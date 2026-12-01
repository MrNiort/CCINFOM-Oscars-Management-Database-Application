// Needs common.js: apiFetch(url, options) -> parsed JSON (throws Error(message) on non-2xx), showMessage(text, type)
const NOM_API = '/api/nominations';

function td(tr, text, key) {
  const c = document.createElement('td');
  c.dataset.columnKey = key;
  c.textContent = text;
  tr.appendChild(c);
  return c;
}

// Category dropdown for the filter bar, then the first load
async function initNominationList() {
  try {
    const cats = await apiFetch('/api/categories');
    const sel = document.getElementById('filterCategory');
    cats.slice().sort((a, b) => a.categoryCode.localeCompare(b.categoryCode)).forEach(c => {
      const o = document.createElement('option');
      o.value = c.categoryCode;
      o.textContent = c.categoryCode + ' - ' + c.categoryName;
      sel.appendChild(o);
    });
  } catch (e) { /* the list still works without the category filter */ }
  await loadNominations();
}

function resetNominationFilters() {
  document.getElementById('filterYear').value = '';
  document.getElementById('filterCategory').value = '';
  document.getElementById('filterResult').value = '';
  document.getElementById('sortBy').value = 'id';
  loadNominations();
}

// Proposal 3.0: view by ceremony year, category and result; sorted by year, grouped by category code
async function loadNominations() {
  const params = new URLSearchParams();
  const year = document.getElementById('filterYear').value.trim();
  const code = document.getElementById('filterCategory').value;
  const result = document.getElementById('filterResult').value;
  const sort = document.getElementById('sortBy').value;
  if (year) params.set('year', year);
  if (code) params.set('categoryCode', code);
  if (result) params.set('result', result);
  if (sort) params.set('sort', sort);
  const q = params.toString() ? '?' + params : '';
  const body = document.getElementById('nomBody');
  try {
    const rows = await apiFetch(NOM_API + q);
    body.innerHTML = '';
    if (!rows.length) { const tr = body.insertRow(); const c = td(tr, 'No nominations found.'); c.colSpan = 9; return; }
    const groupedByYearAndCategory = sort === 'grouped';
    const groupedByCategory = sort === 'category_grouped';
    let lastGroup = null;
    rows.forEach(n => {
      const group = groupedByCategory ? n.categoryCode : n.ceremonyYear + '|' + n.categoryCode;
      if ((groupedByYearAndCategory || groupedByCategory) && group !== lastGroup) {
        lastGroup = group;
        const head = body.insertRow();
        head.className = 'group-row';
        const hc = head.insertCell();
        hc.colSpan = 9;
        hc.textContent = groupedByCategory
          ? n.categoryCode + ' - ' + n.categoryName
          : n.ceremonyYear + ' - ' + n.categoryCode + ' ' + n.categoryName;
      }
      const tr = body.insertRow();
      td(tr, n.nominationId, 'id'); td(tr, n.ceremonyYear, 'year');
      const rc = tr.insertCell(); const b = document.createElement('span');
      rc.dataset.columnKey = 'result';
      b.className = 'badge ' + (n.result === 'Won' ? 'badge-won' : 'badge-nominated'); b.textContent = n.result; rc.appendChild(b);
      td(tr, n.categoryCode, 'code'); td(tr, n.categoryName, 'category');
      td(tr, n.movieId, 'movieId'); td(tr, n.movieTitle, 'movie'); td(tr, n.nominees, 'nominees');
      const act = tr.insertCell();
      act.dataset.columnKey = 'actions';
      act.className = 'nowrap';
      const buttonGroup = document.createElement('div');
      buttonGroup.className = 'btn-group';
      const view = document.createElement('a');
      view.className = 'btn btn-outline btn-sm';
      view.href = 'view.html?id=' + n.nominationId;
      view.textContent = 'View';
      const edit = document.createElement('a');
      edit.className = 'btn btn-outline btn-sm';
      edit.href = 'form.html?id=' + n.nominationId;
      edit.textContent = 'Edit';
      const del = document.createElement('button');
      del.type = 'button';
      del.className = 'btn btn-danger btn-sm';
      del.textContent = 'Delete';
      del.addEventListener('click', () => deleteNomination(
        n.nominationId,
        n.movieTitle + ' nomination (' + n.ceremonyYear + ', ' + n.categoryCode + ')'
      ));
      buttonGroup.append(view, edit, del);
      act.appendChild(buttonGroup);
    });
  } catch (e) { showMessage(e.message, 'error'); }
}

function deleteNomination(id, itemName, redirectAfterDelete = false) {
  confirmDelete(itemName || 'Nomination #' + id, async () => {
    try {
      await apiFetch(NOM_API + '/' + id, { method: 'DELETE' });
      if (redirectAfterDelete) {
        showAlert('alertBox', 'Nomination deleted. Redirecting...', 'success');
        setTimeout(() => { location.href = 'list.html'; }, 1000);
      } else {
        showAlert('alertBox', `${itemName || 'Nomination #' + id} deleted successfully.`, 'success');
        loadNominations();
      }
    } catch (e) {
      if (redirectAfterDelete) showAlert('alertBox', e.message, 'error', 0);
      else showMessage(e.message, 'error');
    }
  });
}

