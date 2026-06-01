/** @type {import('tailwindcss').Config} */
export default {
  content: [
    './index.html',
    './src/**/*.{vue,js,ts,jsx,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        brand: '#0051FF',
        surface: '#FFFFFF',
        dark: '#000000',
        'text-primary': '#171717',
        'text-secondary': '#737373',
        'divider': '#E5E5E5',
        danger: '#DC2626',
        safe: '#16A34A',
      },
      fontSize: {
        'elderly': '1.125rem',
        'elderly-lg': '1.5rem',
        'elderly-xl': '2rem',
        'elderly-2xl': '3rem',
        'elderly-3xl': '3.75rem',
      },
      spacing: {
        'elderly-touch': '3rem',
      },
    },
  },
  plugins: [],
}
