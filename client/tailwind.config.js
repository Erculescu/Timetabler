/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {
            colors: {
                primary: '#c5c5c9',
                secondary: '#464CFA',
            },
            fontFamily: {
                sans: ['Arial', 'sans-serif'],
            },
        },
    },
    plugins: [],
}
