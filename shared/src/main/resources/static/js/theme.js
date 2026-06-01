(function () {
    const root = document.documentElement;
    const btn = document.getElementById('theme-toggle');
    const label = document.getElementById('theme-label');

    function applyTheme(theme) {
        root.setAttribute('data-theme', theme);
        label.textContent = theme === 'dark' ? '[ dark ]' : '[ light ]';
        localStorage.setItem('theme', theme);
    }

    const saved = localStorage.getItem('theme');
    const preferred = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
    applyTheme(saved || preferred);

    btn.addEventListener('click', function () {
        const current = root.getAttribute('data-theme');
        applyTheme(current === 'dark' ? 'light' : 'dark');
    });
})();