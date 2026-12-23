const $ = (id) => document.getElementById(id);
let page = 0;
let capsules = [];
let lastLoad = 0;

async function api(path, method = 'GET', body) {
  const res = await fetch('/api/capsules' + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body && JSON.stringify(body),
  });
  $('instance').textContent = res.headers.get('X-Served-By') ?? 'unknown';
  if (!res.ok) {
    const problem = await res.json().catch(() => ({}));
    const fieldErrors = Object.values(problem.errors ?? {}).join('. ');
    throw new Error(fieldErrors || problem.detail || `Request failed (${res.status})`);
  }
  return res.json();
}

function element(tag, className, text) {
  const el = document.createElement(tag);
  el.className = className;
  el.textContent = text; // never innerHTML: capsules are written by strangers
  return el;
}

function countdown(opensAt) {
  const seconds = Math.max(0, Math.ceil((new Date(opensAt) - Date.now()) / 1000));
  const days = Math.floor(seconds / 86400);
  const clock = [seconds / 3600 % 24, seconds / 60 % 60, seconds % 60]
    .map((n) => String(Math.floor(n)).padStart(2, '0')).join(':');
  return days ? `${days}d ${clock}` : clock;
}

function render(capsule, justOpened) {
  const li = element('li', capsule.sealed ? 'sealed' : 'open', '');
  li.classList.toggle('just-opened', justOpened);

  const date = new Date(capsule.opensAt).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' });
  const time = element('time', '', `${capsule.sealed ? 'Opens' : 'Opened'} ${date}`);
  time.dateTime = capsule.opensAt;
  li.append(element('h2', '', capsule.title), time);

  if (capsule.sealed) {
    const left = element('p', 'countdown', countdown(capsule.opensAt));
    left.dataset.opensAt = capsule.opensAt;
    li.append(left);
  } else {
    const heart = element('button', 'heart', `♥ ${capsule.hearts}`);
    heart.type = 'button';
    heart.setAttribute('aria-label', `Send a heart to ${capsule.title}, ${capsule.hearts} so far`);
    heart.onclick = () => run(() => api(`/${capsule.id}/hearts`, 'POST'));
    li.append(element('p', 'message', capsule.message), heart);
  }
  return li;
}

async function load() {
  lastLoad = Date.now();
  const data = await api(`?page=${page}`);
  const wasSealed = new Set(capsules.filter((c) => c.sealed).map((c) => c.id));
  capsules = data.content;
  $('capsules').replaceChildren(...capsules.map((c) => render(c, !c.sealed && wasSealed.has(c.id))));
  $('empty').hidden = data.page.totalElements > 0;
  $('pages').hidden = data.page.totalPages < 2;
  $('page').textContent = `Page ${page + 1} of ${data.page.totalPages}`;
  $('prev').disabled = page === 0;
  $('next').disabled = page + 1 >= data.page.totalPages;
}

// Runs a change, then reloads the capsules whether or not it worked.
async function run(change) {
  let error;
  try { await change?.(); } catch (e) { error = e; }
  try { await load(); } catch (e) { error ??= e; }
  $('error').textContent = error?.message ?? '';
  $('error').hidden = !error;
}

// Every second: update the countdowns, and fetch any capsule whose time has come.
// The server decides when it is open, so if clocks differ this asks again after 3 seconds.
setInterval(() => {
  document.querySelectorAll('.countdown').forEach((el) => {
    el.textContent = countdown(el.dataset.opensAt);
  });
  const due = capsules.some((c) => c.sealed && new Date(c.opensAt) <= Date.now());
  if (due && Date.now() - lastLoad > 3000) load().catch(() => {});
}, 1000);

document.querySelectorAll('[data-minutes]').forEach((button) => {
  button.onclick = () => {
    const date = new Date(Date.now() + button.dataset.minutes * 60000);
    // datetime-local expects local time without a zone.
    const local = new Date(date - date.getTimezoneOffset() * 60000);
    $('opens-at').step = 1; // allow seconds
    $('opens-at').value = local.toISOString().slice(0, 19);
  };
});

$('new-capsule').onsubmit = (event) => {
  event.preventDefault();
  run(async () => {
    await api('', 'POST', {
      title: $('title').value,
      message: $('message').value,
      opensAt: new Date($('opens-at').value).toISOString(),
    });
    event.target.reset();
    page = 0;
  });
};
$('prev').onclick = () => { page--; run(); };
$('next').onclick = () => { page++; run(); };
run();
