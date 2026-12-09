/* ========== 1. Form definitions: [field name, label, input type] ========== */
const FORMS = {
  deposit:  { title: 'Deposit',      url: '/api/deposit',  fields: [
    ['account', 'Account number', 'number'], ['amount', 'Amount', 'number']] },
  withdraw: { title: 'Withdraw',     url: '/api/withdraw', fields: [
    ['account', 'Account number', 'number'], ['amount', 'Amount', 'number']] },
  transfer: { title: 'Transfer',     url: '/api/transfer', fields: [
    ['from', 'From account', 'number'], ['to', 'To account', 'number'], ['amount', 'Amount', 'number']] },
  register: { title: 'New customer', url: '/api/register', fields: [
    ['name', 'Full name', 'text'], ['email', 'Email', 'email'],
    ['phone', 'Phone (10 digits)', 'text'], ['address', 'Address', 'text']] },
  open:     { title: 'New account',  url: '/api/open',     fields: [
    ['customerId', 'Customer ID', 'number'], ['type', 'Account type', 'select'],
    ['amount', 'Opening deposit', 'number']] }
};

/* ========== 2. State ========== */
let currentAccount = null;   // account shown in the passbook
let currentTab = 'deposit';  // active action tab
let shownBalance = 0;        // used for the balance count animation

/* ========== 3. Helpers ========== */
const $ = selector => document.querySelector(selector);

function showToast(message, isError = false) {
  const toast = $('#toast');
  toast.textContent = message;
  toast.className = 'toast show' + (isError ? ' error' : '');
  setTimeout(() => toast.className = 'toast', 3200);
}

// Calls the Java backend. Throws an Error with the server's message on failure.
async function api(path, data = {}, useGet = false) {
  const params = new URLSearchParams(data);
  const response = useGet
    ? await fetch(path + '?' + params)
    : await fetch(path, { method: 'POST', body: params });
  const json = await response.json();
  if (!response.ok) throw new Error(json.error);
  return json;
}

/* ========== 4. Rendering ========== */
function animateBalance(target) {
  const from = shownBalance;
  const start = performance.now();
  shownBalance = target;

  function frame(now) {
    const progress = Math.min(1, (now - start) / 600);
    const value = from + (target - from) * progress;
    $('#balance').textContent = '₹' + value.toLocaleString('en-IN',
      { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    if (progress < 1) requestAnimationFrame(frame);
  }
  requestAnimationFrame(frame);
}

function renderPassbook(data) {
  currentAccount = data.account;
  $('#account-input').value = data.account;
  $('#account-label').textContent = 'A/C ' + data.account;
  animateBalance(data.balance);

  $('#tape').innerHTML = data.statement.length
    ? data.statement.map(renderTransaction).join('')
    : '<li>No transactions yet</li>';
}

function renderTransaction(t) {
  const isCredit = t.type === 'DEPOSIT' || t.type === 'TRANSFER_IN';
  return `
    <li class="${isCredit ? 'credit' : 'debit'}">
      <b>${isCredit ? '+' : '−'} ₹${t.amount.toFixed(2)}</b>
      <span>${t.type.replace('_', ' ').toLowerCase()} · ${t.note}</span>
      <small>${t.time.slice(0, 16)} · balance ₹${t.after.toFixed(2)}</small>
    </li>`;
}

function renderTabs() {
  $('#tabs').innerHTML = Object.entries(FORMS).map(([key, form]) =>
    `<button type="button" data-tab="${key}"
             class="${key === currentTab ? 'active' : ''}">${form.title}</button>`
  ).join('');
}

function renderForm() {
  const form = FORMS[currentTab];
  const inputs = form.fields.map(([name, label, type]) => {
    if (type === 'select') {
      return `<label>${label}
        <select name="${name}">
          <option value="SAVINGS">Savings (min ₹500)</option>
          <option value="CURRENT">Current</option>
        </select></label>`;
    }
    const prefill = currentAccount && ['account', 'from'].includes(name) ? currentAccount : '';
    const extra = name === 'amount' ? 'step="0.01" min="0"' : '';
    return `<label>${label}
      <input name="${name}" type="${type}" value="${prefill}" ${extra} required></label>`;
  }).join('');

  $('#form').innerHTML = inputs + `<button>${form.title}</button>`;
}

/* ========== 5. Actions ========== */
async function lookupAccount() {
  try {
    renderPassbook(await api('/api/account', { number: $('#account-input').value }, true));
  } catch (error) {
    showToast(error.message, true);
  }
}

async function submitForm(event) {
  event.preventDefault();
  try {
    const data = Object.fromEntries(new FormData(event.target));
    const result = await api(FORMS[currentTab].url, data);

    if (result.customerId) {
      showToast('Customer created. Your Customer ID is ' + result.customerId);
    } else if (result.accountNumber) {
      renderPassbook(await api('/api/account', { number: result.accountNumber }, true));
      showToast('Account opened: ' + result.accountNumber);
    } else {
      renderPassbook(result);
      showToast('Done');
    }
    if (!result.customerId) renderForm();   // refresh the prefilled account number
  } catch (error) {
    showToast(error.message, true);
  }
}

/* ========== 6. Events and start-up ========== */
$('#lookup-btn').addEventListener('click', lookupAccount);
$('#account-input').addEventListener('keydown', e => { if (e.key === 'Enter') lookupAccount(); });
$('#form').addEventListener('submit', submitForm);
$('#tabs').addEventListener('click', e => {
  const button = e.target.closest('button');
  if (!button) return;
  currentTab = button.dataset.tab;
  renderTabs();
  renderForm();
});

renderTabs();
renderForm();
