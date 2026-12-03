/*
 * Тесты логики масок файлов синхронизации (servlets.SyncFiles.FileMask / FileNameFilter).
 * FileMask.getPointIndex используется при разборе имён DBF/MDT-файлов
 * в MdtWrite и WriteDataFiles (файловая синхронизация).
 */
package servlets.SyncFiles;

import java.io.File;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 * @author QA
 */
public class FileMaskNGTest {

    @Test
    public void testGetPointIndexSimple() {
        Assert.assertEquals(FileMask.getPointIndex("transat.dbf"), "transat");
    }

    @Test
    public void testGetPointIndexUpperExtension() {
        Assert.assertEquals(FileMask.getPointIndex("TRANSAT.DBF"), "TRANSAT");
    }

    @Test
    public void testGetPointIndexFirstDot() {
        // Берётся имя до ПЕРВОЙ точки
        Assert.assertEquals(FileMask.getPointIndex("data.backup.dbf"), "data");
    }

    @Test
    public void testGetPointIndexNoExtension() {
        // Регрессия: раньше возвращалась пустая строка (k=0 по умолчанию)
        Assert.assertEquals(FileMask.getPointIndex("noextension"), "noextension");
    }

    @Test
    public void testAcceptByMask() throws Exception {
        File dir = new File(".");
        java.lang.reflect.Constructor<FileMask> c =
                FileMask.class.getDeclaredConstructor(String.class);
        c.setAccessible(true);
        FileMask mask = c.newInstance("transat");
        Assert.assertTrue(mask.accept(dir, "transat.dbf"));
        Assert.assertFalse(mask.accept(dir, "other.dbf"));
    }

    @Test
    public void testFileNameFilterRegexCaseInsensitive() throws Exception {
        java.lang.reflect.Constructor<FileNameFilter> c =
                FileNameFilter.class.getDeclaredConstructor(String.class);
        c.setAccessible(true);
        FileNameFilter f = c.newInstance(".*\\.dbf");
        Assert.assertTrue(f.accept(new File("."), "DATA.DBF"));
        Assert.assertTrue(f.accept(new File("."), "data.dbf"));
        Assert.assertFalse(f.accept(new File("."), "data.mdt"));
    }
}
