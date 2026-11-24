let genresLoaded = false;

// list page
async function initList() {
    document.getElementById('btnSearch').addEventListener('click', loadMovies);
    document.getElementById('btnClear').addEventListener('click', () => {
        document.getElementById('search').value = '';
        document.getElementById('genre').value = '';
        loadMovies();
    });
    await loadMovies();
}

async function loadMovies() {
    const params = new URLSearchParams();
    const search = document.getElementById('search').value.trim();
    const genre = document.getElementById('genre').value;
    if (search) params.set('search', search);
    if (genre) params.set('genre', genre);
    try {
        const movies = await api('/movies?' + params.toString());
        if (!genresLoaded) fillGenres(movies);
        renderRows(movies);
    } catch (e) {
        showMessage(e.message, true);
    }
}

function fillGenres(movies) {
    const select = document.getElementById('genre');
    const genres = [...new Set(movies.map(m => m.genre).filter(Boolean))].sort();
    for (const g of genres) {
        const opt = document.createElement('option');
        opt.value = g;
        opt.textContent = g;
        select.appendChild(opt);
    }
    genresLoaded = true;
}

function renderRows(movies) {
    const body = document.getElementById('rows');
    body.replaceChildren();
    if (movies.length === 0) {
        const tr = document.createElement('tr');
        const td = document.createElement('td');
        td.colSpan = 8;
        td.textContent = 'No movies found.';
        tr.appendChild(td);
        body.appendChild(tr);
        return;
    }
    for (const m of movies) {
        const tr = document.createElement('tr');
        [m.movieId, m.movieTitle, m.director, m.genre,
        m.durationInMinutes, m.ageRating, m.releaseDate].forEach(v => {
        const td = document.createElement('td');
        td.textContent = v ?? '';
        tr.appendChild(td);
        });
        const actions = document.createElement('td');
        const edit = document.createElement('a');
        edit.className = 'btn';
        edit.href = 'form.html?id=' + m.movieId;
        edit.textContent = 'Edit';
        const del = document.createElement('button');
        del.className = 'btn danger';
        del.textContent = 'Delete';
        del.addEventListener('click', () => deleteMovie(m.movieId, m.movieTitle));
        actions.append(edit, ' ', del);
        tr.appendChild(actions);
        body.appendChild(tr);
    }
}

async function deleteMovie(id, title) {
    if (!confirm('Delete "' + title + '"?')) return;
    try {
        await api('/movies?id=' + id, { method: 'DELETE' });
        showMessage('Movie deleted.', false);
        await loadMovies();
    } catch (e) {
        showMessage(e.message, true);
    }
}

// form page
async function initForm() {
    const id = new URLSearchParams(location.search).get('id');
    const form = document.getElementById('movieForm');

    if (id) {
        document.getElementById('formTitle').textContent = 'Edit Movie';
        try {
        const m = await api('/movies?id=' + encodeURIComponent(id));
        form.movieTitle.value = m.movieTitle ?? '';
        form.director.value = m.director ?? '';
        form.genre.value = m.genre ?? '';
        form.durationInMinutes.value = m.durationInMinutes ?? '';
        form.ageRating.value = m.ageRating ?? '';
        form.releaseDate.value = m.releaseDate ?? '';
        } catch (e) {
        showMessage(e.message, true);
        return;
        }
    }

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const movie = {
        movieTitle: form.movieTitle.value.trim(),
        director: form.director.value.trim(),
        genre: form.genre.value.trim(),
        durationInMinutes: Number(form.durationInMinutes.value),
        ageRating: form.ageRating.value.trim(),
        releaseDate: form.releaseDate.value
        };
        try {
        if (id) {
            movie.movieId = Number(id);
            await api('/movies', { method: 'PUT', body: JSON.stringify(movie) });
        } else {
            await api('/movies', { method: 'POST', body: JSON.stringify(movie) });
        }
        location.href = 'list.html';
        } catch (err) {
        showMessage(err.message, true);
        }
    });
}