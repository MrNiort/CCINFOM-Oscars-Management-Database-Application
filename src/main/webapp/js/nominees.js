/* ============================================================
   NOMINEES.JS — Frontend logic for nominee pages
   ============================================================ */

/* ---------- LIST PAGE ---------- */

/** Load the role filter dropdown options. */
async function loadRoleFilter() {
    try {
        const roles = await apiFetch('/nominees/roles');
        const select = document.getElementById('roleFilter');
        roles.forEach(role => {
            const opt = document.createElement('option');
            opt.value = role;
            opt.textContent = role;
            select.appendChild(opt);
        });
    } catch (err) {
        console.error('Failed to load roles:', err);
    }
}

/** Load nominees into the list table. */
async function loadNominees() {
    const tbody = document.getElementById('nomineeTableBody');
    if (!tbody) return;

    showLoading('nomineeTableBody');

    try {
        const role = document.getElementById('roleFilter')?.value || '';
        const sort = document.getElementById('sortBy')?.value || 'id';
        const params = new URLSearchParams();
        if (role) params.set('role', role);
        if (sort) params.set('sort', sort);
        const endpoint = `/nominees?${params.toString()}`;

        const nominees = await apiFetch(endpoint);

        if (nominees.length === 0) {
            showEmpty('nomineeTableBody',
                role ? `No nominees found with role "${role}".` : 'No nominees found.');
            return;
        }

        tbody.innerHTML = nominees.map(n => `
            <tr class="${n.result === 'Won' ? 'winner-row' : ''}">
                <td data-column-key="id">${n.nomineeId}</td>
                <td data-column-key="name"><a href="view.html?id=${n.nomineeId}">${esc(n.firstName)} ${esc(n.lastName)}</a></td>
                <td data-column-key="gender">${esc(n.gender)}</td>
                <td data-column-key="role">${esc(n.role)}</td>
                <td data-column-key="movieId">${n.movieId ?? '—'}</td>
                <td data-column-key="nominationId">${n.nominationId ?? '—'}</td>
                <td data-column-key="movie">${esc(n.movieTitle || '—')}</td>
                <td data-column-key="category">${esc(n.categoryName || '—')}</td>
                <td data-column-key="year">${n.ceremonyYear || '—'}</td>
                <td data-column-key="result"><span class="badge ${n.result === 'Won' ? 'badge-won' : 'badge-nominated'}">${esc(n.result || '—')}</span></td>
                <td data-column-key="lastName">${esc(n.lastName)}</td>
                <td data-column-key="firstName">${esc(n.firstName)}</td>
                <td data-column-key="actions">
                    <div class="btn-group">
                        <a href="view.html?id=${n.nomineeId}" class="btn btn-outline btn-sm">View</a>
                        <a href="form.html?id=${n.nomineeId}" class="btn btn-outline btn-sm">Edit</a>
                        <button class="btn btn-danger btn-sm"
                                onclick="deleteNomineeFromList(${n.nomineeId}, '${esc(n.firstName)} ${esc(n.lastName)}')">
                            Delete
                        </button>
                    </div>
                </td>
            </tr>
        `).join('');

    } catch (err) {
        showAlert('alertBox', err.message, 'error');
        showEmpty('nomineeTableBody', 'Failed to load nominees.');
    }
}

/** Delete from the list page with confirmation. */
function deleteNomineeFromList(id, name) {
    confirmDelete(name, async () => {
        try {
            await apiFetch(`/nominees?id=${id}`, { method: 'DELETE' });
            showAlert('alertBox', `${name} deleted successfully.`, 'success');
            loadNominees();
        } catch (err) {
            showAlert('alertBox', err.message, 'error');
        }
    });
}


/* ---------- FORM PAGE (Add / Edit) ---------- */

/**
 * Fill the Nomination dropdown. Only nominations in Individual categories are listed,
 * because Film categories (e.g. Best Picture) have no nominees. The movie is not typed:
 * the server takes it from the nomination.
 */
async function loadNominationChoices() {
    const select = document.getElementById('nominationId');
    select.length = 1;                 // keep only the "Select nomination..." placeholder, so a second call never duplicates options

    let noms;
    try {
        noms = await apiFetch('/api/nominations');
    } catch (err) {
        showAlert('alertBox', 'Could not load nominations: ' + err.message, 'error', 0);
        return;
    }
    if (!noms.length) {
        showAlert('alertBox', 'There are no nominations yet. Add a nomination first (Nominations, then Add nomination).', 'error', 0);
        return;
    }

    // Which categories are Film categories? If this request fails, every nomination stays selectable
    // and the server still enforces the rule when you save.
    let filmCodes = new Set();
    try {
        const cats = await apiFetch('/api/categories');
        filmCodes = new Set(cats.filter(c => c.awardType === 'Film').map(c => c.categoryCode));
    } catch (err) {
        console.warn('Could not load categories:', err.message);
    }

    let selectable = 0;
    noms.forEach(n => {
        const isFilm = filmCodes.has(n.categoryCode);
        const opt = document.createElement('option');
        opt.value = n.nominationId;
        opt.textContent = n.ceremonyYear + ' | ' + n.categoryName + ' | ' + n.movieTitle
                        + (isFilm ? '  (Film category, no nominees)' : '');
        opt.dataset.movie = n.movieTitle;
        opt.disabled = isFilm;
        if (!isFilm) selectable++;
        select.appendChild(opt);
    });

    if (selectable === 0) {
        showAlert('alertBox',
            'Every existing nomination is in a Film category (such as Best Picture), which has no nominees. '
            + 'Add a nomination in a category like Best Director or Best Actor first.', 'error', 0);
    }
}

