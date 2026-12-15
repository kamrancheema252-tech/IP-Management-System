/* ============================================================
   IPMS front-end
   Plain JS, no frameworks. Talks to WebServer.java via /api/*.
   ============================================================ */

const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => [...r.querySelectorAll(s)];

const el = {
  login: $('#loginView'),
  app: $('#appView'),
  view: $('#view'),
  modal: $('#modalRoot'),
  toasts: $('#toasts'),
  title: $('#pageTitle'),
  sub: $('#pageSub'),
  search: $('#globalSearch'),
  navCount: $('#navCount'),
  dbDot: $('#dbDot'),
  dbState: $('#dbState'),
  dbMeter: $('#dbMeter'),
  loginDb: $('#loginDb'),
  loginDbText: $('#loginDbText'),
  userName: $('#userName'),
  avatar: $('#avatar'),
};

const state = {
  user: '',
  token: sessionStorage.getItem('ipms_token') || '',
  records: [],
  view: 'overview',
  query: '',
  filter: 'all',
  sort: { key: 'id', dir: 1 },
  loading: true,
};

/* ------------------------------------------------------------
   Icons
   ------------------------------------------------------------ */
const I = {
  server: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><rect x="3" y="4" width="18" height="6.5" rx="2"/><rect x="3" y="13.5" width="18" height="6.5" rx="2"/><path d="M7 7.2h.01M7 16.8h.01"/></svg>',
  check: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M20 6.5 9.5 17 4 11.5"/></svg>',
  plug: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M9 3v5M15 3v5"/><path d="M6 8h12v3a6 6 0 0 1-12 0V8Z"/><path d="M12 17v4"/></svg>',
  net: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><circle cx="12" cy="5" r="2.5"/><circle cx="5" cy="19" r="2.5"/><circle cx="19" cy="19" r="2.5"/><path d="M12 7.5v4M12 11.5 6.5 16.5M12 11.5l5.5 5"/></svg>',
  plus: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>',
  edit: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20h4l10-10a2.8 2.8 0 0 0-4-4L4 16v4Z"/><path d="m13.5 6.5 4 4"/></svg>',
  trash: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 7h16M9.5 7V4.8h5V7M6.5 7l.9 12.2h9.2L17.5 7"/></svg>',
  download: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v11M7.5 10 12 14.5 16.5 10M4.5 19.5h15"/></svg>',
  box: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z"/><path d="m4.3 7.7 7.7 4.4 7.7-4.4M12 12.1V21"/></svg>',
  shield: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round"><path d="M12 3 5 6v6c0 4.2 3 7.7 7 9 4-1.3 7-4.8 7-9V6l-7-3Z"/></svg>',
};

/* ------------------------------------------------------------
   API
   ------------------------------------------------------------ */
async function api(path, data, opts = {}) {
  const headers = {};
  if (state.token) headers['X-Token'] = state.token;
  let body;
  if (data) {
    headers['Content-Type'] = 'application/x-www-form-urlencoded';
    body = new URLSearchParams(data).toString();
  }
  const res = await fetch(path, { method: data ? 'POST' : 'GET', headers, body });
  const json = await res.json().catch(() => ({ ok: false, error: 'Server returned an invalid response.' }));
  if (res.status === 401 && path !== '/api/login') {
    signOut(true);
    throw new Error(json.error || 'Session expired.');
  }
  if (!json.ok) throw new Error(json.error || `Request failed (${res.status}).`);
  return json;
}

/* ------------------------------------------------------------
   Utilities
   ------------------------------------------------------------ */
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const nf = new Intl.NumberFormat();

function toast(kind, title, text) {
  const glyph = kind === 'ok' ? '✓' : kind === 'err' ? '!' : 'i';
  const node = document.createElement('div');
  node.className = `toast ${kind}`;
  node.innerHTML = `<div class="tico">${glyph}</div><div><b>${esc(title)}</b>${text ? `<p>${esc(text)}</p>` : ''}</div>`;
  el.toasts.appendChild(node);
  setTimeout(() => {
    node.classList.add('out');
    setTimeout(() => node.remove(), 220);
  }, 3600);
}

