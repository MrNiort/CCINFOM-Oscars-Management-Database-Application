// Shared helpers for EVERY page. One file serves all three coding styles on the team:
//   apiFetch('/api/nominations?year=1')   full /api path   (Calingo, Cruz)
//   apiFetch('/nominees/roles')           path after /api  (Rinon)
//   api('/movies?id=1')                   path after /api  (Cruz)
const CTX = '/oscars';            // web app context path (WAR name)
const API = CTX + '/api';
const API_BASE = API;

async function apiFetch(url, options = {}) {
  const path = url.startsWith('/api/') ? CTX + url : API + url;
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  const res = await fetch(path, { ...options, headers });
  let data = null;
  try { data = await res.json(); } catch (e) { /* empty or non-JSON body */ }
  if (!res.ok) {
    throw new Error((data && data.error) || 'Request failed (' + res.status + ')');
  }
  return data;
}

function api(path, options) { return apiFetch('/api' + path, options); }

/* ---------- messages ---------- */

// For pages with <div id="message">. type: 'error' or 'success' (true also means error).
function showMessage(text, type) {
  const isError = type === true || type === 'error';
  const box = document.getElementById('message');
  if (box) {
    box.textContent = text;
    box.className = 'message ' + (isError ? 'error' : 'success');
    return;
  }
  const alertBox = document.getElementById('messageBox');   // Armedilla's pages
  if (alertBox) {
    alertBox.textContent = text;
    alertBox.className = 'alert alert-' + (isError ? 'error' : 'success') + ' show';
  }
}

function clearMessage() {
  const box = document.getElementById('message');
  if (box) { box.textContent = ''; box.className = ''; }
  const alertBox = document.getElementById('messageBox');
  if (alertBox) { alertBox.textContent = ''; alertBox.className = 'alert'; }
}

// Names used by Armedilla's category pages
function escapeHtml(str) { return esc(str); }
function getQueryParam(name) { return getParam(name); }

// For pages with <div id="alertBox" class="alert">.
function showAlert(containerId, message, type = 'error', autoHideMs = 5000) {
  const el = document.getElementById(containerId);
  if (!el) return;
  el.className = 'alert alert-' + type + ' show';
  el.textContent = message;
  if (autoHideMs > 0) setTimeout(() => el.classList.remove('show'), autoHideMs);
}

function hideAlert(containerId) {
  const el = document.getElementById(containerId);
  if (el) el.classList.remove('show');
}

/* ---------- loading and empty states ---------- */

function showLoading(containerId) {
  const el = document.getElementById(containerId);
  if (el) el.innerHTML = '<div class="loading-overlay"><div class="spinner"></div><span>Loading...</span></div>';
}

function showEmpty(containerId, message = 'No records found.') {
  const el = document.getElementById(containerId);
  if (!el) return;
  if (el.tagName === 'TBODY') {
    const columnCount = el.closest('table')?.tHead?.rows[0]?.cells.length || 1;
    el.replaceChildren();
    const row = el.insertRow();
    const cell = row.insertCell();
    cell.colSpan = columnCount;
    cell.textContent = message;
    return;
  }
  el.innerHTML = '<div class="empty-state"><p>' + esc(message) + '</p></div>';
}

/* ---------- misc ---------- */

function getParam(name) {
  return new URLSearchParams(window.location.search).get(name);
}

function esc(str) {
  if (str == null) return '';
  const div = document.createElement('div');
  div.textContent = String(str);
  return div.innerHTML;
}

function confirmDelete(itemName, onConfirm) {
  const existing = document.getElementById('deleteModal');
  if (existing) existing.remove();

  const overlay = document.createElement('div');
  overlay.id = 'deleteModal';
  overlay.className = 'modal-overlay show';
  overlay.innerHTML =
    '<div class="modal-box"><h3>Confirm Delete</h3>' +
    '<p>Are you sure you want to delete <strong>' + esc(itemName) + '</strong>? This action cannot be undone.</p>' +
    '<div class="modal-actions">' +
    '<button type="button" class="btn btn-outline" id="cancelDelete">Cancel</button>' +
    '<button type="button" class="btn btn-danger" id="confirmDeleteBtn">Delete</button></div></div>';
  document.body.appendChild(overlay);

  document.getElementById('cancelDelete').addEventListener('click', () => overlay.remove());
  document.getElementById('confirmDeleteBtn').addEventListener('click', () => { overlay.remove(); onConfirm(); });
  overlay.addEventListener('click', e => { if (e.target === overlay) overlay.remove(); });
}

