// Needs common.js: apiFetch(url, options) -> parsed JSON (throws Error(message) on non-2xx), showMessage(text, type)
const NOM_API = '/api/nominations';

function td(tr, text) { const c = document.createElement('td'); c.textContent = text; tr.appendChild(c); return c; }

async function loadNominations() {
  const year = document.getElementById('filterYear').value;
  const q = year ? '?year=' + encodeURIComponent(year) : '';
  const body = document.getElementById('nomBody');
  try {
    const rows = await apiFetch(NOM_API + q);
    body.innerHTML = '';
    if (!rows.length) { const tr = body.insertRow(); const c = td(tr, 'No nominations found.'); c.colSpan = 6; return; }
    rows.forEach(n => {
      const tr = body.insertRow();
      td(tr, n.ceremonyYear); td(tr, n.categoryName); td(tr, n.movieTitle); td(tr, n.nominees);
      const rc = tr.insertCell(); const b = document.createElement('span');
      b.className = 'badge ' + (n.result === 'Won' ? 'badge-won' : 'badge-nominated'); b.textContent = n.result; rc.appendChild(b);
      const act = tr.insertCell();
      act.innerHTML = `<a href="view.html?id=${n.nominationId}">View</a> | <a href="form.html?id=${n.nominationId}">Edit</a> | `;
      const del = document.createElement('a'); del.href = '#'; del.textContent = 'Delete';
      del.onclick = e => { e.preventDefault(); deleteNomination(n.nominationId); };
      act.appendChild(del);
    });
  } catch (e) { showMessage(e.message, 'error'); }
}

async function deleteNomination(id) {
  if (!confirm('Delete this nomination?')) return;
  try { await apiFetch(NOM_API + '/' + id, { method: 'DELETE' }); showMessage('Nomination deleted.', 'success'); loadNominations(); }
  catch (e) { showMessage(e.message, 'error'); }
}

function fillSelect(id, items, valueKey, labelKey) {
  const sel = document.getElementById(id);
  items.forEach(i => { const o = document.createElement('option'); o.value = i[valueKey]; o.textContent = i[labelKey]; sel.appendChild(o); });
}

// ASSUMES: /api/movies -> [{movieId, movieTitle}], /api/categories -> [{categoryCode, categoryName}]
async function initNominationForm() {
  const id = new URLSearchParams(location.search).get('id');

  document.getElementById('nomForm').onsubmit = async ev => {
    ev.preventDefault();
    const data = {
      movieId: +document.getElementById('movieId').value,
      categoryCode: document.getElementById('categoryCode').value,
      ceremonyYear: +document.getElementById('ceremonyYear').value,
      result: document.getElementById('result').value
    };
    try {
      await apiFetch(NOM_API + (id ? '/' + id : ''), { method: id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
      location.href = 'list.html';
    } catch (e) { showMessage(e.message, 'error'); }
  };

  const [movies, cats] = await Promise.allSettled([apiFetch('/api/movies'), apiFetch('/api/categories')]);
  const problems = [];
  if (movies.status === 'fulfilled') fillSelect('movieId', movies.value, 'movieId', 'movieTitle');
  else problems.push('movies (' + movies.reason.message + ')');
  if (cats.status === 'fulfilled') fillSelect('categoryCode', cats.value, 'categoryCode', 'categoryName');
  else problems.push('categories (' + cats.reason.message + ')');
  if (problems.length) showMessage('Could not load ' + problems.join(' and ') + '.', 'error');

  if (id) {
    try {
      document.getElementById('formTitle').textContent = 'Edit Nomination';
      const n = await apiFetch(NOM_API + '/' + id);
      ['movieId', 'categoryCode', 'ceremonyYear', 'result'].forEach(k => document.getElementById(k).value = n[k]);
    } catch (e) { showMessage(e.message, 'error'); }
  }
}

async function initNominationView() {
  const id = new URLSearchParams(location.search).get('id');
  try {
    const n = await apiFetch(NOM_API + '/' + id);
    const set = (k, v) => document.getElementById(k).textContent = v;
    set('vYear', n.ceremonyYear); set('vCategory', n.categoryName); set('vMovie', n.movieTitle);
    set('vNominees', n.nominees || '(none recorded)'); set('vResult', n.result);
    document.getElementById('editLink').href = 'form.html?id=' + id;
  } catch (e) { showMessage(e.message, 'error'); }
}
