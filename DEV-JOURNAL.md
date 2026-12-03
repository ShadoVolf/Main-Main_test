# DEV-JOURNAL — Main-NetBeans-Unified / Main-Main_test

## Проект
- Java web-приложение НПК-2 (Tomcat 8.5, servlets). Исходники: `src\java`, фронт (React SPA): `web\assets`.
- Сборка: Ant из NetBeans 8.2 (`D:\Program Files\NetBeans 8.2\extide\ant\bin\ant.bat`), цель `dist` → `dist\Main.war`.
  JAVA_HOME = `C:\Program Files\Eclipse Adoptium\jdk-17.0.8.101-hotspot`.
- БД (MariaDB): host `MES1:3306`, БД `coordinator` / `control`, user `xampp`. Драйвер `org.mariadb.jdbc.Driver`.
  Константы — `src\java\servlets\Options\NPK2ServerConstants.java`. Соединение с `characterEncoding=cp1251`.

## Текущая задача: редактор спецификаций
Исходная логика (эталон): `C:\Users\dima\PycharmProjects\DashBoard\SpecEditor` (Python, constants.py/logic.py/ui.py).
Целевой проект: `D:\Documents\GitHub\Main-NetBeans-Unified\Main-Main_test` (Java).

### Что было сломано (найдено 03.12.2026)
1. `SpecEditorService.specTable()` искал `specification`→`spc_main`→`spc`. `spc_main` — ДРУГАЯ схема, и она ПУСТАЯ (0 строк), реальные данные в `specification` (4692 строки). Портал читал пустую таблицу.
2. `handleSaveSpecification` сравнивал `cols.contains("name")` в нижнем регистре, а `getTableColumns` отдаёт `Name` → условие никогда не истинно, ничего не писалось.
3. `querySpecifications` строила `params` из несуществующих колонок `spc_main` (Fmin/FLmin и т.п.).
4. Запросы `spc_map_table` падали: `Use`, `Max`, `Min` — зарезервированные слова, нужны бэктики.

### Что сделано
- `PortalUtil.coerceValue`: пустая строка в char/varchar/text → `"no"` (как в Python); нечисло в float/decimal → `null` (а не 0.0).
- `SpecEditorService` переписан под реальную `specification`:
  - Динамические поля: `{column,label,section,type,value}` по фактическим колонкам; BIT→"1"/"0"; "no"→пусто.
  - Метки/секции (`COLUMN_META`) покрывают main/nu_params/tch_params/extra/rt/sphere/quality/corrections/tolerances/spur/phase/options/print.
  - `listSpecs`, `loadSpec`, `saveSpec` (пишет только изменённое + журнал), `createSpec` (копия по copyFrom, без ID), `deleteSpec`→корзина, `normsFor` (spc_map_table с бэктиками, флаги BIT=1), `lookups`.
- `PortalApiServlet`: маршруты `GET /specifications/{id}`, `/specifications/lookups`, `/specifications/{id}/norms`; переписаны `handleGetSpecifications`, `handleSaveSpecification`; добавлен `handleCreateSpecification`; `querySpecifications()` переписан под `specification` (для PSI-аналитики, params из норм).

### Проверка
- Полная сборка `ant dist` — BUILD SUCCESSFUL, `dist\Main.war`.
- JDBC-тест против живой coordinator: список 500, loadSpec 392 поля, 13 секций, normsFor 9 норм, saveSpec+откат, createSpec(копия)+deleteSpec, справочники (resonatortypes 106, korpus 15, profiles 220, tu 91, modes 6, print 74) — все OK.

## Следующие шаги (если понадобится)
- Проверить в браузере живой SpecEditorView (SPA) — чекбоксы BIT шлют "1"/"0"/true; фронт ожидает fields[] (контракт обновлён).
- Возможно: кириллица в data через cp1251 — если появятся кракозябры, перевести Connect на UTF-8 (ВЛИЯЕТ НА ВЕСЬ ПРОЕКТ — согласовать).
