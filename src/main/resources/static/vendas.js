/* ============================================================
   vendas.js — PDV (Frente de Caixa) + Histórico de Vendas
   ============================================================ */

/* ===================== PDV ===================== */

let _pdvItens      = [];   // todos os itens disponíveis
let _pdvClientes   = [];   // todos os clientes
let _cart          = [];   // [ { item, quantidade } ]
let _clienteSel    = null; // cliente selecionado
let _pdvInitialized = false;

async function initPdv(forceRefresh = false) {
  if (_pdvInitialized && !forceRefresh) { renderPdvGrid(_pdvItens); return; }
  _pdvInitialized = true;

  document.getElementById('pdv-product-grid').innerHTML =
    '<div class="loading-state">Carregando produtos...</div>';

  try {
    _pdvItens = await api('GET', '/api/itens');
    const query = document.getElementById('pdv-grid-search').value;
    if (query) filterPdvGrid(query);
    else renderPdvGrid(_pdvItens);
  } catch (err) {
    document.getElementById('pdv-product-grid').innerHTML =
      `<div class="empty-state"><span><i class="fa-solid fa-triangle-exclamation" aria-hidden="true"></i></span><p>${formatApiError(err)}</p></div>`;
  }
}

async function sincronizarProdutos(event) {
  event.preventDefault();
  const button = document.getElementById('btn-sync-products');
  const icon = document.getElementById('sync-products-icon');
  button.disabled = true;
  icon.classList.add('spin');

  try {
    await initPdv(true);
  } finally {
    button.disabled = false;
    icon.classList.remove('spin');
  }
}

/* ---- Grade de produtos ---- */
function renderPdvGrid(lista) {
  const grid = document.getElementById('pdv-product-grid');
  if (!lista.length) {
    grid.innerHTML = '<div class="empty-state"><span><i class="fa-solid fa-box-open" aria-hidden="true"></i></span><p>Nenhum produto disponível</p></div>';
    return;
  }
  grid.innerHTML = lista.map(item => `
    <div class="pdv-product-card ${item.qtdEstoque === 0 ? 'esgotado' : ''}"
         onclick="${item.qtdEstoque > 0 ? `addToCart(${item.id})` : 'void(0)'}">
      <span class="pdv-product-name">${escHtml(item.nome)}</span>
      <span class="pdv-product-sku">${escHtml(item.sku)}</span>
      <span class="pdv-product-price">${moeda(item.precoVenda)}</span>
      <span class="pdv-product-stock ${item.qtdEstoque === 0 ? 'zero' : item.qtdEstoque < 5 ? 'low' : ''}">
        ${item.qtdEstoque === 0 ? 'Sem estoque' : `Estoque: ${item.qtdEstoque}`}
      </span>
    </div>
  `).join('');
}

function filterPdvGrid(query) {
  const q = query.toLowerCase();
  const filtrado = _pdvItens.filter(i =>
    i.nome.toLowerCase().includes(q) || i.sku.toLowerCase().includes(q)
  );
  renderPdvGrid(filtrado);
}

/* ---- Busca de itens na caixa de texto ---- */
let _pdvItemSearchTimeout;
function searchItensPdv(val) {
  clearTimeout(_pdvItemSearchTimeout);
  const dd = document.getElementById('pdv-item-dropdown');
  if (!val.trim()) { dd.classList.add('hidden'); return; }

  _pdvItemSearchTimeout = setTimeout(() => {
    const q = val.toLowerCase();
    const res = _pdvItens.filter(i =>
      (i.nome.toLowerCase().includes(q) || i.sku.toLowerCase().includes(q)) &&
      i.qtdEstoque > 0
    ).slice(0, 8);

    if (!res.length) {
      dd.innerHTML = '<div class="search-dropdown-item" style="color:var(--text-muted)">Nenhum resultado</div>';
    } else {
      dd.innerHTML = res.map(i => `
        <div class="search-dropdown-item" onclick="addToCart(${i.id}); closeDropdown('pdv-item-dropdown'); document.getElementById('pdv-item-search').value='';">
          <strong>${escHtml(i.nome)}</strong>
          <small>${escHtml(i.sku)} · ${moeda(i.precoVenda)} · Estoque: ${i.qtdEstoque}</small>
        </div>
      `).join('');
    }
    dd.classList.remove('hidden');
  }, 220);
}

