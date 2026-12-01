const API = '/api/v1/products';
const modal = new bootstrap.Modal(document.getElementById('productModal'));
const form = document.getElementById('productForm');
const $ = id => document.getElementById(id);

function esc(s) {
  const d = document.createElement('div');
  d.textContent = s == null ? '' : String(s);
  return d.innerHTML;
}

function showAlert(msg, type = 'success') {
  $('alertBox').innerHTML =
    `<div class="alert alert-${type} alert-dismissible fade show" role="alert">${esc(msg)}
     <button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>`;
  setTimeout(() => { $('alertBox').innerHTML = ''; }, 4000);
}

async function request(url, options) {
  const res = await fetch(url, options);
  if (!res.ok) {
    let msg = 'Request failed (' + res.status + ')';
    try { const e = await res.json(); if (e.message) msg = e.message; } catch (_) {}
    throw new Error(msg);
  }
  return res.status === 204 ? null : res.json();
}

function render(products, title) {
  $('tableTitle').textContent = title;
  const body = $('tableBody');
  if (!products.length) {
    body.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No products found.</td></tr>';
    return;
  }
  body.innerHTML = products.map((p, index) => `
    <tr>
      <td>${index + 1}</td>
      <td>${esc(p.productName)}</td>
      <td>${esc(p.category)}</td>
      <td class="text-end">${Number(p.price).toFixed(2)}</td>
      <td class="text-end">${p.quantity}</td>
      <td>${p.lowStock
          ? '<span class="badge bg-danger">Low stock</span>'
          : '<span class="badge bg-success">In stock</span>'}</td>
      <td class="text-end">
        <button class="btn btn-sm btn-outline-primary" onclick="editProduct(${p.productId})">Edit</button>
        <button class="btn btn-sm btn-outline-danger" onclick="deleteProduct(${p.productId})">Delete</button>
      </td>
    </tr>`).join('');
}

async function loadAll(sort = false) {
  try {
    const data = await request(API + (sort ? '?sortByQuantity=true' : ''));
    render(data, sort ? 'All products (lowest quantity first)' : 'All products');
  } catch (e) { showAlert(e.message, 'danger'); }
}

function openAdd() {
  form.reset();
  form.classList.remove('was-validated');
  $('productId').value = '';
  $('modalTitle').textContent = 'Add product';
  modal.show();
}

async function editProduct(id) {
  try {
    const p = await request(`${API}/${id}`);
    form.classList.remove('was-validated');
    $('productId').value = p.productId;
    $('productName').value = p.productName;
    $('category').value = p.category;
    $('price').value = p.price;
    $('quantity').value = p.quantity;
    $('modalTitle').textContent = 'Edit product';
    modal.show();
  } catch (e) { showAlert(e.message, 'danger'); }
}

async function deleteProduct(id) {
  if (!confirm('Delete product ' + id + '?')) return;
  try {
    await request(`${API}/${id}`, { method: 'DELETE' });
    showAlert('Product deleted.');
    loadAll();
  } catch (e) { showAlert(e.message, 'danger'); }
}

form.addEventListener('submit', async ev => {
  ev.preventDefault();
  form.classList.add('was-validated');
  if (!form.checkValidity()) return;

  const id = $('productId').value;
  const payload = {
    productName: $('productName').value.trim(),
    category: $('category').value.trim(),
    price: parseFloat($('price').value),
    quantity: parseInt($('quantity').value, 10)
  };
  try {
    await request(id ? `${API}/${id}` : API, {
      method: id ? 'PUT' : 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    modal.hide();
    showAlert(id ? 'Product updated.' : 'Product added.');
    loadAll();
  } catch (e) { showAlert(e.message, 'danger'); }
});

$('btnAdd').onclick = openAdd;
$('btnAll').onclick = () => loadAll();
$('btnSort').onclick = () => loadAll(true);

$('btnPrice').onclick = async () => {
  const v = $('minPrice').value;
  if (v === '') return showAlert('Enter a minimum price.', 'warning');
  try {
    render(await request(`${API}/reports/price?minPrice=${encodeURIComponent(v)}`), 'Products with price >= ' + v);
  } catch (e) { showAlert(e.message, 'danger'); }
};

$('btnCategory').onclick = async () => {
  const v = $('categoryFilter').value.trim();
  if (!v) return showAlert('Enter a category.', 'warning');
  try {
    render(await request(`${API}/reports/category?category=${encodeURIComponent(v)}`), 'Category: ' + v);
  } catch (e) { showAlert(e.message, 'danger'); }
};

$('btnTop').onclick = async () => {
  const v = $('limit').value;
  if (v === '' || Number(v) < 1) return showAlert('Enter a number of 1 or more.', 'warning');
  try {
    render(await request(`${API}/reports/top-stock?limit=${encodeURIComponent(v)}`), 'Top ' + v + ' by stock');
  } catch (e) { showAlert(e.message, 'danger'); }
};

loadAll();
