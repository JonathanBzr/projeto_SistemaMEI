/* ============================================================
   itens.js — CRUD de Produtos
   ============================================================ */

let _todosItens = [];

/* ---- Carregar lista ---- */
async function loadItens() {
  const wrap = document.getElementById('itens-list');
  wrap.innerHTML = '<div class="loading-state">Carregando produtos...</div>';

  try {
    _todosItens = await api('GET', '/api/itens');
    renderItens(_todosItens);
  } catch (err) {
    wrap.innerHTML = `<div class="empty-state"><span><i class="fa-solid fa-triangle-exclamation" aria-hidden="true"></i></span><p>${formatApiError(err)}</p></div>`;
  }
}

function renderItens(lista) {
  const wrap = document.getElementById('itens-list');
  const isMei = sessionStorage.getItem('mei_role') === 'ROLE_MEI';

  if (!lista.length) {
    wrap.innerHTML = '<div class="empty-state"><span><i class="fa-solid fa-box-open" aria-hidden="true"></i></span><p>Nenhum produto cadastrado</p></div>';
    return;
  }

  const rows = lista.map(item => `
    <tr>
      <td><strong>${escHtml(item.nome)}</strong></td>
      <td><code>${escHtml(item.sku)}</code></td>
      <td>${moeda(item.precoVenda)}</td>
      <td>${moeda(item.custo)}</td>
      <td>
        <span class="${item.qtdEstoque === 0 ? 'badge badge-danger' : item.qtdEstoque < 5 ? 'badge badge-warning' : 'badge badge-success'}">
          ${item.qtdEstoque} un.
        </span>
      </td>
      ${isMei ? `
      <td>
        <div class="actions">
          <button class="btn btn-outline" style="padding:.35rem .65rem;font-size:.8rem"
            onclick="openItemModal(${JSON.stringify(item).replace(/"/g, '&quot;')})"><i class="fa-solid fa-pen-to-square" aria-hidden="true"></i> Editar</button>
          <button class="btn btn-danger" style="padding:.35rem .65rem;font-size:.8rem"
            onclick="desativarItem(${item.id}, '${escHtml(item.nome)}')"><i class="fa-solid fa-trash-can" aria-hidden="true"></i> Desativar</button>
        </div>
      </td>` : '<td></td>'}
    </tr>
  `).join('');

  wrap.innerHTML = `
    <table class="data-table">
      <thead>
        <tr>
          <th>Nome</th><th>SKU</th><th>Preço de venda</th><th>Custo</th><th>Estoque</th>
          ${isMei ? '<th>Ações</th>' : '<th></th>'}
        </tr>
      </thead>
      <tbody>${rows}</tbody>
    </table>`;
}

function filterItens(query) {
  const q = query.toLowerCase();
  const filtrado = _todosItens.filter(i =>
    i.nome.toLowerCase().includes(q) || i.sku.toLowerCase().includes(q)
  );
  renderItens(filtrado);
}

/* ---- Modal de criação / edição ---- */
function openItemModal(item = null) {
  document.getElementById('modal-item-title').textContent = item ? 'Editar produto' : 'Novo produto';
  document.getElementById('item-id').value       = item?.id ?? '';
  document.getElementById('item-nome').value     = item?.nome ?? '';
  document.getElementById('item-sku').value      = item?.sku ?? '';
  document.getElementById('item-estoque').value  = item?.qtdEstoque ?? '';
  document.getElementById('item-preco').value    = item?.precoVenda ?? '';
  document.getElementById('item-custo').value    = item?.custo ?? '';
  hideFieldError('item-error');
  openModal('modal-item');
}

async function submitItem(event) {
  event.preventDefault();
  hideFieldError('item-error');

  const id    = document.getElementById('item-id').value;
  const body  = {
    nome:        document.getElementById('item-nome').value.trim(),
    sku:         document.getElementById('item-sku').value.trim(),
    qtdEstoque:  parseInt(document.getElementById('item-estoque').value, 10),
    precoVenda:  parseFloat(document.getElementById('item-preco').value),
    custo:       parseFloat(document.getElementById('item-custo').value),
  };

  const btn = document.getElementById('btn-save-item');
  btn.disabled = true; btn.textContent = 'Salvando...';

  try {
    if (id) {
      await api('PUT', `/api/itens/${id}`, body);
      showToast('Produto atualizado com sucesso!');
    } else {
      await api('POST', '/api/itens', body);
      showToast('Produto cadastrado com sucesso!');
    }
    closeModal('modal-item');
    await loadItens();
  } catch (err) {
    showFieldError('item-error', err);
  } finally {
    btn.disabled = false; btn.textContent = 'Salvar';
  }
}

async function desativarItem(id, nome) {
  if (!confirm(`Desativar "${nome}"?\n\nO produto não aparecerá mais nas listagens, mas o histórico de vendas será preservado.`)) return;
  try {
    await api('DELETE', `/api/itens/${id}`);
    showToast(`"${nome}" desativado.`, 'info');
    await loadItens();
  } catch (err) {
    showToast(formatApiError(err), 'error');
  }
}

/* ---- Utilitário de escape HTML ---- */
function escHtml(str) {
  return String(str ?? '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}
