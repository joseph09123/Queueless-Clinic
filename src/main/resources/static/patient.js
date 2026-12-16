const $ = selector => document.querySelector(selector);
const api = async (path, options = {}) => {
  const response = await fetch(`/api${path}`, {...options,credentials:'same-origin',cache:'no-store',headers:{'Content-Type':'application/json',...(options.headers||{})}});
  const raw = await response.text();
  let data = {}; try { data = raw ? JSON.parse(raw) : {}; } catch { data = {message:response.status===504 ? 'The server timed out. Your request may still have been saved. Refresh the page before trying again.' : raw.slice(0,200)}; }
  if (!response.ok) throw new Error(data.message || data.detail || data.error || data.title || `Request failed (${response.status}).`);
  return data;
};
const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const formatClock = value => { const [hours, minutes] = String(value || '').split(':').map(Number); return `${String(hours % 12 || 12).padStart(2,'0')}:${String(minutes).padStart(2,'0')} ${hours >= 12 ? 'PM' : 'AM'}`; };
$('#today').textContent = new Intl.DateTimeFormat('en-PH',{dateStyle:'full'}).format(new Date());
async function loadClinicSettings(){
  try {
    const settings=await api('/clinic-settings');
    const barangay=settings.designatedBarangay||'';
    $('#barangayPolicy').textContent=barangay ? `This clinic currently accepts registrations from residents of ${barangay} only.` : 'The clinic has not configured its designated barangay yet. Registration is temporarily unavailable.';
    $('#patientBarangay').placeholder=barangay ? `Enter ${barangay} if you live there` : 'Clinic coverage not configured';
    if(barangay) $('#patientBarangay').value=barangay;
    $('#registerForm button[type="submit"], #registerForm button:not([type])').disabled=!barangay;
  } catch(error) {
    $('#barangayPolicy').textContent='Unable to load clinic registration coverage. Please try again later.';
  }
}
const localToday=()=>{const d=new Date();return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;};
$('#appointmentDate').min = localToday();
async function loadAvailableSlots(){
 const service=$('#serviceSelect').value, date=$('#appointmentDate').value, select=$('#slotSelect');
 select.disabled=true; select.innerHTML='<option value="">Loading available times...</option>';
 if(!service||!date){select.innerHTML='<option value="">Choose a service and date first</option>';$('#slotAvailability').textContent='Select a consultation and date to view available times.';return;}
 try{const slots=await api(`/patient/slots?date=${encodeURIComponent(date)}&consultationService=${encodeURIComponent(service)}`);select.innerHTML='<option value="">Choose an exact appointment time</option>'+slots.map(s=>`<option value="${s.slotID}">${formatClock(s.startTime)} · ${s.capacity-s.bookedCount} place(s) left</option>`).join('');select.disabled=!slots.length;$('#slotAvailability').textContent=slots.length?`${slots.length} exact appointment time(s) available. Choose the time that works for you.`:'No available times for this service and date. Please choose another date or consultation service.';}catch(err){select.innerHTML='<option value="">Unable to load times</option>';$('#slotAvailability').textContent=err.message;}
}

