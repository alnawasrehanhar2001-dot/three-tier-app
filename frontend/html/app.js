const $ = (id) => document.getElementById(id);
let page = 0;

async function api(path, method = 'GET', body) {
  const res = await fetch('/api/tasks' + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body && JSON.stringify(body),
  });
  $('instance').textContent = res.headers.get('X-Served-By') ?? 'unknown';
  if (!res.ok) {
    const problem = await res.json().catch(() => ({}));
    throw new Error(problem.detail ?? `Request failed (${res.status})`);
  }
  return res.status === 204 ? null : res.json();
}

function render(task) {
  const li = document.createElement('li');
  li.classList.toggle('done', task.completed);

  const box = document.createElement('input');
  box.type = 'checkbox';
  box.id = `task-${task.id}`;
  box.checked = task.completed;
  box.onchange = () => run(() => api(`/${task.id}`, 'PUT', {
    title: task.title, description: task.description, completed: box.checked,
  }));

  const label = document.createElement('label');
  label.htmlFor = box.id;
  label.textContent = task.title;

  const remove = document.createElement('button');
  remove.type = 'button';
  remove.textContent = 'Delete';
  remove.setAttribute('aria-label', `Delete ${task.title}`);
  remove.onclick = () => run(() => api(`/${task.id}`, 'DELETE'));

  li.append(box, label, remove);
  return li;
}

async function load() {
  let data = await api(`?page=${page}`);
  // Deleting the last task on the last page leaves that page empty.
  if (page > 0 && page >= data.page.totalPages) {
    page = Math.max(0, data.page.totalPages - 1);
    data = await api(`?page=${page}`);
  }
  $('tasks').replaceChildren(...data.content.map(render));
  $('empty').hidden = data.page.totalElements > 0;
  $('page').textContent = `Page ${page + 1} of ${Math.max(1, data.page.totalPages)}`;
  $('prev').disabled = page === 0;
  $('next').disabled = page + 1 >= data.page.totalPages;
}

// Runs a change, then reloads the list whether or not it worked.
async function run(change) {
  let error;
  try { await change?.(); } catch (e) { error = e; }
  try { await load(); } catch (e) { error ??= e; }
  $('error').textContent = error?.message ?? '';
  $('error').hidden = !error;
}

$('new-task').onsubmit = (event) => {
  event.preventDefault();
  run(async () => {
    await api('', 'POST', { title: $('title').value });
    $('title').value = '';
    page = 0;
  });
};
$('prev').onclick = () => { page--; run(); };
$('next').onclick = () => { page++; run(); };
run();