function subnetOf(ip) {
  const p = String(ip).split('.');
  return p.length >= 3 ? `${p[0]}.${p[1]}.${p[2]}.0/24` : 'Unknown';
}

function stats() {
  const r = state.records;
  const by = { assigned: 0, free: 0, reserved: 0 };
  r.forEach((x) => { const k = (x.status || '').toLowerCase(); if (by[k] !== undefined) by[k]++; });
  const subnets = {};
  r.forEach((x) => { const s = subnetOf(x.ipAddress); subnets[s] = (subnets[s] || 0) + 1; });
  const top = Object.entries(subnets).sort((a, b) => b[1] - a[1]).slice(0, 5);
  return { total: r.length, ...by, subnets: Object.keys(subnets).length, top };
}

function visibleRecords() {
  const q = state.query.trim().toLowerCase();
  let rows = state.records.filter((r) => {
    const okQ = !q || r.computerName.toLowerCase().includes(q) || r.ipAddress.toLowerCase().includes(q);
    const okF = state.filter === 'all' || (r.status || '').toLowerCase() === state.filter;
    return okQ && okF;
  });
  const { key, dir } = state.sort;
  rows.sort((a, b) => {
    let x = a[key], y = b[key];
    if (key === 'id') { x = +x; y = +y; }
    else { x = String(x).toLowerCase(); y = String(y).toLowerCase(); }
    return x < y ? -dir : x > y ? dir : 0;
  });
  return rows;
}

/* ------------------------------------------------------------
   Auth
   ------------------------------------------------------------ */
$('#loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = $('#loginBtn');
  const err = $('#loginError');
  err.hidden = true;
  btn.disabled = true;
  btn.querySelector('.label').hidden = true;
  btn.querySelector('.spinner').hidden = false;

  try {
    const out = await api('/api/login', {
      username: $('#user').value.trim(),
      password: $('#pass').value,
    });
    state.token = out.token;
    state.user = out.user || 'admin';
    sessionStorage.setItem('ipms_token', out.token);
    await enterApp();
  } catch (ex) {
    err.textContent = ex.message;
    err.hidden = false;
    $('#pass').select();
  } finally {
    btn.disabled = false;
    btn.querySelector('.label').hidden = false;
    btn.querySelector('.spinner').hidden = true;
  }
});

$('#reveal').addEventListener('click', () => {
  const p = $('#pass');
  p.type = p.type === 'password' ? 'text' : 'password';
  p.focus();
});

document.addEventListener('keydown', (e) => {
  if (e.key === '/' && !/input|textarea/i.test(document.activeElement.tagName)) {
    e.preventDefault();
    (el.login.hidden ? el.search : $('#user')).focus();
  }
  if (e.key === 'Escape') closeModal();
});

async function enterApp() {
  el.login.hidden = true;
  el.app.hidden = false;
  el.userName.textContent = state.user || 'admin';
  el.avatar.textContent = (state.user || 'A')[0].toUpperCase();
  await loadRecords();
  setView('overview');
}

function signOut(silent) {
  const token = state.token;
  state.token = '';
  sessionStorage.removeItem('ipms_token');
  if (token) fetch('/api/logout', { method: 'POST', headers: { 'X-Token': token } }).catch(() => {});
  el.app.hidden = true;
  el.login.hidden = false;
  setTimeout(() => $('#pass').focus(), 30);
  if (!silent) toast('info', 'Signed out', 'Your session has been closed.');
}

$('#logoutBtn').addEventListener('click', () => signOut(false));

/* ------------------------------------------------------------
   Data
   ------------------------------------------------------------ */
async function loadRecords() {
  state.loading = true;
  try {
    const out = await api('/api/records');
    state.records = out.items || [];
  } catch (ex) {
    toast('err', 'Could not load records', ex.message);
  } finally {
    state.loading = false;
    el.navCount.textContent = state.records.length;
    if (state.view !== 'about') render();
  }
}

/* ------------------------------------------------------------
   Navigation
   ------------------------------------------------------------ */
