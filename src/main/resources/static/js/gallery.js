let jwtToken = null;
let currentUsername = null;
let selectedPhotoId = null;

window.addEventListener('load', () => {
    jwtToken = localStorage.getItem('jwtToken');
    currentUsername = localStorage.getItem('currentUsername');

    console.log('Učitano iz localStorage:', { jwtToken, currentUsername });

    updateCurrentUserInfo();
    loadPhotos();
});

// ------------------ NAV / GOST / USER / ADMIN ------------------

function updateCurrentUserInfo() {
    const infoEl = document.getElementById('currentUserInfo');
    const loginLink = document.getElementById('loginLink');
    const registerLink = document.getElementById('registerLink');
    const logoutBtn = document.getElementById('logoutBtn');
    const addPhotoBox = document.getElementById('addPhotoBox');

    if (!infoEl) return;

    if (jwtToken && currentUsername) {
        infoEl.textContent = 'Ulogovan si kao: ' + currentUsername;

        if (loginLink) loginLink.style.display = 'none';
        if (registerLink) registerLink.style.display = 'none';
        if (logoutBtn) logoutBtn.style.display = 'inline-block';

        // prikaz forme za dodavanje slike
        if (addPhotoBox) addPhotoBox.style.display = 'block';

    } else {
        infoEl.textContent = 'Pregledaš kao gost – možeš da vidiš slike i komentare, ali ne i da objavljuješ.';

        if (loginLink) loginLink.style.display = 'inline';
        if (registerLink) registerLink.style.display = 'inline';
        if (logoutBtn) logoutBtn.style.display = 'none';

        // sakrij formu za dodavanje slike
        if (addPhotoBox) addPhotoBox.style.display = 'none';
    }
}


function logout() {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('currentUsername');
    jwtToken = null;
    currentUsername = null;
    updateCurrentUserInfo();

    // malo osveženje da ne ostanu stara dugmad
    setTimeout(() => {
        window.location.href = '/gallery.html';
    }, 100);
}

// ------------------ FOTO: LISTA ------------------

async function loadPhotos() {
    const listEl = document.getElementById('photosList');
    listEl.innerHTML = 'Učitavanje...';

    try {
        const resp = await fetch('/api/photos');

        console.log('GET /api/photos status:', resp.status);

        if (!resp.ok) {
            listEl.textContent = 'Greška prilikom učitavanja fotografija.';
            return;
        }

        const photos = await resp.json();

        if (!photos.length) {
            listEl.textContent = 'Još uvek nema fotografija.';
            return;
        }

        listEl.innerHTML = '';
        photos.forEach(photo => {
            const div = document.createElement('div');
            div.className = 'photo-item';
            div.onclick = () => selectPhoto(photo);
            div.innerHTML = `
                <div class="photo-header">
                    <h3>${photo.title}</h3>
                </div>
                <small>Autor: ${photo.ownerUsername || 'nepoznat'}</small><br>
                <small>${photo.createdAt || ''}</small>
            `;
            listEl.appendChild(div);
        });
    } catch (e) {
        console.error(e);
        listEl.textContent = 'Greška prilikom povezivanja sa serverom.';
    }
}

// ------------------ FOTO: DETALJI + OBRISATI ------------------

function selectPhoto(photo) {
    selectedPhotoId = photo.id;
    const detailsEl = document.getElementById('photoDetails');

    let html = `
        <h3>${photo.title}</h3>
        <p>${photo.description || ''}</p>
        <p><small>Autor: ${photo.ownerUsername || 'nepoznat'}</small></p>
        ${photo.imageUrl ? `<img class="photo-preview" src="${photo.imageUrl}" alt="slika">` : ''}
    `;

    const isAdmin = currentUsername && currentUsername.toLowerCase() === 'admin';
    const isOwner = currentUsername && currentUsername === photo.ownerUsername;

    if (jwtToken && (isOwner || isAdmin)) {
        html += `
            <br>
            <button class="secondary" onclick="deletePhoto(${photo.id})">
                Obriši fotografiju
            </button>
        `;
    }

    detailsEl.innerHTML = html;

    loadCommentsForPhoto(photo.id);
}

