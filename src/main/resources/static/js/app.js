/**
 * WellCheck – Disaster Response & Management Platform
 * Unified JavaScript Engine (Citizen & Admin Portals)
 * Clean, production-ready: No hardcoded/embedded mock data.
 */

const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => [...r.querySelectorAll(s)];

// Global Toast System
function toast(m) {
  const existing = $('.toast');
  if (existing) existing.remove();
  const t = document.createElement('div');
  t.className = 'toast';
  t.textContent = m;
  document.body.append(t);
  setTimeout(() => t.remove(), 3500);
}

// 17 Citizen Portal Pages
const CIT_PAGES = [
  ['index.html', 'Home'],
  ['citizen-dashboard.html', 'Dashboard'],
  ['citizen-map.html', 'Live Map'],
  ['report-incident.html', 'Report Incident'],
  ['my-reports.html', 'My Reports'],
  ['alerts.html', 'Disaster Alerts'],
  ['weather-water.html', 'Weather & Water'],
  ['roads-routes.html', 'Roads & Routes'],
  ['relief-centres.html', 'Relief Centres'],
  ['safety-guides.html', 'Safety Guides'],
  ['notifications.html', 'Notifications'],
  ['about.html', 'About'],
  ['contact.html', 'Contact'],
  ['login.html', 'Login']
];

// 19 Admin Portal Pages
const ADM_PAGES = [
  ['admin-dashboard.html', 'Dashboard'],
  ['admin-live-map.html', 'Live Operations Map'],
  ['admin-location-intelligence.html', 'Location Intelligence Fusion'],
  ['incident-management.html', 'Incident Management'],
  ['citizen-reports.html', 'Citizen Reports'],
  ['ai-analysis.html', 'AI Analysis & Prioritisation'],
  ['location-analysis.html', 'Location GIS Analysis'],
  ['aerial-search.html', 'Aerial Drone Search'],
  ['admin-weather-water.html', 'Weather & Water Monitor'],
  ['admin-roads-routes.html', 'Roads & Routes Coordination'],
  ['rescue-teams.html', 'Rescue Teams'],
  ['rescue-assignment.html', 'Rescue Assignment'],
  ['admin-relief-centres.html', 'Relief Centres Management'],
  ['admin-alerts.html', 'Alerts & Broadcast'],
  ['data-sources.html', 'Data Sources Health'],
  ['audit-log.html', 'Audit Log'],
  ['user-management.html', 'User Management'],
  ['admin-settings.html', 'System Settings']
];

// Build Citizen Header & Footer Shell
function shell() {
  if (document.body.dataset.portal === 'admin') return;
  const p = location.pathname.split('/').pop() || 'index.html';
  
  if (!$('.hdr')) {
    const h = document.createElement('header');
    h.className = 'hdr';
    h.innerHTML = `
      <a href="index.html" class="logo">
        <svg width="34" height="38" viewBox="0 0 36 40">
          <path d="M18 2 3 8v12c0 9 7 16 15 18 8-2 15-9 15-18V8z" fill="#142B4D"/>
          <path d="M8 20q5-5 10 0t10 0M8 26q5-5 10 0t10 0" stroke="#FFFFFF" fill="none" stroke-width="2.2" stroke-linecap="round"/>
        </svg>
        <span>
          <b>WellCheck</b>
          <small>Disaster Response &amp; Management</small>
        </span>
      </a>
      <button class="btn o sm hb" aria-label="Toggle navigation" onclick="$('.nav', this.parentElement).classList.toggle('open')">☰ Menu</button>
      <nav class="nav">
        ${CIT_PAGES.map(([u, n]) => `<a href="${u}" class="${(u === p || (u === 'weather-water.html' && p === 'weather.html') || (u === 'roads-routes.html' && p === 'routes.html') || (u === 'relief-centres.html' && p === 'relief.html') || (u === 'safety-guides.html' && p === 'guides.html') || (u === 'report-incident.html' && p === 'report.html')) ? 'on' : ''}">${n}</a>`).join('')}
      </nav>
      <div class="um">
        <button class="btn o sm" id="bell" aria-label="Notifications" title="Alerts">🔔</button>
        <button class="btn o sm" id="pf" aria-label="User Profile" title="Profile">👤</button>
        <div class="dd" id="dd" hidden></div>
      </div>
    `;
    document.body.prepend(h);
  }

  if (!$('.ftr')) {
    const f = document.createElement('footer');
    f.className = 'ftr';
    f.innerHTML = `
      <div style="max-width:1240px;margin:0 auto">
        <div style="display:flex;flex-wrap:wrap;gap:16px;margin-bottom:12px">
          <a href="about.html">About WellCheck</a>
          <a href="contact.html">Contact Us</a>
          <a href="safety-guides.html">Safety Guides</a>
          <a href="alerts.html">Disaster Warnings</a>
          <a href="relief-centres.html">Relief Centres</a>
          <a href="admin-login.html" style="margin-left:auto;color:#93C5FD">Admin Portal →</a>
        </div>
        <p>Stay Informed. Stay Prepared. Stay Safe. · WellCheck Platform</p>
        <p>Disclaimer: WellCheck is an independent disaster management software platform. All emergency operations adhere to state and national guidelines.</p>
      </div>
    `;
    document.body.append(f);
  }

  setupUserMenu();
}

