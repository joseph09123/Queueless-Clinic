
const $ = selector => document.querySelector(selector);

const api = async (path, options = {}) => {
  const response = await fetch(`/api${path}`, {
    credentials: 'include',
    cache: 'no-store',
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    }
  });

  const raw = await response.text();
  let data = {};

  try {
    data = raw ? JSON.parse(raw) : {};
  } catch {
    data = { message: raw.slice(0, 200) };
  }

  if (!response.ok) {
    throw new Error(
      data.message ||
      data.detail ||
      data.error ||
      `Request failed (${response.status})`
    );
  }

  return data;
};

const esc = value => String(value ?? '').replace(/[&<>"']/g, char => ({
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#39;'
}[char]));

const today = () => {
  const date = new Date();

  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
};

const dateLabel = value => {
  if (!value) return 'Date not set';

  const date = new Date(`${value}T00:00:00`);

  return Number.isNaN(date.getTime())
    ? 'Date not set'
    : new Intl.DateTimeFormat('en-PH', { dateStyle: 'medium' }).format(date);
};

const clock = value => {
  if (!value) return 'Time not set';

  const [hour, minute] = String(value).slice(0, 5).split(':').map(Number);

  if (Number.isNaN(hour) || Number.isNaN(minute)) return 'Time not set';

  return `${hour % 12 || 12}:${String(minute).padStart(2, '0')} ${hour >= 12 ? 'PM' : 'AM'}`;
};

const getPatientValue = (patient, ...keys) => {
  for (const key of keys) {
    const value = patient?.[key];

    if (value !== null && value !== undefined && String(value).trim() !== '') {
      return value;
    }
  }

  return 'Not provided';
};

let appointments = [];
let queue = [];
let currentUser = null;

function showPatientModal() {
  const modal = $('#doctorPatientModal');

  if (!modal) {
    throw new Error('Patient information modal is missing from doctor.html.');
  }

  modal.hidden = false;
  modal.setAttribute('aria-hidden', 'false');
}

function closePatientModal() {
  const modal = $('#doctorPatientModal');

  if (!modal) return;

  modal.hidden = true;
  modal.setAttribute('aria-hidden', 'true');
}

function renderPatientDetails(patient) {
  const container = $('#doctorPatientDetails');

  if (!container) {
    throw new Error('Patient information container is missing from doctor.html.');
  }

  const patientId = getPatientValue(patient, 'patientID', 'patientId', 'personID', 'personId');
  const fullName = getPatientValue(patient, 'fullName', 'name');

  const details = [
    ['Patient ID', patientId],
    ['Full name', fullName],
    ['Address', getPatientValue(patient, 'address')],
    ['Barangay', getPatientValue(patient, 'barangay')],
    ['Contact number', getPatientValue(patient, 'contactNumber')],
    ['Classification', getPatientValue(patient, 'classification')],
    [
      'Eligibility verification',
      patient?.eligibilityVerified === true
        ? 'Verified'
        : patient?.eligibilityVerified === false
          ? 'Not verified'
          : 'Not provided'
    ]
  ];

  container.innerHTML = `
    <div class="doctor-patient-profile">
      <div class="doctor-patient-profile-heading">
        <h3>${esc(fullName)}</h3>
        <p>Patient record #${esc(patientId)}</p>
      </div>

      <div class="doctor-patient-details-grid">
        ${details.map(([label, value]) => `
          <div class="doctor-patient-detail">
            <span>${esc(label)}</span>
            <strong>${esc(value)}</strong>
          </div>
        `).join('')}
      </div>
    </div>
  `;

  showPatientModal();
}

async function viewPatient(patientId, button) {
  if (!patientId) {
    $('#doctorMessage').textContent = 'Patient reference is unavailable.';
    return;
  }

  const originalText = button?.textContent || 'View patient';

  if (button) {
    button.disabled = true;
    button.textContent = 'Loading...';
  }

  try {
    const patient = await api(`/doctor/patients/${encodeURIComponent(patientId)}`);

    if (!patient || typeof patient !== 'object') {
      throw new Error('Patient information could not be retrieved.');
    }

    renderPatientDetails(patient);
    $('#doctorMessage').textContent = '';
  } catch (error) {
    $('#doctorMessage').textContent = error.message;
  } finally {
    if (button) {
      button.disabled = false;
      button.textContent = originalText;
    }
  }
}

