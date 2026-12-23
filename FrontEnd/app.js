// Change this URL if the backend runs on another port
const API = location.port === '8080' ? '/api' : 'http://localhost:8080/api';

const $ = id => document.getElementById(id);
const day = $('day'), form = $('form');
let rooms = [], dayBookings = [];

const esc = s => String(s).replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const mins = t => { const [h, m] = t.split(':').map(Number); return h * 60 + m; };
const hm = t => t.slice(0, 5);

function notify(text, type = 'danger') {
  $('alert').className = `alert alert-${type}`;
  $('alert').textContent = text;
  $('alert').scrollIntoView({ block: 'nearest' });
}

async function api(path, options) {
  let res;
  try { res = await fetch(API + path, options); }
  catch { throw new Error('Cannot reach the server. Check that the backend is running.'); }
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.message || `Request failed (${res.status}).`);
  }
  return res.status === 204 ? null : res.json();
}

const time = m => `${String(Math.floor(m / 60)).padStart(2, '0')}:${String(m % 60).padStart(2, '0')}`;

// Smallest free room that fits (same rule as the backend)
function bestRoom(start, end) {
  return rooms
    .filter(r => r.capacity >= Number(form.numOfPerson.value)
      && (!form.hasProjector.checked || r.hasProjector)
      && (!form.hasVideo.checked || r.hasVideoConference)
      && !dayBookings.some(b => b.roomId === r.id && start < mins(b.endTime) && end > mins(b.startTime)))
    .sort((a, b) => a.capacity - b.capacity)[0];
}

function suggest() {
  const start = mins(form.startTime.value || '0:0'), end = mins(form.endTime.value || '0:0');
  const length = end - start;
  let text = '';
  if (start >= 480 && end <= 1080 && length >= 15 && length <= 240) {
    const room = bestRoom(start, end);
    if (room) text = `Suggested room: ${room.name} (${room.capacity} people)`;
    else {
      const now = new Date();
      let t = day.value === day.min ? Math.max(480, Math.ceil((now.getHours() * 60 + now.getMinutes()) / 15) * 15) : 480;
      const free = [];
      for (; t + length <= 1080; t += 15) if (bestRoom(t, t + length)) free.push(t);
      free.sort((a, b) => Math.abs(a - start) - Math.abs(b - start));
      text = free.length
        ? `No room is free then. Nearest free slot: ${time(free[0])} - ${time(free[0] + length)} (${bestRoom(free[0], free[0] + length).name})`
        : 'No suitable room on this day. Try another date, fewer people or less equipment.';
    }
  }
  $('suggest').textContent = text;
}

function renderRooms() {
  const yes = v => v ? 'Yes' : 'No';
  $('roomRows').innerHTML = rooms.map(r => `<tr><td>${esc(r.name)}</td><td>${r.capacity}</td><td>${r.floor}</td>
    <td>${yes(r.hasProjector)}</td><td>${yes(r.hasVideoConference)}</td>
    <td><button class="btn btn-sm btn-outline-danger" data-id="${r.id}">Delete</button></td></tr>`).join('')
    || '<tr><td colspan="6" class="text-center text-muted">No rooms yet. Add the first room.</td></tr>';
}