/** Show which movie the chosen nomination belongs to. */
function updateMovieDisplay() {
    const select = document.getElementById('nominationId');
    const opt = select.options[select.selectedIndex];
    document.getElementById('movieDisplay').value = (opt && opt.dataset.movie) ? opt.dataset.movie : '';
}

/** Load a nominee's data into the form for editing. */
async function loadNomineeForEdit(id) {
    document.getElementById('formTitle').textContent = 'Edit Nominee';
    document.getElementById('submitBtn').textContent = 'Update Nominee';

    try {
        const n = await apiFetch(`/nominees?id=${id}`);

        document.getElementById('nomineeId').value    = n.nomineeId;
        document.getElementById('firstName').value     = n.firstName;
        document.getElementById('lastName').value      = n.lastName;
        document.getElementById('gender').value        = n.gender;
        document.getElementById('role').value          = n.role;
        document.getElementById('nominationId').value  = n.nominationId;
        updateMovieDisplay();

    } catch (err) {
        showAlert('alertBox', err.message, 'error', 0);
    }
}

/** Save (create or update) a nominee from the form. */
async function saveNominee() {
    hideAlert('alertBox');

    const idField = document.getElementById('nomineeId').value;
    const isEdit  = idField !== '';

    const payload = {
        firstName:    document.getElementById('firstName').value.trim(),
        lastName:     document.getElementById('lastName').value.trim(),
        gender:       document.getElementById('gender').value,
        role:         document.getElementById('role').value.trim(),
        nominationId: parseInt(document.getElementById('nominationId').value),
    };

    if (isEdit) {
        payload.nomineeId = parseInt(idField);
    }

    try {
        if (isEdit) {
            await apiFetch('/nominees', {
                method: 'PUT',
                body: JSON.stringify(payload),
            });
            showAlert('alertBox', 'Nominee updated successfully!', 'success');
        } else {
            const result = await apiFetch('/nominees', {
                method: 'POST',
                body: JSON.stringify(payload),
            });
            showAlert('alertBox',
                `Nominee created successfully! (ID: ${result.nomineeId})`, 'success');
            // Redirect to view after short delay
            setTimeout(() => {
                window.location.href = `view.html?id=${result.nomineeId}`;
            }, 1200);
        }
    } catch (err) {
        showAlert('alertBox', err.message, 'error');
    }
}


/* ---------- VIEW PAGE ---------- */

/** Load and display a single nominee's full details. */
async function loadNomineeDetail(id) {
    try {
        const n = await apiFetch(`/nominees?id=${id}`);

        // Update header
        document.getElementById('nomineeName').textContent = `${n.firstName} ${n.lastName}`;
        document.getElementById('nomineeSubtitle').textContent = `Nominee ID: ${n.nomineeId}`;
        document.getElementById('editBtn').href = `form.html?id=${n.nomineeId}`;

        // Build detail view
        const card = document.getElementById('detailCard');
        card.innerHTML = `
            <div class="detail-grid">
                <span class="detail-label">Nominee ID</span>
                <span class="detail-value">${n.nomineeId}</span>

                <span class="detail-label">Full Name</span>
                <span class="detail-value">${esc(n.firstName)} ${esc(n.lastName)}</span>

                <span class="detail-label">Gender</span>
                <span class="detail-value">${esc(n.gender)}</span>

                <span class="detail-label">Role</span>
                <span class="detail-value">${esc(n.role)}</span>

                <span class="detail-label">Movie</span>
                <span class="detail-value">${esc(n.movieTitle || '—')}</span>

                <span class="detail-label">Category</span>
                <span class="detail-value">${esc(n.categoryName || '—')}</span>

                <span class="detail-label">Ceremony Year</span>
                <span class="detail-value">${n.ceremonyYear || '—'}</span>

                <span class="detail-label">Result</span>
                <span class="detail-value">
                    <span class="badge ${n.result === 'Won' ? 'badge-won' : 'badge-nominated'}">
                        ${esc(n.result || '—')}
                    </span>
                </span>
            </div>`;

        // Wire up delete button
        document.getElementById('deleteBtn').addEventListener('click', () => {
            confirmDelete(`${n.firstName} ${n.lastName}`, async () => {
                try {
                    await apiFetch(`/nominees?id=${n.nomineeId}`, { method: 'DELETE' });
                    showAlert('alertBox', 'Nominee deleted. Redirecting...', 'success');
                    setTimeout(() => {
                        window.location.href = 'list.html';
                    }, 1000);
                } catch (err) {
                    showAlert('alertBox', err.message, 'error');
                }
            });
        });

    } catch (err) {
        showAlert('alertBox', err.message, 'error', 0);
        document.getElementById('detailCard').innerHTML = `
            <div class="empty-state">
                <div class="icon">&#128533;</div>
                <p>Could not load nominee details.</p>
            </div>`;
    }
}