async function deletePhoto(photoId) {
    if (!jwtToken) return;
    if (!confirm('Da li si siguran da želiš da obrišeš ovu fotografiju?')) return;

    const statusEl = document.getElementById('photoStatus');
    statusEl.textContent = '';

    try {
        const resp = await fetch(`/api/photos/${photoId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': 'Bearer ' + jwtToken
            }
        });

        if (!resp.ok && resp.status !== 204) {
            const text = await resp.text();
            statusEl.textContent = 'Greška pri brisanju (' + resp.status + '): ' + text;
            statusEl.classList.add('error');
        } else {
            statusEl.textContent = 'Fotografija obrisana.';
            statusEl.classList.remove('error');
            selectedPhotoId = null;
            document.getElementById('photoDetails').innerHTML = '<p>Izaberi fotografiju iz liste.</p>';
            document.getElementById('commentsList').innerHTML = '';
            loadPhotos();
        }
    } catch (e) {
        statusEl.textContent = 'Greška prilikom povezivanja sa serverom.';
        statusEl.classList.add('error');
    }
}

// ------------------ FOTO: DODAVANJE ------------------

async function createPhoto() {
    const title = document.getElementById('photoTitle').value.trim();
    const description = document.getElementById('photoDescription').value.trim();
    const imageUrl = document.getElementById('photoImageUrl').value.trim();
    const statusEl = document.getElementById('photoStatus');
    statusEl.textContent = '';

    if (!jwtToken) {
        statusEl.textContent = 'Moraš biti ulogovan da bi dodao fotografiju.';
        statusEl.classList.add('error');
        return;
    }
    if (!title || !imageUrl) {
        statusEl.textContent = 'Naslov i URL slike su obavezni.';
        statusEl.classList.add('error');
        return;
    }

    try {
        const resp = await fetch('/api/photos', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + jwtToken
            },
            body: JSON.stringify({ title, description, imageUrl })
        });

        console.log('POST /api/photos status:', resp.status);

        if (!resp.ok) {
            const text = await resp.text();
            statusEl.textContent = 'Greška: ' + text;
            statusEl.classList.add('error');
        } else {
            statusEl.textContent = 'Fotografija uspešno objavljena!';
            statusEl.classList.remove('error');
            document.getElementById('photoTitle').value = '';
            document.getElementById('photoDescription').value = '';
            document.getElementById('photoImageUrl').value = '';
            loadPhotos();
        }
    } catch (e) {
        statusEl.textContent = 'Greška prilikom povezivanja sa serverom.';
        statusEl.classList.add('error');
    }
}

// ------------------ KOMENTARI ------------------

async function loadCommentsForPhoto(photoId) {
    const listEl = document.getElementById('commentsList');
    listEl.innerHTML = 'Učitavanje komentara...';

    try {
        const resp = await fetch(`/api/comments/photo/${photoId}`);

        if (!resp.ok) {
            listEl.textContent = 'Greška prilikom učitavanja komentara.';
            return;
        }

        const comments = await resp.json();

        if (!comments.length) {
            listEl.textContent = 'Još uvek nema komentara.';
            return;
        }

        listEl.innerHTML = '';

        comments.forEach(c => {
            const div = document.createElement('div');
            div.className = 'comment';

            const isAdmin = currentUsername && currentUsername.toLowerCase() === 'admin';
            const isOwner = currentUsername && currentUsername === c.authorUsername;

            let actionsHtml = '';
            if (jwtToken && (isOwner || isAdmin)) {
                actionsHtml = `
                    <button class="secondary" style="margin-top:4px;" onclick="deleteComment(${c.id})">
                        Obriši
                    </button>
                `;
            }

            div.innerHTML = `
                <p>${c.content}</p>
                <small>Autor: ${c.authorUsername || 'nepoznat'} | ${c.createdAt || ''}</small><br>
                ${actionsHtml}
            `;

            listEl.appendChild(div);
        });

    } catch (e) {
        listEl.textContent = 'Greška prilikom povezivanja sa serverom.';
    }
}

async function addComment() {
    const content = document.getElementById('commentContent').value.trim();
    const statusEl = document.getElementById('commentStatus');
    statusEl.textContent = '';

    if (!jwtToken) {
        statusEl.textContent = 'Moraš biti ulogovan da bi dodao komentar.';
        statusEl.classList.add('error');
        return;
    }
    if (!selectedPhotoId) {
        statusEl.textContent = 'Izaberi fotografiju iz liste.';
        statusEl.classList.add('error');
        return;
    }
    if (!content) {
        statusEl.textContent = 'Komentar ne može biti prazan.';
        statusEl.classList.add('error');
        return;
    }

    try {
        const resp = await fetch('/api/comments', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + jwtToken
            },
            body: JSON.stringify({ content, photoId: selectedPhotoId })
        });

        if (!resp.ok) {
            const text = await resp.text();
            statusEl.textContent = 'Greška: ' + text;
            statusEl.classList.add('error');
        } else {
            statusEl.textContent = 'Komentar dodat!';
            statusEl.classList.remove('error');
            document.getElementById('commentContent').value = '';
            loadCommentsForPhoto(selectedPhotoId);
        }
    } catch (e) {
        statusEl.textContent = 'Greška prilikom povezivanja sa serverom.';
        statusEl.classList.add('error');
    }
}

async function deleteComment(commentId) {
    if (!jwtToken) return;
    if (!confirm('Da li si siguran da želiš da obrišeš ovaj komentar?')) return;

    const statusEl = document.getElementById('commentStatus');
    statusEl.textContent = '';

    try {
        const resp = await fetch(`/api/comments/${commentId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': 'Bearer ' + jwtToken
            }
        });

        if (!resp.ok && resp.status !== 204) {
            const text = await resp.text();
            statusEl.textContent = 'Greška pri brisanju (' + resp.status + '): ' + text;
            statusEl.classList.add('error');
        } else {
            statusEl.textContent = 'Komentar obrisan.';
            statusEl.classList.remove('error');
            if (selectedPhotoId) {
                loadCommentsForPhoto(selectedPhotoId);
            }
        }
    } catch (e) {
        statusEl.textContent = 'Greška prilikom povezivanja sa serverom.';
        statusEl.classList.add('error');
    }
}