/* ---- Busca de clientes ---- */
let _pdvClienteSearchTimeout;
let _pdvClienteSearchId = 0;

function searchClientesPdv(val) {
  clearTimeout(_pdvClienteSearchTimeout);
  const dd = document.getElementById('pdv-cliente-dropdown');
  const searchId = ++_pdvClienteSearchId;
  const query = val.trim().toLocaleLowerCase('pt-BR');

  if (!query) {
    dd.classList.add('hidden');
    return;
  }

  _clienteSel = null;
  document.getElementById('pdv-cliente-id').value = '';
  document.getElementById('pdv-cliente-selected').classList.add('hidden');
  dd.innerHTML = '<div class="search-dropdown-item">Buscando clientes...</div>';
  dd.classList.remove('hidden');

  _pdvClienteSearchTimeout = setTimeout(async () => {
    try {
      _pdvClientes = await api('GET', '/api/clientes');
      if (searchId !== _pdvClienteSearchId) return;

      const cpfQuery = query.replace(/\D/g, '');
      const res = _pdvClientes.filter(cliente => {
        const nomeMatches = (cliente.nome || '').toLocaleLowerCase('pt-BR').includes(query);
        const cpf = (cliente.cpfCnpj || '').replace(/\D/g, '');
        return nomeMatches || (cpfQuery.length > 0 && cpf.includes(cpfQuery));
      }).slice(0, 6);

      if (!res.length) {
        dd.innerHTML = '<div class="search-dropdown-item" style="color:var(--text-muted)">Nenhum resultado</div>';
      } else {
        dd.innerHTML = res.map(cliente => `
          <div class="search-dropdown-item" onclick="selectClientePdv(${cliente.id})">
            <strong>${escHtml(cliente.nome)}</strong>
            <small>${formatDoc(cliente.cpfCnpj)}</small>
          </div>
        `).join('');
      }
    } catch (error) {
      if (searchId !== _pdvClienteSearchId) return;
      dd.innerHTML = `<div class="search-dropdown-item" style="color:var(--text-muted)">${escHtml(formatApiError(error))}</div>`;
    }
  }, 250);
}

function selectClientePdv(id) {
  const cliente = _pdvClientes.find(candidate => candidate.id === id);
  if (!cliente) return;

  clearTimeout(_pdvClienteSearchTimeout);
  _pdvClienteSearchId++;
  _clienteSel = cliente.id;
  document.getElementById('pdv-cliente-id').value = cliente.id;
  document.getElementById('pdv-cliente-nome').textContent = cliente.nome;
  document.getElementById('pdv-cliente-selected').classList.remove('hidden');
  document.getElementById('pdv-cliente-search').value = '';
  closeDropdown('pdv-cliente-dropdown');
}

function clearClientePdv() {
  clearTimeout(_pdvClienteSearchTimeout);
  _pdvClienteSearchId++;
  _clienteSel = null;
  document.getElementById('pdv-cliente-id').value = '';
  document.getElementById('pdv-cliente-selected').classList.add('hidden');
  document.getElementById('pdv-cliente-search').value = '';
}

function closeDropdown(id) {
  document.getElementById(id).classList.add('hidden');
}

// Fecha dropdowns ao clicar fora
document.addEventListener('click', (e) => {
  ['pdv-item-dropdown', 'pdv-cliente-dropdown'].forEach(id => {
    const dd = document.getElementById(id);
    if (dd && !dd.parentElement.contains(e.target)) dd.classList.add('hidden');
  });
});

/* ---- Carrinho ---- */
function addToCart(itemId) {
  const item = _pdvItens.find(i => i.id === itemId);
  if (!item || item.qtdEstoque <= 0) return;

  const existing = _cart.find(c => c.item.id === itemId);
  if (existing) {
    if (existing.quantidade < item.qtdEstoque) {
      existing.quantidade++;
    } else {
      showToast(`Estoque máximo: ${item.qtdEstoque} unidades`, 'info');
      return;
    }
  } else {
    _cart.push({ item, quantidade: 1 });
  }
  renderCart();
}

