/*
 * Тесты логики разбиения/сборки строк (Utils.SplitString),
 * используется в логах синхронизации БД (SplitString.ArrayToString).
 */
package Utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Vector;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 * @author QA
 */
public class SplitStringNGTest {

    @Test
    public void testSplitDefaultComma() {
        Vector v = SplitString.split("a,b,c");
        Assert.assertEquals(v.size(), 3);
        Assert.assertEquals(v.get(0), "a");
        Assert.assertEquals(v.get(2), "c");
    }

    @Test
    public void testSplitCustomSeparator() {
        Vector v = SplitString.split("2024|01|15", "\\|");
        Assert.assertEquals(v.size(), 3);
        Assert.assertEquals(v.get(1), "01");
    }

    @Test
    public void testStrToArraySingleValue() {
        ArrayList list = SplitString.StrToArray("single", ",");
        Assert.assertEquals(list.size(), 1);
        Assert.assertEquals(list.get(0), "single");
    }

    @Test
    public void testArrayToStringRoundTrip() {
        ArrayList list = new ArrayList(Arrays.asList("шаг1", "шаг2", "шаг3"));
        String joined = SplitString.ArrayToString(list, "\n");
        String[] parts = joined.split("\n");
        Assert.assertEquals(parts.length, 3);
        Assert.assertEquals(parts[2], "шаг3");
        // Повторная сборка даёт тот же результат
        Assert.assertEquals(SplitString.ArrayToString(Arrays.asList(parts), "\n"), joined);
    }

    @Test
    public void testArrayToStringEmpty() {
        Assert.assertEquals(SplitString.ArrayToString(new ArrayList(), "\n"), "");
    }
}