function setView(v) {
  state.view = v;
  $$('.nav-item').forEach((b) => b.classList.toggle('active', b.dataset.view === v));
  const titles = {
    overview: ['Overview', 'Network address space at a glance'],
    records: ['IP Records', 'Every registered device and its address'],
    about: ['About', 'Project, stack and database details'],
  };
  [el.title.textContent, el.sub.textContent] = titles[v];
  render();
}

$('#nav').addEventListener('click', (e) => {
  const btn = e.target.closest('.nav-item');
  if (!btn) return;
  setView(btn.dataset.view);
});

$('#newBtn').addEventListener('click', () => openRecordModal());

el.search.addEventListener('input', () => {
  state.query = el.search.value;
  if (state.view !== 'records') setView('records');
  else render();
});

/* ------------------------------------------------------------
   Render
   ------------------------------------------------------------ */
function render() {
  if (state.loading) {
    el.view.innerHTML = `<div class="card" style="padding:22px;display:grid;gap:14px">
      <div class="skel" style="height:22px;width:38%"></div>
      <div class="skel" style="height:90px"></div>
      <div class="skel" style="height:90px"></div></div>`;
    return;
  }
  if (state.view === 'overview') renderOverview();
  else if (state.view === 'records') renderRecords();
  else renderAbout();
}

function statCard(kind, icon, label, value, foot) {
  return `<div class="stat ${kind}">
    <div class="stat-top"><div class="stat-ico">${icon}</div><span class="stat-label">${label}</span></div>
    <div class="stat-value">${value}</div>
    <div class="stat-foot">${foot}</div>
  </div>`;
}

function renderOverview() {
  const s = stats();
  const pct = (n) => (s.total ? Math.round((n / s.total) * 100) : 0);
  const recent = [...state.records].reverse().slice(0, 6);

  const bars = s.top.length
    ? s.top.map(([name, n]) => `
      <div class="bar-row">
        <span class="bname">${esc(name)}</span>
        <div class="track"><i style="width:${s.total ? Math.round((n / s.total) * 100) : 0}%"></i></div>
        <span class="bval">${n}</span>
      </div>`).join('')
    : `<div class="hinttext">No subnets yet — add your first record.</div>`;

  const C = 2 * Math.PI * 52;
  const segs = [['assigned', s.assigned], ['free', s.free], ['reserved', s.reserved]];
  let offset = 0;
  const rings = segs.map(([k, n]) => {
    const len = s.total ? (n / s.total) * C : 0;
    const stroke = `<circle cx="66" cy="66" r="52" fill="none" stroke="var(--${k === 'assigned' ? 'accent' : k === 'free' ? 'ok' : 'warn'})"
      stroke-width="12" stroke-dasharray="${len} ${C - len}" stroke-dashoffset="${-offset}" stroke-linecap="butt"/>`;
    offset += len;
    return stroke;
  }).join('');

  el.view.innerHTML = `
    <section class="stats">
      ${statCard('', I.server, 'Total devices', nf.format(s.total), 'Registered in MySQL')}
      ${statCard('', I.check, 'Assigned', nf.format(s.assigned), `${pct(s.assigned)}% of address space`)}
      ${statCard('ok', I.plug, 'Available', nf.format(s.free), `${pct(s.free)}% ready to allocate`)}
      ${statCard('cyan', I.net, 'Subnets', nf.format(s.subnets), 'Distinct /24 networks')}
    </section>

    <section class="grid-2">
      <div class="card">
        <div class="card-head">
          <div><h3>Allocation by subnet</h3><p>Devices grouped per /24 network</p></div>
          <div class="right"><span class="badge assigned">${s.total} total</span></div>
        </div>
        <div class="bars">${bars}</div>
      </div>

      <div class="card">
        <div class="card-head">
          <div><h3>Status split</h3><p>Current address states</p></div>
        </div>
        <div class="donut-wrap">
          <div class="donut">
            <svg width="132" height="132" viewBox="0 0 132 132">
              <circle cx="66" cy="66" r="52" fill="none" stroke="rgba(255,255,255,.06)" stroke-width="12"/>
              ${rings}
            </svg>
            <div class="center"><div><strong>${s.total}</strong><span>records</span></div></div>
          </div>
          <div class="legend">
            <div class="legend-item"><i class="sw assigned"></i>Assigned <b>${s.assigned}</b></div>
            <div class="legend-item"><i class="sw free"></i>Free <b>${s.free}</b></div>
            <div class="legend-item"><i class="sw reserved"></i>Reserved <b>${s.reserved}</b></div>
          </div>
        </div>
      </div>
    </section>

    <section class="card table-card">
      <div class="card-head" style="padding-bottom:14px">
        <div><h3>Recently added</h3><p>Latest devices registered by the administrator</p></div>
        <div class="right">
          <button class="btn ghost sm" data-act="all-records">View all</button>
          <button class="btn sm" data-act="export">${I.download} Export CSV</button>
        </div>
      </div>
      ${recent.length ? tableHtml(recent, true) : emptyHtml('No records yet', 'Register the first device to start building your address plan.')}
    </section>`;

  el.view.querySelector('[data-act="all-records"]')?.addEventListener('click', () => setView('records'));
  el.view.querySelector('[data-act="export"]')?.addEventListener('click', exportCsv);
  bindTable(el.view);
}

