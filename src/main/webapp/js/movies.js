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
        const view = document.createElement('a');
        view.className = 'btn';
        view.href = 'view.html?id=' + m.movieId;
        view.textContent = 'View';
        const edit = document.createElement('a');
        edit.className = 'btn';
        edit.href = 'form.html?id=' + m.movieId;
        edit.textContent = 'Edit';
        const del = document.createElement('button');
        del.className = 'btn danger';
        del.textContent = 'Delete';
        del.addEventListener('click', () => deleteMovie(m.movieId, m.movieTitle));
        actions.append(view, ' ', edit, ' ', del);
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

// view page
async function initView() {
    const id = new URLSearchParams(location.search).get('id');
    if (!id) {
        showMessage('No movie selected. Open a movie from the list.', true);
        return;
    }
    const q = '/movies?id=' + encodeURIComponent(id);
    try {
        const [movie, rows] = await Promise.all([api(q), api(q + '&related=true')]);
        renderDetails(movie);
        renderNominations(rows);
    } catch (e) {
        showMessage(e.message, true);
    }
}

function renderDetails(m) {
    document.title = m.movieTitle + ' - Movie details';
    document.getElementById('movieHeading').textContent = m.movieTitle;
    document.getElementById('editLink').href = 'form.html?id=' + m.movieId;
    document.querySelectorAll('[data-field]').forEach(el => {
        const v = m[el.dataset.field];
        el.textContent = (v === null || v === undefined || v === '') ? '-' : v;
    });
}

function renderNominations(rows) {
    const groups = new Map();
    for (const r of rows) {
        if (!groups.has(r.nominationId)) groups.set(r.nominationId, { ...r, nominees: [] });
        if (r.nominationId != null) {
            const name = [r.firstName, r.lastName].filter(Boolean).join(' ');
            groups.get(r.nominationId).nominees.push(r.role ? name + ' (' + r.role + ')' : name);
        }
    }

    const list = [...groups.values()];
    const wins = list.filter(g => g.result === 'Won').length;
    document.getElementById('summary').textContent = list.length === 0
        ? 'This movie has no nominations yet.'
        : list.length + (list.length === 1 ? ' nomination, ' : ' nominations, ') + wins + ' won.';

    const body = document.getElementById('nominations');
    body.replaceChildren();
    if (list.length === 0) {
        const tr = document.createElement('tr');
        const td = document.createElement('td');
        td.colSpan = 4;
        td.textContent = 'Nominations recorded for this movie.';
        tr.appendChild(td);
        body.appendChild(tr);
        return;
    }

    for (const g of list) {
        const tr = document.createElement('tr');

        const year = document.createElement('td');
        year.textContent = g.ceremonyYear;

        const category = document.createElement('td');
        category.textContent = g.categoryName;

        const result = document.createElement('td');
        const badge = document.createElement('span');
        badge.className = 'badge ' + (g.result === 'Won' ? 'won' : 'nominated');
        badge.textContent = g.result;
        result.appendChild(badge);

        const nominees = document.createElement('td');
        if (g.nominees.length === 0) {
            nominees.textContent = '-';
        } else {
            const ul = document.createElement('ul');
            ul.className = 'nominees';
            for (const n of g.nominees) {
                const li = document.createElement('li');
                li.textContent = n;
                ul.appendChild(li);
            }
            nominees.appendChild(ul);
        }

        tr.append(year, category, result, nominees);
        body.appendChild(tr);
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