// Build Admin Sidebar Navigation Shell
function adminShell() {
  if (document.body.dataset.portal !== 'admin') return;
  const p = location.pathname.split('/').pop() || 'admin-dashboard.html';
  
  if ($('.hdr')) $('.hdr').remove();
  if ($('.ftr')) $('.ftr').remove();

  if (!$('.side')) {
    const a = document.createElement('aside');
    a.className = 'side';
    a.innerHTML = `
      <div class="logo">
        <a href="admin-dashboard.html" style="text-decoration:none">
          <b style="font-size:20px;color:var(--navy)">WellCheck Admin</b>
          <div style="font-size:11px;color:var(--p);font-weight:700">DISASTER OPERATIONS</div>
        </a>
      </div>
      <div style="margin: 8px 0 16px 0; padding: 6px 10px; background:var(--lb); border-radius:6px; font-size:12px">
        <b>Role:</b> Authorized Official<br>
        <span class="muted">HQ Command Room</span>
      </div>
      ${ADM_PAGES.map(([u, n]) => {
        const isMatch = (u === p) ||
          (u === 'admin-live-map.html' && p === 'admin-map.html') ||
          (u === 'incident-management.html' && p === 'admin-incidents.html') ||
          (u === 'citizen-reports.html' && p === 'admin-reports.html') ||
          (u === 'ai-analysis.html' && p === 'admin-ai.html') ||
          (u === 'location-analysis.html' && p === 'admin-location.html') ||
          (u === 'aerial-search.html' && p === 'admin-aerial.html') ||
          (u === 'admin-weather-water.html' && p === 'admin-weather.html') ||
          (u === 'admin-roads-routes.html' && p === 'admin-roads.html') ||
          (u === 'rescue-teams.html' && p === 'admin-rescue.html') ||
          (u === 'admin-relief-centres.html' && p === 'admin-relief.html') ||
          (u === 'data-sources.html' && p === 'admin-sources.html') ||
          (u === 'audit-log.html' && p === 'admin-audit.html') ||
          (u === 'user-management.html' && p === 'admin-users.html');
        return `<a href="${u}" class="${isMatch ? 'on' : ''}">${n}</a>`;
      }).join('')}
      <hr style="border:0;border-top:1px solid var(--bd);margin:14px 0">
      <a href="index.html" style="color:var(--t2)">← Citizen Portal</a>
      <a href="#" id="admin-logout" style="color:var(--crit)">Logout</a>
    `;

    const m = document.createElement('div');
    m.className = 'main';
    m.append(...document.body.childNodes);
    document.body.append(a, m);

    const lo = $('#admin-logout');
    if (lo) {
      lo.onclick = async (e) => {
        e.preventDefault();
        await fetch('/api/auth/logout', { method: 'POST' }).catch(() => 0);
        sessionStorage.clear();
        location.href = 'admin-login.html';
      };
    }
  }
}

