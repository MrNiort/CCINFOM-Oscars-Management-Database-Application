/* ============================================================
   REPORTS.JS: frontend logic for all Section 4.0 reports (shared file).
   Needs common.js. One function (or group) per teammate:
     initTopMovies / generateTopMovies          Cruz
     generateNomineeAchievements                Rinon
     loadCategoryWinners                        Calingo
     (Category Group)                           Armedilla: add yours below
   ============================================================ */

function renderReportBarChart(chartId, rows, labelKey, metrics, limit) {
    const chart = document.getElementById(chartId);
    const chartRows = limit ? rows.slice(0, limit) : rows;
    const valueFor = (row, key) => {
        const value = Number(row[key]);
        return Number.isFinite(value) && value > 0 ? value : 0;
    };
    const maxValue = Math.max(1, ...chartRows.flatMap(row =>
        metrics.map(metric => valueFor(row, metric.key))));

    chart.innerHTML = `
        <div class="report-chart-legend" aria-hidden="true">
            ${metrics.map(metric => `
                <span class="report-chart-legend-item">
                    <span class="report-chart-swatch ${metric.className}"></span>
                    ${esc(metric.label)}
                </span>
            `).join('')}
        </div>
        <div class="report-chart-plot" role="img"
             aria-label="Bar chart comparing ${esc(metrics.map(metric => metric.label).join(' and '))} across ${chartRows.length} items">
            ${chartRows.map(row => `
                <div class="report-chart-row">
                    <span class="report-chart-label">${esc(row[labelKey])}</span>
                    <div class="report-chart-bars">
                        ${metrics.map(metric => {
                            const value = valueFor(row, metric.key);
                            const width = value === 0 ? 0 : (value / maxValue) * 100;
                            return `
                                <div class="report-chart-bar-row">
                                    <span class="report-chart-track">
                                        <span class="report-chart-fill ${metric.className}" style="width: ${width.toFixed(2)}%"></span>
                                    </span>
                                    <strong>${value}</strong>
                                </div>
                            `;
                        }).join('')}
                    </div>
                </div>
            `).join('')}
        </div>`;
}

/* =====================================================
 *  TOP MOVIES REPORT  (Cruz)
 * ===================================================== */

function initTopMovies() {
    const input = document.getElementById('yearInput');
    document.getElementById('generateBtn').addEventListener('click', generateTopMovies);
    input.addEventListener('keydown', e => {
        if (e.key === 'Enter') { e.preventDefault(); generateTopMovies(); }
    });
    const urlYear = getParam('year');
    if (urlYear) { input.value = urlYear; generateTopMovies(); }
}

async function generateTopMovies() {
    const input = document.getElementById('yearInput');
    const year = parseInt(input.value, 10);
    const box = document.getElementById('message');
    const body = document.getElementById('topBody');
    const statsRow = document.getElementById('topStatsRow');
    const reportCard = document.getElementById('topReportCard');
    const chartPanel = document.getElementById('topChartPanel');

    box.textContent = ''; box.className = '';
    statsRow.style.display = 'none';
    reportCard.style.display = 'none';
    chartPanel.hidden = true;
    body.replaceChildren();
    if (isNaN(year) || year < 1929) {
        showMessage('Enter a ceremony year of 1929 or later.', 'error');
        input.focus();
        return;
    }

    try {
        const rows = await apiFetch('/api/reports/top-movies?year=' + year);
        reportCard.style.display = 'block';
        if (rows.length === 0) {
            document.getElementById('topReportHeading').textContent = 'No Results for ' + year;
            const tr = body.insertRow();
            const c = tr.insertCell();
            c.colSpan = 5;
            c.textContent = 'No nominations found for ceremony year ' + year + '.';
            return;
        }
        const nominations = rows.reduce((sum, r) => sum + Number(r.totalNominations || 0), 0);
        const wins = rows.reduce((sum, r) => sum + r.totalWins, 0);
        document.getElementById('statMovies').textContent = rows.length;
        document.getElementById('statMovieNominations').textContent = nominations;
        document.getElementById('statMovieWins').textContent = wins;
        document.getElementById('statMovieWinRate').textContent =
            (nominations ? Math.round((wins / nominations) * 100) : 0) + '%';
        statsRow.style.display = 'grid';
        document.getElementById('topReportHeading').textContent = 'Top Movies — ' + year;
        renderReportBarChart('topMoviesChart', rows, 'movieTitle', [
            { key: 'totalNominations', label: 'Nominations', className: 'nominations' },
            { key: 'totalWins', label: 'Wins', className: 'wins' }
        ], 10);
        chartPanel.hidden = false;
        rows.forEach((r, i) => {
            const tr = body.insertRow();
            [i + 1, r.movieTitle, r.director, r.totalNominations, r.totalWins]
                .forEach(v => { tr.insertCell().textContent = v ?? ''; });
            if (r.totalWins > 0) tr.className = 'winner-row';
        });
    } catch (e) {
        showMessage(e.message, 'error');
    }
}

/* =====================================================
 *  NOMINEE ACHIEVEMENTS REPORT  (Rinon)
 * ===================================================== */

