const $ = selector => document.querySelector(selector);
const api = async (path, options = {}) => {
  const response = await fetch(`/api${path}`, {...options,credentials:'include',cache:'no-store',headers:{'Content-Type':'application/json',...(options.headers||{})}});
  const raw = await response.text();
  let data = {}; try { data = raw ? JSON.parse(raw) : {}; } catch { data = {message:response.status===504 ? 'The server timed out. Your request may still have been saved. Refresh the page before trying again.' : raw.slice(0,200)}; }
  if (!response.ok) throw new Error(data.message || data.detail || data.error || data.title || `Request failed (${response.status}).`);
  return data;
};
const esc = value => String(value ?? '').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
$('#today').textContent = new Intl.DateTimeFormat('en-PH',{dateStyle:'full'}).format(new Date());
let patients=[];
async function refresh(){
 const results=await Promise.allSettled([api('/staff/patients'),api('/staff/queue'),api('/staff/appointments')]);
 if(results[0].status==='rejected') throw results[0].reason;
 const p=results[0].value, q=results[1].status==='fulfilled'?results[1].value:[], a=results[2].status==='fulfilled'?results[2].value:[];patients=p;
 $('#patientCount').textContent=p.length;$('#queueCount').textContent=q.filter(x=>!['Completed','Cancelled'].includes(x.queueStatus)).length;$('#appointmentCount').textContent=a.length;
 $('#walkinPatient').innerHTML='<option value="">Choose patient</option>'+p.map(x=>`<option value="${x.patientID}">${esc(x.fullName)} · #${x.patientID}</option>`).join('');
 await loadWalkInSlots();
 renderPatients();
 $('#queueList').innerHTML=q.length?q.map(x=>{const person=p.find(y=>y.patientID===x.patientID);const booking=a.find(y=>y.patientID===x.patientID&&['Check-in','In Consultation'].includes(y.status)&&y.appointmentDate===localStaffToday());const scheduled=booking?.appointmentStartTime?` · Appointment ${esc(booking.appointmentStartTime.slice(0,5))}`:'';return `<article class="queue-item"><div><div class="queue-person">${esc(person?.fullName||`Patient #${x.patientID}`)}</div><div class="queue-meta">Ticket #${x.queueNumber}${scheduled} · Checked in ${esc(String(x.checkInTime||'').slice(11,16))}</div></div><select class="queue-status-select" data-id="${x.queueID}"><option ${x.queueStatus==='Waiting'?'selected':''}>Waiting</option><option ${x.queueStatus==='Serving'?'selected':''}>Serving</option><option ${x.queueStatus==='Completed'?'selected':''}>Completed</option><option ${x.queueStatus==='Cancelled'?'selected':''}>Cancelled</option></select></article>`}).join(''):(results[1].status==='rejected'?'<p class="empty">Queue could not load. Use Refresh to try again.</p>':'<p class="empty">No patients in queue.</p>');
 $('#appointmentList').innerHTML=a.length?a.map(x=>{const person=p.find(y=>y.patientID===x.patientID);return `<article class="queue-item"><div><div class="queue-person">${esc(person?.fullName||`Patient #${x.patientID}`)} · ${esc(x.consultationService)}</div><div class="queue-meta">${esc(x.appointmentDate)} · ${x.appointmentStartTime?esc(x.appointmentStartTime.slice(0,5)+"–"+x.appointmentEndTime.slice(0,5)):"Time pending"} · Booking #${x.appointmentID}</div></div><select class="appointment-status-select" data-id="${x.appointmentID}">${['Booked','Cancelled','Check-in','In Consultation','Done','No-Show'].map(s=>`<option ${x.status===s?'selected':''}>${s}</option>`).join('')}</select></article>`}).join(''):(results[2].status==='rejected'?'<p class="empty">Appointments could not load. Use Refresh to try again.</p>':'<p class="empty">No appointments yet.</p>');
 if(results[1].status==='rejected'||results[2].status==='rejected') $('#staffMessage').textContent='Some dashboard information could not load. Use Refresh to try again.';
}
function renderPatients(){const term=$('#patientSearch').value.toLowerCase();const filtered=patients.filter(p=>`${p.fullName} ${p.patientID} ${p.contactNumber} ${p.barangay} ${p.classification}`.toLowerCase().includes(term));$('#patientList').innerHTML=filtered.length?filtered.map(p=>`<article class="queue-item"><div><div class="queue-person">${esc(p.fullName)} · #${p.patientID}</div><div class="queue-meta">${esc(p.barangay)} · ${esc(p.classification)} · ${esc(p.contactNumber)}</div><div class="queue-meta">${p.eligibilityVerified?'Verified':'Awaiting verification'}</div></div>${p.eligibilityVerified?'<span class="queue-status">Verified</span>':`<button class="text-button verify-patient" data-id="${p.patientID}">Verify</button>`}</article>`).join(''):'<p class="empty">No matching patient records.</p>';}
async function loadSettings(){
 const settings=await api('/staff/settings');
 $('#clinicName').value=settings.clinicName||'';
 $('#designatedBarangay').value=settings.designatedBarangay||'';
}
async function openDashboard(role='STAFF'){
 $('#staffLoginPanel').hidden=true;
 $('#staffDashboard').hidden=false;
 const tasks=[refresh().catch(err=>$('#staffMessage').textContent=err.message),loadSettings().catch(err=>$('#settingsMessage').textContent=err.message),loadSlots().catch(err=>$('#slotMessage').textContent=err.message),loadServiceOptions().catch(err=>$('#serviceMessage').textContent=err.message),loadWeeklySchedule().catch(err=>$('#weeklyScheduleMessage').textContent=err.message)];
 await Promise.allSettled(tasks);
}
async function checkSession(){try{const user=await api('/auth/me');if(user.role==='ADMIN'){location.href='/admin.html';return;}if(user.role==='STAFF')await openDashboard(user.role);}catch{}}
$('#staffLoginForm').addEventListener('submit',async e=>{e.preventDefault();const body=Object.fromEntries(new FormData(e.currentTarget));const button=e.currentTarget.querySelector('button[type=submit],button:not([type])');button.disabled=true;try{const login=await api('/auth/staff/login',{method:'POST',body:JSON.stringify(body)});const user=await api('/auth/me');if(user.role!==login.role)throw new Error('Your sign-in session could not be confirmed. Please sign in again.');if(user.role==='ADMIN'){location.href='/admin.html';return;}if(user.role!=='STAFF')throw new Error('This account is not a Staff account.');await openDashboard(user.role);}catch(err){$('#staffLoginMessage').textContent=err.message;}finally{button.disabled=false;}});
$('#staffLogout').addEventListener('click',async()=>{const button=$('#staffLogout');button.disabled=true;try{await api('/auth/logout',{method:'POST'});location.reload();}catch(err){$('#staffMessage').textContent=err.message;button.disabled=false;}});
$('#refreshStaff').addEventListener('click',async()=>{const results=await Promise.allSettled([refresh(),loadSlots(),loadServiceOptions()]);const failed=results.find(result=>result.status==='rejected');$('#staffMessage').textContent=failed?failed.reason.message:'Dashboard refreshed.';});
$('#patientSearch').addEventListener('input',renderPatients);
$('#patientList').addEventListener('click',async e=>{const b=e.target.closest('.verify-patient');if(!b)return;try{await api(`/staff/patients/${b.dataset.id}/verify`,{method:'PATCH'});await refresh();}catch(err){$('#staffMessage').textContent=err.message;}});
$('#walkinForm').addEventListener('submit',async e=>{e.preventDefault();try{const slotId=$('#walkinSlot').value?Number($('#walkinSlot').value):null;const entry=await api('/staff/queue',{method:'POST',body:JSON.stringify({patientId:Number($('#walkinPatient').value),slotId})});$('#staffMessage').textContent=slotId?'Walk-in assigned to the selected appointment time and added to appointment history.':"Walk-in added to today's live queue.";await refresh();}catch(err){$('#staffMessage').textContent=err.message;}});
$('#newWalkinForm').addEventListener('submit',async e=>{e.preventDefault();const form=e.currentTarget;const button=form.querySelector('button[type=submit],button:not([type])');const body=Object.fromEntries(new FormData(form));button.disabled=true;try{const result=await api('/staff/walkins',{method:'POST',body:JSON.stringify(body)});const success=result.appointment?`${result.patient.fullName} registered and assigned to ${result.appointment.appointmentDate} at ${result.appointment.appointmentStartTime.slice(0,5)}. The booking is in appointment history.`:`${result.patient.fullName} registered and added to today's live queue. Queue number: ${result.queueEntry.queueNumber}.`;$('#staffMessage').textContent=success;form.reset();try{await refresh();}catch(refreshError){$('#staffMessage').textContent=`${success} The dashboard could not refresh. Use Refresh to reload the queue.`;}}catch(err){$('#staffMessage').textContent=err.message;}finally{button.disabled=false;}});
$('#queueList').addEventListener('change',async e=>{if(!e.target.matches('.queue-status-select'))return;try{await api(`/staff/queue/${e.target.dataset.id}`,{method:'PATCH',body:JSON.stringify({status:e.target.value})});await refresh();}catch(err){$('#staffMessage').textContent=err.message;await refresh();}});
$('#appointmentList').addEventListener('change',async e=>{if(!e.target.matches('.appointment-status-select'))return;try{await api(`/staff/appointments/${e.target.dataset.id}`,{method:'PATCH',body:JSON.stringify({status:e.target.value})});await refresh();}catch(err){$('#staffMessage').textContent=err.message;await refresh();}});
checkSession();

$('#clinicSettingsForm').addEventListener('submit',async e=>{
 e.preventDefault();
 const body=Object.fromEntries(new FormData(e.currentTarget));
 try{
  const saved=await api('/staff/settings',{method:'PUT',body:JSON.stringify(body)});
  $('#clinicName').value=saved.clinicName;
  $('#designatedBarangay').value=saved.designatedBarangay;
  $('#settingsMessage').textContent=`Settings saved. New registrations are limited to ${saved.designatedBarangay}.`;
 }catch(err){$('#settingsMessage').textContent=err.message;}
});

const weekdayNames=['MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'];
async function loadWeeklySchedule(){
 const days=await api('/staff/weekly-schedule');
 $('#weeklyScheduleRows').innerHTML=days.map(day=>`<article class="queue-item weekly-day-row"><div class="weekly-day-heading"><label><input type="checkbox" name="open" data-day="${day.day}" ${day.open?'checked':''}> <strong>${day.day[0]+day.day.slice(1).toLowerCase()}</strong></label></div><div class="weekly-day-fields"><label>Opens<input type="time" name="openingTime" data-day="${day.day}" value="${day.openingTime}" ${day.open?'':'disabled'}></label><label>Closes<input type="time" name="closingTime" data-day="${day.day}" value="${day.closingTime}" ${day.open?'':'disabled'}></label><label>Lunch starts<input type="time" name="lunchStart" data-day="${day.day}" value="${day.lunchStart}" ${day.open?'':'disabled'}></label><label>Lunch ends<input type="time" name="lunchEnd" data-day="${day.day}" value="${day.lunchEnd}" ${day.open?'':'disabled'}></label><label>Appointment minutes<input type="number" name="durationMinutes" data-day="${day.day}" min="5" max="240" value="${day.durationMinutes}" ${day.open?'':'disabled'}></label><label>Patients per slot<input type="number" name="capacity" data-day="${day.day}" min="1" max="500" value="${day.capacity}" ${day.open?'':'disabled'}></label></div></article>`).join('');
}
$('#weeklyScheduleRows').addEventListener('change',e=>{
 if(!e.target.matches('input[name="open"]'))return;
 const day=e.target.dataset.day;
 $('#weeklyScheduleRows').querySelectorAll(`[data-day="${day}"]:not([name="open"])`).forEach(input=>input.disabled=!e.target.checked);
});
$('#weeklyScheduleForm').addEventListener('submit',async e=>{
 e.preventDefault();
 const days=weekdayNames.map(day=>{
  const field=name=>$('#weeklyScheduleRows').querySelector(`[name="${name}"][data-day="${day}"]`);
  return {day,open:field('open').checked,openingTime:field('openingTime').value||'07:00',closingTime:field('closingTime').value||'17:00',lunchStart:field('lunchStart').value||'12:00',lunchEnd:field('lunchEnd').value||'13:00',durationMinutes:Number(field('durationMinutes').value||60),capacity:Number(field('capacity').value||1)};
 });
 const button=e.currentTarget.querySelector('button[type="submit"]');button.disabled=true;
 try{await api('/staff/weekly-schedule',{method:'PUT',body:JSON.stringify({days})});$('#weeklyScheduleMessage').textContent='Weekly clinic schedule saved. New available dates will use these operating hours and lunch break.';}
 catch(err){$('#weeklyScheduleMessage').textContent=err.message;}
 finally{button.disabled=false;}
});

const nextSevenDays=()=>{const end=new Date();end.setDate(end.getDate()+6);return `${end.getFullYear()}-${String(end.getMonth()+1).padStart(2,'0')}-${String(end.getDate()).padStart(2,'0')}`;};
const staffDateLabel=value=>new Intl.DateTimeFormat('en-PH',{weekday:'long',month:'short',day:'numeric',year:'numeric'}).format(new Date(`${value}T00:00:00`));
async function loadWalkInSlots(){
 try{
  const slots=await api('/staff/slots');
  const now=new Date();const currentMinutes=now.getHours()*60+now.getMinutes();
  const available=slots.filter(s=>s.slotDate<=nextSevenDays() && s.bookedCount<s.capacity && (s.slotDate>localStaffToday() || (s.slotDate===localStaffToday() && Number(s.startTime.slice(0,2))*60+Number(s.startTime.slice(3,5))>currentMinutes)));
  const options=`<option value="">Add to today's live queue now</option>`+available.map(s=>`<option value="${s.slotID}">${esc(staffDateLabel(s.slotDate))} · ${esc(s.startTime.slice(0,5))}–${esc(s.endTime.slice(0,5))} · ${esc(s.consultationService)} · ${s.capacity-s.bookedCount} place(s) left</option>`).join('');
  $('#walkinSlot').innerHTML=options;$('#newWalkinSlot').innerHTML=options;
 }catch(err){$('#staffMessage').textContent=`Could not load appointment times: ${err.message}`;}
}
async function loadSlots(){
 const allSlots=await api('/staff/slots');
 const slots=allSlots.filter(s=>s.slotDate>=localStaffToday() && s.slotDate<=nextSevenDays())
  .sort((a,b)=>a.slotDate.localeCompare(b.slotDate)||a.startTime.localeCompare(b.startTime)||a.consultationService.localeCompare(b.consultationService));
 const days=[...new Set(slots.map(s=>s.slotDate))];
 const services=[...new Set(slots.map(slot=>slot.consultationService))].sort((a,b)=>a.localeCompare(b));
 $('#slotList').innerHTML=slots.length?days.map(date=>{
  const daySlots=slots.filter(slot=>slot.slotDate===date);
  const groups=services.map(service=>({service,items:daySlots.filter(slot=>slot.consultationService===service)})).filter(group=>group.items.length);
  const totalAvailable=daySlots.reduce((n,slot)=>n+Math.max(0,slot.capacity-slot.bookedCount),0);
  return `<section class="slot-day-group"><div class="slot-day-heading"><div><h3>${esc(staffDateLabel(date))}</h3><p>${daySlots.length} appointment slots · ${groups.length} services</p></div><span class="queue-status">${totalAvailable} available</span></div><div class="slot-service-groups">${groups.map(group=>{
   const booked=group.items.reduce((n,slot)=>n+slot.bookedCount,0);
   const available=group.items.reduce((n,slot)=>n+Math.max(0,slot.capacity-slot.bookedCount),0);
   const capacity=group.items.reduce((n,slot)=>n+slot.capacity,0);
   return `<details class="slot-service-group"><summary><span class="slot-service-title">${esc(group.service)}</span><span class="slot-service-summary">${group.items.length} times · ${booked} booked · ${available} available / ${capacity}</span></summary><div class="slot-time-list">${group.items.map(slot=>`<article class="slot-time-row"><div class="slot-time-info"><strong>${esc(slot.startTime.slice(0,5))}–${esc(slot.endTime.slice(0,5))}</strong><span>${slot.bookedCount} booked · ${Math.max(0,slot.capacity-slot.bookedCount)} available</span></div><div class="item-actions"><label class="slot-capacity-label" for="capacity-${slot.slotID}">Capacity</label><input id="capacity-${slot.slotID}" class="slot-capacity" type="number" min="${slot.bookedCount}" max="500" value="${slot.capacity}" data-id="${slot.slotID}"><button class="text-button save-slot" data-id="${slot.slotID}">Save</button><button class="text-button delete-slot" data-id="${slot.slotID}" ${slot.bookedCount?'disabled title="Existing bookings prevent deletion"':''}>Delete</button></div></article>`).join('')}</div></details>`;
  }).join('')}</div></section>`;
 }).join(''):'<p class="empty">No appointment times are published for the next seven days. Use “Generate next 7 days” or create a custom schedule.</p>';
}
$('#generateSlotsButton').addEventListener('click',async()=>{
 const button=$('#generateSlotsButton');button.disabled=true;
 try{
  const result=await api('/staff/slots/generate?days=7',{method:'POST'});
  $('#slotMessage').textContent=result.message;
  await loadSlots();
  await loadWalkInSlots();
 }catch(err){$('#slotMessage').textContent=err.message;}
 finally{button.disabled=false;}
});
const localStaffToday=()=>{const d=new Date();return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;};
$('#slotDate').min=localStaffToday();
$('#slotForm').addEventListener('submit',async e=>{
 e.preventDefault();const form=e.currentTarget;const body=Object.fromEntries(new FormData(form));body.capacity=Number(body.capacity);body.durationMinutes=Number(body.durationMinutes);
 const button=form.querySelector('button[type=submit],button:not([type])');button.disabled=true;
 try{const created=await api('/staff/slots',{method:'POST',body:JSON.stringify(body)});$('#slotMessage').textContent=`Created ${created.length} exact appointment time(s). Patients can now choose their preferred available time.`;form.reset();$('#slotDate').min=localStaffToday();await loadSlots();}
 catch(err){$('#slotMessage').textContent=err.message;}finally{button.disabled=false;}
});
$('#slotList').addEventListener('click',async e=>{
 const save=e.target.closest('.save-slot'), del=e.target.closest('.delete-slot');
 try{
  if(save){const id=save.dataset.id;const capacity=Number($(`#capacity-${id}`).value);save.disabled=true;await api(`/staff/slots/${id}`,{method:'PATCH',body:JSON.stringify({capacity})});$('#slotMessage').textContent='Slot capacity updated.';await loadSlots();}
  if(del){if(!window.confirm('Delete this time slot? This action cannot be undone.'))return;del.disabled=true;await api(`/staff/slots/${del.dataset.id}`,{method:'DELETE'});$('#slotMessage').textContent='Time slot deleted.';await loadSlots();}
 }catch(err){$('#slotMessage').textContent=err.message;}finally{if(save)save.disabled=false;if(del)del.disabled=false;}
});

async function loadServiceOptions(){
 const services=await api('/staff/services');
 $('#serviceOptions').innerHTML=services.map(service=>`<label class="service-option"><input type="checkbox" name="availableServices" value="${esc(service.name)}" ${service.enabled?'checked':''}> ${esc(service.name)}</label>`).join('');
 const active=services.filter(service=>service.enabled).map(service=>service.name);
 const selected=$('#slotService').value;
 $('#slotService').innerHTML=active.map(name=>`<option value="${esc(name)}">${esc(name)}</option>`).join('');
 if(active.includes(selected)) $('#slotService').value=selected;
 $('#slotForm button').disabled=!active.length;
}
$('#serviceForm').addEventListener('submit',async e=>{
 e.preventDefault();const availableServices=[...e.currentTarget.querySelectorAll('input[name="availableServices"]:checked')].map(input=>input.value);
 try{const result=await api('/staff/services',{method:'PUT',body:JSON.stringify({availableServices})});$('#serviceMessage').textContent=result.message;await loadServiceOptions();await refresh();}
 catch(err){$('#serviceMessage').textContent=err.message;}
});