function fillSelect(id, items, valueKey, labelKey) {
  const sel = document.getElementById(id);
  items.forEach(i => { const o = document.createElement('option'); o.value = i[valueKey]; o.textContent = i[labelKey]; sel.appendChild(o); });
}

// ASSUMES: /api/movies -> [{movieId, movieTitle}], /api/categories -> [{categoryCode, categoryName}]
async function initNominationForm() {
  const id = new URLSearchParams(location.search).get('id');

  // Load each list on its own, so one failing request does not leave both dropdowns empty.
  const [movies, cats] = await Promise.allSettled([apiFetch('/api/movies'), apiFetch('/api/categories')]);
  const problems = [];
  if (movies.status === 'fulfilled') fillSelect('movieId', movies.value, 'movieId', 'movieTitle');
  else problems.push('movies (' + movies.reason.message + ')');
  if (cats.status === 'fulfilled') fillSelect('categoryCode', cats.value, 'categoryCode', 'categoryName');
  else problems.push('categories (' + cats.reason.message + ')');
  if (problems.length) showAlert('alertBox', 'Could not load ' + problems.join(' and ') + '.', 'error', 0);

  if (id) {
    try {
      document.getElementById('formTitle').textContent = 'Edit Nomination';
      document.getElementById('submitBtn').textContent = 'Update Nomination';
      const n = await apiFetch(NOM_API + '/' + id);
      ['movieId', 'categoryCode', 'ceremonyYear', 'result'].forEach(k => document.getElementById(k).value = n[k]);
    } catch (e) { showAlert('alertBox', e.message, 'error', 0); }
  }

  document.getElementById('nomForm').onsubmit = async ev => {
    ev.preventDefault();
    hideAlert('alertBox');
    const data = {
      movieId: +document.getElementById('movieId').value,
      categoryCode: document.getElementById('categoryCode').value,
      ceremonyYear: +document.getElementById('ceremonyYear').value,
      result: document.getElementById('result').value
    };
    try {
      if (data.result === 'Won') {
        const params = new URLSearchParams({
          year: String(data.ceremonyYear),
          categoryCode: data.categoryCode,
          result: 'Won'
        });
        const winners = await apiFetch(NOM_API + '?' + params.toString());
        const hasOtherWinner = winners.some(n => Number(n.nominationId) !== Number(id || 0));
        if (hasOtherWinner) {
          showAlert(
            'alertBox',
            `A winner is already recorded for this category in ${data.ceremonyYear}. Each category can have only one winner per ceremony year.`,
            'error',
            0
          );
          return;
        }
      }

      if (id) {
        await apiFetch(NOM_API + '/' + id, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
        showAlert('alertBox', 'Nomination updated successfully!', 'success');
      } else {
        const result = await apiFetch(NOM_API, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
        showAlert('alertBox', `Nomination created successfully! (ID: ${result.nominationId})`, 'success');
        setTimeout(() => {
          location.href = `view.html?id=${result.nominationId}`;
        }, 1200);
      }
    } catch (e) { showAlert('alertBox', e.message, 'error', 0); }
  };
}

async function initNominationView() {
  const id = new URLSearchParams(location.search).get('id');
  if (!id) {
    showAlert('alertBox', 'No nomination selected. Open a nomination from the list.', 'error', 0);
    document.getElementById('detailCard').innerHTML = '<div class="empty-state"><p>No nomination selected.</p></div>';
    return;
  }
  try {
    const n = await apiFetch(NOM_API + '/' + id);
    document.title = n.categoryName + ' - Nomination details';
    document.getElementById('nominationHeading').textContent = n.categoryName || 'Nomination Details';
    document.getElementById('nominationSubtitle').textContent = 'Nomination ID: ' + n.nominationId;
    document.getElementById('editLink').href = 'form.html?id=' + id;
    document.getElementById('detailCard').innerHTML = `
      <div class="detail-grid">
        <span class="detail-label">Nomination ID</span><span class="detail-value">${esc(n.nominationId)}</span>
        <span class="detail-label">Ceremony year</span><span class="detail-value">${esc(n.ceremonyYear)}</span>
        <span class="detail-label">Result</span>
        <span class="detail-value"><span class="badge ${n.result === 'Won' ? 'badge-won' : 'badge-nominated'}">${esc(n.result)}</span></span>
        <span class="detail-label">Movie ID</span><span class="detail-value">${esc(n.movieId)}</span>
        <span class="detail-label">Movie</span><span class="detail-value">${esc(n.movieTitle || '—')}</span>
        <span class="detail-label">Category code</span><span class="detail-value">${esc(n.categoryCode)}</span>
        <span class="detail-label">Category</span><span class="detail-value">${esc(n.categoryName || '—')}</span>
        <span class="detail-label">Nominee(s)</span><span class="detail-value">${esc(n.nominees || '(none recorded)')}</span>
      </div>`;
    document.getElementById('deleteBtn').addEventListener('click', () => {
      deleteNomination(
        n.nominationId,
        n.movieTitle + ' nomination (' + n.ceremonyYear + ', ' + n.categoryCode + ')',
        true
      );
    });
  } catch (e) {
    showAlert('alertBox', e.message, 'error', 0);
    document.getElementById('detailCard').innerHTML = '<div class="empty-state"><p>Could not load nomination details.</p></div>';
  }
}