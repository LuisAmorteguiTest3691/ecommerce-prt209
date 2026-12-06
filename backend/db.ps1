param(
    [Parameter(Position = 0)][string]$Command,
    [Parameter(Position = 1)][string]$Action,
    [Parameter(Position = 2)][string]$Name,
    [switch]$NoBuild
)

$ErrorActionPreference = 'Stop'
$Root = $PSScriptRoot
$MigrationsDir = Join-Path $Root 'infrastructure\src\main\resources\db\migration'
$SnapshotFile = Join-Path $Root 'infrastructure\src\main\resources\db\snapshot\ModelSnapshot.sql'
$AppConfig = Join-Path $Root 'api\src\main\resources\application.yml'
$LogDir = Join-Path $Root 'api\target'

function Show-Usage {
    Write-Host ''
    Write-Host 'Uso:'
    Write-Host '  .\db.ps1 migrations add <Nombre>     Genera una migración con los cambios del modelo y actualiza el snapshot'
    Write-Host '  .\db.ps1 migrations remove           Elimina la última migración si no ha sido aplicada'
    Write-Host '  .\db.ps1 migrations list             Lista las migraciones y su estado'
    Write-Host '  .\db.ps1 database update [<Nombre>]  Aplica las migraciones pendientes, opcionalmente hasta <Nombre>'
    Write-Host ''
    Write-Host 'Opciones:'
    Write-Host '  -NoBuild                             No compila el proyecto antes de ejecutar'
    Write-Host ''
}

function Initialize-Environment {
    if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = [Environment]::GetEnvironmentVariable('DB_PASSWORD', 'User') }
    if (-not $env:DB_PASSWORD) { throw 'La variable de entorno DB_PASSWORD no está definida' }
    if (-not $env:DB_USERNAME) { $env:DB_USERNAME = [Environment]::GetEnvironmentVariable('DB_USERNAME', 'User') }
    if (-not $env:DB_USERNAME) { $env:DB_USERNAME = 'ecommerce_app' }
}

function Get-DbConnection {
    $url = $env:SPRING_DATASOURCE_URL
    if (-not $url) {
        $match = Select-String -Path $AppConfig -Pattern 'url:\s*(jdbc:sqlserver:\S+)' | Select-Object -First 1
        $url = $match.Matches[0].Groups[1].Value
    }
    if ($url -notmatch 'jdbc:sqlserver://([^;:/]+)(:(\d+))?') { throw "URL de conexión no válida: $url" }
    $server = if ($Matches[3]) { "$($Matches[1]),$($Matches[3])" } else { $Matches[1] }
    if ($url -notmatch 'databaseName=([^;]+)') { throw "La URL no indica databaseName: $url" }
    [pscustomobject]@{ Server = $server; Database = $Matches[1] }
}

function Get-AppliedVersions {
    $connection = Get-DbConnection
    $query = "SET NOCOUNT ON; IF OBJECT_ID('flyway_schema_history') IS NOT NULL SELECT version FROM flyway_schema_history WHERE success = 1 AND version IS NOT NULL"
    $env:SQLCMDPASSWORD = $env:DB_PASSWORD
    try {
        $result = & sqlcmd -S $connection.Server -d $connection.Database -U $env:DB_USERNAME -C -h -1 -W -b -Q $query
        if ($LASTEXITCODE -ne 0) { throw "No fue posible consultar la base de datos: $result" }
    }
    finally {
        Remove-Item Env:SQLCMDPASSWORD -ErrorAction SilentlyContinue
    }
    $result | ForEach-Object { "$_".Trim() } | Where-Object { $_ }
}

function Get-Migrations {
    if (-not (Test-Path $MigrationsDir)) { return }
    Get-ChildItem $MigrationsDir -Filter 'V*__*.sql' |
        Where-Object { $_.BaseName -match '^V(\d+)__(.+)$' } |
        ForEach-Object {
            $null = $_.BaseName -match '^V(\d+)__(.+)$'
            [pscustomobject]@{ Version = $Matches[1]; Name = $Matches[2]; File = $_ }
        } |
        Sort-Object { [decimal]$_.Version }
}

