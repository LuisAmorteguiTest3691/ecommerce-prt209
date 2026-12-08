<script setup lang="ts">
import Button from 'primevue/button'
import FloatLabel from 'primevue/floatlabel'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Password from 'primevue/password'
import { useToast } from 'primevue/usetoast'
import { reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

import logo from '@/assets/images/thomas-greg-logo.png'
import type { ApiError } from '@/modules/common/http/types'

import { useAuthStore } from '../store/auth.store'

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const SPECIAL_CHARACTER_PATTERN = /[^a-zA-Z0-9]/

const authStore = useAuthStore()
const router = useRouter()
const toast = useToast()

const form = reactive({ userName: '', email: '', password: '', passwordConfirm: '' })
const errors = reactive({ userName: '', email: '', password: '', passwordConfirm: '' })
const loading = ref(false)

function validate(): boolean {
  errors.userName = form.userName.trim() ? '' : 'El usuario es obligatorio.'
  errors.email = EMAIL_PATTERN.test(form.email.trim()) ? '' : 'Ingresa un correo válido.'
  if (form.password.length < 8) {
    errors.password = 'La contraseña debe tener al menos 8 caracteres.'
  } else if (!SPECIAL_CHARACTER_PATTERN.test(form.password)) {
    errors.password = 'La contraseña debe contener al menos un carácter especial.'
  } else {
    errors.password = ''
  }
  errors.passwordConfirm =
    form.passwordConfirm === form.password ? '' : 'Las contraseñas no coinciden.'
  return !errors.userName && !errors.email && !errors.password && !errors.passwordConfirm
}

async function submit() {
  if (!validate()) {
    return
  }
  loading.value = true
  try {
    await authStore.register({
      userName: form.userName.trim(),
      email: form.email.trim(),
      password: form.password,
      passwordConfirm: form.passwordConfirm,
    })
    toast.add({
      severity: 'success',
      summary: 'Cuenta creada',
      detail: `Bienvenido, ${authStore.user?.userName}`,
      life: 3000,
    })
    await router.push({ name: 'home' })
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'No se pudo crear la cuenta',
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-page">
    <div class="register-glow" />

    <main class="register-content">
      <section class="register-card">
        <img :src="logo" alt="Thomas Greg & Sons" class="register-logo" />
        <h1 class="register-title">Crear cuenta</h1>
        <p class="register-subtitle">Regístrate para comprar en la tienda</p>

        <form class="register-form" @submit.prevent="submit">
          <div class="field">
            <FloatLabel variant="on">
              <InputText
                id="register-user"
                v-model="form.userName"
                maxlength="50"
                autocomplete="username"
                :invalid="!!errors.userName"
                fluid
              />
              <label for="register-user">Usuario</label>
            </FloatLabel>
            <Message v-if="errors.userName" severity="error" size="small" variant="simple">
              {{ errors.userName }}
            </Message>
          </div>

          <div class="field">
            <FloatLabel variant="on">
              <InputText
                id="register-email"
                v-model="form.email"
                type="email"
                maxlength="150"
                autocomplete="email"
                :invalid="!!errors.email"
                fluid
              />
              <label for="register-email">Correo</label>
            </FloatLabel>
            <Message v-if="errors.email" severity="error" size="small" variant="simple">
              {{ errors.email }}
            </Message>
          </div>

          <div class="field">
            <FloatLabel variant="on">
              <Password
                input-id="register-password"
                v-model="form.password"
                :feedback="false"
                toggle-mask
                autocomplete="new-password"
                :invalid="!!errors.password"
                fluid
              />
              <label for="register-password">Contraseña</label>
            </FloatLabel>
            <Message v-if="errors.password" severity="error" size="small" variant="simple">
              {{ errors.password }}
            </Message>
            <small v-else class="field-hint">Mínimo 8 caracteres y un carácter especial.</small>
          </div>

          <div class="field">
            <FloatLabel variant="on">
              <Password
                input-id="register-password-confirm"
                v-model="form.passwordConfirm"
                :feedback="false"
                toggle-mask
                autocomplete="new-password"
                :invalid="!!errors.passwordConfirm"
                fluid
              />
              <label for="register-password-confirm">Confirmar contraseña</label>
            </FloatLabel>
            <Message v-if="errors.passwordConfirm" severity="error" size="small" variant="simple">
              {{ errors.passwordConfirm }}
            </Message>
          </div>

          <Button
            type="submit"
            label="Crear cuenta"
            icon="pi pi-user-plus"
            :loading="loading"
            class="btn-flash"
            fluid
          />
        </form>

        <p class="register-footer">
          ¿Ya tienes cuenta?
          <RouterLink :to="{ name: 'login' }" class="register-link">Inicia sesión</RouterLink>
        </p>
      </section>
    </main>
  </div>
</template>

<style scoped>
.register-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: linear-gradient(
    125deg,
    #002413,
    #004f28,
    #006935,
    #2e8a5a,
    #8cc63f,
    #006935,
    #00321a
  );
  background-size: 400% 400%;
  animation: gradient-shift 18s ease-in-out infinite;
}

.register-glow {
  position: absolute;
  inset: -20%;
  background:
    radial-gradient(circle at 20% 25%, rgb(255 255 255 / 0.18), transparent 40%),
    radial-gradient(circle at 80% 75%, rgb(140 198 63 / 0.25), transparent 45%);
  pointer-events: none;
}

.register-content {
  position: relative;
  z-index: 1;
  display: flex;
  min-height: 100vh;
  align-items: center;
  justify-content: center;
  padding: 2.5rem 1.5rem;
}

.register-card {
  width: 100%;
  max-width: 28rem;
  padding: 2.25rem 2rem;
  border-radius: 1.5rem;
  background: rgb(255 255 255 / 0.96);
  box-shadow: 0 30px 60px -15px rgb(0 36 19 / 0.55);
  animation: card-rise 0.6s cubic-bezier(0.22, 1, 0.36, 1);
}

.register-logo {
  display: block;
  width: 180px;
  aspect-ratio: 425 / 220;
  margin: 0 auto 1rem;
}

.register-title {
  color: var(--p-primary-800);
  font-size: 1.75rem;
  font-weight: 700;
  text-align: center;
}

.register-subtitle {
  margin: 0.25rem 0 1.75rem;
  color: var(--p-surface-500);
  text-align: center;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.field-hint {
  color: var(--p-surface-400);
  font-size: 0.75rem;
}

.register-footer {
  margin-top: 1.5rem;
  color: var(--p-surface-500);
  font-size: 0.9rem;
  text-align: center;
}

.register-link {
  color: var(--p-primary-700);
  font-weight: 600;
}

.register-link:hover {
  text-decoration: underline;
}

@keyframes gradient-shift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

@keyframes card-rise {
  from {
    opacity: 0;
    translate: 0 1.5rem;
  }
  to {
    opacity: 1;
    translate: 0 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  .register-page,
  .register-card {
    animation: none;
  }
}
</style>
