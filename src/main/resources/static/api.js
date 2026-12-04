/* ============================================================
   api.js — Cliente HTTP centralizado para o Sistema MEI
   ============================================================ */

const BASE_URL = window.location.port === '8080' ? '' : 'http://localhost:8080';

/**
 * Realiza uma chamada HTTP à API do Sistema MEI.
 * @param {string} method  - GET | POST | PUT | DELETE
 * @param {string} path    - Ex: '/api/itens'
 * @param {object} [body]  - Payload JSON (opcional)
 * @param {boolean} [plain] - true para aceitar text/plain (recibo)
 * @returns {Promise<any>}
 */
async function api(method, path, body = null, plain = false) {
  const headers = { 'Content-Type': 'application/json' };

  const token = sessionStorage.getItem('mei_token');
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const opts = { method, headers };
  if (body) opts.body = JSON.stringify(body);

  const res = await fetch(BASE_URL + path, opts);

  // Sem conteúdo (ex: DELETE 204)
  if (res.status === 204) return null;

  if (res.status === 401) {
    clearSession();
    window.location.assign(`${BASE_URL}/index.html`);
    throw new ApiError(401, 'Sua sessão expirou. Faça login novamente.');
  }

  if (res.status === 403) {
    const message = 'Acesso negado. Você não tem permissão para esta ação.';
    window.alert(message);
    throw new ApiError(403, message);
  }

  // Recibo retorna text/plain
  if (plain) {
    if (!res.ok) throw new ApiError(res.status, 'Erro ao buscar recibo');
    return await res.text();
  }

  const data = await res.json().catch(() => null);

  if (!res.ok) {
    // Usa a mensagem padronizada ErroResposta do backend
    const msg = data?.mensagem || data?.erro || 'Erro inesperado';
    const detalhes = data?.detalhes || null;
    throw new ApiError(res.status, msg, detalhes);
  }

  return data;
}

class ApiError extends Error {
  constructor(status, message, detalhes = null) {
    super(message);
    this.status = status;
    this.detalhes = detalhes;
  }
}

/**
 * Formata mensagem de erro para exibição.
 * Se houver detalhes (validação), lista cada um.
 */
function formatApiError(err) {
  if (err instanceof ApiError && err.detalhes?.length) {
    return err.detalhes
      .map((detalhe) => typeof detalhe === 'string'
        ? detalhe
        : `${detalhe.campo}: ${detalhe.mensagem}`)
      .join('\n');
  }
  return err.message || 'Erro inesperado. Tente novamente.';
}

/**
 * Exibe mensagem de erro num elemento de alerta.
 */
function showFieldError(elementId, err) {
  const el = document.getElementById(elementId);
  if (!el) return;
  el.textContent = formatApiError(err);
  el.classList.remove('hidden');
}

function hideFieldError(elementId) {
  const el = document.getElementById(elementId);
  if (el) el.classList.add('hidden');
}

/**
 * Ativa/desativa estado de loading num botão.
 */
function setBtnLoading(btnId, loading) {
  const btn = document.getElementById(btnId);
  if (!btn) return;
  const text    = btn.querySelector('.btn-text');
  const spinner = btn.querySelector('.btn-spinner');
  btn.disabled  = loading;
  if (text)    text.classList.toggle('hidden', loading);
  if (spinner) spinner.classList.toggle('hidden', !loading);
}
