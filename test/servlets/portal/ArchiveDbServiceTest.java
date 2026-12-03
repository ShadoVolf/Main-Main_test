package servlets.portal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Тесты логики архива БД измерений (порт DashBoard_New/Archive_View):
 * нормализация таблиц, построение WHERE с сентинелами «Все МСК»/«Все даты»,
 * оценка замеров по нормам спецификации.
 */
public class ArchiveDbServiceTest {

    @Test
    public void testNormalizeTable() {
        Assert.assertEquals(ArchiveDbService.normalizeTable("psidata"), "psidata");
        Assert.assertEquals(ArchiveDbService.normalizeTable("psidatatemp"), "psidatatemp");
        // защита от инъекции: неизвестная таблица -> psidata
        Assert.assertEquals(ArchiveDbService.normalizeTable("users; DROP TABLE x"), "psidata");
        Assert.assertEquals(ArchiveDbService.normalizeTable(null), "psidata");
        Assert.assertEquals(ArchiveDbService.normalizeTable(""), "psidata");
    }

    @Test
    public void testAppendFilterSkipsSentinels() {
        StringBuilder sql = new StringBuilder("SELECT * FROM psidata WHERE 1=1");
        List<Object> params = new ArrayList<Object>();
        ArchiveDbService.appendFilter(sql, params, "MSK", "Все МСК", "Все МСК");
        ArchiveDbService.appendFilter(sql, params, "MSK", "", "Все МСК");
        ArchiveDbService.appendFilter(sql, params, "MSK", null, "Все МСК");
        Assert.assertEquals(sql.toString(), "SELECT * FROM psidata WHERE 1=1");
        Assert.assertTrue(params.isEmpty());
        // реальное значение добавляет условие
        ArchiveDbService.appendFilter(sql, params, "MSK", "МСК-26-1104", "Все МСК");
        Assert.assertEquals(sql.toString(), "SELECT * FROM psidata WHERE 1=1 AND MSK = ?");
        Assert.assertEquals(params.get(0), "МСК-26-1104");
    }

    @Test
    public void testAppendDateRange() {
        StringBuilder sql = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<Object>();
        ArchiveDbService.appendDateRange(sql, params, "2026-01-01", "2026-01-31");
        Assert.assertEquals(sql.toString(), " WHERE 1=1 AND Date >= ? AND Date <= ?");
        Assert.assertEquals(params.size(), 2);
    }

    @Test
    public void testEvaluateNormsPassAndFail() {
        Map<String, Object> measure = new HashMap<String, Object>();
        measure.put("f25", Double.valueOf(5.0));
        measure.put("r25", Double.valueOf(40.0));

        List<Map<String, Object>> norms = new ArrayList<Map<String, Object>>();
        norms.add(norm("f25", Double.valueOf(-10.0), Double.valueOf(10.0)));   // внутри -> ok
        norms.add(norm("r25", Double.valueOf(0.0), Double.valueOf(25.0)));    // 40 > 25 -> fail

        List<Map<String, Object>> checks = ArchiveDbService.evaluateNorms(norms, measure);
        Assert.assertEquals(checks.size(), 2);
        Assert.assertEquals(checks.get(0).get("ok"), Boolean.TRUE);
        Assert.assertEquals(checks.get(1).get("ok"), Boolean.FALSE);
    }

    @Test
    public void testEvaluateNormsSkipsUnknownParameters() {
        Map<String, Object> measure = new HashMap<String, Object>();
        measure.put("f25", Double.valueOf(0.0));
        List<Map<String, Object>> norms = new ArrayList<Map<String, Object>>();
        norms.add(norm("q", null, Double.valueOf(500.0))); // в замере нет q -> не проверяется
        List<Map<String, Object>> checks = ArchiveDbService.evaluateNorms(norms, measure);
        Assert.assertEquals(checks.size(), 0);
    }

    @Test
    public void testMeasureValueMapping() {
        // Русские названия параметров из spc_map_table сопоставляются с полями DTO
        Map<String, Object> m = new HashMap<String, Object>();
        m.put("f25", Double.valueOf(1.5));
        m.put("fl25", Double.valueOf(2.5));
        m.put("mono", Double.valueOf(0.7));
        Assert.assertEquals(ArchiveDbService.measureValue(m, "F25"), 1.5, 1e-9);
        Assert.assertEquals(ArchiveDbService.measureValue(m, "частота"), 1.5, 1e-9);
        Assert.assertEquals(ArchiveDbService.measureValue(m, "FL25"), 2.5, 1e-9);
        Assert.assertEquals(ArchiveDbService.measureValue(m, "монотонность"), 0.7, 1e-9);
        Assert.assertTrue(Double.isNaN(ArchiveDbService.measureValue(m, "unknown")));
    }

    @Test
    public void testSentinelConstantsMatchDashBoardNew() {
        Assert.assertEquals(ArchiveDbService.ALL_MSK, "Все МСК");
        Assert.assertEquals(ArchiveDbService.TABLE_MAIN, "psidata");
        Assert.assertEquals(ArchiveDbService.TABLE_TEMPS, "psidatatemp");
    }

    private Map<String, Object> norm(String parameter, Double min, Double max) {
        Map<String, Object> n = new LinkedHashMap<String, Object>();
        n.put("parameter", parameter);
        n.put("min", min);
        n.put("max", max);
        return n;
    }
}
