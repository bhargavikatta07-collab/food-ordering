// Shared helpers used by every page.

/** Builds an element safely (text is never parsed as HTML). */
function el(tag, text, cls) {
  const e = document.createElement(tag);
  if (text !== undefined && text !== null) e.textContent = text;
  if (cls) e.className = cls;
  return e;
}

/** Calls the server. Redirects to the login page on 401. Throws Error(message) on failures. */
async function api(url, method = 'GET', data = null) {
  const opts = { method, headers: {} };
  if (data) {
    opts.headers['Content-Type'] = 'application/x-www-form-urlencoded';
    opts.body = new URLSearchParams(data).toString();
  }
  const res = await fetch(url, opts);
  let body = {};
  try { body = await res.json(); } catch (e) { /* empty body */ }
  if (res.status === 401 && !location.pathname.endsWith('login.html')) {
    sessionStorage.removeItem('user');
    location.href = 'login.html';
    throw new Error('Please log in.');
  }
  if (!res.ok) throw new Error(body.error || 'Something went wrong.');
  return body;
}

function currentUser() {
  try { return JSON.parse(sessionStorage.getItem('user')); } catch (e) { return null; }
}

function rupees(n) { return 'Rs. ' + Number(n).toFixed(2); }

function showMsg(id, text, ok) {
  const m = document.getElementById(id);
  m.textContent = text;
  m.className = 'msg ' + (ok ? 'ok' : 'err');
}

/** Draws the navigation bar. Pages call renderNav() on load. */
function renderNav() {
  const u = currentUser();
  const h = document.getElementById('nav');
  h.replaceChildren();
  h.appendChild(el('h1', 'Food Ordering'));
  const link = (href, text) => { const a = el('a', text); a.href = href; h.appendChild(a); return a; };
  if (!u) { link('login.html', 'Login'); link('register.html', 'Register'); return; }
  link('menu.html', 'Menu');
  const cart = link('cart.html', 'Cart');
  cart.appendChild(el('span', '0', 'cartcount')).id = 'cartCount';
  link('orders.html', 'My Orders');
  if (u.role === 'ADMIN') link('admin.html', 'Admin');
  h.appendChild(el('span', 'Hi, ' + u.name));
  const out = el('button', 'Logout');
  out.onclick = async () => {
    try { await api('logout', 'POST'); } catch (e) { /* ignore */ }
    sessionStorage.removeItem('user');
    location.href = 'login.html';
  };
  h.appendChild(out);
  updateCartCount();
}

/** Updates the number shown next to "Cart" without reloading the page. */
async function updateCartCount(items) {
  try {
    items = items || await api('cart');
    const n = items.reduce((s, i) => s + i.quantity, 0);
    const c = document.getElementById('cartCount');
    if (c) c.textContent = n;
  } catch (e) { /* not logged in */ }
}

/** Adds a Show/Hide button inside a password field. */
function addPasswordToggle(inputId) {
  const input = document.getElementById(inputId);
  if (!input || input.parentNode.classList.contains('pwwrap')) return;
  const wrap = el('div', null, 'pwwrap');
  input.parentNode.insertBefore(wrap, input);
  wrap.appendChild(input);
  const btn = el('button', 'Show', 'pwtoggle');
  btn.type = 'button';
  btn.setAttribute('aria-label', 'Show or hide password');
  btn.onclick = () => {
    const hidden = input.type === 'password';
    input.type = hidden ? 'text' : 'password';
    btn.textContent = hidden ? 'Hide' : 'Show';
  };
  wrap.appendChild(btn);
}

/** Star text for a rating from 0 to 5, e.g. 4 -> "★★★★☆". */
function starText(n) {
  n = Math.round(n);
  return '★'.repeat(n) + '☆'.repeat(5 - n);
}

/** Small colored label for payment status. */
function payBadge(o) {
  const b = el('span', o.paymentStatus, 'badge' + (o.paymentStatus === 'Paid' ? '' : ' pending'));
  return b;
}
function payLabel(m) { return m === 'COD' ? 'Cash on Delivery' : m === 'UPI' ? 'UPI' : m === 'CARD' ? 'Card' : m; }