function updateCartQty(itemId, newQty) {
  const entry = _cart.find(c => c.item.id === itemId);
  if (!entry) return;
  const qty = parseInt(newQty, 10);
  if (isNaN(qty) || qty < 1) { removeFromCart(itemId); return; }
  if (qty > entry.item.qtdEstoque) {
    showToast(`Estoque disponível: ${entry.item.qtdEstoque}`, 'info');
    renderCart();
    return;
  }
  entry.quantidade = qty;
  renderCart();
}

function removeFromCart(itemId) {
  _cart = _cart.filter(c => c.item.id !== itemId);
  renderCart();
}

function renderCart() {
  const empty  = document.getElementById('cart-empty');
  const table  = document.getElementById('cart-table');
  const tbody  = document.getElementById('cart-body');
  const totalEl = document.getElementById('cart-total');
  const btnFin = document.getElementById('btn-finalizar-venda');

  if (_cart.length === 0) {
    empty.classList.remove('hidden');
    table.classList.add('hidden');
    totalEl.textContent = 'R$ 0,00';
    btnFin.disabled = true;
    return;
  }

  empty.classList.add('hidden');
  table.classList.remove('hidden');

  let total = 0;
  tbody.innerHTML = _cart.map(entry => {
    const sub = entry.quantidade * entry.item.precoVenda;
    total += sub;
    return `
      <tr>
        <td>${escHtml(entry.item.nome)}</td>
        <td>
          <input class="cart-qty-input" type="number" min="1" max="${entry.item.qtdEstoque}"
            value="${entry.quantidade}"
            onchange="updateCartQty(${entry.item.id}, this.value)" />
        </td>
        <td>${moeda(entry.item.precoVenda)}</td>
        <td>${moeda(sub)}</td>
        <td><button class="btn-remove-cart" onclick="removeFromCart(${entry.item.id})" aria-label="Remover produto"><i class="fa-solid fa-trash-can" aria-hidden="true"></i></button></td>
      </tr>`;
  }).join('');

  totalEl.textContent = moeda(total);
  btnFin.disabled = false;
}

/* ---- Finalizar venda ---- */
let _totalPagamento = 0;

function finalizarVenda() {
  if (_cart.length === 0) return;

  _totalPagamento = _cart.reduce((total, entry) =>
    total + entry.quantidade * Math.round(entry.item.precoVenda * 100), 0
  ) / 100;
  document.getElementById('pagamento-total-valor').textContent = moeda(_totalPagamento);
  document.querySelectorAll('input[name="forma-pagamento"]').forEach(input => {
    input.checked = false;
  });
  document.getElementById('valor-pago').value = '';
  document.getElementById('pagamento-dinheiro').classList.add('hidden');
  document.getElementById('pagamento-troco-valor').textContent = moeda(0);
  document.getElementById('pagamento-troco-valor').parentElement.classList.remove('insuficiente');
  document.getElementById('btn-confirmar-pagamento').disabled = true;
  const modal = document.getElementById('modal-pagamento');
  modal.classList.remove('hidden');
  modal.setAttribute('aria-hidden', 'false');
}

function selecionarFormaPagamento() {
  const formaPagamento = document.querySelector('input[name="forma-pagamento"]:checked')?.value;
  const campoDinheiro = document.getElementById('pagamento-dinheiro');
  const valorPago = document.getElementById('valor-pago');
  const troco = document.getElementById('pagamento-troco-valor');
  const confirmar = document.getElementById('btn-confirmar-pagamento');

  campoDinheiro.classList.toggle('hidden', formaPagamento !== 'DINHEIRO');
  troco.textContent = moeda(0);
  troco.parentElement.classList.remove('insuficiente');
  confirmar.disabled = !formaPagamento;
  if (formaPagamento === 'DINHEIRO') {
    valorPago.value = '';
    atualizarTroco();
    valorPago.focus();
  }
}

