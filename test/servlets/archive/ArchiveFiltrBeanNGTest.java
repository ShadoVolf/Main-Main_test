/*
 * Тесты файлового фильтра архива (servlets.archive.ArchiveFiltrBean).
 * Контракт бина, передаваемого в ArchiveFiles.jsp из ArchiveFiltr-сервлета.
 */
package servlets.archive;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 * @author QA
 */
public class ArchiveFiltrBeanNGTest {

    @Test
    public void testFilterFieldsRoundTrip() {
        ArchiveFiltrBean b = new ArchiveFiltrBean();
        b.setDate("15");
        b.setMonth("06");
        b.setYear("2024");
        b.setMachine("VNA-1");
        b.setSort("Date");
        b.setPage("1");
        Assert.assertEquals(b.getDate(), "15");
        Assert.assertEquals(b.getMonth(), "06");
        Assert.assertEquals(b.getYear(), "2024");
        Assert.assertEquals(b.getMachine(), "VNA-1");
        Assert.assertEquals(b.getSort(), "Date");
        Assert.assertEquals(b.getPage(), "1");
    }

    @Test
    public void testFilterDefaultsAreNull() {
        // Свежий бин не должен содержать предзаполненных значений фильтра
        ArchiveFiltrBean b = new ArchiveFiltrBean();
        Assert.assertNull(b.getDate());
        Assert.assertNull(b.getYear());
        Assert.assertNull(b.getPage());
    }

    @Test
    public void testFilterPageChange() {
        // Пагинация архива: 200 записей на страницу, страница передаётся строкой
        ArchiveFiltrBean b = new ArchiveFiltrBean();
        b.setPage("3");
        Assert.assertEquals(Integer.parseInt(b.getPage()), 3);
    }
}