async function loadDashboard(){
  const results=await Promise.allSettled([api('/patient/profile'),api('/patient/appointments'),api('/services'),api('/patient/queue')]);
  if(results[0].status==='rejected') throw results[0].reason;
  const profile=results[0].value, appointments=results[1].status==='fulfilled'?results[1].value:[], services=results[2].status==='fulfilled'?results[2].value:[], queue=results[3].status==='fulfilled'?results[3].value:[];
  $('#patientGreeting').textContent = `Good day, ${profile.fullName}`;
  const verified = profile.eligibilityVerified === true;
  const bookingSubmit = $('#bookingForm button[type="submit"], #bookingForm button:not([type])');
  if (bookingSubmit) bookingSubmit.disabled = !verified;
  $('#bookingMessage').textContent = verified
    ? 'Your patient information is verified. You can book an available appointment time.'
    : 'Your registration is received. Please wait for clinic staff to verify your patient information before booking.';
  $('#profileName').value=profile.fullName||'';$('#profileContact').value=profile.contactNumber||'';$('#profileAddress').value=profile.address||'';$('#profileBarangay').value=profile.barangay||'';
  $('#serviceSelect').innerHTML = '<option value="">Choose consultation</option>' + services.map(s=>`<option>${escapeHtml(s)}</option>`).join('');
  $('#myAppointments').innerHTML = appointments.length ? appointments.map(a=>`<article class="queue-item"><div><div class="queue-person">${escapeHtml(a.consultationService)}</div><div class="queue-meta">${escapeHtml(a.appointmentDate)} · ${a.appointmentStartTime?escapeHtml(a.appointmentStartTime.slice(0,5)+' – '+a.appointmentEndTime.slice(0,5)):'Time pending'} · Booking #${a.appointmentID}</div></div><div class="item-actions"><span class="queue-status">${escapeHtml(a.status)}</span>${!['Cancelled','Done','No-Show'].includes(a.status)?`<button class="text-button cancel-booking" data-id="${a.appointmentID}">Cancel</button>`:''}</div></article>`).join('') : '<p class="empty">You have no appointments yet.</p>';
  $('#myQueue').innerHTML = queue.length ? queue.map(q=>{const booking=appointments.find(a=>a.appointmentDate===localToday()&&['Check-in','In Consultation'].includes(a.status));const time=booking?.appointmentStartTime?` · Appointment ${formatClock(booking.appointmentStartTime)}`:'';return `<article class="queue-item"><div><div class="queue-person">Queue ticket #${q.queueNumber}</div><div class="queue-meta">Checked in ${escapeHtml(String(q.checkInTime||'').slice(11,16))}${time}</div></div><span class="queue-status">${escapeHtml(q.queueStatus)}</span></article>`}).join('') : '<p class="empty">You do not have an active queue entry.</p>';
  $('#authPanel').hidden = true; $('#patientDashboard').hidden = false;
  if(results.slice(1).some(result=>result.status==='rejected')) $('#bookingMessage').textContent='Some information could not load. Use Refresh to try again.';
}
async function checkSession(){try{const user=await api('/auth/me');if(user.role==='PATIENT')await loadDashboard();}catch{}}
$('#loginForm').addEventListener('submit',async e=>{e.preventDefault();const body=Object.fromEntries(new FormData(e.currentTarget));try{await api('/auth/patient/login',{method:'POST',body:JSON.stringify(body)});await loadDashboard();}catch(err){$('#loginMessage').textContent=err.message;}});
$('#registerForm').addEventListener('submit',async e=>{e.preventDefault();const form=e.currentTarget;const button=form.querySelector('button[type=submit],button:not([type])');const body=Object.fromEntries(new FormData(form));button.disabled=true;try{await api('/auth/patient/register',{method:'POST',body:JSON.stringify(body)});history.replaceState(null,'','/patient.html');await loadDashboard();}catch(err){$('#registerMessage').textContent=err.message;}finally{button.disabled=false;}});

$('#profileForm').addEventListener('submit',async e=>{
 const form=e.currentTarget; e.preventDefault(); const button=form.querySelector('button'); const body=Object.fromEntries(new FormData(form)); button.disabled=true;
 try{const profile=await api('/patient/profile',{method:'PUT',body:JSON.stringify(body)});$('#profileMessage').textContent='Profile updated successfully.';$('#patientGreeting').textContent=`Good day, ${profile.fullName}`;}
 catch(err){$('#profileMessage').textContent=err.message;}finally{button.disabled=false;}
});

$('#serviceSelect').addEventListener('change',loadAvailableSlots);
$('#appointmentDate').addEventListener('change',loadAvailableSlots);
$('#bookingForm').addEventListener('submit',async e=>{e.preventDefault();const form=e.currentTarget;const submit=form.querySelector('button[type=submit],button:not([type])');const body=Object.fromEntries(new FormData(form));if(!body.slotId){$('#bookingMessage').textContent='Please choose an available time slot.';return;}submit.disabled=true;try{await api('/patient/appointments',{method:'POST',body:JSON.stringify({slotId:Number(body.slotId)})});$('#bookingMessage').textContent='Appointment booked successfully.';form.reset();try{await loadDashboard();}catch(refreshError){$('#bookingMessage').textContent='Appointment booked successfully, but the dashboard could not refresh. Press Refresh to check your booking.';}}catch(err){$('#bookingMessage').textContent=err.message;}finally{submit.disabled=false;}});
$('#myAppointments').addEventListener('click',async e=>{const button=e.target.closest('.cancel-booking');if(!button)return;if(!window.confirm('Cancel this appointment? The time slot will become available to another patient.'))return;try{button.disabled=true;await api(`/patient/appointments/${button.dataset.id}/cancel`,{method:'PATCH'});await loadDashboard();}catch(err){$('#bookingMessage').textContent=err.message;}finally{button.disabled=false;}});
$('#refreshButton').addEventListener('click',()=>loadDashboard().catch(e=>$('#bookingMessage').textContent=e.message));
$('#logoutButton').addEventListener('click',async()=>{const button=$('#logoutButton');button.disabled=true;try{await api('/auth/logout',{method:'POST'});location.replace('/patient.html');}catch(err){$('#bookingMessage').textContent=err.message;button.disabled=false;}});
loadClinicSettings();
checkSession();
