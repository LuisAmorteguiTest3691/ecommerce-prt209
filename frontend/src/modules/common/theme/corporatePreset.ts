import Aura from '@primeuix/themes/aura'
import { definePreset } from '@primeuix/themes'

export const CorporatePreset = definePreset(Aura, {
  semantic: {
    primary: {
      50: '#e8f4ed',
      100: '#c6e2d2',
      200: '#94c7ab',
      300: '#5fa882',
      400: '#2e8a5a',
      500: '#006935',
      600: '#005d2f',
      700: '#004f28',
      800: '#004021',
      900: '#00321a',
      950: '#002413',
    },
    colorScheme: {
      dark: {
        surface: {
          0: '#ffffff',
          50: '#eef6f1',
          100: '#d6e7dd',
          200: '#b9d1c3',
          300: '#a3bdae',
          400: '#86a594',
          500: '#5f7d6c',
          600: '#3e5a4a',
          700: '#22372b',
          800: '#14241b',
          900: '#0a1510',
          950: '#050d09',
        },
        primary: {
          color: '#8cc63f',
          contrastColor: '#03140a',
          hoverColor: '#a3e05a',
          activeColor: '#b9e08a',
        },
        highlight: {
          background: 'rgba(140, 198, 63, 0.16)',
          focusBackground: 'rgba(140, 198, 63, 0.26)',
          color: '#d9f5b5',
          focusColor: '#ffffff',
        },
        focusRing: {
          color: '#5eead4',
        },
        formField: {
          background: 'rgba(3, 12, 8, 0.75)',
          disabledBackground: 'rgba(20, 36, 27, 0.6)',
          filledBackground: 'rgba(3, 12, 8, 0.75)',
          borderColor: 'rgba(94, 234, 212, 0.22)',
          hoverBorderColor: 'rgba(94, 234, 212, 0.5)',
          focusBorderColor: '#5eead4',
        },
        content: {
          background: '#0a1510',
          hoverBackground: 'rgba(94, 234, 212, 0.06)',
          borderColor: 'rgba(94, 234, 212, 0.14)',
        },
        overlay: {
          select: {
            background: '#07120d',
            borderColor: 'rgba(94, 234, 212, 0.3)',
          },
          popover: {
            background: '#07120d',
            borderColor: 'rgba(94, 234, 212, 0.3)',
          },
          modal: {
            background: '#07120d',
            borderColor: 'rgba(94, 234, 212, 0.3)',
          },
        },
        list: {
          option: {
            focusBackground: 'rgba(94, 234, 212, 0.1)',
          },
        },
        navigation: {
          item: {
            focusBackground: 'rgba(94, 234, 212, 0.1)',
            activeBackground: 'rgba(140, 198, 63, 0.16)',
          },
        },
        mask: {
          background: 'rgba(0, 8, 4, 0.7)',
        },
      },
    },
  },
  components: {
    datatable: {
      header: { background: 'transparent' },
      headerCell: { background: 'rgba(94, 234, 212, 0.05)' },
      row: { background: 'transparent' },
      footerCell: { background: 'transparent' },
      footer: { background: 'transparent' },
    },
    paginator: {
      root: { background: 'transparent' },
    },
  },
})