function renderNomineeAchievementsMessage(message) {
    const tbody = document.getElementById('reportTableBody');
    tbody.replaceChildren();
    const row = tbody.insertRow();
    const cell = row.insertCell();
    cell.colSpan = 6;
    cell.textContent = message;
    cell.style.textAlign = 'center';
}

async function generateNomineeAchievements() {
    const yearInput = document.getElementById('yearInput');
    const year = yearInput.value.trim();
    const chartPanel = document.getElementById('nomineeChartPanel');
    chartPanel.hidden = true;

    // Validate
    if (!year) {
        showAlert('alertBox', 'Please enter a ceremony year.', 'error');
        yearInput.focus();
        return;
    }

    const yearNum = parseInt(year);
    if (isNaN(yearNum) || yearNum < 1929) {
        showAlert('alertBox', 'Year must be 1929 or later (the first Academy Awards).', 'error');
        yearInput.focus();
        return;
    }

    hideAlert('alertBox');

    // Show loading
    const reportCard = document.getElementById('reportCard');
    const statsRow   = document.getElementById('statsRow');
    reportCard.style.display = 'block';
    statsRow.style.display   = 'none';
    showLoading('reportTableBody');

    try {
        const rows = await apiFetch(`/reports/nominee-achievements?year=${yearNum}`);

        if (rows.length === 0) {
            renderNomineeAchievementsMessage(`No nominees found for ceremony year ${yearNum}.`);
            document.getElementById('reportHeading').textContent = `No Results for ${yearNum}`;
            return;
        }

        // Compute summary stats
        const totalNominees     = rows.length;
        const totalNominations  = rows.reduce((sum, r) => sum + r.totalNominations, 0);
        const totalWins         = rows.reduce((sum, r) => sum + r.totalWins, 0);
        const winRate           = totalNominations > 0
            ? Math.round((totalWins / totalNominations) * 100) : 0;

        // Update stat cards
        document.getElementById('statNominees').textContent     = totalNominees;
        document.getElementById('statNominations').textContent  = totalNominations;
        document.getElementById('statWins').textContent          = totalWins;
        document.getElementById('statWinRate').textContent       = winRate + '%';
        statsRow.style.display = 'grid';

        // Update heading
        document.getElementById('reportHeading').textContent =
            `Nominee Achievements — ${yearNum}`;

        renderReportBarChart('nomineeAchievementsChart', rows, 'nomineeName', [
            { key: 'totalNominations', label: 'Nominations', className: 'nominations' },
            { key: 'totalWins', label: 'Wins', className: 'wins' }
        ], 10);
        chartPanel.hidden = false;

        // Build table rows
        const tbody = document.getElementById('reportTableBody');
        tbody.innerHTML = rows.map((r, idx) => `
            <tr class="${r.totalWins > 0 ? 'winner-row' : ''}">
                <td>${idx + 1}</td>
                <td>
                    ${esc(r.nomineeName)}
                    ${r.totalWins > 0 ? ' <span class="badge badge-won">Winner</span>' : ''}
                </td>
                <td>${esc(r.role)}</td>
                <td>${esc(r.movieTitle)}</td>
                <td style="text-align: center; font-weight: 600;">${r.totalNominations}</td>
                <td style="text-align: center; font-weight: 600; ${r.totalWins > 0 ? 'color: var(--gold-dark);' : ''}">${r.totalWins}</td>
            </tr>
        `).join('');

    } catch (err) {
        showAlert('alertBox', err.message, 'error');
        renderNomineeAchievementsMessage('Failed to generate report.');
    }
}

/* =====================================================
 *  CATEGORY WINNERS REPORT  (Calingo)
 * ===================================================== */

function initCategoryWinners() {
  const yearMode = document.getElementById('yearMode');
  const yearInput = document.getElementById('filterYear');
  const updateYearInput = () => {
    yearInput.disabled = yearMode.value !== 'year';
    if (yearInput.disabled) yearInput.value = '';
  };
  yearMode.addEventListener('change', updateYearInput);
  updateYearInput();
}

