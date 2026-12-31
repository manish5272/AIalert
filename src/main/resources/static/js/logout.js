document.querySelector('a[href="/logout"]').onclick = async e => {
    e.preventDefault();
    const token = document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];
    await fetch('/logout', { method: 'POST', headers: { 'X-XSRF-TOKEN': token } });
    location.href = '/login.html?logout';
};