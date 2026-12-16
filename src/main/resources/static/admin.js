const $ = selector => document.querySelector(selector);
const api = async (path, options = {}) => {
  const response = await fetch(`/api${path}`, {
    ...options,
    credentials: 'same-origin',
    cache: 'no-store',
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }
  });
  const raw = await response.text();
  let data = {};
  try { data = raw ? JSON.parse(raw) : {}; } catch { data = { message: raw }; }
  if (!response.ok) throw new Error(data.message || data.detail || data.error || `Request failed (${response.status}).`);
  return data;
};
const esc = value => String(value ?? '').replace(/[&<>"']/g, char => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[char]));

async function load() {
  const data = await api('/admin/accounts');
  $('#staffAccounts').innerHTML = data.staff.length
    ? data.staff.map(username => `<article class="queue-item"><span>${esc(username)}</span><div class="item-actions"><span class="queue-status">Staff</span><button type="button" class="text-button delete-account" data-role="staff" data-username="${esc(username)}">Remove</button></div></article>`).join('')
    : '<p class="empty">No staff accounts created yet.</p>';
  $('#doctorAccounts').innerHTML = data.doctors.length
    ? data.doctors.map(username => `<article class="queue-item"><span>${esc(username)}</span><div class="item-actions"><span class="queue-status">Doctor</span><button type="button" class="text-button delete-account" data-role="doctor" data-username="${esc(username)}">Remove</button></div></article>`).join('')
    : '<p class="empty">No doctor accounts created yet.</p>';
}

async function show() {
  const me = await api('/auth/me');
  if (me.role !== 'ADMIN') throw new Error('Administrator access is required.');
  $('#adminLoginPanel').hidden = true;
  $('#adminDashboard').hidden = false;
  await load();
}

$('#adminLoginForm').addEventListener('submit', async event => {
  event.preventDefault();
  const form = event.currentTarget;
  const button = form.querySelector('button[type="submit"], button:not([type])');
  button.disabled = true;
  $('#adminLoginMessage').textContent = '';
  try {
    const credentials = Object.fromEntries(new FormData(form));
    const user = await api('/auth/staff/login', { method: 'POST', body: JSON.stringify(credentials) });
    if (user.role !== 'ADMIN') throw new Error('This account is not an administrator.');
    await show();
  } catch (error) {
    $('#adminLoginMessage').textContent = error.message;
  } finally {
    button.disabled = false;
  }
});

async function createAccount(form, role) {
  const button = form.querySelector('button[type="submit"], button:not([type])');
  const message = role === 'staff' ? $('#staffMessage') : $('#doctorMessage');
  if (button.disabled) return;
  button.disabled = true;
  message.textContent = '';
  const payload = Object.fromEntries(new FormData(form));
  try {
    const result = await api(`/admin/accounts/${role}`, { method: 'POST', body: JSON.stringify(payload) });
    form.reset();
    message.textContent = result.message || `${role === 'staff' ? 'Staff' : 'Doctor'} account created successfully.`;
    try {
      await load();
    } catch (refreshError) {
      message.textContent += ' The account was created, but the list could not refresh. Use Refresh or reload the page.';
    }
  } catch (error) {
    message.textContent = error.message || 'Account could not be created. Please check the details and try again.';
  } finally {
    button.disabled = false;
  }
}

$('#createStaffForm').addEventListener('submit', event => {
  event.preventDefault();
  createAccount(event.currentTarget, 'staff');
});
$('#createDoctorForm').addEventListener('submit', event => {
  event.preventDefault();
  createAccount(event.currentTarget, 'doctor');
});
$('#adminLogout').addEventListener('click', async () => {
  const button = $('#adminLogout');
  button.disabled = true;
  try {
    await api('/auth/logout', { method: 'POST' });
    location.replace('/admin.html');
  } catch (error) {
    button.disabled = false;
    $('#staffMessage').textContent = error.message;
  }
});

$('#adminDashboard').addEventListener('click', async event => {
  const button = event.target.closest('.delete-account');
  if (!button || button.disabled) return;
  const { username, role } = button.dataset;
  if (!window.confirm(`Remove the ${role} account "${username}"? This account will no longer be able to sign in.`)) return;
  button.disabled = true;
  const message = role === 'staff' ? $('#staffMessage') : $('#doctorMessage');
  try {
    await api(`/admin/accounts/${role}/${encodeURIComponent(username)}`, { method: 'DELETE' });
    message.textContent = `${role === 'staff' ? 'Staff' : 'Doctor'} account removed.`;
    await load();
  } catch (error) {
    message.textContent = error.message;
    button.disabled = false;
  }
});

show().catch(() => {});
