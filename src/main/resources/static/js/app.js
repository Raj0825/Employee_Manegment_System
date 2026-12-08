const token = localStorage.getItem('token');
if (!token) location = 'login.html';
const isAdmin = localStorage.getItem('role') === 'ADMIN';
document.getElementById('who').textContent = localStorage.getItem('username') + ' (' + localStorage.getItem('role') + ')';

// [key, label, type]  type: text | email | number | date | select:A,B | ref:<endpoint>
const cfg = {
  employees: { title: 'Employees', label: 'name', fields: [
    ['name','Name','text'],['email','Email','email'],['phone','Phone','text'],
    ['position','Position','text'],['salary','Salary','number'],['department','Department','ref:departments']] },
  departments: { title: 'Departments', label: 'name', fields: [
    ['name','Name','text'],['description','Description','text']] },
  tasks: { title: 'Tasks', label: 'title', fields: [
    ['title','Title','text'],['description','Description','text'],
    ['status','Status','select:TODO,IN_PROGRESS,DONE'],['dueDate','Due Date','date'],['assignee','Assignee','ref:employees']] }
};
let cur = 'employees', rows = [], editId = null;

const $ = id => document.getElementById(id);
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
function logout() { localStorage.clear(); location = 'login.html'; }

async function api(path, method = 'GET', body) {
  const r = await fetch('/api/' + path, { method,
    headers: { 'Content-Type': 'application/json', Authorization: 'Bearer ' + token },
    body: body ? JSON.stringify(body) : undefined });
  if (r.status === 401) { logout(); throw new Error('Session expired'); }
  if (r.status === 403) throw new Error('Not allowed (admin only)');
  if (!r.ok) throw new Error('Request failed. Check for duplicates or linked records.');
  const t = await r.text(); return t ? JSON.parse(t) : null;
}

async function show(tab) {
  cur = tab; const c = cfg[tab];
  document.querySelectorAll('.sidebar a').forEach(a => a.classList.toggle('active', a.dataset.tab === tab));
  $('pageTitle').textContent = c.title; $('tblTitle').textContent = 'All ' + c.title;
  $('addBtn').style.display = isAdmin ? '' : 'none';
  rows = await api(tab);
  $('thead').innerHTML = '<tr>' + c.fields.map(f => `<th>${f[1]}</th>`).join('') + (isAdmin ? '<th>Actions</th>' : '') + '</tr>';
  $('tbody').innerHTML = rows.map(r => '<tr>' + c.fields.map(f => `<td>${cell(r, f)}</td>`).join('') +
    (isAdmin ? `<td><button class="sm" onclick="openForm(${r.id})">Edit</button><button class="sm danger" onclick="del(${r.id})">Delete</button></td>` : '') + '</tr>').join('')
    || `<tr><td colspan="9">No records yet.</td></tr>`;
  loadStats();
}
function cell(r, f) {
  const v = r[f[0]];
  if (f[2].startsWith('ref:')) return esc(v ? (v.name || v.title) : '-');
  if (f[0] === 'status') return `<span class="badge ${esc(v)}">${esc(v)}</span>`;
  return esc(v);
}
async function loadStats() {
  const all = await Promise.all(Object.keys(cfg).map(k => api(k)));
  $('stats').innerHTML = Object.keys(cfg).map((k, i) => `<div class="card"><b>${all[i].length}</b>${cfg[k].title}</div>`).join('');
}

async function openForm(id) {
  editId = id ?? null; const c = cfg[cur]; const rec = rows.find(r => r.id === id) || {};
  $('formTitle').textContent = (id ? 'Edit ' : 'Add ') + c.title.slice(0, -1); $('formErr').textContent = '';
  let html = '';
  for (const [k, label, type] of c.fields) {
    html += `<label>${label}</label>`;
    if (type.startsWith('ref:')) {
      const list = await api(type.slice(4)); const sel = rec[k]?.id;
      html += `<select name="${k}"><option value="">-- none --</option>` +
        list.map(o => `<option value="${o.id}" ${o.id === sel ? 'selected' : ''}>${esc(o.name || o.title)}</option>`).join('') + '</select>';
    } else if (type.startsWith('select:')) {
      html += `<select name="${k}">` + type.slice(7).split(',').map(o => `<option ${o === rec[k] ? 'selected' : ''}>${o}</option>`).join('') + '</select>';
    } else html += `<input name="${k}" type="${type}" value="${esc(rec[k])}" ${k === 'name' || k === 'title' || k === 'email' ? 'required' : ''}>`;
  }
  $('form').innerHTML = html; $('modal').classList.add('open');
}
function closeForm() { $('modal').classList.remove('open'); }

async function save(e) {
  e.preventDefault(); const c = cfg[cur]; const fd = new FormData($('form')); const body = {};
  for (const [k, , type] of c.fields) {
    const v = fd.get(k);
    if (type.startsWith('ref:')) body[k] = v ? { id: Number(v) } : null;
    else if (type === 'number') body[k] = v === '' ? null : Number(v);
    else body[k] = v === '' ? null : v;
  }
  try { await api(cur + (editId ? '/' + editId : ''), editId ? 'PUT' : 'POST', body); closeForm(); show(cur); }
  catch (err) { $('formErr').textContent = err.message; }
}
async function del(id) {
  if (!confirm('Delete this record?')) return;
  try { await api(cur + '/' + id, 'DELETE'); show(cur); } catch (err) { alert(err.message); }
}

document.querySelectorAll('.sidebar a').forEach(a => a.onclick = () => show(a.dataset.tab));
show('employees');
