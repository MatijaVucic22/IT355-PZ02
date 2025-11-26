async function registerUser() {
    const username = document.getElementById('regUsername').value.trim();
    const email = document.getElementById('regEmail').value.trim();
    const password = document.getElementById('regPassword').value.trim();
    const statusEl = document.getElementById('registerStatus');

    statusEl.textContent = '';
    statusEl.classList.remove('error');

    if (!username || !email || !password) {
        statusEl.textContent = 'Popuni sva polja.';
        statusEl.classList.add('error');
        return;
    }

    try {
        const resp = await fetch('/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, password })
        });

        if (!resp.ok) {
            const text = await resp.text();
            statusEl.textContent = 'Greška: ' + text;
            statusEl.classList.add('error');
            return;
        }

        // backend vraća plain text "User registered successfully"
        const text = await resp.text();
        statusEl.textContent = text || 'Uspešna registracija!';

        setTimeout(() => {
            window.location.href = '/login.html';
        }, 800);

    } catch (e) {
        statusEl.textContent = 'Greška prilikom povezivanja sa serverom.';
        statusEl.classList.add('error');
    }

}
