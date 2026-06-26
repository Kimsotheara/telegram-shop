/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js}'],
  theme: {
    extend: {
      colors: {
        brand: {
          DEFAULT: '#229ED9', // Telegram blue
          dark: '#1b7fad',
        },
      },
    },
  },
  plugins: [],
}
