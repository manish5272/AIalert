const message = document.getElementById('message');
if (location.search.includes('logout')) message.textContent = 'You’re logged out.';

document.getElementById('login').onsubmit = async e => {
    e.preventDefault();
    const token = document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];
    const res = await fetch('/login', {
        method: 'POST',
        headers: { 'X-XSRF-TOKEN': token },
        body: new URLSearchParams(new FormData(e.target))
    });
    if (res.ok && !res.url.includes('error')) location.href = '/';
    else message.textContent = 'Login failed. Check your username and password.';
};