function renderAppointments() {
  const dateFilter = $('#doctorDateFilter');
  const searchInput = $('#doctorSearch');
  const statusFilter = $('#doctorStatusFilter');
  const appointmentList = $('#doctorAppointmentList');

  if (!dateFilter || !searchInput || !statusFilter || !appointmentList) return;

  const date = dateFilter.value;
  const term = searchInput.value.trim().toLowerCase();
  const status = statusFilter.value;

  const filtered = appointments.filter(item => {
    const matchesDate = !date || item.appointmentDate === date;

    const text = `
      booking ${item.appointmentID}
      patient ${item.patientID}
      ${item.consultationService}
      ${item.status}
    `.toLowerCase();

    return matchesDate &&
      text.includes(term) &&
      (status === 'ALL' || item.status === status);
  }).sort((a, b) =>
    `${a.appointmentDate} ${a.appointmentStartTime || ''}`.localeCompare(
      `${b.appointmentDate} ${b.appointmentStartTime || ''}`
    )
  );

  appointmentList.innerHTML = filtered.length
    ? filtered.map(item => {
        const canStart = item.status === 'Check-in';
        const canComplete = item.status === 'In Consultation';

        const action = canStart
          ? `<button class="primary doctor-action" data-id="${esc(item.appointmentID)}" data-status="In Consultation" type="button">Start consultation</button>`
          : canComplete
            ? `<button class="primary doctor-action" data-id="${esc(item.appointmentID)}" data-status="Done" type="button">Mark completed</button>`
            : '';

        return `
          <article class="queue-item doctor-appointment-item">
            <div class="doctor-appointment-info">
              <div class="queue-person">
                ${esc(item.consultationService)}
                <span class="doctor-booking-id">#${esc(item.appointmentID)}</span>
              </div>

              <div class="queue-meta">
                ${dateLabel(item.appointmentDate)} ·
                ${clock(item.appointmentStartTime)}–${clock(item.appointmentEndTime)}
              </div>

              <div class="queue-meta">
                Patient reference #${esc(item.patientID)}
              </div>
            </div>

            <div class="doctor-appointment-actions">
              <span class="queue-status doctor-status-pill">
                ${esc(item.status)}
              </span>

              <button
                type="button"
                class="doctor-view-patient"
                data-patient-id="${esc(item.patientID)}">
                View patient
              </button>

              ${action}
            </div>
          </article>
        `;
      }).join('')
    : '<p class="empty">No appointments match the selected date, search, and status.</p>';
}

function renderQueue() {
  const queueList = $('#doctorQueueList');

  if (!queueList) return;

  const active = queue
    .filter(item => ['Waiting', 'Serving'].includes(item.queueStatus))
    .sort((a, b) => a.queueNumber - b.queueNumber);

  queueList.innerHTML = active.length
    ? active.map(item => `
        <article class="queue-item">
          <div>
            <div class="queue-person">
              Queue ticket #${esc(item.queueNumber)}
            </div>

            <div class="queue-meta">
              Patient reference #${esc(item.patientID)}
            </div>

            <div class="queue-meta">
              Checked in ${esc(String(item.checkInTime || '').slice(11, 16) || 'Time unavailable')}
            </div>

            <button
              type="button"
              class="doctor-view-patient"
              data-patient-id="${esc(item.patientID)}">
              View patient
            </button>
          </div>

          <span class="queue-status">
            ${esc(item.queueStatus)}
          </span>
        </article>
      `).join('')
    : '<p class="empty">There are no active queue entries right now.</p>';
}

function renderStats() {
  const day = today();
  const todayItems = appointments.filter(item => item.appointmentDate === day);

  $('#doctorTodayCount').textContent = todayItems.length;

  $('#doctorWaitingCount').textContent =
    todayItems.filter(item => item.status === 'Check-in').length;

  $('#doctorActiveCount').textContent =
    todayItems.filter(item => item.status === 'In Consultation').length;

  $('#doctorCompletedCount').textContent =
    todayItems.filter(item => item.status === 'Done').length;
}