function render(bookings) {
  const hours = Array.from({ length: 10 }, (_, i) => `<span>${String(i + 8).padStart(2, '0')}:00</span>`).join('');

  $('timeline').innerHTML = `<div class="line"><div class="room"></div><div class="hours">${hours}</div></div>` +
    rooms.map(r => {
      const list = bookings.filter(b => b.roomId === r.id);
      const used = list.reduce((sum, b) => sum + mins(b.endTime) - mins(b.startTime), 0);
      const blocks = list.map(b => {
        const left = (mins(b.startTime) - 480) / 6;
        const width = (mins(b.endTime) - mins(b.startTime)) / 6;
        const tip = `${esc(b.title)} (${hm(b.startTime)} - ${hm(b.endTime)})`;
        return `<div class="block" style="left:${left}%;width:${width}%" title="${tip}">${esc(b.title)}</div>`;
      }).join('');
      const extras = [r.hasProjector && 'Projector', r.hasVideoConference && 'Video'].filter(Boolean).join(', ');
      return `<div class="line"><div class="room"><strong>${esc(r.name)}</strong>
        ${r.capacity} people, floor ${r.floor}<br>${extras || 'No equipment'}<br>Usage ${Math.round(used / 6)}%</div>
        <div class="track">${blocks}</div></div>`;
    }).join('');

  $('rows').innerHTML = bookings
    .sort((a, b) => a.startTime.localeCompare(b.startTime))
    .map(b => `<tr><td>${esc(b.title)}</td><td>${esc(b.organizerName)}</td>
      <td>${esc(rooms.find(r => r.id === b.roomId)?.name ?? b.roomId)}</td>
      <td dir="ltr">${hm(b.startTime)} - ${hm(b.endTime)}</td><td>${b.numOfPerson}</td>
      <td><button class="btn btn-sm btn-outline-danger" data-id="${b.id}">Cancel</button></td></tr>`)
    .join('') || '<tr><td colspan="6" class="text-center text-muted">No bookings on this day. Book the first meeting.</td></tr>';
}

async function load() {
  const date = day.value;
  if (!date) return;
  try {
    const [r, bookings] = await Promise.all([api('/rooms'), api(`/bookings/date?date=${date}`)]);
    if (date !== day.value) return;
    rooms = r;
    dayBookings = bookings;
    render(bookings);
    renderRooms();
    suggest();
  } catch (e) { notify(e.message); }
}

form.addEventListener('submit', async e => {
  e.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  const length = mins(data.endTime) - mins(data.startTime);
  if (!day.value || day.value < day.min) return notify('Choose today or a future date.');
  if (length < 15 || length > 240) return notify('A booking lasts 15 minutes to 4 hours, and must end after it starts.');

  const body = {
    ...data,
    date: day.value,
    numOfPerson: Number(data.numOfPerson),
    hasProjector: form.hasProjector.checked,
    hasVideo: form.hasVideo.checked,
    roomId: 1 // Required by the DTO only; the backend picks the room
  };
  const button = form.querySelector('button');
  button.disabled = true;
  try {
    const b = await api('/bookings', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    await load();
    notify(`Booked room ${rooms.find(r => r.id === b.roomId)?.name ?? b.roomId}.`, 'success');
    form.reset();
    suggest();
  } catch (err) { notify(err.message); }
  finally { button.disabled = false; }
});

$('rows').addEventListener('click', async e => {
  const id = e.target.dataset.id;
  if (!id || !confirm('Cancel this booking?')) return;
  try {
    await api(`/bookings/${id}`, { method: 'DELETE' });
    await load();
    notify('Booking cancelled.', 'success');
  } catch (err) { notify(err.message); }
});

form.addEventListener('input', suggest);

$('roomForm').addEventListener('submit', async e => {
  e.preventDefault();
  const f = e.target;
  const body = {
    name: f.elements.namedItem('name').value.trim(),
    capacity: Number(f.capacity.value),
    floor: Number(f.floor.value),
    hasProjector: f.hasProjector.checked,
    hasVideoConference: f.hasVideoConference.checked
  };
  try {
    await api('/rooms', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    f.reset();
    await load();
    notify('Room added.', 'success');
  } catch (err) { notify(err.message); }
});

$('roomRows').addEventListener('click', async e => {
  const id = e.target.dataset.id;
  if (!id || !confirm('Delete this room?')) return;
  try {
    await api(`/rooms/${id}`, { method: 'DELETE' });
    await load();
    notify('Room deleted.', 'success');
  } catch (err) { notify(err.message); }
});


day.value = day.min = new Date().toLocaleDateString('en-CA');
day.addEventListener('change', () => { $('alert').className = 'alert d-none'; load(); });
load();
