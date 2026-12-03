package servlets.portal;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Тесты чистой логики SpecEditorService (порт DashBoard_New/SpecEditor):
 * секции редактора, определения параметров, валидация границ min/max.
 */
public class SpecEditorServiceTest {

    @Test
    public void testSectionsMatchDashBoardNew() {
        // SECTION_ORDER из SpecEditor/constants.py: 13 секций
        Assert.assertEquals(SpecEditorService.sections().size(), 13);
        Assert.assertEquals(SpecEditorService.sections().get(0).get("key"), "main");
        Assert.assertEquals(SpecEditorService.sections().get(0).get("label"), "Основное");
        Assert.assertEquals(SpecEditorService.sections().get(8).get("key"), "tolerances");
        Assert.assertEquals(SpecEditorService.sections().get(12).get("key"), "print");
    }

    @Test
    public void testParamDefsCoverToleranceGroups() {
        // 18 групп Dopusk* из TOLERANCE_GROUPS + основные параметры
        int dopusk = 0;
        for (java.util.Map<String, Object> p : SpecEditorService.paramDefs()) {
            String key = String.valueOf(p.get("key"));
            if (key.startsWith("dopusk_") || key.equals("dopusk_f")) {
                dopusk++;
            }
            Assert.assertNotNull(p.get("section"), "У параметра " + key + " нет секции");
            Assert.assertNotNull(p.get("label"));
            Assert.assertNotNull(p.get("unit"));
        }
        Assert.assertTrue(dopusk >= 18, "Ожидалось минимум 18 групп допусков, найдено " + dopusk);
        Assert.assertTrue(SpecEditorService.paramDefs().size() >= 38);
    }

    @Test
    public void testValidateBoundsDetectsMinGreaterThanMax() {
        java.util.Map<String, Object> p = new java.util.HashMap<String, Object>();
        p.put("key", "f25");
        p.put("label", "Частота при НУ");
        p.put("enabled", Boolean.TRUE);
        p.put("min", Double.valueOf(15.0));
        p.put("max", Double.valueOf(-15.0));
        java.util.Map<String, Object> body = new java.util.HashMap<String, Object>();
        body.put("params", java.util.Collections.singletonList(p));
        String err = SpecEditorService.validateBounds(body);
        Assert.assertNotNull(err);
        Assert.assertTrue(err.contains("Частота при НУ"));
    }

    @Test
    public void testValidateBoundsAcceptsCorrectRange() {
        java.util.Map<String, Object> p = new java.util.HashMap<String, Object>();
        p.put("key", "f25");
        p.put("label", "Частота при НУ");
        p.put("enabled", Boolean.TRUE);
        p.put("min", Double.valueOf(-10.0));
        p.put("max", Double.valueOf(10.0));
        java.util.Map<String, Object> body = new java.util.HashMap<String, Object>();
        body.put("params", java.util.Collections.singletonList(p));
        Assert.assertNull(SpecEditorService.validateBounds(body));
    }

    @Test
    public void testValidateBoundsSkipsDisabledAndNull() {
        java.util.Map<String, Object> disabled = new java.util.HashMap<String, Object>();
        disabled.put("key", "q");
        disabled.put("enabled", Boolean.FALSE);
        disabled.put("min", Double.valueOf(100.0));
        disabled.put("max", Double.valueOf(-100.0));
        java.util.Map<String, Object> nullBounds = new java.util.HashMap<String, Object>();
        nullBounds.put("key", "c0");
        java.util.List<Object> params = new java.util.ArrayList<Object>();
        params.add(disabled);
        params.add(nullBounds);
        java.util.Map<String, Object> body = new java.util.HashMap<String, Object>();
        body.put("params", params);
        Assert.assertNull(SpecEditorService.validateBounds(body));
    }
}
