/* ============================================================
   auth.js — Login, Registro e Logout
   ============================================================ */

/**
 * Decodifica o payload do JWT (sem verificação de assinatura — só leitura).
 */
function parseJwt(token) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(base64));
  } catch {
    return {};
  }
}

// Migra a sessão persistente antiga uma única vez e remove os tokens de localStorage.
for (const key of ['mei_token', 'mei_role', 'mei_nome']) {
  const legacyValue = localStorage.getItem(key);
  if (!sessionStorage.getItem(key) && legacyValue) sessionStorage.setItem(key, legacyValue);
  localStorage.removeItem(key);
}

/**
 * Mantém os dados da sessão apenas enquanto a aba do navegador estiver aberta.
 */
function saveSession(tokenData) {
  sessionStorage.setItem('mei_token', tokenData.token);
  const payload = parseJwt(tokenData.token);
  // O Spring Security armazena roles em "authorities" ou "roles"
  const authorities = payload.authorities || payload.roles || payload.role || '';
  const roleStr = Array.isArray(authorities) ? authorities[0] : authorities;
  sessionStorage.setItem('mei_role', roleStr || '');
  sessionStorage.setItem('mei_nome', payload.nome || payload.sub || '');
}

function clearSession() {
  sessionStorage.removeItem('mei_token');
  sessionStorage.removeItem('mei_role');
  sessionStorage.removeItem('mei_nome');
}

/* ---- Login ---- */
async function handleLogin(event) {
  event.preventDefault();
  hideFieldError('login-error');
  setBtnLoading('btn-login', true);

  try {
    const tokenData = await api('POST', '/api/auth/login', {
      email: document.getElementById('login-email').value.trim(),
      senha: document.getElementById('login-senha').value,
    });
    saveSession(tokenData);
    window.location.href = 'dashboard.html';
  } catch (err) {
    showFieldError('login-error', err);
  } finally {
    setBtnLoading('btn-login', false);
  }
}

/* ---- Registro ---- */
async function handleRegister(event) {
  event.preventDefault();
  hideFieldError('register-error');

  const senha = document.getElementById('reg-senha').value;
  const confirmarSenha = document.getElementById('confirm-senha').value;
  if (senha !== confirmarSenha) {
    showFieldError('register-error', new Error('As senhas não coincidem. Tente novamente.'));
    return;
  }

  setBtnLoading('btn-register', true);

  try {
    const tokenData = await api('POST', '/api/auth/registrar', {
      nome:  document.getElementById('reg-nome').value.trim(),
      email: document.getElementById('reg-email').value.trim(),
      senha,
    });
    saveSession(tokenData);
    window.location.href = 'dashboard.html';
  } catch (err) {
    showFieldError('register-error', err);
  } finally {
    setBtnLoading('btn-register', false);
  }
}

/* ---- Logout ---- */
function handleLogout() {
  clearSession();
  window.location.href = 'index.html';
}