function atualizarTroco() {
  const valorPago = Number(document.getElementById('valor-pago').value);
  const troco = document.getElementById('pagamento-troco-valor');
  const confirmar = document.getElementById('btn-confirmar-pagamento');
  const suficiente = Number.isFinite(valorPago) &&
    Math.round(valorPago * 100) >= Math.round(_totalPagamento * 100);

  if (!document.getElementById('valor-pago').value || !suficiente) {
    troco.textContent = 'Valor insuficiente';
    troco.parentElement.classList.add('insuficiente');
    confirmar.disabled = true;
    return;
  }

  troco.textContent = moeda(
    (Math.round(valorPago * 100) - Math.round(_totalPagamento * 100)) / 100
  );
  troco.parentElement.classList.remove('insuficiente');
  confirmar.disabled = false;
}

function cancelarPagamento() {
  const modal = document.getElementById('modal-pagamento');
  if (document.getElementById('btn-confirmar-pagamento').dataset.processando === 'true') return;
  modal.classList.add('hidden');
  modal.setAttribute('aria-hidden', 'true');
}

async function confirmarPagamento() {
  if (_cart.length === 0) return;
  const formaPagamento = document.querySelector('input[name="forma-pagamento"]:checked')?.value;
  if (!formaPagamento) return;

  const btn = document.getElementById('btn-confirmar-pagamento');
  if (formaPagamento === 'DINHEIRO' &&
      Math.round(Number(document.getElementById('valor-pago').value) * 100) <
        Math.round(_totalPagamento * 100)) return;

  btn.disabled = true;
  btn.dataset.processando = 'true';
  btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin" aria-hidden="true"></i> Processando...';
  const body = {
    clienteId: document.getElementById('pdv-cliente-id').value
      ? Number(document.getElementById('pdv-cliente-id').value)
      : null,
    formaPagamento,
    itens: _cart.map(c => ({ itemId: c.item.id, quantidade: c.quantidade })),
  };

  try {
    const venda = await api('POST', '/api/vendas', body);
    btn.dataset.processando = 'false';
    cancelarPagamento();
    _cart = [];
    _clienteSel = null;
    _pdvInitialized = false; // força recarregar estoque
    clearClientePdv();
    renderCart();
    showToast(`Venda #${venda.id} registrada! Total: ${moeda(venda.valorTotal)}`, 'success');
    // Recarrega itens para atualizar estoque na grade
    initPdv();
  } catch (err) {
    showToast(formatApiError(err), 'error');
  } finally {
    btn.dataset.processando = 'false';
    btn.innerHTML = '<i class="fa-solid fa-circle-check" aria-hidden="true"></i> Confirmar Pagamento';
    btn.disabled = formaPagamento === 'DINHEIRO'
      ? Math.round(Number(document.getElementById('valor-pago').value) * 100) <
        Math.round(_totalPagamento * 100)
      : false;
  }
}

document.getElementById('valor-pago').addEventListener('input', atualizarTroco);

/* ===================== HISTÓRICO DE VENDAS ===================== */

let _todasVendas = [];
let _vendaAtual  = null;

async function loadVendas() {
  const wrap = document.getElementById('vendas-list');
  wrap.innerHTML = '<div class="loading-state">Carregando vendas...</div>';

  try {
    const role = sessionStorage.getItem('mei_role');
    const endpoint = role === 'ROLE_MEI' ? '/api/vendas' : '/api/vendas/minhas';
    _todasVendas = await api('GET', endpoint);
    applyVendasFilter();
  } catch (err) {
    wrap.innerHTML = `<div class="empty-state"><span><i class="fa-solid fa-triangle-exclamation" aria-hidden="true"></i></span><p>${formatApiError(err)}</p></div>`;
  }
}

function applyVendasFilter() {
  const status = document.getElementById('vendas-filter-status')?.value || '';
  const filtrado = status
    ? _todasVendas.filter(v => v.status === status)
    : _todasVendas;
  renderVendas(filtrado);
}

