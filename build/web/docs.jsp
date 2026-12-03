<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<%
/* Документация портала (таблица documentation).
   Теги: portal — документация модулей портала НПК-2,
   dashboard — документация DashBoard_New (доступна для чтения). */
%>
<html lang="ru">
<head>
<meta charset="utf-8">
<title>НПК-2 — Документация</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
  body { font-family: 'Segoe UI', Arial, sans-serif; background:#f1f5f9; color:#0f172a; margin:0; }
  .wrap { max-width: 1200px; margin: 0 auto; padding: 20px; }
  h1 { font-size: 22px; margin: 0 0 4px; }
  .sub { color:#64748b; font-size: 13px; margin-bottom: 18px; }
  .nav { margin-bottom: 14px; font-size: 13px; }
  .nav a { color:#0369a1; text-decoration:none; margin-right: 14px; }
  .cols { display: grid; grid-template-columns: 320px 1fr; gap: 16px; align-items: start; }
  .card { background:#fff; border:1px solid #e2e8f0; border-radius: 10px; padding: 14px; }
  .tabs { display:flex; gap: 6px; margin-bottom: 12px; }
  .tab { padding: 6px 12px; border-radius: 7px; border: 1px solid #cbd5e1; background:#fff; font-size: 13px; cursor:pointer; }
  .tab.active { background:#0284c7; color:#fff; border-color:#0284c7; }
  input.search { width: 100%; box-sizing: border-box; font-size: 13px; padding: 8px 10px; border-radius: 7px; border: 1px solid #cbd5e1; margin-bottom: 10px; }
  .item { padding: 9px 10px; border-radius: 8px; cursor:pointer; border: 1px solid transparent; }
  .item:hover { background:#f0f9ff; }
  .item.active { background:#e0f2fe; border-color:#7dd3fc; }
  .item .t { font-size: 13px; font-weight: 600; }
  .item .s { font-size: 11px; color:#64748b; margin-top: 2px; }
  .sect { font-size: 11px; text-transform: uppercase; letter-spacing: .5px; color:#94a3b8; margin: 12px 0 4px; }
  .content { font-size: 14px; line-height: 1.65; }
  .content h1, .content h2 { font-size: 18px; border-bottom: 1px solid #e2e8f0; padding-bottom: 6px; }
  .content pre { background:#0f172a; color:#e2e8f0; padding: 12px; border-radius: 8px; overflow-x: auto; font-size: 12px; }
  .content code { background:#f1f5f9; padding: 1px 5px; border-radius: 4px; font-size: 13px; }
  .content pre code { background: none; padding: 0; }
  .badge { display:inline-block; font-size: 10px; padding: 2px 8px; border-radius: 10px; margin-left: 6px; vertical-align: middle; }
  .badge.portal { background:#e0f2fe; color:#0369a1; }
  .badge.dashboard { background:#fef3c7; color:#92400e; }
  .empty { color:#94a3b8; text-align:center; padding: 40px 0; font-size: 14px; }
</style>
</head>
<body>
<div class="wrap">
  <div class="nav">
    <a href="index.html">Портал НПК-2</a>
    <a href="filearchive.jsp">Файловый архив</a>
    <a href="updates.jsp">История обновлений</a>
    <a href="monitor.jsp">Монитор записи</a>
  </div>
  <h1>Документация</h1>
  <div class="sub">Статьи модулей портала НПК-2 (тег «portal») и документация DashBoard_New (тег «dashboard»). Таблица documentation с колонкой Tag.</div>

  <div class="cols">
    <div class="card">
      <div class="tabs">
        <button class="tab active" data-tag="" onclick="setTag('', this)">Все</button>
        <button class="tab" data-tag="portal" onclick="setTag('portal', this)">Портал</button>
        <button class="tab" data-tag="dashboard" onclick="setTag('dashboard', this)">DashBoard_New</button>
      </div>
      <input class="search" id="q" placeholder="Поиск по статьям…" oninput="onSearch()">
      <div id="list"><div class="empty">Загрузка…</div></div>
    </div>
    <div class="card">
      <div id="article"><div class="empty">Выберите статью слева</div></div>
    </div>
  </div>
</div>
<script>
var tag = '';
var items = [];
var searchTimer = null;

function setTag(t, btn) {
  tag = t;
  var tabs = document.querySelectorAll('.tab');
  for (var i = 0; i < tabs.length; i++) tabs[i].className = 'tab';
  btn.className = 'tab active';
  loadList();
}

function onSearch() {
  if (searchTimer) clearTimeout(searchTimer);
  searchTimer = setTimeout(loadList, 350);
}

function esc(s) {
  return String(s || '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

/* Мини-рендер Markdown: заголовки, код, списки, жирный/курсив */
function md(s) {
  var lines = String(s || '').split('\n');
  var out = [], inCode = false, codeBuf = [], inList = false;
  for (var i = 0; i < lines.length; i++) {
    var ln = lines[i];
    if (ln.trim().slice(0,3) === '```') {
      if (inCode) { out.push('<pre><code>' + esc(codeBuf.join('\n')) + '</code></pre>'); codeBuf = []; inCode = false; }
      else { flushList(); inCode = true; }
      continue;
    }
    if (inCode) { codeBuf.push(ln); continue; }
    function flushList(){ if (inList) { out.push('</ul>'); inList = false; } }
    var h = ln.match(/^(\#{1,3})\s+(.*)$/);
    if (h) { flushList(); out.push('<h' + h[1].length + '>' + inline(h[2]) + '</h' + h[1].length + '>'); continue; }
    if (/^\s*[-*]\s+/.test(ln) || /^\s*\d+\.\s+/.test(ln)) {
      if (!inList) { out.push('<ul>'); inList = true; }
      out.push('<li>' + inline(ln.replace(/^\s*([-*]|\d+\.)\s+/, '')) + '</li>');
      continue;
    }
    flushList();
    if (ln.trim() === '') { out.push('<br>'); continue; }
    out.push('<p>' + inline(ln) + '</p>');
  }
  function flushList2(){ if (inList) { out.push('</ul>'); inList = false; } }
  if (inList) out.push('</ul>');
  if (inCode && codeBuf.length) out.push('<pre><code>' + esc(codeBuf.join('\n')) + '</code></pre>');
  function inline(t) {
    t = esc(t);
    t = t.replace(/\*\*([^*]+)\*\*/g, '<b>$1</b>');
    t = t.replace(/`([^`]+)`/g, '<code>$1</code>');
    t = t.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2">$1</a>');
    return t;
  }
  return out.join('\n');
}

function loadList() {
  var q = document.getElementById('q').value;
  fetch('api/docs' + (tag || q ? '?' : '') + (tag ? 'tag=' + tag + '&' : '') + (q ? 'search=' + encodeURIComponent(q) : ''))
    .then(function(r){ return r.json(); })
    .then(function(d) {
      items = d.items || [];
      var list = document.getElementById('list');
      if (!items.length) { list.innerHTML = '<div class="empty">Статьи не найдены</div>'; return; }
      var html = '', lastSection = null;
      for (var i = 0; i < items.length; i++) {
        var it = items[i];
        if (it.section !== lastSection) {
          html += '<div class="sect">' + esc(it.section) + '</div>';
          lastSection = it.section;
        }
        html += '<div class="item" data-id="' + it.id + '" onclick="openDoc(' + it.id + ')">' +
          '<div class="t">' + esc(it.title) +
          '<span class="badge ' + esc(it.tag) + '">' + (it.tag === 'dashboard' ? 'DashBoard' : 'Портал') + '</span></div>' +
          '<div class="s">обновлено: ' + esc(String(it.updatedAt || '').slice(0, 16)) + '</div></div>';
      }
      list.innerHTML = html;
    })
    .catch(function(e) { document.getElementById('list').innerHTML = '<div class="empty">Ошибка: ' + esc(String(e)) + '</div>'; });
}

function openDoc(id) {
  fetch('api/docs/' + id).then(function(r){ return r.json(); }).then(function(d) {
    var els = document.querySelectorAll('.item');
    for (var i = 0; i < els.length; i++) {
      els[i].className = els[i].getAttribute('data-id') == String(id) ? 'item active' : 'item';
    }
    document.getElementById('article').innerHTML =
      '<div style="font-size:11px;color:#94a3b8;margin-bottom:6px">' + esc(d.section) +
      ' · slug: ' + esc(d.slug) + ' · обновлено: ' + esc(String(d.updatedAt || '').slice(0, 16)) + '</div>' +
      '<div class="content">' + md(d.content) + '</div>';
    window.scrollTo(0, 0);
  }).catch(function(e) { document.getElementById('article').innerHTML = '<div class="empty">Ошибка: ' + esc(String(e)) + '</div>'; });
}

loadList();
</script>
</body>
</html>
