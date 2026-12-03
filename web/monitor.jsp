<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page import="Login.User"%>
<%
/* Dashboard администрирования: реал-тайм наблюдение за модулями записи
   файлов в БД с установок (MdtWrite, WriteDataFiles, DBFWrite, MDTWrite_1,
   WriteFiles, MdbWrite), включая логи и ошибки.
   Опрос /api/admin/monitor каждые 5 секунд. Доступ: AccessLevel <= 1. */
%>
<%
    User lu = (User) session.getAttribute("loginuser");
    boolean isAdmin = (lu != null && lu.getAccessLevel() <= 1);
    if (!isAdmin) {
%>
<!DOCTYPE html>
<html lang="ru"><head><meta charset="utf-8"><title>НПК-2 — Монитор записи</title>
<meta http-equiv="refresh" content="0; URL=login.jsp"></head>
<body style="font-family:'Segoe UI',Arial,sans-serif;background:#f1f5f9">
<div style="max-width:600px;margin:80px auto;background:#fffbeb;border:1px solid #fcd34d;color:#92400e;padding:18px;border-radius:10px">
Требуется вход под учётной записью администратора (уровень доступа &le; 1).
Перенаправление на страницу входа…
</div></body></html>
<%
        return;
    }
%>
<html lang="ru">
<head>
<meta charset="utf-8">
<title>НПК-2 — Монитор записи файлов в БД</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
  body { font-family: 'Segoe UI', Arial, sans-serif; background:#0f172a; color:#e2e8f0; margin:0; }
  .wrap { max-width: 1300px; margin: 0 auto; padding: 20px; }
  h1 { font-size: 22px; margin: 0 0 4px; color:#fff; }
  .sub { color:#94a3b8; font-size: 13px; margin-bottom: 18px; }
  .nav { margin-bottom: 14px; font-size: 13px; }
  .nav a { color:#7dd3fc; text-decoration:none; margin-right: 14px; }
  .kpis { display:grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 16px; }
  .kpi { background:#1e293b; border:1px solid #334155; border-radius: 10px; padding: 14px; }
  .kpi .v { font-size: 26px; font-weight: 700; color:#fff; }
  .kpi .l { font-size: 11px; color:#94a3b8; margin-top: 3px; }
  .kpi.err .v { color:#f87171; }
  .kpi.ok .v { color:#4ade80; }
  .mods { display:grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 12px; margin-bottom: 16px; }
  .mod { background:#1e293b; border:1px solid #334155; border-radius: 10px; padding: 13px; }
  .mod .n { font-weight: 700; font-size: 14px; color:#fff; }
  .mod .row { display:flex; justify-content: space-between; font-size: 12px; color:#94a3b8; margin-top: 6px; }
  .mod .ok { color:#4ade80; } .mod .bad { color:#f87171; }
  .bar { height: 5px; background:#334155; border-radius: 3px; margin-top: 8px; overflow: hidden; }
  .bar div { height: 100%; background:#4ade80; }
  .grid2 { display:grid; grid-template-columns: 1fr 1fr; gap: 12px; }
  .panel { background:#1e293b; border:1px solid #334155; border-radius: 10px; padding: 13px; margin-bottom: 12px; }
  .panel h2 { font-size: 14px; margin: 0 0 10px; color:#e2e8f0; }
  table { width: 100%; border-collapse: collapse; font-size: 12px; }
  th { text-align: left; color:#94a3b8; border-bottom: 1px solid #334155; padding: 5px 8px; font-weight: 600; }
  td { border-bottom: 1px solid #1e293b; padding: 5px 8px; vertical-align: top; }
  .lv { display:inline-block; padding: 1px 8px; border-radius: 6px; font-size: 10px; font-weight: 700; }
  .lv.INFO { background:#164e63; color:#67e8f9; }
  .lv.WARN { background:#78350f; color:#fcd34d; }
  .lv.ERROR { background:#7f1d1d; color:#fca5a5; }
  .mono { font-family: Consolas, monospace; }
  .live { display:inline-block; width:9px; height:9px; border-radius: 50%; background:#4ade80; margin-right: 6px; animation: pulse 1.5s infinite; }
  @keyframes pulse { 0% {opacity: 1} 50% {opacity: .35} 100% {opacity: 1} }
  .ctr { font-size: 12px; color:#94a3b8; margin-bottom: 12px; }
  .ctr button { background:#334155; color:#e2e8f0; border:none; border-radius: 7px; padding: 6px 14px; font-size: 12px; cursor:pointer; }
  .scroll { max-height: 420px; overflow-y: auto; }
  .scroll::-webkit-scrollbar { width: 8px; }
  .scroll::-webkit-scrollbar-thumb { background:#334155; border-radius: 4px; }
</style>
</head>
<body>
<div class="wrap">
  <div class="nav">
    <a href="index.html">Портал НПК-2</a>
    <a href="filearchive.jsp">Файловый архив</a>
    <a href="docs.jsp">Документация</a>
    <a href="updates.jsp">История обновлений</a>
  </div>
  <h1><span class="live" id="liveDot"></span>Монитор записи файлов в БД</h1>
  <div class="sub">Реал-тайм наблюдение за модулями MdtWrite / WriteDataFiles (DBFWrite, MDTWrite_1) / WriteFiles / MdbWrite / FileArchive. Опрос каждые 5 секунд, события sync_monitor_events + ErrorLog + db_sync_log.</div>

  <div class="kpis">
    <div class="kpi"><div class="v" id="kTotal">0</div><div class="l">Событий всего</div></div>
    <div class="kpi err"><div class="v" id="kErrors">0</div><div class="l">Ошибок</div></div>
    <div class="kpi"><div class="v" id="kHour">0</div><div class="l">За последний час</div></div>
    <div class="kpi ok"><div class="v" id="kRows">0</div><div class="l">Строк записано в БД</div></div>
  </div>

  <div class="ctr">
    <button onclick="toggleAuto()" id="autoBtn">Пауза</button>
    <span style="margin-left:10px">обновлено: <span id="genAt">—</span></span>
  </div>

  <div class="mods" id="mods"></div>

  <div class="grid2">
    <div class="panel">
      <h2>Последние события записи</h2>
      <div class="scroll"><table><thead><tr><th>Время</th><th>Модуль</th><th>Уровень</th><th>Сообщение</th></tr></thead><tbody id="evBody"></tbody></table></div>
    </div>
    <div>
      <div class="panel">
        <h2>Ошибки</h2>
        <div class="scroll"><table><thead><tr><th>Время</th><th>Модуль</th><th>Сообщение</th></tr></thead><tbody id="erBody"></tbody></table></div>
      </div>
      <div class="panel">
        <h2>Лог синхронизации БД (db_sync_log)</h2>
        <div class="scroll"><table><thead><tr><th>Время</th><th>Сообщение</th></tr></thead><tbody id="syncBody"></tbody></table></div>
      </div>
    </div>
  </div>
</div>
<script>
var auto = true;
var timer = null;

function esc(s) {
  return String(s == null ? '' : s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

function refresh() {
  fetch('api/admin/monitor', { credentials: 'same-origin' })
    .then(function(r) { return r.json().then(function(d){ return {ok: r.ok, d: d}; }); })
    .then(function(res) {
      if (!res.ok) {
        document.getElementById('liveDot').style.background = '#f87171';
        return;
      }
      var d = res.d;
      document.getElementById('liveDot').style.background = '#4ade80';
      document.getElementById('genAt').textContent = d.generatedAt || '';
      var t = d.totals || {};
      document.getElementById('kTotal').textContent = t.total || 0;
      document.getElementById('kErrors').textContent = t.errors || 0;
      document.getElementById('kHour').textContent = t.lastHour || 0;
      document.getElementById('kRows').textContent = t.rowsAffected || 0;

      var mods = d.modules || [];
      var mh = '';
      for (var i = 0; i < mods.length; i++) {
        var m = mods[i];
        var errPct = m.total24h ? Math.round(100 * (m.errors24h || 0) / m.total24h) : 0;
        mh += '<div class="mod"><div class="n">' + esc(m.module) + '</div>' +
          '<div class="row"><span>событий за 24ч: <b>' + (m.total24h || 0) + '</b></span>' +
          '<span class="' + ((m.errors24h || 0) > 0 ? 'bad' : 'ok') + '">ошибок: ' + (m.errors24h || 0) + '</span></div>' +
          '<div class="row"><span>строк в БД: <b>' + (m.rowsAffected || 0) + '</b></span>' +
          '<span>' + esc(String(m.lastTime || '').slice(5, 16)) + '</span></div>' +
          '<div class="bar"><div style="width:' + (100 - errPct) + '%"></div></div></div>';
      }
      document.getElementById('mods').innerHTML = mods.length ? mh : '<div class="mod">Событий пока нет — модули записи ещё не запускались с момента создания таблицы sync_monitor_events.</div>';

      var ev = d.recent || [];
      var eh = '';
      for (var j = 0; j < ev.length; j++) {
        var e = ev[j];
        eh += '<tr><td class="mono">' + esc(String(e.createdAt || '').slice(5, 16)) + '</td>' +
          '<td>' + esc(e.module) + '</td>' +
          '<td><span class="lv ' + esc(e.level) + '">' + esc(e.level) + '</span></td>' +
          '<td>' + esc(e.message) + (e.filePath ? '<br><span class="mono" style="color:#64748b">' + esc(e.filePath) + '</span>' : '') + '</td></tr>';
      }
      document.getElementById('evBody').innerHTML = eh || '<tr><td colspan="4" style="color:#64748b">нет событий</td></tr>';

      var er = d.errors || [];
      var rh = '';
      for (var k = 0; k < er.length; k++) {
        var x = er[k];
        rh += '<tr><td class="mono">' + esc(String(x.createdAt || '').slice(5, 16)) + '</td>' +
          '<td>' + esc(x.module) + '</td>' +
          '<td>' + esc(x.message) + '</td></tr>';
      }
      document.getElementById('erBody').innerHTML = rh || '<tr><td colspan="3" style="color:#64748b">ошибок нет</td></tr>';

      var sl = d.dbSyncLog || [];
      var sh = '';
      for (var q = 0; q < sl.length; q++) {
        var s = sl[q];
        sh += '<tr><td class="mono">' + esc(String(s.time || '').slice(5, 16)) + '</td>' +
          '<td>' + esc(s.log) + (s.detail ? '<br><span style="color:#64748b">' + esc(String(s.detail).slice(0, 300)) + '</span>' : '') + '</td></tr>';
      }
      document.getElementById('syncBody').innerHTML = sh || '<tr><td colspan="2" style="color:#64748b">таблица db_sync_log пуста или отсутствует</td></tr>';
    })
    .catch(function() { document.getElementById('liveDot').style.background = '#f87171'; });
}

function toggleAuto() {
  auto = !auto;
  document.getElementById('autoBtn').textContent = auto ? 'Пауза' : 'Продолжить';
  if (auto) { timer = setInterval(refresh, 5000); } else { clearInterval(timer); }
}

timer = setInterval(refresh, 5000);
refresh();
</script>
</body>
</html>