async function refresh() {
  const [appointmentData, queueData] = await Promise.all([
    api('/doctor/appointments'),
    api('/doctor/queue')
  ]);

  appointments = Array.isArray(appointmentData)
    ? appointmentData
    : appointmentData.appointments || [];

  queue = Array.isArray(queueData)
    ? queueData
    : queueData.queue || [];

  renderStats();
  renderAppointments();
  renderQueue();

  $('#doctorMessage').textContent =
    `Updated ${new Intl.DateTimeFormat('en-PH', { timeStyle: 'short' }).format(new Date())}.`;
}

async function showDashboard() {
  const user = await api('/auth/me');

  if (user.role !== 'DOCTOR') {
    throw new Error('Doctor access is required.');
  }

  currentUser = user;

  $('#doctorLoginPanel').hidden = true;
  $('#doctorDashboard').hidden = false;

  $('#doctorGreeting').textContent =
    `Good day, ${user.displayName || 'Doctor'}`;

  $('#doctorDateFilter').value = today();

  await refresh();
}

const todayElement = $('#doctorToday');

if (todayElement) {
  todayElement.textContent =
    new Intl.DateTimeFormat('en-PH', { dateStyle: 'full' }).format(new Date());
}

$('#doctorLoginForm')?.addEventListener('submit', async event => {
  event.preventDefault();

  const button = event.currentTarget.querySelector('button[type="submit"]');
  const message = $('#doctorLoginMessage');

  button.disabled = true;
  message.textContent = '';

  try {
    await api('/auth/doctor/login', {
      method: 'POST',
      body: JSON.stringify(
        Object.fromEntries(new FormData(event.currentTarget))
      )
    });

    await showDashboard();
  } catch (error) {
    message.textContent = error.message;
  } finally {
    button.disabled = false;
  }
});

$('#doctorRefresh')?.addEventListener('click', () => {
  const message = $('#doctorMessage');

  message.textContent = 'Refreshing...';

  refresh().catch(error => {
    message.textContent = error.message;
  });
});

$('#doctorDateFilter')?.addEventListener('change', renderAppointments);
$('#doctorSearch')?.addEventListener('input', renderAppointments);
$('#doctorStatusFilter')?.addEventListener('change', renderAppointments);

$('#doctorAppointmentList')?.addEventListener('click', async event => {
  const patientButton = event.target.closest('.doctor-view-patient');

  if (patientButton) {
    await viewPatient(patientButton.dataset.patientId, patientButton);
    return;
  }

  const button = event.target.closest('.doctor-action');

  if (!button) return;

  button.disabled = true;

  try {
    await api(`/doctor/appointments/${encodeURIComponent(button.dataset.id)}`, {
      method: 'PATCH',
      body: JSON.stringify({ status: button.dataset.status })
    });

    await refresh();
  } catch (error) {
    $('#doctorMessage').textContent = error.message;

    try {
      await refresh();
    } catch (refreshError) {
      $('#doctorMessage').textContent = refreshError.message;
    }
  }
});

$('#doctorQueueList')?.addEventListener('click', async event => {
  const button = event.target.closest('.doctor-view-patient');

  if (!button) return;

  await viewPatient(button.dataset.patientId, button);
});

$('#closePatientModal')?.addEventListener('click', closePatientModal);
$('#closePatientModalBottom')?.addEventListener('click', closePatientModal);

$('#doctorPatientModal')?.addEventListener('click', event => {
  if (event.target.id === 'doctorPatientModal') {
    closePatientModal();
  }
});

document.addEventListener('keydown', event => {
  if (event.key === 'Escape') {
    closePatientModal();
  }
});

$('#doctorLogout')?.addEventListener('click', async () => {
  try {
    await api('/auth/logout', { method: 'POST' });
  } finally {
    location.replace('/doctor.html');
  }
});

showDashboard().catch(() => {});
