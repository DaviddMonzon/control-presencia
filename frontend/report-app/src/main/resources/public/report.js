const REFRESH = 20000;

function reload() {
    if (document.hidden || document.activeElement.matches('input, select')) return;
    fetch('/health').then(answer => answer.ok && location.reload()).catch(() => {});
}

if (document.querySelector('[data-live]')) setInterval(reload, REFRESH);
