/* ============================================================
   faturamento.js — Relatório de Faturamento MEI
   ============================================================ */

function initFaturamento() {
  // Pré-seleciona o mês atual
  const now = new Date();
  const selAno = document.getElementById('fat-ano');
  const selMes = document.getElementById('fat-mes');
  if (selAno) selAno.value = now.getFullYear();
  if (selMes) selMes.value = now.getMonth() + 1;
}

async function carregarFaturamento() {
  const ano = document.getElementById('fat-ano').value;
  const mes = document.getElementById('fat-mes').value;

  if (!ano) { showToast('Selecione o ano', 'info'); return; }

  const empty = document.getElementById('fat-empty');
  const result = document.getElementById('fat-resultado');
  empty.classList.add('hidden');
  result.classList.add('hidden');

  const path = mes ? `/api/vendas/faturamento?ano=${ano}&mes=${mes}` : `/api/vendas/faturamento?ano=${ano}`;

  try {
    const data = await api('GET', path);
    renderFaturamento(data);
    result.classList.remove('hidden');
  } catch (err) {
    showToast(formatApiError(err), 'error');
    empty.classList.remove('hidden');
  }
}

function renderFaturamento(data) {
  // Cards
  document.getElementById('fat-total').textContent  = moeda(data.faturamentoTotal || 0);
  document.getElementById('fat-qtd').textContent    = data.quantidadeVendas ?? '0';
  document.getElementById('fat-ticket').textContent = moeda(data.ticketMedio || 0);

  // Teto MEI
  const limite    = Number(data.limiteAnualMEI || 0);
  const percent   = Number(data.percentualAtingidoMEI || 0);
  const fat       = Number(data.faturamentoTotal || 0);
  const restante  = Math.max(0, limite - fat);

  document.getElementById('fat-limite-label').textContent  = `Limite anual: ${moeda(limite)}`;
  document.getElementById('fat-percent-label').textContent = `${percent.toFixed(1)}% utilizado`;
  document.getElementById('fat-restante-label').textContent = `Restante: ${moeda(restante)}`;

  const bar = document.getElementById('fat-progress-bar');
  const pct = Math.min(percent, 100);
  bar.style.width = pct + '%';
  bar.classList.remove('warn', 'danger');
  if (pct >= 90)     bar.classList.add('danger');
  else if (pct >= 70) bar.classList.add('warn');

  // Alerta
  const alerta = document.getElementById('fat-alerta');
  alerta.classList.toggle('hidden', pct < 70);
  if (pct >= 90) {
    alerta.innerHTML = '<i class="fa-solid fa-triangle-exclamation" aria-hidden="true"></i> Atenção: você atingiu ' + pct.toFixed(1) + '% do limite anual do MEI! Considere orientação contábil.';
  } else if (pct >= 70) {
    alerta.innerHTML = '<i class="fa-solid fa-triangle-exclamation" aria-hidden="true"></i> Você utilizou ' + pct.toFixed(1) + '% do limite anual do MEI. Fique atento ao faturamento.';
  }
}
