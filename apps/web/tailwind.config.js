/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        ghost: {
          ink: '#15171a',
          muted: '#738a94',
          surface: '#f9fafb',
          subtle: '#f4f6f8',
          border: '#e5e7eb',
          line: '#e5eff5',
          accent: '#30cf43',
          danger: '#f50b23',
        },
      },
      fontFamily: {
        sans: ['Inter', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'Roboto', 'sans-serif'],
        serif: ['Newsreader', 'Georgia', 'Cambria', 'serif'],
      },
    },
  },
  plugins: [],
};
