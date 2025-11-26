async function loginUser() {
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value.trim();
    const statusEl = document.getElementById('loginStatus');

    statusEl.textContent = '';
    statusEl.classList.remove('error');

    if (!username || !password) {
        statusEl.textContent = 'Unesi korisničko ime i lozinku.';
        statusEl.classList.add('error');
        return;
    }

    try {
        const resp = await fetch('/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (!resp.ok) {
            const text = await resp.text();
            statusEl.textContent = 'Neuspešna prijava: ' + text;
            statusEl.classList.add('error');
            return;
        }

        const data = await resp.json();

        localStorage.setItem('jwtToken', data.token);
        localStorage.setItem('currentUsername', username);

        statusEl.textContent = 'Uspešna prijava, preusmeravanje...';

        setTimeout(() => {
            window.location.href = '/gallery.html';
        }, 500);

    } catch (e) {
        statusEl.textContent = 'Greška prilikom povezivanja sa serverom.';
        statusEl.classList.add('error');
    }
}