function initColumnPickers() {
  document.querySelectorAll('[data-column-picker]').forEach(picker => {
    const table = document.getElementById(picker.dataset.columnPicker);
    const headerRow = table?.tHead?.rows[0];
    const body = table?.tBodies[0];
    if (!table || !headerRow || !body) {
      throw new Error('Column picker table was not found: ' + picker.dataset.columnPicker);
    }

    const toggles = Array.from(picker.querySelectorAll('input[type="checkbox"][data-column-key]'));
    const layoutSelect = document.querySelector('[data-column-layout-for="' + table.id + '"]');
    let currentOrder = Array.from(headerRow.cells).map(cell => cell.dataset.columnKey);
    let draggedKey = null;

    const parseKeys = value => (value || '').split(',').map(key => key.trim()).filter(Boolean);
    const reorderRow = (row, order) => {
      if (row.cells.length === 1 && row.cells[0].colSpan > 1) return;
      const cells = order
        .map(key => Array.from(row.cells).find(cell => cell.dataset.columnKey === key))
        .filter(Boolean);
      cells.forEach((cell, index) => {
        if (row.cells[index] !== cell) row.insertBefore(cell, row.cells[index] || null);
      });
    };
    const applyOrder = order => {
      reorderRow(headerRow, order);
      Array.from(body.rows).forEach(row => reorderRow(row, order));
      currentOrder = Array.from(headerRow.cells).map(cell => cell.dataset.columnKey);
    };
    const updateColumns = () => {
      const hiddenKeys = new Set(toggles
        .filter(toggle => !toggle.checked)
        .map(toggle => toggle.dataset.columnKey));

      Array.from(headerRow.cells).forEach(cell => {
        cell.hidden = hiddenKeys.has(cell.dataset.columnKey);
      });

      const visibleCount = Array.from(headerRow.cells)
        .filter(cell => !hiddenKeys.has(cell.dataset.columnKey)).length;
      Array.from(body.rows).forEach(row => {
        if (row.cells.length === 1 && row.cells[0].colSpan > 1) {
          row.cells[0].colSpan = visibleCount;
          return;
        }
        Array.from(row.cells).forEach(cell => {
          cell.hidden = hiddenKeys.has(cell.dataset.columnKey);
        });
      });
    };

    const applyLayout = layout => {
      if (layout !== 'default' && layout !== 'schema') return;
      const order = parseKeys(table.dataset[layout + 'Order']);
      const hiddenKeys = new Set(parseKeys(table.dataset['layout' + layout[0].toUpperCase() + layout.slice(1) + 'Hidden']));
      toggles.forEach(toggle => {
        toggle.checked = !hiddenKeys.has(toggle.dataset.columnKey);
      });
      if (order.length) applyOrder(order);
      updateColumns();
    };

    picker.addEventListener('change', updateColumns);
    if (layoutSelect) {
      layoutSelect.addEventListener('change', () => applyLayout(layoutSelect.value));
      applyLayout(layoutSelect.value || 'default');
    } else {
      applyLayout('default');
    }

    headerRow.querySelectorAll('th[data-column-key]').forEach(cell => {
      cell.draggable = cell.dataset.columnKey !== 'actions';
      if (cell.draggable) cell.title = 'Drag to reorder columns';
    });
    headerRow.addEventListener('dragstart', event => {
      const cell = event.target.closest('th[data-column-key]');
      if (!cell || !cell.draggable) return;
      draggedKey = cell.dataset.columnKey;
      cell.classList.add('column-dragging');
      event.dataTransfer.effectAllowed = 'move';
      event.dataTransfer.setData('text/plain', draggedKey);
    });
    headerRow.addEventListener('dragover', event => {
      if (event.target.closest('th[data-column-key]')) event.preventDefault();
    });
    headerRow.addEventListener('drop', event => {
      const target = event.target.closest('th[data-column-key]');
      if (!draggedKey || !target || target.dataset.columnKey === 'actions') return;
      event.preventDefault();
      const order = currentOrder.filter(key => key !== draggedKey);
      const targetIndex = order.indexOf(target.dataset.columnKey);
      const targetRect = target.getBoundingClientRect();
      const insertAfter = event.clientX > targetRect.left + targetRect.width / 2;
      const insertIndex = targetIndex < 0
        ? order.length
        : targetIndex + (insertAfter ? 1 : 0);
      order.splice(insertIndex, 0, draggedKey);
      applyOrder(order);
      if (layoutSelect) layoutSelect.value = 'custom';
    });
    headerRow.addEventListener('dragend', event => {
      event.target.closest('th[data-column-key]')?.classList.remove('column-dragging');
      draggedKey = null;
    });

    new MutationObserver(() => {
      applyOrder(currentOrder);
      updateColumns();
    }).observe(body, { childList: true });
    updateColumns();
  });
}

/* ---------- site header: logo, divider line, tabs ----------
   Every inner page loads this file, so the header is built here once.
   It replaces the old <header class="site-header"> / <nav class="navbar"> markup on each page,
   so teammates do not need to edit their pages. Change tab names or order in NAV_ITEMS. */
const NAV_ITEMS = [
  ['movies', 'Movies'],
  ['nominees', 'Nominees'],
  ['nominations', 'Nominations'],
  ['categories', 'Categories'],
  ['reports', 'Reports']
];

function buildHeader() {
  const old = document.querySelector('header.site-header, header.navbar, nav.navbar');
  if (!old) return;

  const header = document.createElement('header');
  header.className = 'oscars-header';

  const logoLink = document.createElement('a');
  logoLink.className = 'logo-link';
  logoLink.href = CTX + '/index.html';
  const img = document.createElement('img');
  img.src = CTX + '/images/oscars-logo.png';
  img.alt = 'Oscars home';
  logoLink.appendChild(img);

  const tabs = document.createElement('nav');
  tabs.className = 'tabs';
  tabs.setAttribute('aria-label', 'Main');
  NAV_ITEMS.forEach(([folder, label]) => {
    const a = document.createElement('a');
    a.href = CTX + '/' + folder + '/' + (folder === 'reports' ? 'index.html' : 'list.html');
    a.textContent = label;
    if (location.pathname.startsWith(CTX + '/' + folder + '/')) {
      a.classList.add('active');
      a.setAttribute('aria-current', 'page');
    }
    tabs.appendChild(a);
  });

  header.append(logoLink, tabs);
  old.replaceWith(header);
}

document.addEventListener('DOMContentLoaded', () => {
  buildHeader();
  initColumnPickers();
});