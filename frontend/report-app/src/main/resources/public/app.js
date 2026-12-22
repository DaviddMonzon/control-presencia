const all = selector => [...document.querySelectorAll(selector)];
const capitalized = text => text.charAt(0).toUpperCase() + text.slice(1);

function showNow() {
    const now = new Date();
    const day = `${now.toLocaleDateString('es-ES', {weekday: 'long'})} ${now.getDate()} ${now.toLocaleDateString('es-ES', {month: 'short'})}`;
    all('[data-now]').forEach(clock => clock.textContent = `${capitalized(day)} · ${now.toLocaleTimeString('es-ES', {hour: '2-digit', minute: '2-digit'})}`);
}

all('[data-filters]').forEach(form => form.addEventListener('change', () => form.requestSubmit()));
all('form[method=post]').forEach(form => form.addEventListener('submit', () => setTimeout(() => form.querySelectorAll('button').forEach(button => button.disabled = true))));
all('[data-link]').forEach(row => row.addEventListener('click', event => {
    if (!event.target.closest('a, button')) location.href = row.dataset.link;
}));
setInterval(showNow, 1000);
