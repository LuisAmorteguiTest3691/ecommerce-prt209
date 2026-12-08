<script setup lang="ts">
import Button from 'primevue/button'
import FloatLabel from 'primevue/floatlabel'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import { useToast } from 'primevue/usetoast'
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import logo from '@/assets/images/thomas-greg-logo.png'
import type { ApiError } from '@/modules/common/http/types'

import { useAuthStore } from '../store/auth.store'

const INTRO_DURATION_MS = 2200
const FLIGHT_DURATION_MS = 1300

const authStore = useAuthStore()
const router = useRouter()
const toast = useToast()

const form = reactive({ email: '', password: '' })
const loading = ref(false)
const ready = ref(false)
const logoLanded = ref(false)
const floatingLogo = ref<HTMLElement | null>(null)
const floatingImage = ref<HTMLImageElement | null>(null)
const cardLogo = ref<HTMLImageElement | null>(null)
let introTimer: ReturnType<typeof setTimeout> | undefined

onMounted(() => {
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  introTimer = setTimeout(() => showForm(reduceMotion), reduceMotion ? 0 : INTRO_DURATION_MS)
})

onBeforeUnmount(() => clearTimeout(introTimer))

async function showForm(reduceMotion: boolean) {
  ready.value = true
  await nextTick()

  const floating = floatingLogo.value
  const from = floatingImage.value?.getBoundingClientRect()
  const to = cardLogo.value?.getBoundingClientRect()
  if (reduceMotion || !floating || !from || !to) {
    logoLanded.value = true
    return
  }

  const currentScale = Number(getComputedStyle(floating).scale) || 1
  const dx = to.left + to.width / 2 - (from.left + from.width / 2)
  const dy = to.top + to.height / 2 - (from.top + from.height / 2)

  const flight = floating.animate(
    [
      {
        translate: '-50% -50%',
        scale: `${currentScale}`,
        boxShadow: '0 25px 50px -12px rgb(0 36 19 / 0.5)',
      },
      {
        translate: `calc(-50% + ${dx}px) calc(-50% + ${dy}px)`,
        scale: `${currentScale * (to.width / from.width)}`,
        boxShadow: '0 0 0 0 rgb(0 36 19 / 0)',
      },
    ],
    { duration: FLIGHT_DURATION_MS, easing: 'cubic-bezier(0.65, 0, 0.35, 1)', fill: 'forwards' },
  )
  await flight.finished
  logoLanded.value = true
}

