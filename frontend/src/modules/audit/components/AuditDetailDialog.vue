<script setup lang="ts">
import Dialog from 'primevue/dialog'
import Tag from 'primevue/tag'
import { computed } from 'vue'

import { formatDateTime } from '@/modules/common/utils/format'

import { AUDIT_ACTION_META, AUDIT_ENTITY_LABELS, type AuditLog } from '../types/audit.types'

const props = defineProps<{
  log: AuditLog | null
  userName: string
}>()

const visible = defineModel<boolean>('visible', { required: true })

const action = computed(() => (props.log?.action ? AUDIT_ACTION_META[props.log.action] : null))

function prettyJson(value: string | null): string {
  if (!value) {
    return ''
  }
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}
</script>

<template>
  <Dialog
    v-model:visible="visible"
    header="Detalle de auditoría"
    modal
    :draggable="false"
    :style="{ width: '40rem' }"
    :breakpoints="{ '640px': '94vw' }"
  >
    <div v-if="log" class="audit-detail">
      <dl class="audit-meta">
        <div>
          <dt>Fecha</dt>
          <dd>{{ formatDateTime(log.occurredAt) }}</dd>
        </div>
        <div>
          <dt>Usuario</dt>
          <dd>{{ userName }}</dd>
        </div>
        <div>
          <dt>Entidad</dt>
          <dd>{{ AUDIT_ENTITY_LABELS[log.entityName] ?? log.entityName }} #{{ log.entityId }}</dd>
        </div>
        <div>
          <dt>Acción</dt>
          <dd>
            <Tag v-if="action" :value="action.label" :severity="action.severity" />
          </dd>
        </div>
      </dl>

      <div class="audit-values">
        <section v-if="log.oldValues">
          <h3 class="values-title">Valores anteriores</h3>
          <pre class="values-code">{{ prettyJson(log.oldValues) }}</pre>
        </section>
        <section>
          <h3 class="values-title">Valores registrados</h3>
          <pre v-if="log.newValues" class="values-code">{{ prettyJson(log.newValues) }}</pre>
          <p v-else class="text-sm text-muted-color">Sin datos registrados.</p>
        </section>
      </div>
    </div>
  </Dialog>
</template>

<style scoped>
.audit-detail {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.audit-meta {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(12rem, 1fr));
  gap: 1rem;
  padding: 1rem 1.25rem;
  border-radius: 0.75rem;
  background: var(--neo-panel-soft);
}

.audit-meta dt {
  color: var(--p-text-muted-color);
  font-size: 0.72rem;
  font-weight: 600;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

.audit-meta dd {
  margin-top: 0.2rem;
  color: var(--p-text-color);
  font-weight: 600;
}

.audit-values {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(16rem, 1fr));
  gap: 1rem;
}

.values-title {
  margin-bottom: 0.5rem;
  color: var(--p-text-muted-color);
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

.values-code {
  overflow: auto;
  max-height: 20rem;
  padding: 1rem;
  border-radius: 0.75rem;
  background: #00321a;
  color: #d9f2c2;
  font-size: 0.8rem;
  line-height: 1.5;
}
</style>