async function loadCategoryWinners() {
  const yearMode = document.getElementById('yearMode').value;
  const yearInput = document.getElementById('filterYear');
  const year = yearMode === 'year' ? yearInput.value.trim() : '';
  const body = document.getElementById('winnersBody');
  const statsRow = document.getElementById('categoryWinnersStatsRow');
  const reportCard = document.getElementById('categoryWinnersReportCard');
  const chartPanel = document.getElementById('categoryWinnersChartPanel');
  clearMessage();
  statsRow.style.display = 'none';
  reportCard.style.display = 'none';
  chartPanel.hidden = true;
  body.replaceChildren();
  if (yearMode === 'year' && (!year || !Number.isInteger(Number(year)) || Number(year) < 1929 || Number(year) > 2099)) {
    showMessage('Enter a ceremony year from 1929 to 2099, or choose Across all years.', 'error');
    yearInput.focus();
    return;
  }
  try {
    const rows = await apiFetch('/api/reports/category-winners' + (year ? '?year=' + encodeURIComponent(year) : ''));
    reportCard.style.display = 'block';
    if (!rows.length) {
      document.getElementById('categoryWinnersReportHeading').textContent =
        year ? 'No Results for ' + year : 'No Results Across All Years';
      const tr = body.insertRow();
      const c = tr.insertCell();
      c.textContent = year
        ? 'No winners found for ceremony year ' + year + '.'
        : 'No winners found across all years.';
      c.colSpan = 5;
      return;
    }

    const distinctCount = key => new Set(rows.map(row => row[key]).filter(Boolean)).size;
    document.getElementById('statWinningRecords').textContent = rows.length;
    document.getElementById('statWinningCategories').textContent = distinctCount('categoryName');
    document.getElementById('statWinningMovies').textContent = distinctCount('movieTitle');
    document.getElementById('statWinningGroups').textContent = distinctCount('categoryGroup');
    statsRow.style.display = 'grid';
    document.getElementById('categoryWinnersReportHeading').textContent =
      year ? 'Category Winners — ' + year : 'Category Winners — All Years';

    const winsByGroup = new Map();
    rows.forEach(row => winsByGroup.set(row.categoryGroup, (winsByGroup.get(row.categoryGroup) || 0) + 1));
    const chartRows = Array.from(winsByGroup, ([categoryGroup, totalWins]) => ({ categoryGroup, totalWins }))
        .sort((a, b) => b.totalWins - a.totalWins || a.categoryGroup.localeCompare(b.categoryGroup));
    renderReportBarChart('categoryWinnersChart', chartRows, 'categoryGroup', [
      { key: 'totalWins', label: 'Winning nominations', className: 'wins' }
    ]);
    chartPanel.hidden = false;
    rows.forEach(r => {
      const tr = body.insertRow();
      [r.ceremonyYear, r.categoryGroup, r.categoryName, r.movieTitle, r.nominees].forEach(v => { tr.insertCell().textContent = v; });
    });
  } catch (e) { showMessage(e.message, 'error'); }
}

/* =====================================================
 *  CATEGORY GROUP REPORT  (Armedilla): add your function here
 * ===================================================== */

function initCategoryGroup() {
    const input = document.getElementById('yearInput');
    document.getElementById('generateBtn').addEventListener('click', generateCategoryGroup);
    input.addEventListener('keydown', e => {
        if (e.key === 'Enter') { e.preventDefault(); generateCategoryGroup(); }
    });
    const urlYear = getParam('year');
    if (urlYear) { input.value = urlYear; generateCategoryGroup(); }
}

async function generateCategoryGroup() {
    const input = document.getElementById('yearInput');
    const year = parseInt(input.value, 10);
    const body = document.getElementById('groupBody');
    const statsRow = document.getElementById('categoryGroupStatsRow');
    const reportCard = document.getElementById('categoryGroupReportCard');
    const chartPanel = document.getElementById('categoryGroupChartPanel');

    clearMessage();
    statsRow.style.display = 'none';
    reportCard.style.display = 'none';
    chartPanel.hidden = true;
    body.replaceChildren();
    if (isNaN(year) || year < 1929) {
        showMessage('Enter a ceremony year of 1929 or later.', 'error');
        input.focus();
        return;
    }

    try {
        const rows = await apiFetch('/api/reports/category-group?year=' + year);
        reportCard.style.display = 'block';
        if (rows.length === 0) {
            document.getElementById('categoryGroupReportHeading').textContent = 'No Results for ' + year;
            const tr = body.insertRow();
            const c = tr.insertCell();
            c.colSpan = 3;
            c.textContent = 'No nominations found for ceremony year ' + year + '.';
            return;
        }
        const noms = rows.reduce((sum, r) => sum + r.totalNominations, 0);
        const wins = rows.reduce((sum, r) => sum + r.totalWins, 0);
        document.getElementById('statCategoryGroups').textContent = rows.length;
        document.getElementById('statGroupNominations').textContent = noms;
        document.getElementById('statGroupWins').textContent = wins;
        document.getElementById('statGroupWinRate').textContent =
            (noms ? Math.round((wins / noms) * 100) : 0) + '%';
        statsRow.style.display = 'grid';
        document.getElementById('categoryGroupReportHeading').textContent = 'Category Groups — ' + year;
        const chartRows = rows.slice().sort((a, b) =>
            b.totalNominations - a.totalNominations ||
            b.totalWins - a.totalWins ||
            a.categoryGroup.localeCompare(b.categoryGroup));
        renderReportBarChart('categoryGroupChart', chartRows, 'categoryGroup', [
            { key: 'totalNominations', label: 'Nominations', className: 'nominations' },
            { key: 'totalWins', label: 'Wins', className: 'wins' }
        ]);
        chartPanel.hidden = false;
        rows.forEach(r => {
            const tr = body.insertRow();
            [r.categoryGroup, r.totalNominations, r.totalWins]
                .forEach(v => { tr.insertCell().textContent = v ?? ''; });
        });
    } catch (e) {
        showMessage(e.message, 'error');
    }
}