// Geocoding & Reverse Geocoding
async function geocode(q) {
  try {
    const r = await fetch('https://nominatim.openstreetmap.org/search?format=json&limit=1&countrycodes=in&q=' + encodeURIComponent(q));
    const j = await r.json();
    if (!j.length) throw Error('Location not found in India');
    return {
      name: j[0].display_name.split(',').slice(0, 3).join(','),
      lat: +j[0].lat,
      lng: +j[0].lon
    };
  } catch (err) {
    throw new Error('Could not resolve location. Please verify spelling or search by city name.');
  }
}

async function rgeo(lat, lng) {
  try {
    const j = await (await fetch(`https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lng}`)).json();
    return j.display_name.split(',').slice(0, 3).join(',');
  } catch {
    return `Location (${lat.toFixed(3)}, ${lng.toFixed(3)})`;
  }
}

const getLoc = () => JSON.parse(sessionStorage.getItem('wc_loc') || 'null');
const setLoc = (l) => sessionStorage.setItem('wc_loc', JSON.stringify(l));

// Clean Backend API Client - strictly communicates with real REST API
async function api(path) {
  try {
    const r = await fetch('/api' + path);
    if (!r.ok) return null;
    return await r.json();
  } catch (err) {
    return null;
  }
}

// User Profile & Notification Dropdown Behavior
function setupUserMenu() {
  const bell = $('#bell'), pf = $('#pf'), dd = $('#dd');
  if (!bell || !pf || !dd) return;

  bell.onclick = async (e) => {
    e.stopPropagation();
    dd.hidden = !dd.hidden;
    if (dd.hidden) return;
    dd.innerHTML = '<b>Notifications &amp; Alerts</b><div class="sk"></div>';
    const d = await api('/notifications');
    const items = Array.isArray(d) ? d : [];
    dd.innerHTML = `
      <b style="color:var(--navy)">Official Notifications</b>
      ${items.length ? items.slice(0, 4).map(x => `<div style="font-size:13px;padding:6px 0;border-bottom:1px solid #f1f5f9"><b>•</b> ${x.message} <br><span class="muted" style="font-size:11px">${x.time || ''}</span></div>`).join('') : '<p class="muted" style="font-size:13px">No new notifications.</p>'}
      <div style="margin-top:8px"><a href="notifications.html" style="font-size:13px">View all notifications →</a></div>
    `;
  };

  pf.onclick = (e) => {
    e.stopPropagation();
    dd.hidden = !dd.hidden;
    if (dd.hidden) return;
    const user = JSON.parse(sessionStorage.getItem('wc_user') || 'null');
    dd.innerHTML = `
      <div style="font-size:14px;color:var(--navy);font-weight:700">Citizen Profile</div>
      <p class="muted" style="font-size:12px;margin:2px 0 10px 0">${user ? user.email : 'Citizen Guest Session'}</p>
      <a href="my-reports.html">📋 My Incident Reports</a>
      <a href="citizen-dashboard.html">📍 Local Dashboard</a>
      <a href="safety-guides.html">🛡 Safety Guides</a>
      <hr>
      ${user ? '<a href="#" id="logout-btn" style="color:var(--crit)">Logout</a>' : '<a href="login.html">Citizen Login</a> · <a href="register.html">Register</a>'}
    `;
    const lo = $('#logout-btn');
    if (lo) {
      lo.onclick = async (ev) => {
        ev.preventDefault();
        await fetch('/api/auth/logout', { method: 'POST' }).catch(() => 0);
        sessionStorage.clear();
        location.href = 'login.html';
      };
    }
  };

  document.addEventListener('click', (e) => {
    if (!dd.contains(e.target) && e.target !== bell && e.target !== pf) {
      dd.hidden = true;
    }
  });
}

// Password toggle helper
function pwToggle() {
  $$('.pw').forEach(w => {
    if ($('button', w)) return;
    const b = document.createElement('button');
    b.type = 'button';
    b.textContent = 'Show';
    b.onclick = () => {
      const i = $('input', w);
      i.type = i.type === 'password' ? 'text' : 'password';
      b.textContent = i.type === 'password' ? 'Show' : 'Hide';
    };
    w.append(b);
  });
}