async function submit() {
  loading.value = true
  try {
    await authStore.login(form)
    toast.add({
      severity: 'success',
      summary: 'Bienvenido',
      detail: authStore.user?.userName,
      life: 3000,
    })
    await router.push({ name: 'home' })
  } catch (error) {
    toast.add({
      severity: 'error',
      summary: 'No se pudo iniciar sesión',
      detail: (error as ApiError).message,
      life: 5000,
    })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page" :class="{ 'is-ready': ready }">
    <div class="login-glow" />

    <div class="login-lines" aria-hidden="true">
      <span v-for="line in 7" :key="line" :class="`line line-${line}`" />
    </div>

    <div v-if="!logoLanded" ref="floatingLogo" class="login-logo">
      <img ref="floatingImage" :src="logo" alt="Thomas Greg & Sons" />
    </div>

    <Transition name="form-rise">
      <main v-if="ready" class="login-content">
        <section class="login-card">
          <img
            ref="cardLogo"
            :src="logo"
            alt="Thomas Greg & Sons"
            class="card-logo"
            :class="{ 'is-visible': logoLanded }"
          />
          <h1 class="text-center text-3xl font-bold text-primary-800">Bienvenido</h1>
          <p class="mt-1 mb-8 text-center text-surface-500">Ingresa con tu cuenta para continuar</p>

          <form class="flex flex-col gap-6" @submit.prevent="submit">
            <FloatLabel variant="on">
              <InputText id="email" v-model="form.email" type="email" autocomplete="email" fluid />
              <label for="email">Correo</label>
            </FloatLabel>
            <FloatLabel variant="on">
              <Password
                input-id="password"
                v-model="form.password"
                :feedback="false"
                toggle-mask
                fluid
                autocomplete="current-password"
              />
              <label for="password">Contraseña</label>
            </FloatLabel>
            <Button
              type="submit"
              label="Ingresar"
              icon="pi pi-sign-in"
              :loading="loading"
              class="login-button mt-2"
              fluid
            />
          </form>
        </section>
        <p class="mt-6 text-center font-display text-xs tracking-[0.2em] text-white/80 uppercase">
          E-commerce · Prueba técnica PRT-209
        </p>
      </main>
    </Transition>
  </div>
</template>

<style scoped>
.login-page {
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

.login-glow {
  position: absolute;
  inset: -20%;
  background:
    radial-gradient(circle at 20% 25%, rgb(255 255 255 / 0.18), transparent 40%),
    radial-gradient(circle at 80% 75%, rgb(140 198 63 / 0.25), transparent 45%);
  animation: glow-drift 14s ease-in-out infinite alternate;
  pointer-events: none;
}

.login-lines {
  position: absolute;
  inset: 0;
  pointer-events: none;
  transition: opacity 0.8s ease;
}

.is-ready .login-lines {
  opacity: 0;
}

.line {
  position: absolute;
  left: -50%;
  width: 200%;
  background: linear-gradient(90deg, transparent 10%, var(--line-color) 50%, transparent 90%);
  clip-path: polygon(0 50%, 50% 0, 100% 50%, 50% 100%);
  filter: blur(0.4px);
  opacity: 0;
  animation: line-sweep 1.6s cubic-bezier(0.65, 0, 0.35, 1) forwards;
}

.line-1 {
  top: 18%;
  height: 4px;
  rotate: -16deg;
  --line-color: #ffffff;
  animation-delay: 0.7s;
}

.line-2 {
  top: 32%;
  height: 10px;
  rotate: -9deg;
  --line-color: #8cc63f;
  animation-delay: 0.85s;
  animation-duration: 1.9s;
}

.line-3 {
  top: 47%;
  height: 6px;
  rotate: 12deg;
  --line-color: #c6e2d2;
  animation-delay: 1s;
  animation-direction: reverse;
}

.line-4 {
  top: 58%;
  height: 16px;
  rotate: -22deg;
  --line-color: rgb(46 138 90 / 0.9);
  animation-delay: 0.75s;
  animation-duration: 2.1s;
}

.line-5 {
  top: 70%;
  height: 3px;
  rotate: 5deg;
  --line-color: #ffffff;
  animation-delay: 1.15s;
  animation-direction: reverse;
}

.line-6 {
  top: 82%;
  height: 10px;
  rotate: -4deg;
  --line-color: #94c7ab;
  animation-delay: 0.95s;
}

.line-7 {
  top: 8%;
  height: 12px;
  rotate: 19deg;
  --line-color: rgb(140 198 63 / 0.8);
  animation-delay: 1.25s;
  animation-direction: reverse;
  animation-duration: 1.4s;
}

.login-logo {
  position: absolute;
  z-index: 2;
  top: 50%;
  left: 50%;
  padding: 1.5rem 2rem;
  border-radius: 1.5rem;
  background: rgb(255 255 255 / 0.95);
  box-shadow: 0 25px 50px -12px rgb(0 36 19 / 0.5);
  translate: -50% -50%;
  scale: 1.15;
  animation: logo-enter 0.9s cubic-bezier(0.34, 1.56, 0.64, 1) both;
  will-change: translate, scale;
}

.login-logo img {
  display: block;
  width: 300px;
  aspect-ratio: 425 / 220;
}

.card-logo {
  display: block;
  width: 260px;
  aspect-ratio: 425 / 220;
  margin: 0 auto 1.5rem;
  visibility: hidden;
}

.card-logo.is-visible {
  visibility: visible;
}

.login-content {
  position: relative;
  z-index: 1;
  display: flex;
  min-height: 100vh;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2.5rem 1.5rem;
}

.login-card {
  width: 100%;
  max-width: 28rem;
  padding: 2.5rem 2rem;
  border-radius: 1.5rem;
  background: rgb(255 255 255 / 0.96);
  box-shadow: 0 30px 60px -15px rgb(0 36 19 / 0.55);
  backdrop-filter: blur(12px);
}

.form-rise-enter-active {
  transition: opacity 0.9s ease 0.3s;
}

.form-rise-enter-from {
  opacity: 0;
}

.login-button {
  position: relative;
  overflow: hidden;
  border-radius: 0.5rem;
  transition:
    box-shadow 0.3s ease,
    filter 0.3s ease;
}

.login-button::after {
  position: absolute;
  top: -50%;
  left: -75%;
  width: 45%;
  height: 200%;
  background: linear-gradient(
    90deg,
    transparent,
    rgb(255 255 255 / 0.15) 30%,
    rgb(255 255 255 / 0.75) 50%,
    rgb(255 255 255 / 0.15) 70%,
    transparent
  );
  content: '';
  pointer-events: none;
  rotate: 20deg;
}

.login-button:not(:disabled):hover {
  box-shadow:
    0 0 0 3px rgb(140 198 63 / 0.35),
    0 10px 25px -8px rgb(0 105 53 / 0.8);
  filter: brightness(1.08);
}

.login-button:not(:disabled):hover::after {
  animation: button-flash 0.75s ease-out;
}

.login-button:not(:disabled):active {
  translate: 0 1px;
}

@keyframes button-flash {
  from {
    left: -75%;
  }
  to {
    left: 130%;
  }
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

@keyframes glow-drift {
  from {
    transform: translate(-4%, -2%) rotate(0deg);
  }
  to {
    transform: translate(4%, 3%) rotate(8deg);
  }
}

@keyframes logo-enter {
  from {
    opacity: 0;
    scale: 0.6;
  }
  to {
    opacity: 1;
    scale: 1.15;
  }
}

@keyframes line-sweep {
  0% {
    opacity: 0;
    transform: translateX(-60%);
  }
  40% {
    opacity: 0.9;
  }
  100% {
    opacity: 0;
    transform: translateX(60%);
  }
}

@media (prefers-reduced-motion: reduce) {
  .login-page,
  .login-glow,
  .line,
  .login-logo,
  .login-button:not(:disabled):hover::after {
    animation: none;
  }

  .form-rise-enter-active {
    transition: none;
  }
}
</style>
