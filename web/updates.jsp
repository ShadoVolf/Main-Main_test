<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page import="Login.User"%>
<%
/* История обновлений портала и модулей (таблица update_history).
   Администратор (AccessLevel <= 1) может добавлять записи. */
%>
<%
    User lu = (User) session.getAttribute("loginuser");
    boolean isAdmin = (lu != null && lu.getAccessLevel() <= 1);
%>
<html lang="ru">
<head>
<meta charset="utf-8">
<title>НПК-2 — История обновлений</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
  body { font-family: 'Segoe UI', Arial, sans-serif; background:#f1f5f9; color:#0f172a; margin:0; }
  .wrap { max-width: 1000px; margin: 0 auto; padding: 20px; }
  h1 { font-size: 22px; margin: 0 0 4px; }
  .sub { color:#64748b; font-size: 13px; margin-bottom: 18px; }
  .nav { margin-bottom: 14px; font-size: 13px; }
  .nav a { color:#0369a1; text-decoration:none; margin-right: 14px; }
  .ver { display:inline-block; background:#0284c7; color:#fff; border-radius: 8px; padding: 3px 12px; font-size: 13px; font-weight: 600; }
  .card { background:#fff; border:1px solid #e2e8f0; border-radius: 10px; padding: 14px; margin-bottom: 16px; }
  .item { border-bottom: 1px solid #eef2f6; padding: 12px 4px; }
  .item:last-child { border-bottom: none; }
  .ih { display:flex; align-items:center; gap: 10px; flex-wrap: wrap; }
  .vb { background:#e0f2fe; color:#0369a1; font-family: Consolas, monospace; font-weight: 600; font-size: 12px; padding: 2px 10px; border-radius: 8px; }
  .mb { background:#dcfce7; color:#166534; font-size: 11px; padding: 2px 8px; border-radius: 8px; }
  .dt { color:#64748b; font-size: 12px; }
  .ttl { font-weight: 600; font-size: 14px; margin-top: 6px; }
  .desc { font-size: 13px; color:#334155; margin-top: 4px; white-space: pre-line; }
  label { display:block; font-size: 11px; color:#64748b; margin: 8px 0 3px; }
  input, textarea { width: 100%; box-sizing: border-box; font-size: 13px; padding: 8px 10px; border-radius: 7px; border: 1px solid #cbd5e1; font-family: inherit; }
  button.primary { background:#0284c7; border:none; color:#fff; padding: 9px 18px; border-radius: 7px; font-size: 13px; cursor:pointer; margin-top: 12px; }
  button.primary:hover { background:#0369a1; }
  .err { color:#dc2626; font-size: 13px; margin-top: 8px; }
  .ok { color:#16a34a; font-size: 13px; margin-top: 8px; }
  .login-note { background:#fffbeb; border:1px solid #fcd34d; color:#92400e; font-size: 13px; padding: 10px 14px; border-radius: 8px; }
</style>
</head>
<body>
<div class="wrap">
  <div class="nav">
    <a href="index.html">Портал НПК-2</a>
    <a href="filearchive.jsp">Файловый архив</a>
    <a href="docs.jsp">Документация</a>
    <a href="monitor.jsp">Монитор записи</a>
  </div>
  <h1>История обновлений <span class="ver" id="curVer">…</span></h1>
  <div class="sub">Версии портала и модулей НПК-2 (таблица update_history).<%= isAdmin ? " Вы вошли как администратор — доступна форма добавления." : "" %></div>

  <% if (isAdmin) { %>
  <div class="card">
    <b style="font-size:14px">Добавить запись об обновлении</b>
    <div style="display:grid; grid-template-columns: 1fr 1fr; gap: 12px;">
      <div><label>Версия (например 1.9.9)</label><input id="nvVer" placeholder="1.9.9"></div>
      <div><label>Дата (ДД.ММ.ГГГГ или пусто — сегодня)</label><input id="nvDate" placeholder="03.12.2026"></div>
      <div><label>Модуль</label><input id="nvModule" placeholder="Портал НПК-2 / SpecEditor / Монитор…"></div>
      <div><label>Заголовок</label><input id="nvTitle" placeholder="Что обновлено"></div>
    </div>
    <label>Описание изменений</label>
    <textarea id="nvDesc" rows="4" placeholder="Подробное описание изменений"></textarea>
    <button class="primary" onclick="addUpdate()">Добавить запись</button>
    <div class="err" id="addErr"></div>
    <div class="ok" id="addOk"></div>
  </div>
  <% } else { %>
  <div class="login-note">Для добавления записей войдите в систему под учётной записью администратора.</div>
  <% } %>

  <div class="card" id="list"><div style="color:#94a3b8;text-align:center;padding:30px">Загрузка…</div></div>
</div>
<script>
function esc(s) {
  return String(s || '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

function load() {
  fetch('api/updates').then(function(r){ return r.json(); }).then(function(d) {
    document.getElementById('curVer').textContent = 'v' + (d.currentVersion || '?') + ' от ' + (d.currentDate || '');
    var items = d.items || [];
    var box = document.getElementById('list');
    if (!items.length) { box.innerHTML = '<div style="color:#94a3b8;text-align:center;padding:30px">Записей пока нет</div>'; return; }
    var html = '';
    for (var i = 0; i < items.length; i++) {
      var it = items[i];
      html += '<div class="item">' +
        '<div class="ih"><span class="vb">v' + esc(it.version) + '</span>' +
        '<span class="mb">' + esc(it.module) + '</span>' +
        '<span class="dt">' + esc(it.releaseDate || String(it.createdAt || '').slice(0, 10)) + '</span>' +
        (it.author ? '<span class="dt">автор: ' + esc(it.author) + '</span>' : '') + '</div>' +
        '<div class="ttl">' + esc(it.title) + '</div>' +
        (it.description ? '<div class="desc">' + esc(it.description) + '</div>' : '') +
        '</div>';
    }
    box.innerHTML = html;
  }).catch(function(e) {
    document.getElementById('list').innerHTML = '<div class="err">Ошибка загрузки: ' + esc(String(e)) + '</div>';
  });
}

function addUpdate() {
  document.getElementById('addErr').textContent = '';
  document.getElementById('addOk').textContent = '';
  var body = JSON.stringify({
    version: document.getElementById('nvVer').value,
    releaseDate: document.getElementById('nvDate').value,
    module: document.getElementById('nvModule').value,
    title: document.getElementById('nvTitle').value,
    description: document.getElementById('nvDesc').value
  });
  fetch('api/updates', { method: 'POST', headers: {'Content-Type':'application/json'}, body: body, credentials: 'same-origin' })
    .then(function(r){ return r.json().then(function(d){ return {ok: r.ok, d: d}; }); })
    .then(function(res) {
      if (!res.ok) { document.getElementById('addErr').textContent = res.d.error || 'Ошибка добавления'; return; }
      document.getElementById('addOk').textContent = 'Запись добавлена';
      document.getElementById('nvVer').value = '';
      document.getElementById('nvTitle').value = '';
      document.getElementById('nvDesc').value = '';
      load();
    })
    .catch(function(e) { document.getElementById('addErr').textContent = String(e); });
}

load();
</script>
</body>
</html>
