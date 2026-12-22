const DAY = 24 * 60;

function minutesOf(slot) {
    const [hours, minutes] = slot.querySelector('[data-start]').value.split(':').map(Number);
    return {start: hours * 60 + minutes, length: slot.querySelector('[data-length]').value * 60};
}

function draw(preview, from, to, carried) {
    const bar = document.createElement('b');
    bar.style.left = `${from * 100 / DAY}%`;
    bar.style.width = `${(to - from) * 100 / DAY}%`;
    bar.classList.toggle('carried', carried);
    preview.append(bar);
}

function showPreview() {
    const preview = document.querySelector('[data-preview]');
    if (!preview) return;
    preview.querySelectorAll('b').forEach(bar => bar.remove());
    document.querySelectorAll('[data-slot]').forEach(slot => {
        const {start, length} = minutesOf(slot);
        if (!(start >= 0 && length > 0 && length <= DAY)) return;
        draw(preview, start, Math.min(DAY, start + length), false);
        if (start + length > DAY) draw(preview, 0, start + length - DAY, true);
    });
}

document.querySelectorAll('[data-confirm]').forEach(button => button.addEventListener('click', event => {
    if (!confirm(button.dataset.confirm)) event.preventDefault();
}));
document.addEventListener('input', showPreview);
showPreview();