function Invoke-Build {
    if ($NoBuild) { return }
    Write-Host 'Compilando el proyecto...'
    Push-Location $Root
    try {
        & (Join-Path $Root 'mvnw.cmd') -q -DskipTests package
        if ($LASTEXITCODE -ne 0) { throw 'La compilación falló' }
    }
    finally {
        Pop-Location
    }
}

function Get-AppJar {
    $jar = Get-ChildItem (Join-Path $Root 'api\target') -Filter 'api-*.jar' -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notlike '*-plain.jar' } |
        Select-Object -First 1
    if (-not $jar) { throw 'No se encontró el jar de la API, ejecuta el comando sin -NoBuild' }
    $jar.FullName
}

function Invoke-App([string[]]$Arguments) {
    $all = @('-jar', (Get-AppJar), '--spring.main.web-application-type=none', '--spring.main.banner-mode=off') + $Arguments
    $argumentLine = ($all | ForEach-Object { if ($_ -match '\s') { '"' + $_ + '"' } else { $_ } }) -join ' '
    $outLog = Join-Path $LogDir 'db-tool.log'
    $errLog = Join-Path $LogDir 'db-tool-error.log'
    $process = Start-Process java -ArgumentList $argumentLine -NoNewWindow -Wait -PassThru -RedirectStandardOutput $outLog -RedirectStandardError $errLog
    if ($process.ExitCode -ne 0) {
        Get-Content $outLog, $errLog | Select-String 'ERROR|Caused by|Exception' | Select-Object -First 15 | ForEach-Object { Write-Host $_ -ForegroundColor Red }
        throw "La aplicación terminó con error, revisa $outLog"
    }
}

function Get-SchemaArguments([string]$ScriptAction, [string]$Target) {
    @(
        '--spring.flyway.enabled=false',
        '--spring.jpa.hibernate.ddl-auto=none',
        "--spring.jpa.properties.jakarta.persistence.schema-generation.scripts.action=$ScriptAction",
        "--spring.jpa.properties.jakarta.persistence.schema-generation.scripts.create-target=$Target",
        '--spring.jpa.properties.hibernate.hbm2ddl.create_namespaces=true',
        '--spring.jpa.properties.hibernate.hbm2ddl.delimiter=;',
        '--spring.jpa.properties.hibernate.format_sql=true'
    )
}

function Test-EmptyFile([string]$Path) {
    (-not (Test-Path $Path)) -or [string]::IsNullOrWhiteSpace((Get-Content $Path -Raw))
}

function Format-SqlBatches([string]$Path) {
    $lines = Get-Content $Path | ForEach-Object { $_.TrimEnd() }
    $output = foreach ($line in $lines) {
        $line
        if ($line -match ';$') { 'GO'; '' }
    }
    [IO.File]::WriteAllLines($Path, [string[]]$output, (New-Object Text.UTF8Encoding $false))
}

function Update-Snapshot {
    New-Item -ItemType Directory -Force (Split-Path $SnapshotFile) | Out-Null
    if (Test-Path $SnapshotFile) { Remove-Item $SnapshotFile }
    Invoke-App (Get-SchemaArguments 'create' $SnapshotFile)
    Format-SqlBatches $SnapshotFile
}

