package servlets.portal;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Тесты модуля документации (таблица documentation с тегами portal/dashboard),
 * истории обновлений, монитора записи и файлового архива.
 */
public class PortalServicesTest {

    // ==================== DocsService ====================

    @Test
    public void testNormalizeSlugTransliteration() {
        // латиница и цифры сохраняются, кириллица схлопывается в дефисы
        Assert.assertEquals(DocsService.normalizeSlug("Spec Editor v2"), "spec-editor-v2");
        Assert.assertEquals(DocsService.normalizeSlug("  SLUG-2024  "), "slug-2024");
    }

    @Test
    public void testNormalizeSlugNeverEmpty() {
        // кириллица без латиницы и мусор -> fallback doc-<timestamp>
        Assert.assertTrue(DocsService.normalizeSlug("###").startsWith("doc-"));
        Assert.assertTrue(DocsService.normalizeSlug("Редактор спецификаций").startsWith("doc-"));
        Assert.assertTrue(DocsService.normalizeSlug(null).startsWith("doc-"));
        Assert.assertTrue(DocsService.normalizeSlug("").startsWith("doc-"));
    }

    @Test
    public void testNormalizeSlugLengthCap() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            sb.append('a');
        }
        Assert.assertTrue(DocsService.normalizeSlug(sb.toString()).length() <= 150);
    }

    @Test
    public void testSeedArticlesCoverAllModules() {
        // 6 статей портала + 3 DashBoard_New
        int portal = 0;
        int dashboard = 0;
        for (String[] a : DocsService.SEED_ARTICLES) {
            Assert.assertEquals(a.length, 5);
            if (DocsService.TAG_PORTAL.equals(a[0])) {
                portal++;
            } else if (DocsService.TAG_DASHBOARD.equals(a[0])) {
                dashboard++;
            } else {
                Assert.fail("Неизвестный тег статьи: " + a[0]);
            }
        }
        Assert.assertTrue(portal >= 6, "Ожидалось минимум 6 статей портала");
        Assert.assertTrue(dashboard >= 3, "Ожидалось минимум 3 статьи DashBoard_New");
    }

    // ==================== UpdateHistoryService ====================

    @Test
    public void testVersionValidation() {
        Assert.assertTrue(UpdateHistoryService.isValidVersion("1.9.8"));
        Assert.assertTrue(UpdateHistoryService.isValidVersion("2.0"));
        Assert.assertTrue(UpdateHistoryService.isValidVersion("1.9.7-beta"));
        Assert.assertFalse(UpdateHistoryService.isValidVersion("abc"));
        Assert.assertFalse(UpdateHistoryService.isValidVersion(""));
        Assert.assertFalse(UpdateHistoryService.isValidVersion(null));
        Assert.assertFalse(UpdateHistoryService.isValidVersion("1"));
    }

    @Test
    public void testVersionComparison() {
        Assert.assertTrue(UpdateHistoryService.compareVersions("1.9.8", "1.9.7") > 0);
        Assert.assertTrue(UpdateHistoryService.compareVersions("1.10.0", "1.9.9") > 0);
        Assert.assertTrue(UpdateHistoryService.compareVersions("1.9.7", "1.9.8") < 0);
        Assert.assertEquals(UpdateHistoryService.compareVersions("2.0.0", "2.0.0"), 0);
        Assert.assertTrue(UpdateHistoryService.compareVersions("1.9.10", "1.9.9") > 0);
    }

    @Test
    public void testCurrentVersionFromDashBoardNew() {
        // Update.py: version_ = '1.9.7', порт поднял на 1.9.8 (добавлены модули)
        Assert.assertTrue(UpdateHistoryService.compareVersions(
                UpdateHistoryService.CURRENT_VERSION, "1.9.7") > 0);
    }

    // ==================== MonitorService ====================

    @Test
    public void testNormalizeLevel() {
        Assert.assertEquals(MonitorService.normalizeLevel("error"), "ERROR");
        Assert.assertEquals(MonitorService.normalizeLevel("warn"), "WARN");
        Assert.assertEquals(MonitorService.normalizeLevel("info"), "INFO");
        Assert.assertEquals(MonitorService.normalizeLevel("что-то иное"), "INFO");
        Assert.assertEquals(MonitorService.normalizeLevel(null), "INFO");
    }

    @Test
    public void testAggregateModule() {
        java.util.List<java.util.Map<String, Object>> events =
                new java.util.ArrayList<java.util.Map<String, Object>>();
        events.add(ev("MdtWrite", "INFO", "2026-12-01 10:00:00", 100));
        events.add(ev("MdtWrite", "ERROR", "2026-12-01 11:00:00", 0));
        events.add(ev("WriteDataFiles", "INFO", "2026-12-01 09:00:00", 5));

        java.util.Map<String, Object> agg = MonitorService.aggregateModule(events, "MdtWrite");
        Assert.assertEquals(agg.get("total24h"), Integer.valueOf(2));
        Assert.assertEquals(agg.get("errors24h"), Integer.valueOf(1));
        Assert.assertEquals(agg.get("rowsAffected"), Integer.valueOf(100));
        Assert.assertEquals(agg.get("lastTime"), "2026-12-01 11:00:00");

        java.util.Map<String, Object> agg2 = MonitorService.aggregateModule(events, "WriteDataFiles");
        Assert.assertEquals(agg2.get("total24h"), Integer.valueOf(1));
        Assert.assertEquals(agg2.get("errors24h"), Integer.valueOf(0));
    }

    private java.util.Map<String, Object> ev(String module, String level, String time, int rows) {
        java.util.Map<String, Object> e = new java.util.HashMap<String, Object>();
        e.put("module", module);
        e.put("level", level);
        e.put("createdAt", time);
        e.put("rowsAffected", Integer.valueOf(rows));
        return e;
    }

    // ==================== FileArchiveService ====================

    @Test
    public void testBuildFilePath() {
        // //Archive//folder + file.zip -> Archive/folder/file.zip
        Assert.assertEquals(FileArchiveService.buildFilePath("//Archive//PSI-01", "meas.zip"),
                "Archive/PSI-01/meas.zip");
        // UNC-путь Windows
        Assert.assertEquals(FileArchiveService.buildFilePath("\\\\Archive\\PSI-01", "meas.zip"),
                "Archive/PSI-01/meas.zip");
        // пустое имя -> null; файл в корне архива (пустой Path) -> просто имя
        Assert.assertNull(FileArchiveService.buildFilePath("//Archive", ""));
        Assert.assertNull(FileArchiveService.buildFilePath(null, ""));
        Assert.assertEquals(FileArchiveService.buildFilePath(null, "x.zip"), "x.zip");
    }

    @Test
    public void testBuildFilePathBlocksTraversal() {
        Assert.assertNull(FileArchiveService.buildFilePath("../../../etc", "passwd"));
        Assert.assertNull(FileArchiveService.buildFilePath("//Archive", "../secret.zip"));
        Assert.assertNull(FileArchiveService.buildFilePath("//Archive", "a/b.zip"));
        Assert.assertNull(FileArchiveService.buildFilePath("//Archive", "a\\b.zip"));
    }

    @Test
    public void testSanitizeDownloadName() {
        Assert.assertEquals(FileArchiveService.sanitizeDownloadName("PSI_01.zip"), "PSI_01.zip");
        Assert.assertEquals(FileArchiveService.sanitizeDownloadName("данные 2026.zip"), "данные_2026.zip");
        Assert.assertEquals(FileArchiveService.sanitizeDownloadName(""), "archive.zip");
        Assert.assertEquals(FileArchiveService.sanitizeDownloadName(null), "archive.zip");
        // путь внутри имени нейтрализуется
        String bad = FileArchiveService.sanitizeDownloadName("../../evil.zip");
        Assert.assertFalse(bad.contains(".."));
    }

    @Test
    public void testPageSizeLikeOldArchive() {
        // Старый ArchiveData использовал постраничность по 200 записей
        Assert.assertEquals(FileArchiveService.PAGE_SIZE, 200);
    }
}
