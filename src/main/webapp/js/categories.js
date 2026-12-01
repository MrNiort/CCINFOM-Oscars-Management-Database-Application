async function loadCategories() {
  clearMessage();
  const group = document.getElementById('filterGroup')?.value.trim() || '';
  const awardType = document.getElementById('filterAwardType')?.value || '';
  const status = document.getElementById('filterStatus')?.value || '';
  const sort = document.getElementById('sortBy')?.value || '';

  const params = new URLSearchParams();
  if (group) params.set('categoryGroup', group);
  if (awardType) params.set('awardType', awardType);
  if (status) params.set('status', status);
  if (sort) params.set('sort', sort);

  try {
    const query = params.toString() ? `?${params}` : '';
    const categories = await apiFetch(`/api/categories${query}`);
    const tbody = document.getElementById('categoriesTableBody');

    if (!categories.length) {
      tbody.innerHTML = '<tr><td colspan="7">No category records found.</td></tr>';
      return;
    }

    let lastGroup = null;   // for the grouped sort, rows arrive by group then name, so a new group starts a new heading
    tbody.innerHTML = categories.map(c => {
      const heading = (sort === 'grouped' && c.categoryGroup !== lastGroup)
        ? `<tr class="group-row"><td colspan="7">${escapeHtml(c.categoryGroup)}</td></tr>` : '';
      lastGroup = c.categoryGroup;
      return heading + `
      <tr>
        <td data-column-key="group">${escapeHtml(c.categoryGroup)}</td>
        <td data-column-key="code"><strong>${escapeHtml(c.categoryCode)}</strong></td>
        <td data-column-key="name">${escapeHtml(c.categoryName)}</td>
        <td data-column-key="awardType">${escapeHtml(c.awardType)}</td>
        <td data-column-key="year">${escapeHtml(c.yearIntroduced)}</td>
        <td data-column-key="status"><span class="badge badge-${c.status.toLowerCase()}">${escapeHtml(c.status)}</span></td>
        <td class="actions" data-column-key="actions">
          <a class="btn btn-secondary btn-sm" href="view.html?code=${encodeURIComponent(c.categoryCode)}">View</a>
          <a class="btn btn-secondary btn-sm" href="form.html?code=${encodeURIComponent(c.categoryCode)}">Edit</a>
          <button class="btn btn-danger btn-sm" onclick="deleteCategory('${escapeHtml(c.categoryCode)}')">Delete</button>
        </td>
      </tr>`;
    }).join('');
  } catch (err) {
    showMessage(err.message, 'error');
  }
}

async function deleteCategory(code) {
  if (!confirm(`Delete category ${code}?`)) return;
  try {
    await apiFetch(`/api/categories?code=${encodeURIComponent(code)}`, { method: 'DELETE' });
    showMessage('Category deleted successfully.', 'success');
    loadCategories();
  } catch (err) {
    showMessage(err.message, 'error');
  }
}

async function initCategoryForm() {
  const code = getQueryParam('code');
  const codeInput = document.getElementById('categoryCode');

  if (code) {
    document.getElementById('formTitle').textContent = 'Edit Category';
    codeInput.readOnly = true;
    try {
      const data = await apiFetch(`/api/categories?code=${encodeURIComponent(code)}`);
      const c = data.category;
      codeInput.value = c.categoryCode;
      document.getElementById('categoryName').value = c.categoryName;
      document.getElementById('categoryGroup').value = c.categoryGroup;
      document.getElementById('awardType').value = c.awardType;
      document.getElementById('yearIntroduced').value = c.yearIntroduced;
      document.getElementById('status').value = c.status;
    } catch (err) {
      showMessage(err.message, 'error');
    }
  }

  document.getElementById('categoryForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    clearMessage();
    const payload = {
      categoryCode: codeInput.value.trim().toUpperCase(),
      categoryName: document.getElementById('categoryName').value.trim(),
      categoryGroup: document.getElementById('categoryGroup').value.trim(),
      awardType: document.getElementById('awardType').value,
      yearIntroduced: Number(document.getElementById('yearIntroduced').value),
      status: document.getElementById('status').value
    };
    try {
      await apiFetch('/api/categories', {
        method: code ? 'PUT' : 'POST',
        body: JSON.stringify(payload)
      });
      window.location.href = 'list.html';
    } catch (err) {
      showMessage(err.message, 'error');
    }
  });
}

async function loadCategoryView() {
  const code = getQueryParam('code');
  if (!code) {
    showMessage('Missing category code.', 'error');
    return;
  }
  try {
    const data = await apiFetch(`/api/categories?code=${encodeURIComponent(code)}`);
    const c = data.category;
    document.getElementById('categoryDetails').innerHTML = `
      <dt>Category Code</dt><dd>${escapeHtml(c.categoryCode)}</dd>
      <dt>Category Name</dt><dd>${escapeHtml(c.categoryName)}</dd>
      <dt>Category Group</dt><dd>${escapeHtml(c.categoryGroup)}</dd>
      <dt>Award Type</dt><dd>${escapeHtml(c.awardType)}</dd>
      <dt>Year Introduced</dt><dd>${escapeHtml(c.yearIntroduced)}</dd>
      <dt>Status</dt><dd><span class="badge badge-${c.status.toLowerCase()}">${escapeHtml(c.status)}</span></dd>`;
    document.getElementById('editLink').href = `form.html?code=${encodeURIComponent(c.categoryCode)}`;

    const tbody = document.getElementById('relatedNominationsBody');
    const noms = data.nominations || [];
    const summary = document.getElementById('relatedSummary');
    if (summary) {
      const wins = noms.filter(n => n.result === 'Won').length;
      summary.textContent = noms.length === 0
        ? 'This category has no nominations yet.'
        : noms.length + (noms.length === 1 ? ' nomination, ' : ' nominations, ') + wins + ' won.';
    }
    tbody.innerHTML = noms.length
      ? noms.map(n => `
          <tr>
            <td><a href="../nominations/view.html?id=${encodeURIComponent(n.nominationId)}">${escapeHtml(n.nominationId)}</a></td>
            <td>${escapeHtml(n.ceremonyYear)}</td>
            <td>${escapeHtml(c.categoryCode)}</td>
            <td>${escapeHtml(n.movieId)}</td>
            <td><a href="../movies/view.html?id=${encodeURIComponent(n.movieId)}">${escapeHtml(n.movieTitle)}</a></td>
            <td><span class="badge badge-${n.result.toLowerCase()}">${escapeHtml(n.result)}</span></td>
          </tr>`).join('')
      : '<tr><td colspan="6">No related nominations recorded for this category.</td></tr>';
  } catch (err) {
    showMessage(err.message, 'error');
  }
}