function recordRow(r, compact) {
  return `<tr data-id="${r.id}">
    <td>
      <div class="dev">
        <div class="dev-ico">${I.box}</div>
        <div><div class="dev-name">${esc(r.computerName)}</div><div class="dev-id">#${r.id}</div></div>
      </div>
    </td>
    <td><span class="mono">${esc(r.ipAddress)}</span></td>
    <td><span class="badge ${esc((r.status || '').toLowerCase())}">${esc(r.status)}</span></td>
    ${compact ? '' : `<td class="mono col-subnet" style="color:var(--muted);font-size:11.5px">${esc(subnetOf(r.ipAddress))}</td>`}
    <td>
      <div class="row-actions">
        <button class="icon-btn" data-act="edit" title="Edit record">${I.edit}</button>
        <button class="icon-btn del" data-act="delete" title="Delete record">${I.trash}</button>
      </div>
    </td>
  </tr>`;
}

function tableHtml(rows, compact) {
  return `<div class="table-wrap"><table>
    <thead><tr>
      <th class="sortable ${state.sort.key === 'computerName' ? 'sorted' : ''}" data-sort="computerName">Device <span class="arrow">▲</span></th>
      <th class="sortable ${state.sort.key === 'ipAddress' ? 'sorted' : ''}" data-sort="ipAddress">IP address <span class="arrow">▲</span></th>
      <th class="sortable ${state.sort.key === 'status' ? 'sorted' : ''}" data-sort="status">Status <span class="arrow">▲</span></th>
      ${compact ? '' : `<th class="col-subnet">Subnet</th>`}
      <th style="text-align:right">Actions</th>
    </tr></thead>
    <tbody>${rows.map((r) => recordRow(r, compact)).join('')}</tbody>
  </table></div>`;
}

function emptyHtml(title, text) {
  return `<div class="empty">
    <div class="eico">${I.box}</div>
    <h4>${esc(title)}</h4>
    <p>${esc(text)}</p>
    <button class="btn primary" data-act="new">${I.plus} Add record</button>
  </div>`;
}