function renderVendas(lista) {
  const wrap = document.getElementById('vendas-list');
  if (!lista.length) {
    wrap.innerHTML = '<div class="empty-state"><span><i class="fa-solid fa-receipt" aria-hidden="true"></i></span><p>Nenhuma venda encontrada</p></div>';
    return;
  }

  // Ordena mais recentes primeiro
  const sorted = [...lista].sort((a, b) => new Date(b.dataHora) - new Date(a.dataHora));

  wrap.innerHTML = sorted.map(v => {
    const data = new Date(v.dataHora).toLocaleString('pt-BR');
    const badge = v.status === 'REALIZADA'
      ? '<span class="badge badge-success">Realizada</span>'
      : '<span class="badge badge-danger">Cancelada</span>';
    return `
      <div class="venda-card ${v.status === 'CANCELADA' ? 'cancelada' : ''}" onclick="abrirDetalheVenda(${v.id})">
        <div class="venda-info">
          <div class="venda-id">Venda #${v.id}</div>
          <div class="venda-meta">${data} · ${escHtml(v.nomeCliente || 'Cliente não identificado')}</div>
        </div>
        ${badge}
        <span class="venda-total">${moeda(v.valorTotal)}</span>
      </div>`;
  }).join('');
}

async function abrirDetalheVenda(id) {
  const venda = _todasVendas.find(v => v.id === id);
  if (!venda) return;
  _vendaAtual = venda;

  document.getElementById('modal-venda-id').textContent = `#${venda.id}`;

  const data = new Date(venda.dataHora).toLocaleString('pt-BR');
  const badge = venda.status === 'REALIZADA'
    ? '<span class="badge badge-success">Realizada</span>'
    : '<span class="badge badge-danger">Cancelada</span>';

  const itensRows = (venda.itens || []).map(i => `
    <tr>
      <td>${escHtml(i.nomeItem)}</td>
      <td style="text-align:center">${i.quantidade}</td>
      <td>${moeda(i.precoVendido)}</td>
      <td>${moeda(i.subTotal)}</td>
    </tr>`).join('');

  document.getElementById('modal-venda-body').innerHTML = `
    <div class="venda-detalhe-header">
      <div class="venda-detalhe-info">
        <span>Data / Hora <strong>${data}</strong></span>
        <span>Cliente <strong>${escHtml(venda.nomeCliente || '—')}</strong></span>
        <span>Status ${badge}</span>
      </div>
    </div>
    <table class="itens-detalhe-table">
      <thead><tr><th>Produto</th><th>Qtd</th><th>Preço unit.</th><th>Subtotal</th></tr></thead>
      <tbody>${itensRows}</tbody>
    </table>
    <div class="itens-detalhe-total">Total: ${moeda(venda.valorTotal)}</div>`;

  // Apenas o MEI pode cancelar vendas.
  const btnCancelar = document.getElementById('btn-cancelar-venda');
  const isMei = sessionStorage.getItem('mei_role') === 'ROLE_MEI';
  btnCancelar.classList.toggle('hidden', !isMei || venda.status !== 'REALIZADA');

  openModal('modal-venda-detalhe');
}

async function cancelarVendaAtual() {
  if (!_vendaAtual) return;
  if (sessionStorage.getItem('mei_role') !== 'ROLE_MEI') return;
  if (!window.confirm(`Cancelar a Venda #${_vendaAtual.id}?\n\nO estoque dos produtos será restaurado automaticamente.`)) return;

  try {
    const atualizada = await api('PUT', `/api/vendas/${_vendaAtual.id}/cancelar`);
    // Atualiza na lista local
    const idx = _todasVendas.findIndex(v => v.id === _vendaAtual.id);
    if (idx >= 0) _todasVendas[idx] = atualizada;
    closeModal('modal-venda-detalhe');
    applyVendasFilter();
    showToast(`Venda #${atualizada.id} cancelada. Estoque restaurado.`, 'info');
  } catch (err) {
    showToast(formatApiError(err), 'error');
  }
}

async function verReciboAtual() {
  if (!_vendaAtual) return;
  try {
    const texto = await api('GET', `/api/vendas/${_vendaAtual.id}/recibo`, null, true);
    document.getElementById('recibo-content').textContent = texto;
    openModal('modal-recibo');
  } catch (err) {
    showToast(formatApiError(err), 'error');
  }
}

function printRecibo() {
  const conteudo = document.getElementById('recibo-content').textContent;
  const win = window.open('', '_blank', 'width=400,height=600');
  win.document.write(`<html><head><title>Recibo</title>
    <style>body{font-family:monospace;font-size:13px;padding:20px;white-space:pre-wrap}</style>
    </head><body>${escHtml(conteudo)}</body></html>`);
  win.document.close();
  win.focus();
  win.print();
  win.close();
}
