import '@fontsource-variable/inter'
import 'primeicons/primeicons.css'
import './assets/main.css'

import { createPinia } from 'pinia'
import PrimeVue from 'primevue/config'
import ConfirmationService from 'primevue/confirmationservice'
import ToastService from 'primevue/toastservice'
import Tooltip from 'primevue/tooltip'
import { createApp } from 'vue'

import App from './App.vue'
import { CorporatePreset } from './modules/common/theme/corporatePreset'
import router from './router'

const app = createApp(App)

app.use(PrimeVue, {
  theme: {
    preset: CorporatePreset,
    options: {
      darkModeSelector: '.app-dark',
    },
  },
  locale: {
    accept: 'Sí',
    reject: 'No',
    cancel: 'Cancelar',
    clear: 'Limpiar',
    today: 'Hoy',
    firstDayOfWeek: 1,
    dayNames: ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'],
    dayNamesShort: ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'],
    dayNamesMin: ['Do', 'Lu', 'Ma', 'Mi', 'Ju', 'Vi', 'Sá'],
    monthNames: [
      'Enero',
      'Febrero',
      'Marzo',
      'Abril',
      'Mayo',
      'Junio',
      'Julio',
      'Agosto',
      'Septiembre',
      'Octubre',
      'Noviembre',
      'Diciembre',
    ],
    monthNamesShort: [
      'Ene',
      'Feb',
      'Mar',
      'Abr',
      'May',
      'Jun',
      'Jul',
      'Ago',
      'Sep',
      'Oct',
      'Nov',
      'Dic',
    ],
    emptyMessage: 'No hay opciones disponibles',
    emptyFilterMessage: 'No se encontraron resultados',
    startsWith: 'Comienza con',
    contains: 'Contiene',
    notContains: 'No contiene',
    endsWith: 'Termina con',
    equals: 'Igual a',
    notEquals: 'Diferente de',
    noFilter: 'Sin filtro',
    matchAll: 'Cumplir todas',
    matchAny: 'Cumplir alguna',
    addRule: 'Agregar condición',
    removeRule: 'Quitar condición',
    apply: 'Aplicar',
  },
})
app.use(ToastService)
app.use(ConfirmationService)
app.directive('tooltip', Tooltip)
app.use(createPinia())
app.use(router)

app.mount('#app')
