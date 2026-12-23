const all = selector => [...document.querySelectorAll(selector)];
const capitalized = text => text.charAt(0).toUpperCase() + text.slice(1);
const input = document.querySelector('#code');

function showTime() {
    const now = new Date();
    all('[data-clock]').forEach(clock => clock.textContent = now.toLocaleTimeString('es-ES', {hour: '2-digit', minute: '2-digit'}));
    all('[data-day]').forEach(day => day.textContent = capitalized(now.toLocaleDateString('es-ES', {weekday: 'long', day: 'numeric', month: 'long'})));
}

function type(text) {
    if (input.value.length < input.maxLength) input.value += text;
    input.focus();
}

function show(keys) {
    all('[data-keys]').forEach(board => board.hidden = board.dataset.keys !== keys);
    input.focus();
}

function buildLetters() {
    all('[data-row]').forEach(row => [...row.dataset.row].forEach(letter => {
        const key = document.createElement('button');
        key.type = 'button';
        key.dataset.key = key.textContent = letter;
        row.append(key);
    }));
}

function countDown() {
    all('[data-countdown]').forEach(counter => counter.textContent = Math.max(0, counter.textContent - 1));
}

if (input) {
    buildLetters();
    all('[data-key]').forEach(key => key.addEventListener('click', () => type(key.dataset.key)));
    all('[data-show]').forEach(key => key.addEventListener('click', () => show(key.dataset.show)));
    all('[data-erase]').forEach(key => key.addEventListener('click', () => {
        input.value = input.value.slice(0, -1);
        input.focus();
    }));
    input.setSelectionRange(input.value.length, input.value.length);
}

all('[data-once]').forEach(form => form.addEventListener('submit', () => form.querySelector('button').disabled = true));
setInterval(showTime, 1000);
setInterval(countDown, 1000);