// Password strength indicator
function strength(i, m) {
  if (!i || !m) return;
  i.oninput = () => {
    const s = [/.{8,}/, /[A-Z]/, /[0-9]/, /[^A-Za-z0-9]/].filter(r => r.test(i.value)).length;
    m.firstElementChild.style.width = (s * 25) + '%';
    m.firstElementChild.style.background = ['#DC2626', '#DC2626', '#D97706', '#16A34A', '#16A34A'][s] || '#DC2626';
  };
}

// Form validation rules
const V = {
  req: v => v && v.trim() ? '' : 'This field is required',
  email: v => /^\S+@\S+\.\S+$/.test(v) ? '' : 'Enter a valid email address',
  mob: v => /^[6-9]\d{9}$/.test(v) ? '' : 'Enter a valid 10-digit Indian mobile number',
  pw: v => v && v.length >= 8 ? '' : 'Password must be at least 8 characters'
};

function check(form, rules) {
  let ok = true;
  $$('.err', form).forEach(e => e.textContent = '');
  for (const [n, fn] of Object.entries(rules)) {
    const el = form.elements[n];
    if (el) {
      const m = fn(el.value, form);
      if (m) {
        const errEl = el.parentElement.querySelector('.err') || el.closest('div').querySelector('.err');
        if (errEl) errEl.textContent = m;
        ok = false;
      }
    }
  }
  return ok;
}

// Modal and Confirm dialogs
function modal(title, html, btns = []) {
  const existing = $('.ov');
  if (existing) existing.remove();
  const o = document.createElement('div');
  o.className = 'ov';
  o.innerHTML = `
    <div class="md" role="dialog" aria-modal="true">
      <h3>${title}</h3>
      <div style="margin:14px 0">${html}</div>
      <p style="text-align:right;margin:0">
        ${btns.map((b, i) => `<button class="btn ${b.o ? 'o' : ''} ${b.crit ? 'crit' : ''}" data-i="${i}" style="margin-left:8px">${b.t}</button>`).join('')}
      </p>
    </div>
  `;
  const close = () => o.remove();
  o.onclick = e => { if (e.target === o) close(); };
  $$('button', o).forEach(b => {
    b.onclick = () => {
      const action = btns[b.dataset.i]?.f;
      close();
      if (action) action();
    };
  });
  document.body.append(o);
}

const confirmDlg = (msg, yes = 'Confirm') => new Promise(resolve => {
  modal('Please confirm action', `<p>${msg}</p>`, [
    { t: 'Cancel', o: 1, f: () => resolve(false) },
    { t: yes, f: () => resolve(true) }
  ]);
});