function Add-Migration {
    if (-not $Name) { throw 'Debes indicar el nombre: .\db.ps1 migrations add <Nombre>' }
    if ($Name -notmatch '^[A-Za-z][A-Za-z0-9_]*$') { throw 'El nombre solo puede tener letras, números y guion bajo, y debe empezar por letra' }
    $migrations = @(Get-Migrations)
    if ($migrations | Where-Object { $_.Name -eq $Name }) { throw "Ya existe una migración llamada $Name" }
    $applied = @(Get-AppliedVersions)
    $pending = @($migrations | Where-Object { $applied -notcontains $_.Version })
    if ($pending.Count -gt 0) { throw "Hay migraciones sin aplicar ($(($pending | ForEach-Object { $_.Name }) -join ', ')). Ejecuta primero: .\db.ps1 database update" }
    Invoke-Build
    New-Item -ItemType Directory -Force $MigrationsDir | Out-Null
    $version = Get-Date -Format 'yyyyMMddHHmmss'
    $file = Join-Path $MigrationsDir "V${version}__$Name.sql"
    Write-Host 'Comparando el modelo con la base de datos...'
    Invoke-App (Get-SchemaArguments 'update' $file)
    if (Test-EmptyFile $file) {
        Remove-Item $file -ErrorAction SilentlyContinue
        Write-Host 'No hay cambios en el modelo, no se creó ninguna migración' -ForegroundColor Yellow
        return
    }
    Format-SqlBatches $file
    Write-Host 'Actualizando el snapshot del modelo...'
    Update-Snapshot
    Write-Host "Migración creada: $(Split-Path $file -Leaf)" -ForegroundColor Green
    Write-Host "Snapshot actualizado: $(Split-Path $SnapshotFile -Leaf)" -ForegroundColor Green
}

function Remove-Migration {
    $migrations = @(Get-Migrations)
    if ($migrations.Count -eq 0) { throw 'No hay migraciones para eliminar' }
    $last = $migrations[$migrations.Count - 1]
    if (@(Get-AppliedVersions) -contains $last.Version) {
        throw "La migración $($last.Name) ya fue aplicada. Flyway no la revierte: crea una nueva migración con el cambio inverso"
    }
    Remove-Item $last.File.FullName
    if ($migrations.Count -eq 1 -and (Test-Path $SnapshotFile)) { Remove-Item $SnapshotFile }
    Write-Host "Migración eliminada: $($last.File.Name)" -ForegroundColor Green
}

function Show-Migrations {
    $migrations = @(Get-Migrations)
    if ($migrations.Count -eq 0) { Write-Host 'No hay migraciones'; return }
    $applied = @(Get-AppliedVersions)
    $migrations |
        ForEach-Object {
            [pscustomobject]@{
                Version = $_.Version
                Nombre  = $_.Name
                Estado  = if ($applied -contains $_.Version) { 'Aplicada' } else { 'Pendiente' }
            }
        } |
        Format-Table -AutoSize | Out-Host
}

function Update-Database {
    $migrations = @(Get-Migrations)
    if ($migrations.Count -eq 0) { throw 'No hay migraciones, crea una con: .\db.ps1 migrations add <Nombre>' }
    $location = 'filesystem:' + ($MigrationsDir -replace '\\', '/')
    $arguments = @('--spring.flyway.enabled=true', "--spring.flyway.locations=$location")
    if ($Name) {
        $target = $migrations | Where-Object { $_.Name -eq $Name } | Select-Object -First 1
        if (-not $target) { throw "No existe la migración $Name" }
        $later = @(@(Get-AppliedVersions) | Where-Object { [decimal]$_ -gt [decimal]$target.Version })
        if ($later.Count -gt 0) { throw "Ya hay migraciones posteriores a $Name aplicadas. Flyway no revierte migraciones" }
        $arguments += "--spring.flyway.target=$($target.Version)"
        $arguments += '--spring.jpa.hibernate.ddl-auto=none'
    }
    else {
        $arguments += '--spring.jpa.hibernate.ddl-auto=validate'
    }
    Invoke-Build
    Write-Host 'Aplicando migraciones...'
    Invoke-App $arguments
    Write-Host 'Base de datos actualizada' -ForegroundColor Green
    Show-Migrations
}

try {
    Initialize-Environment
    switch ("$Command $Action".Trim()) {
        'migrations add' { Add-Migration }
        'migrations remove' { Remove-Migration }
        'migrations list' { Show-Migrations }
        'database update' { Update-Database }
        default { Show-Usage }
    }
}
catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
