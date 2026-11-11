/* ============================================================
   clientes.js — CRUD de Clientes
   ============================================================ */

let _todosClientes = [];

/* ---- Carregar lista ---- */
async function loadClientes() {
  const wrap = document.getElementById('clientes-list');
  wrap.innerHTML = '<div class="loading-state">Carregando clientes...</div>';

  try {
    _todosClientes = await api('GET', '/api/clientes');
    renderClientes(_todosClientes);
  } catch (err) {
    wrap.innerHTML = `<div class="empty-state"><span><i class="fa-solid fa-triangle-exclamation" aria-hidden="true"></i></span><p>${formatApiError(err)}</p></div>`;
  }
}

function renderClientes(lista) {
  const wrap = document.getElementById('clientes-list');

  if (!lista.length) {
    wrap.innerHTML = '<div class="empty-state"><span><i class="fa-solid fa-user-group" aria-hidden="true"></i></span><p>Nenhum cliente cadastrado</p></div>';
    return;
  }

  const rows = lista.map(c => `
    <tr>
      <td><strong>${escHtml(c.nome)}</strong></td>
      <td>${escHtml(formatDoc(c.cpfCnpj))}</td>
      <td>${escHtml(c.telefone || '—')}</td>
      <td>${escHtml(c.email || '—')}</td>
      <td>
        <button class="btn btn-outline" style="padding:.35rem .65rem;font-size:.8rem"
          onclick="verCliente(${c.id})"><i class="fa-solid fa-eye" aria-hidden="true"></i> Ver</button>
      </td>
    </tr>
  `).join('');

  wrap.innerHTML = `
    <table class="data-table">
      <thead>
        <tr>
          <th>Nome</th><th>CPF / CNPJ</th><th>Telefone</th><th>E-mail</th><th>Ações</th>
        </tr>
      </thead>
      <tbody>${rows}</tbody>
    </table>`;
}

function filterClientes(query) {
  const q = query.toLowerCase();
  const filtrado = _todosClientes.filter(c =>
    c.nome.toLowerCase().includes(q) ||
    (c.cpfCnpj || '').includes(q) ||
    (c.email || '').toLowerCase().includes(q)
  );
  renderClientes(filtrado);
}

async function verCliente(id) {
  try {
    const c = await api('GET', `/api/clientes/${id}`);
    alert(`Cliente: ${c.nome}\nDoc: ${formatDoc(c.cpfCnpj)}\nTelefone: ${c.telefone || '—'}\nE-mail: ${c.email || '—'}`);
  } catch (err) {
    showToast(formatApiError(err), 'error');
  }
}

/* ---- Modal criação ---- */
function openClienteModal() {
  document.getElementById('cliente-nome').value     = '';
  document.getElementById('cliente-cpfcnpj').value  = '';
  document.getElementById('cliente-telefone').value = '';
  document.getElementById('cliente-email').value    = '';
  hideFieldError('cliente-error');
  openModal('modal-cliente');
}

async function submitCliente(event) {
  event.preventDefault();
  hideFieldError('cliente-error');

  // Remove qualquer formatação, mantém só dígitos
  const cpfCnpj = document.getElementById('cliente-cpfcnpj').value.replace(/\D/g, '');

  const body = {
    nome:      document.getElementById('cliente-nome').value.trim(),
    cpfCnpj,
    telefone:  document.getElementById('cliente-telefone').value.trim() || null,
    email:     document.getElementById('cliente-email').value.trim() || null,
  };

  try {
    await api('POST', '/api/clientes', body);
    showToast('Cliente cadastrado com sucesso!');
    closeModal('modal-cliente');
    await loadClientes();
  } catch (err) {
    showFieldError('cliente-error', err);
  }
}

/* ---- Formatação de documento ---- */
function formatDoc(doc) {
  if (!doc) return '—';
  const d = doc.replace(/\D/g, '');
  if (d.length === 11) return d.replace(/(\d{3})(\d{3})(\d{3})(\d{2})/, '$1.$2.$3-$4');
  if (d.length === 14) return d.replace(/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/, '$1.$2.$3/$4-$5');
  return doc;
}
