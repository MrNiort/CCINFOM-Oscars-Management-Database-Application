// Shared reports script. Each report page calls its own init function.
async function loadCategoryWinners() {
  const year = document.getElementById('filterYear').value;
  const body = document.getElementById('winnersBody');
  try {
    const rows = await apiFetch('/api/reports/category-winners' + (year ? '?year=' + encodeURIComponent(year) : ''));
    body.innerHTML = '';
    if (!rows.length) { const tr = body.insertRow(); const c = tr.insertCell(); c.textContent = 'No winners found.'; c.colSpan = 5; return; }
    rows.forEach(r => {
      const tr = body.insertRow();
      [r.ceremonyYear, r.categoryGroup, r.categoryName, r.movieTitle, r.nominees].forEach(v => { tr.insertCell().textContent = v; });
    });
  } catch (e) { showMessage(e.message, 'error'); }
}
