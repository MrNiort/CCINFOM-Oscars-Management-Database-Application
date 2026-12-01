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
    const buttonGroup = document.createElement('div');
    buttonGroup.className = 'btn-group';
    const view = document.createElement('a');
    view.className = 'btn btn-outline btn-sm';
    view.href = 'view.html?id=' + m.movieId;
    view.textContent = 'View';
    const edit = document.createElement('a');
    edit.className = 'btn btn-outline btn-sm';
    edit.href = 'form.html?id=' + m.movieId;
    edit.textContent = 'Edit';
    const del = document.createElement('button');
    del.type = 'button';
    del.className = 'btn btn-danger btn-sm';
    del.textContent = 'Delete';
    del.addEventListener('click', () => deleteMovie(m.movieId, m.movieTitle));
    buttonGroup.append(view, edit, del);
    actions.appendChild(buttonGroup);
    tr.appendChild(actions);
    body.appendChild(tr);
  }
}

function deleteMovie(id, title, redirectAfterDelete = false) {
  confirmDelete(title, async () => {
    try {
      await api('/movies?id=' + id, { method: 'DELETE' });
      if (redirectAfterDelete) {
        showAlert('alertBox', 'Movie deleted. Redirecting...', 'success');
        setTimeout(() => { location.href = 'list.html'; }, 1000);
      } else {
        showAlert('alertBox', `${title} deleted successfully.`, 'success');
        await loadMovies();
      }
    } catch (e) {
      if (redirectAfterDelete) showAlert('alertBox', e.message, 'error', 0);
      else showMessage(e.message, 'error');
    }
  });
}

// view page (movies and related nominations)
async function initMovieView() {
  const id = new URLSearchParams(location.search).get('id');
  if (!id) {
    showAlert('alertBox', 'No movie selected. Open a movie from the list.', 'error', 0);
    document.getElementById('detailCard').innerHTML = '<div class="empty-state"><p>No movie selected.</p></div>';
    return;
  }
  const q = '/movies?id=' + encodeURIComponent(id);
  try {
    const [movie, rows] = await Promise.all([api(q), api(q + '&related=true')]);
    renderDetails(movie);
    renderNominations(rows);
  } catch (e) {
    showAlert('alertBox', e.message, 'error', 0);
    document.getElementById('detailCard').innerHTML = '<div class="empty-state"><p>Could not load movie details.</p></div>';
  }
}

function renderDetails(m) {
  document.title = m.movieTitle + ' - Movie details';
  document.getElementById('movieHeading').textContent = m.movieTitle;
  document.getElementById('movieSubtitle').textContent = 'Movie ID: ' + m.movieId;
  document.getElementById('editLink').href = 'form.html?id=' + m.movieId;
  document.getElementById('detailCard').innerHTML = `
    <div class="detail-grid">
      <span class="detail-label">Movie ID</span><span class="detail-value">${esc(m.movieId)}</span>
      <span class="detail-label">Movie title</span><span class="detail-value">${esc(m.movieTitle)}</span>
      <span class="detail-label">Director</span><span class="detail-value">${esc(m.director || '—')}</span>
      <span class="detail-label">Genre</span><span class="detail-value">${esc(m.genre || '—')}</span>
      <span class="detail-label">Duration (minutes)</span><span class="detail-value">${esc(m.durationInMinutes)}</span>
      <span class="detail-label">Age rating</span><span class="detail-value">${esc(m.ageRating || '—')}</span>
      <span class="detail-label">Release date</span><span class="detail-value">${esc(m.releaseDate || '—')}</span>
    </div>`;
  document.getElementById('deleteBtn').addEventListener('click', () => {
    deleteMovie(m.movieId, m.movieTitle, true);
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
        showAlert('alertBox', 'Movie updated successfully!', 'success');
      } else {
        const result = await api('/movies', { method: 'POST', body: JSON.stringify(movie) });
        showAlert('alertBox', `Movie created successfully! (ID: ${result.movieId})`, 'success');
        setTimeout(() => {
          location.href = `view.html?id=${result.movieId}`;
        }, 1200);
      }
    } catch (err) {
      showAlert('alertBox', err.message, 'error', 0);
    }
  });

  if (id) {
    document.getElementById('formTitle').textContent = 'Edit Movie';
    document.getElementById('submitBtn').textContent = 'Update Movie';
    try {
      const m = await api('/movies?id=' + encodeURIComponent(id));
      form.elements['movieTitle'].value = m.movieTitle ?? '';
      form.elements['director'].value = m.director ?? '';
      form.elements['genre'].value = m.genre ?? '';
      form.elements['durationInMinutes'].value = m.durationInMinutes ?? '';
      form.elements['ageRating'].value = m.ageRating ?? '';
      form.elements['releaseDate'].value = m.releaseDate ?? '';
    } catch (e) {
      showAlert('alertBox', e.message, 'error', 0);
    }
  }
}