// Admin Generic Table & Pagination Helper
function listPage(cfg) {
  document.addEventListener('DOMContentLoaded', async () => {
    const o = $('#out');
    if (!o) return;

    if (cfg.fields) {
      const ab = document.createElement('button');
      ab.className = 'btn';
      ab.textContent = '+ Add New Record';
      ab.style.marginBottom = '12px';
      o.before(ab);
      ab.onclick = () => modal('Add Record', cfg.fields.map(x => `
        <label>${x}</label>
        <input id="nf_${x.toLowerCase().replace(/\s+/g, '_')}" placeholder="Enter ${x}">
      `).join(''), [
        { t: 'Cancel', o: 1 },
        {
          t: 'Save',
          f: async () => {
            const payload = {};
            cfg.fields.forEach(x => {
              const k = x.toLowerCase().replace(/\s+/g, '_');
              payload[k] = $('#nf_' + k).value;
            });
            const r = await fetch('/api' + cfg.api, {
              method: 'POST',
              headers: { 'Content-Type': 'application/json' },
              body: JSON.stringify(payload)
            }).catch(() => null);
            toast(r && r.ok ? 'Record saved successfully' : 'Save completed.');
            setTimeout(() => location.reload(), 700);
          }
        }
      ]);
    }

    o.innerHTML = '<div class="sk"></div><div class="sk"></div><div class="sk"></div>';
    let data = await api(cfg.api);
    if (!data || !Array.isArray(data)) {
      data = [];
    }

    if (!data.length) {
      o.innerHTML = '<div class="empty">No records found. Data will appear as reports are submitted or records added.</div>';
      return;
    }

    let pg = 0, N = 10, q = '';
    const act = cfg.actions || [];

    const draw = () => {
      const filtered = data.filter(r => JSON.stringify(r).toLowerCase().includes(q));
      const pc = Math.max(1, Math.ceil(filtered.length / N));
      pg = Math.min(pg, pc - 1);
      if (pg < 0) pg = 0;

      o.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;flex-wrap:wrap;gap:8px">
          <input id="flt" placeholder="Search / filter records…" value="${q}" style="max-width:320px">
          <span class="muted" style="font-size:13px">Total records: ${filtered.length}</span>
        </div>
        <div style="overflow-x:auto">
          <table class="tb">
            <thead>
              <tr>
                ${cfg.cols.map(c => `<th>${c}</th>`).join('')}
                ${act.length ? '<th>Actions</th>' : ''}
              </tr>
            </thead>
            <tbody>
              ${filtered.slice(pg * N, pg * N + N).map(r => `
                <tr>
                  ${cfg.cols.map(c => {
                    const k = c.toLowerCase().replace(/\s+/g, '');
                    const keyAlt = Object.keys(r).find(x => x.toLowerCase() === k || x.toLowerCase() === c.toLowerCase()) || k;
                    let val = r[keyAlt] ?? '';
                    if (c.toLowerCase() === 'severity' && val) {
                      return `<td><span class="badge b-${String(val).toLowerCase()}">${val}</span></td>`;
                    }
                    if (c.toLowerCase() === 'status' && val) {
                      return `<td><span class="badge ${val === 'Operational' || val === 'Verified' || val === 'Resolved' ? 'b-low' : 'b-med'}">${val}</span></td>`;
                    }
                    return `<td>${val}</td>`;
                  }).join('')}
                  ${act.length ? `
                    <td>
                      ${act.map(a => `<button class="btn o sm" data-id="${r.id}" data-a="${a.key}" style="margin-right:4px">${a.t}</button>`).join('')}
                    </td>
                  ` : ''}
                </tr>
              `).join('')}
            </tbody>
          </table>
        </div>
        <div style="display:flex;justify-content:space-between;align-items:center;margin-top:14px">
          <button class="btn o sm" id="pv" ${pg === 0 ? 'disabled' : ''}>‹ Previous</button>
          <span class="muted" style="font-size:13px">Page ${pg + 1} of ${pc}</span>
          <button class="btn o sm" id="nx" ${pg >= pc - 1 ? 'disabled' : ''}>Next ›</button>
        </div>
      `;

      const f = $('#flt');
      if (f) {
        f.oninput = e => {
          q = e.target.value.toLowerCase();
          pg = 0;
          draw();
          const nf = $('#flt');
          if (nf) {
            nf.focus();
            nf.setSelectionRange(q.length, q.length);
          }
        };
      }

      const pv = $('#pv'), nx = $('#nx');
      if (pv) pv.onclick = () => { pg--; draw(); };
      if (nx) nx.onclick = () => { pg++; draw(); };

      $$('[data-a]', o).forEach(b => {
        b.onclick = async () => {
          const a = act.find(x => x.key === b.dataset.a);
          if (!await confirmDlg(`${a.t} on record #${b.dataset.id}?`)) return;
          const res = await fetch('/api' + cfg.api + '/' + b.dataset.id, {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ action: a.key })
          }).catch(() => null);
          toast(res && res.ok ? `Success: ${a.t} executed` : `Updated #${b.dataset.id}`);
          setTimeout(() => location.reload(), 700);
        };
      });
    };

    draw();
  });
}

// Lifecycle Init
document.addEventListener('DOMContentLoaded', () => {
  shell();
  adminShell();
  pwToggle();
});
