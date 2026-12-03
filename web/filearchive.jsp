<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<%
/* Файловый архив установок — восстановленная страница старого сервера.
   Логика фильтров как в servlets/archive (Год -> Месяц -> Дата -> Установка,
   постранично по 200 записей), скачивание файлов через /api/files/archive/{id}/download. */
%>
<html lang="ru">
<head>
<meta charset="utf-8">
<title>НПК-2 — Файловый архив установок</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
  body { font-family: 'Segoe UI', Arial, sans-serif; background:#f1f5f9; color:#0f172a; margin:0; }
  .wrap { max-width: 1200px; margin: 0 auto; padding: 20px; }
  h1 { font-size: 22px; margin: 0 0 4px; }
  .sub { color:#64748b; font-size: 13px; margin-bottom: 18px; }
  .nav { margin-bottom: 14px; font-size: 13px; }
  .nav a { color:#0369a1; text-decoration:none; margin-right: 14px; }
  .card { background:#fff; border:1px solid #e2e8f0; border-radius: 10px; padding: 14px; margin-bottom: 16px; }
  .filters { display: flex; flex-wrap: wrap; gap: 10px; align-items: end; }
  .filters label { display:block; font-size: 11px; color:#64748b; margin-bottom: 3px; }
  select, button, input { font-size: 13px; padding: 7px 10px; border-radius: 7px; border: 1px solid #cbd5e1; background:#fff; }
  button.primary { background:#0284c7; border-color:#0284c7; color:#fff; cursor:pointer; }
  button.primary:hover { background:#0369a1; }
  table { width: 100%; border-collapse: collapse; font-size: 13px; }
  th { text-align: left; background:#f8fafc; border-bottom: 2px solid #e2e8f0; padding: 8px 10px; font-size: 12px; color:#475569; }
  td { border-bottom: 1px solid #eef2f6; padding: 7px 10px; }
  tr:hover td { background:#f0f9ff; }
  .dl { display:inline-block; padding: 4px 10px; border-radius: 6px; background:#16a34a; color:#fff; text-decoration:none; font-size: 12px; cursor:pointer; border:none; }
  .dl.disabled { background:#cbd5e1; cursor: default; }
  .pager { display:flex; gap: 8px; align-items:center; margin-top: 12px; font-size: 13px; }
  .stats { font-size: 12px; color:#64748b; }
  .err { color:#dc2626; font-size: 13px; margin-top: 10px; }
  .mono { font-family: Consolas, monospace; font-size: 12px; }
</style>
</head>
<body>
<div class="wrap">
  <div class="nav">
    <a href="index.html">Портал НПК-2</a>
    <a href="docs.jsp">Документация</a>
    <a href="updates.jsp">История обновлений</a>
    <a href="monitor.jsp">Монитор записи</a>
  </div>
  <h1>Файловый архив установок</h1>
  <div class="sub">Таблица archive_files: ZIP-архивы измерений с установок. Фильтры Год / Месяц / Дата / Установка, 200 записей на страницу. Скачивание напрямую с архива установок.</div>

  <div class="card">
    <div class="filters">
      <div><label>Год</label><select id="fYear"><option value="">Все</option></select></div>
      <div><label>Месяц</label><select id="fMonth"><option value="">Все</option></select></div>
      <div><label>Дата</label><select id="fDate"><option value="">Все</option></select></div>
      <div><label>Установка</label><select id="fMachine"><option value="">Все</option></select></div>
      <div><button class="primary" onclick="loadPage(1)">Применить</button></div>
      <span class="stats" id="stats"></span>
    </div>
  </div>

  <div class="card">
    <table id="tbl">
      <thead><tr>
        <th>ID</th><th>Файл</th><th>Установка</th><th>Дата</th><th>Размер</th><th>MD5</th><th>Путь</th><th></th>
      </tr></thead>
      <tbody></tbody>
    </table>
    <div class="pager">
      <button onclick="loadPage(page-1)" id="prevBtn">&larr; Назад</button>
      <span id="pageInfo"></span>
      <button onclick="loadPage(page+1)" id="nextBtn">Вперёд &rarr;</button>
      <span class="err" id="err"></span>
    </div>
  </div>
</div>
<script>
var page = 1;
var MONTHS = ['01','02','03','04','05','06','07','08','09','10','11','12'];

function qs(params) {
  var parts = [];
  for (var k in params) { if (params[k]) parts.push(k + '=' + encodeURIComponent(params[k])); }
  return parts.length ? '?' + parts.join('&') : '';
}

function loadOptions() {
  fetch('api/files/archive/options').then(function(r){ return r.json(); }).then(function(d) {
    var years = d.years || [];
    for (var i = 0; i < years.length; i++) {
      document.getElementById('fYear').insertAdjacentHTML('beforeend', '<option>' + years[i] + '</option>');
    }
    for (var j = 0; j < MONTHS.length; j++) {
      document.getElementById('fMonth').insertAdjacentHTML('beforeend', '<option>' + MONTHS[j] + '</option>');
    }
    var m = d.machines || [];
    for (var k = 0; k < m.length; k++) {
      document.getElementById('fMachine').insertAdjacentHTML('beforeend', '<option>' + m[k] + '</option>');
    }
    var s = d.stats || {};
    document.getElementById('stats').textContent =
      'Всего файлов: ' + (s.total || 0) + ' · Установок: ' + (s.machines || 0) +
      (s.lastDater ? ' · Последняя запись: ' + s.lastDater : '');
  }).catch(function(e) { document.getElementById('err').textContent = 'Ошибка загрузки фильтров: ' + e; });
}

function loadDates() {
  var sel = document.getElementById('fDate');
  sel.innerHTML = '<option value="">Все</option>';
  var y = document.getElementById('fYear').value;
  var mo = document.getElementById('fMonth').value;
  if (!y) return;
  var url = 'api/files/archive' + qs({year: y, month: mo, page: 1});
  fetch(url).then(function(r){ return r.json(); }).then(function(d) {
    var rows = d.rows || [];
    var seen = {};
    for (var i = 0; i < rows.length; i++) {
      var dt = rows[i].date;
      if (dt && !seen[dt]) { seen[dt] = 1; sel.insertAdjacentHTML('beforeend', '<option>' + dt + '</option>'); }
    }
  }).catch(function(){});
}

function loadPage(p) {
  if (p < 1) p = 1;
  page = p;
  document.getElementById('err').textContent = '';
  var url = 'api/files/archive' + qs({
    year: document.getElementById('fYear').value,
    month: document.getElementById('fMonth').value,
    date: document.getElementById('fDate').value,
    machine: document.getElementById('fMachine').value,
    page: page
  });
  fetch(url).then(function(r){ return r.json(); }).then(function(d) {
    if (d.error) { document.getElementById('err').textContent = d.error; }
    var tb = document.querySelector('#tbl tbody');
    tb.innerHTML = '';
    var rows = d.rows || [];
    for (var i = 0; i < rows.length; i++) {
      var r = rows[i];
      var btn = r.downloadable
        ? '<button class="dl" onclick="download(' + r.id + ',\'' + (r.name || '').replace(/'/g, '') + '\')">Скачать</button>'
        : '<span class="dl disabled" title="Файл не найден на сервере">Недоступен</span>';
      tb.insertAdjacentHTML('beforeend',
        '<tr><td>' + r.id + '</td>' +
        '<td class="mono">' + (r.name || '') + '</td>' +
        '<td>' + (r.machine || '') + '</td>' +
        '<td>' + (r.date || '') + ' ' + (r.dater || '') + '</td>' +
        '<td>' + (r.size || '') + '</td>' +
        '<td class="mono">' + (r.md5 || '') + '</td>' +
        '<td class="mono">' + (r.path || '') + '</td>' +
        '<td>' + btn + '</td></tr>');
    }
    if (!rows.length) {
      tb.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#94a3b8">Нет записей по фильтру</td></tr>';
    }
    var pages = d.pages || 0;
    document.getElementById('pageInfo').textContent = 'Страница ' + (d.page || page) + ' из ' + pages +
      ' · записей: ' + (d.total || 0);
    document.getElementById('prevBtn').disabled = page <= 1;
    document.getElementById('nextBtn').disabled = page >= pages;
  }).catch(function(e) { document.getElementById('err').textContent = 'Ошибка загрузки: ' + e; });
}

function download(id, name) {
  var a = document.createElement('a');
  a.href = 'api/files/archive/' + id + '/download';
  a.download = name || 'archive.zip';
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
}

document.getElementById('fYear').addEventListener('change', loadDates);
document.getElementById('fMonth').addEventListener('change', loadDates);
loadOptions();
loadPage(1);
</script>
</body>
</html>