function renderRecords() {
  const rows = visibleRecords();
  const s = stats();
  const counts = { all: s.total, assigned: s.assigned, free: s.free, reserved: s.reserved };

  el.view.innerHTML = `
    <section class="card" style="padding:16px 18px">
      <div class="toolbar">
        <div class="chips">
          ${['all', 'assigned', 'free', 'reserved'].map((k) => `
            <button class="chip ${state.filter === k ? 'active' : ''}" data-filter="${k}">
              ${k[0].toUpperCase() + k.slice(1)} <b>${counts[k]}</b>
            </button>`).join('')}
        </div>
        <div style="margin-left:auto;display:flex;gap:8px">
          <button class="btn sm" data-act="export">${I.download} Export CSV</button>
          <button class="btn primary sm" data-act="new">${I.plus} New record</button>
        </div>
      </div>
    </section>

    <section class="card table-card">
      ${rows.length
        ? tableHtml(rows, false) + `<div class="table-foot">
             <span>Showing <b>${rows.length}</b> of ${state.records.length} records</span>
             <div class="right">
               <span class="dot ok"></span> MySQL · ip_management
             </div>
           </div>`
        : emptyHtml(state.query ? 'No matches found' : 'No records here yet',
            state.query ? `Nothing matches "${state.query}". Try another name or IP.` : 'This filter is empty. Add a record to get started.')}
    </section>`;

  $$('.chip', el.view).forEach((c) => c.addEventListener('click', () => {
    state.filter = c.dataset.filter;
    render();
  }));
  el.view.querySelector('[data-act="new"]')?.addEventListener('click', () => openRecordModal());
  el.view.querySelector('[data-act="export"]')?.addEventListener('click', exportCsv);
  bindTable(el.view);
}

function bindTable(root) {
  $$('th.sortable', root).forEach((th) => th.addEventListener('click', () => {
    const k = th.dataset.sort;
    state.sort = { key: k, dir: state.sort.key === k ? -state.sort.dir : 1 };
    if (state.sort.key === 'id') state.sort.key = 'id';
    render();
  }));

  $$('tbody tr', root).forEach((tr) => {
    const id = Number(tr.dataset.id);
    const rec = state.records.find((r) => r.id === id);
    $('[data-act="edit"]', tr)?.addEventListener('click', () => openRecordModal(rec));
    $('[data-act="delete"]', tr)?.addEventListener('click', () => confirmDelete(rec));
  });
}

function renderAbout() {
  el.view.innerHTML = `
    <section class="card">
      <div class="card-head"><div><h3>IP Management System</h3><p>Desktop-grade address administration, delivered in the browser</p></div></div>
      <div class="kv">
        <div class="kv-row"><span>Purpose</span><b>Track IP allocations on a local network</b></div>
        <div class="kv-row"><span>GUI</span><b>Java Swing (desktop) + HTML/CSS/JS console</b></div>
        <div class="kv-row"><span>Backend</span><b>Java 25 · com.sun.net.httpserver</b></div>
        <div class="kv-row"><span>Database</span><b>MySQL 8 · JDBC (mysql-connector)</b></div>
        <div class="kv-row"><span>Schema</span><b><code>ip_management.records</code>, <code>users</code></b></div>
        <div class="kv-row"><span>Server</span><b><code>http://localhost:8080</code></b></div>
      </div>
      <div class="stack">
        <span class="tag">Java</span><span class="tag">JDBC</span><span class="tag">MySQL 8</span>
        <span class="tag">HTTP server</span><span class="tag">Responsive UI</span><span class="tag">No external libraries</span>
      </div>
    </section>

    <section class="grid-2">
      <div class="card"><div class="card-head"><div><h3>Database health</h3><p>Live check against the server</p></div></div>
        <div class="kv">
          <div class="kv-row"><span>Status</span><b id="aboutDb">checking…</b></div>
          <div class="kv-row"><span>Records</span><b>${state.records.length}</b></div>
          <div class="kv-row"><span>Subnets</span><b>${stats().subnets}</b></div>
          <div class="kv-row"><span>Signed in as</span><b>${esc(state.user || 'admin')}</b></div>
        </div>
      </div>
      <div class="card"><div class="card-head"><div><h3>Quick actions</h3><p>Common operations</p></div></div>
        <div class="kv">
          <div class="kv-row"><span>Register a device</span><button class="btn sm" data-act="new">${I.plus} New</button></div>
          <div class="kv-row"><span>Download the table</span><button class="btn sm" data-act="export">${I.download} CSV</button></div>
          <div class="kv-row"><span>Open records</span><button class="btn sm" data-act="records">Open</button></div>
        </div>
      </div>
    </section>`;

  api('/api/ping').then((r) => {
    const box = $('#aboutDb');
    if (box) box.innerHTML = r.db ? '<span style="color:var(--ok)">Connected</span>' : '<span style="color:var(--bad)">Unavailable</span>';
  }).catch(() => {
    const box = $('#aboutDb');
    if (box) box.innerHTML = '<span style="color:var(--bad)">Unavailable</span>';
  });

  el.view.querySelector('[data-act="new"]')?.addEventListener('click', () => openRecordModal());
  el.view.querySelector('[data-act="export"]')?.addEventListener('click', exportCsv);
  el.view.querySelector('[data-act="records"]')?.addEventListener('click', () => setView('records'));
}

