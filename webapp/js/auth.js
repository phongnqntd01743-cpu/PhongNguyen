/* PCForge - Đăng ký / Đăng nhập / Tài khoản
 * Tài khoản và phiên đăng nhập lưu trong LocalStorage (chỉ phục vụ học kiểm thử, KHÔNG dùng cho hệ thống thật:
 * mật khẩu đang lưu dạng văn bản thuần). Các id phần tử là "hợp đồng" với Page Object của Selenium, không đổi tùy tiện. */
var USERS_KEY = "pcforge_users";
var SESSION_KEY = "pcforge_session";
var EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function getUsers() {
  try { return JSON.parse(localStorage.getItem(USERS_KEY)) || []; } catch (e) { return []; }
}
function saveUsers(list) { localStorage.setItem(USERS_KEY, JSON.stringify(list)); }
function getSession() {
  try { return JSON.parse(localStorage.getItem(SESSION_KEY)); } catch (e) { return null; }
}
function setText(id, text) { var el = document.getElementById(id); if (el) el.textContent = text || ""; }
function showMsg(id, text, type) {
  var el = document.getElementById(id);
  if (!el) return;
  el.textContent = text || "";
  el.className = "auth-msg" + (type ? " " + type : "");
}

/* ---------- Đăng ký ---------- */
function validateRegister(name, email, pass, confirm) {
  var errors = {};
  if (!name) errors.errName = "Họ tên không được để trống.";
  else if (name.length < 2) errors.errName = "Họ tên phải có ít nhất 2 ký tự.";
  if (!email) errors.errEmail = "Email không được để trống.";
  else if (!EMAIL_RE.test(email)) errors.errEmail = "Email không hợp lệ.";
  if (!pass) errors.errPassword = "Mật khẩu không được để trống.";
  else if (pass.length < 6) errors.errPassword = "Mật khẩu phải có ít nhất 6 ký tự.";
  if (pass && confirm !== pass) errors.errConfirm = "Mật khẩu xác nhận không khớp.";
  return errors;
}

function handleRegister(ev) {
  ev.preventDefault();
  var name = document.getElementById("regFullName").value.trim();
  var email = document.getElementById("regEmail").value.trim().toLowerCase();
  var pass = document.getElementById("regPassword").value;
  var confirm = document.getElementById("regConfirm").value;
  ["errName", "errEmail", "errPassword", "errConfirm"].forEach(function (id) { setText(id, ""); });
  showMsg("regMessage", "", "");
  var errors = validateRegister(name, email, pass, confirm);
  var keys = Object.keys(errors);
  if (keys.length) { keys.forEach(function (k) { setText(k, errors[k]); }); return; }
  var users = getUsers();
  if (users.some(function (u) { return u.email === email; })) {
    showMsg("regMessage", "Email đã được đăng ký.", "err");
    return;
  }
  users.push({ name: name, email: email, password: pass });
  saveUsers(users);
  window.location.href = "login.html?registered=1";
}

/* ---------- Đăng nhập ---------- */
function handleLogin(ev) {
  ev.preventDefault();
  var email = document.getElementById("loginEmail").value.trim().toLowerCase();
  var pass = document.getElementById("loginPassword").value;
  showMsg("loginMessage", "", "");
  if (!email || !pass) { showMsg("loginMessage", "Vui lòng nhập email và mật khẩu.", "err"); return; }
  var user = getUsers().filter(function (u) { return u.email === email && u.password === pass; })[0];
  if (!user) { showMsg("loginMessage", "Email hoặc mật khẩu không đúng.", "err"); return; }
  localStorage.setItem(SESSION_KEY, JSON.stringify({ name: user.name, email: user.email }));
  window.location.href = "account.html";
}

function logout() {
  localStorage.removeItem(SESSION_KEY);
  window.location.href = "login.html";
}

/* ---------- Khởi tạo từng trang ---------- */
document.addEventListener("DOMContentLoaded", function () {
  var reg = document.getElementById("registerForm");
  if (reg) reg.addEventListener("submit", handleRegister);

  var login = document.getElementById("loginForm");
  if (login) {
    login.addEventListener("submit", handleLogin);
    if (location.search.indexOf("registered=1") !== -1) {
      showMsg("loginNotice", "Đăng ký thành công! Vui lòng đăng nhập.", "ok");
    }
  }

  var account = document.getElementById("accountPage");
  if (account) {
    var s = getSession();
    if (!s) { window.location.href = "login.html"; return; }
    setText("welcomeUser", "Xin chào, " + s.name);
    setText("profileName", s.name);
    setText("profileEmail", s.email);
    document.getElementById("btnLogout").addEventListener("click", logout);
  }

  /* Icon tài khoản trên header: chưa đăng nhập -> login.html, đã đăng nhập -> account.html */
  var btn = document.querySelector(".account-btn");
  if (btn) {
    var sess = getSession();
    btn.setAttribute("href", sess ? "account.html" : "login.html");
    btn.setAttribute("title", sess ? "Tài khoản: " + sess.name : "Đăng nhập");
  }
});
