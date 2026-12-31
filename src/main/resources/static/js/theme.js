let saved;
try { saved = localStorage.getItem('theme'); } catch (e) {}
const system = matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark';
document.documentElement.dataset.theme = saved || system;

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('theme').onclick = () => {
        const root = document.documentElement;
        root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark';
        try { localStorage.setItem('theme', root.dataset.theme); } catch (e) {}
    };
});