/* ------------------------------------------------------------
   Add / edit
   ------------------------------------------------------------ */
function openRecordModal(rec) {
  const edit = !!rec;
  closeModal();

  const overlay = document.createElement('div');
  overlay.className = 'overlay';
  overlay.innerHTML = `
    <div class="modal" role="dialog" aria-modal="true" aria-label="${edit ? 'Edit record' : 'New record'}">
      <div class="modal-head">
        <div>
          <h3>${edit ? 'Edit record' : 'Register a device'}</h3>
          <p>${edit ? 'Update the device details and save.' : 'Assign an IPv4 address to a machine on the network.'}</p>
        </div>
        <button class="icon-btn" data-close aria-label="Close">✕</button>
      </div>
      <form class="modal-body" id="recForm">
        <label class="field"><span>Computer name</span>
          <div class="control"><input name="computerName" placeholder="PC-LAB-05" value="${edit ? esc(rec.computerName) : ''}" autocomplete="off" maxlength="100"></div>
        </label>
        <label class="field"><span>IP address</span>
          <div class="control"><input name="ipAddress" placeholder="192.168.1.14" value="${edit ? esc(rec.ipAddress) : ''}" autocomplete="off" inputmode="decimal" spellcheck="false"></div>
        </label>
        <div class="field"><span>Status</span>
          <div class="seg" id="seg">
            ${['Assigned', 'Free', 'Reserved'].map((v) => `<button type="button" data-v="${v}" class="${(edit ? rec.status : 'Assigned') === v ? 'on' : ''}">${v}</button>`).join('')}
          </div>
        </div>
        <div class="error" id="formError" hidden></div>
        <p class="hinttext">Addresses are validated (0–255 per octet) and must be unique.</p>
      </form>
      <div class="modal-foot">
        <button class="btn ghost" data-close>Cancel</button>
        <button class="btn primary" id="saveRec">${edit ? 'Save changes' : 'Add record'}</button>
      </div>
    </div>`;

  el.modal.appendChild(overlay);
  const form = $('#recForm', overlay);
  let status = edit ? rec.status : 'Assigned';

  $$('#seg button', overlay).forEach((b) => b.addEventListener('click', () => {
    status = b.dataset.v;
    $$('#seg button', overlay).forEach((x) => x.classList.toggle('on', x === b));
  }));

  overlay.addEventListener('click', (e) => { if (e.target === overlay || e.target.closest('[data-close]')) closeModal(); });

  const save = async () => {
    const name = form.computerName.value.trim();
    const ip = form.ipAddress.value.trim();
    const err = $('#formError', overlay);

    const bad = !name ? 'Computer name is required.'
      : !/^((25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)\.){3}(25[0-5]|2[0-4]\d|1\d\d|[1-9]?\d)$/.test(ip) ? 'Enter a valid IPv4 address, e.g. 192.168.1.10.'
      : null;
    if (bad) { err.textContent = bad; err.hidden = false; return; }

    const btn = $('#saveRec', overlay);
    btn.disabled = true;
    try {
      if (edit) {
        await api('/api/records/update', { id: rec.id, computerName: name, ipAddress: ip, status });
        toast('ok', 'Record updated', `${name} · ${ip}`);
      } else {
        await api('/api/records', { computerName: name, ipAddress: ip, status });
        toast('ok', 'Record added', `${name} · ${ip}`);
      }
      closeModal();
      await loadRecords();
      render();
    } catch (ex) {
      err.textContent = ex.message;
      err.hidden = false;
    } finally {
      btn.disabled = false;
    }
  };

  $('#saveRec', overlay).addEventListener('click', save);
  form.addEventListener('submit', (e) => { e.preventDefault(); save(); });
  setTimeout(() => $('input[name="computerName"]', overlay).focus(), 40);
}

