let genresLoaded = false;

// list page
async function initMovieList() {
  document.getElementById('btnSearch').addEventListener('click', loadMovies);
  document.getElementById('sort').addEventListener('change', loadMovies);
  document.getElementById('btnClear').addEventListener('click', () => {
    document.getElementById('search').value = '';
    document.getElementById('genre').value = '';
    document.getElementById('sort').value = 'id';
    loadMovies();
  });
  await loadMovies();
}

async function loadMovies() {
  const params = new URLSearchParams();
  const search = document.getElementById('search').value.trim();
  const genre = document.getElementById('genre').value;
  const sort = document.getElementById('sort').value;
  if (search) params.set('search', search);
  if (genre) params.set('genre', genre);
  if (sort) params.set('sort', sort);
  try {
    const movies = await api('/movies?' + params.toString());
    if (!genresLoaded) fillGenres(movies);
    renderRows(movies);
  } catch (e) {
    showMessage(e.message, 'error');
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
    const grouped = document.getElementById('sort').value === 'director';
  let lastDirector = null;
  for (const m of movies) {
    if (grouped && m.director !== lastDirector) {
      lastDirector = m.director;
      const head = document.createElement('tr');
      head.className = 'group-row';
      const cell = document.createElement('td');
      cell.colSpan = 8;
      cell.textContent = m.director || '(No director)';
      head.appendChild(cell);
      body.appendChild(head);
    }
    const tr = document.createElement('tr');
    const columnKeys = ['id', 'title', 'director', 'genre', 'minutes', 'rating', 'released'];
    [m.movieId, m.movieTitle, m.director, m.genre,
     m.durationInMinutes, m.ageRating, m.releaseDate].forEach((v, i) => {
      const td = document.createElement('td');
      td.dataset.columnKey = columnKeys[i];
      td.textContent = v ?? '';
      if (i === 6) td.className = 'nowrap';   // release date
      tr.appendChild(td);
    });
    const actions = document.createElement('td');
    actions.dataset.columnKey = 'actions';
    actions.className = 'nowrap';
    const view = document.createElement('a');
    view.className = 'btn btn-secondary';
    view.href = 'view.html?id=' + m.movieId;
    view.textContent = 'View';
    const edit = document.createElement('a');
    edit.className = 'btn btn-secondary';
    edit.href = 'form.html?id=' + m.movieId;
    edit.textContent = 'Edit';
    const del = document.createElement('button');
    del.type = 'button';
    del.className = 'btn btn-danger';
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
    showMessage('Movie deleted.', 'success');
    await loadMovies();
  } catch (e) {
    showMessage(e.message, 'error');
  }
}

// view page (movies and related nominations)
async function initMovieView() {
  const id = new URLSearchParams(location.search).get('id');
  if (!id) {
    showMessage('No movie selected. Open a movie from the list.', 'error');
    return;
  }
  const q = '/movies?id=' + encodeURIComponent(id);
  try {
    const [movie, rows] = await Promise.all([api(q), api(q + '&related=true')]);
    renderDetails(movie);
    renderNominations(rows);
  } catch (e) {
    showMessage(e.message, 'error');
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
  // The query returns one row per nominee, so group rows by nomination.
  const groups = new Map();
  for (const r of rows) {
    if (!groups.has(r.nominationId)) groups.set(r.nominationId, { ...r, nominees: [] });
    if (r.nomineeId != null) {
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
    td.textContent = 'No nominations recorded for this movie.';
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
    badge.className = 'badge ' + (g.result === 'Won' ? 'badge-won' : 'badge-nominated');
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

// form page (add and edit)
async function initMovieForm() {
  const id = new URLSearchParams(location.search).get('id');
  const form = document.getElementById('movieForm');

  // Attach the submit handler FIRST, so Save never falls back to a plain browser submit.
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const movie = {
      movieTitle: form.elements['movieTitle'].value.trim(),
      director: form.elements['director'].value.trim(),
      genre: form.elements['genre'].value.trim(),
      durationInMinutes: Number(form.elements['durationInMinutes'].value),
      ageRating: form.elements['ageRating'].value.trim(),
      releaseDate: form.elements['releaseDate'].value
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
      showMessage(err.message, 'error');
    }
  });

  if (id) {
    document.getElementById('formTitle').textContent = 'Edit Movie';
    try {
      const m = await api('/movies?id=' + encodeURIComponent(id));
      form.elements['movieTitle'].value = m.movieTitle ?? '';
      form.elements['director'].value = m.director ?? '';
      form.elements['genre'].value = m.genre ?? '';
      form.elements['durationInMinutes'].value = m.durationInMinutes ?? '';
      form.elements['ageRating'].value = m.ageRating ?? '';
      form.elements['releaseDate'].value = m.releaseDate ?? '';
    } catch (e) {
      showMessage(e.message, 'error');
    }
  }
}