function confirmDelete(rec) {
  closeModal();
  const overlay = document.createElement('div');
  overlay.className = 'overlay';
  overlay.innerHTML = `
    <div class="modal" style="width:min(400px,100%)">
      <div class="modal-head">
        <div><h3>Delete record?</h3><p>${esc(rec.computerName)} · ${esc(rec.ipAddress)}</p></div>
      </div>
      <div class="modal-body"><p class="hinttext" style="font-size:13px;color:var(--muted)">
        This permanently removes the allocation from MySQL. This action cannot be undone.
      </p></div>
      <div class="modal-foot">
        <button class="btn ghost" data-close>Cancel</button>
        <button class="btn danger" id="doDelete">Delete record</button>
      </div>
    </div>`;
  el.modal.appendChild(overlay);
  overlay.addEventListener('click', (e) => { if (e.target === overlay || e.target.closest('[data-close]')) closeModal(); });
  $('#doDelete', overlay).addEventListener('click', async () => {
    try {
      await api('/api/records/delete', { id: rec.id });
      toast('ok', 'Record deleted', `${rec.computerName} was removed.`);
      closeModal();
      await loadRecords();
      render();
    } catch (ex) {
      toast('err', 'Delete failed', ex.message);
    }
  });
}

function closeModal() { el.modal.innerHTML = ''; }

/* ------------------------------------------------------------
   CSV export
   ------------------------------------------------------------ */
function exportCsv() {
  const rows = visibleRecords();
  if (!rows.length) { toast('info', 'Nothing to export', 'No records match the current view.'); return; }
  const head = ['ID', 'Computer Name', 'IP Address', 'Status', 'Subnet'];
  const body = rows.map((r) => [r.id, r.computerName, r.ipAddress, r.status, subnetOf(r.ipAddress)]
    .map((v) => `"${String(v).replace(/"/g, '""')}"`).join(','));
  const blob = new Blob([[head.join(','), ...body].join('\r\n')], { type: 'text/csv;charset=utf-8' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = `ip-records-${new Date().toISOString().slice(0, 10)}.csv`;
  a.click();
  URL.revokeObjectURL(a.href);
  toast('ok', 'Export ready', `${rows.length} records downloaded as CSV.`);
}

/* ------------------------------------------------------------
   Boot
   ------------------------------------------------------------ */
(async function boot() {
  // Allows reopening a running session from a link (used by the desktop
  // launcher and by screenshots); the token is still issued by /api/login.
  const hash = new URLSearchParams(location.hash.slice(1));
  if (hash.get('token')) {
    state.token = hash.get('token');
    sessionStorage.setItem('ipms_token', state.token);
    history.replaceState(null, '', location.pathname);
  }

  try {
    const p = await api('/api/ping');
    const ok = !!p.db;
    el.loginDb.className = `dot ${ok ? 'ok' : 'bad'}`;
    el.loginDbText.textContent = ok ? 'MySQL connected' : 'Database offline';
    el.dbDot.className = `dot ${ok ? 'ok' : 'bad'}`;
    el.dbState.textContent = ok ? 'MySQL 8 · live' : 'MySQL offline';
    el.dbMeter.style.width = ok ? '100%' : '22%';
  } catch {
    el.loginDb.className = 'dot bad';
    el.loginDbText.textContent = 'Server offline';
  }

  // Try to restore an existing session.
  if (state.token) {
    try {
      const out = await api('/api/records');
      state.user = 'admin';
      el.login.hidden = true;
      el.app.hidden = false;
      el.userName.textContent = 'admin';
      el.avatar.textContent = 'A';
      state.records = out.items || [];
      state.loading = false;
      el.navCount.textContent = state.records.length;
      setView('overview');
    } catch {
      state.token = '';
      sessionStorage.removeItem('ipms_token');
    }
  }
})();
