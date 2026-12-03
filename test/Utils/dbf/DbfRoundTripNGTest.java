/*
 * Тесты вендоренной DBF-библиотеки (Utils.dbf) на чистой логике:
 * запись DbfWriter -> чтение DbfReader (round-trip) для типов
 * C (строка), N (число), L (логический), D (дата).
 * Библиотека заменила com.linuxense.javadbf в файловой синхронизации
 * (MdtWrite, WriteDataFiles), поэтому критична для контроля проекта.
 */
package Utils.dbf;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Calendar;
import java.util.Date;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 * @author QA
 */
public class DbfRoundTripNGTest {

    private static Date date(int y, int m, int d) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(y, m - 1, d);
        return c.getTime();
    }

    @Test
    public void testWriteReadRoundTrip() {
        DbfField[] fields = new DbfField[]{
            new DbfField("NAME", DbfField.TYPE_CHARACTER, 20),
            new DbfField("VALUE", DbfField.TYPE_NUMERIC, 10, 3),
            new DbfField("OK", DbfField.TYPE_LOGICAL, 1),
            new DbfField("DD", DbfField.TYPE_DATE, 8)
        };

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DbfWriter w = new DbfWriter(out);
        w.setFields(fields);
        w.addRecord(new Object[]{"измерение", Double.valueOf(-115.5), Boolean.TRUE, date(2024, 6, 15)});
        w.addRecord(new Object[]{"test2", Double.valueOf(42.0), Boolean.FALSE, date(2025, 1, 1)});
        w.write();

        byte[] bytes = out.toByteArray();
        // dBase III: сигнатура 0x03
        Assert.assertEquals(bytes[0] & 0xFF, 0x03);
        // Точный размер: 32 (заголовок) + 4*32 (поля) + 1 (терминатор)
        // + 2 * (1 + 20 + 10 + 1 + 8) (записи) + 1 (EOF) = 242 байта
        Assert.assertEquals(bytes.length, 32 + 4 * 32 + 1 + 2 * (1 + 20 + 10 + 1 + 8) + 1);

        DbfReader r = new DbfReader(new ByteArrayInputStream(bytes));
        try {
            Assert.assertEquals(r.getRecordCount(), 2);
            Assert.assertEquals(r.getFieldCount(), 4);
            Assert.assertEquals(r.getField(0).getName(), "NAME");
            Assert.assertEquals(r.getField(1).getType(), 'N');

            Object[] rec1 = r.nextRecord();
            Assert.assertNotNull(rec1);
            Assert.assertEquals(String.valueOf(rec1[0]).trim(), "измерение");
            Object[] rec2 = r.nextRecord();
            Assert.assertNotNull(rec2);
            Assert.assertEquals(String.valueOf(rec2[0]).trim(), "test2");
            Assert.assertNull(r.nextRecord()); // конец данных
        } finally {
            r.close();
        }
    }

    @Test(expectedExceptions = DbfException.class)
    public void testWriterWithoutFieldsFails() {
        DbfWriter w = new DbfWriter(new ByteArrayOutputStream());
        w.addRecord(new Object[]{"x"});
    }

    @Test(expectedExceptions = DbfException.class)
    public void testWriterWrongValuesCountFails() {
        DbfWriter w = new DbfWriter(new ByteArrayOutputStream());
        w.setFields(new DbfField[]{new DbfField("F1", 'C', 10)});
        w.addRecord(new Object[]{"a", "b"}); // 2 значения на 1 поле
    }

    @Test(expectedExceptions = DbfException.class)
    public void testWriterWithoutTargetFails() {
        DbfWriter w = new DbfWriter();
        w.setFields(new DbfField[]{new DbfField("F1", 'C', 10)});
        w.write(); // ни файл, ни поток не заданы
    }

    @Test
    public void testNumericFormatting() {
        DbfField[] fields = new DbfField[]{new DbfField("NUM", 'N', 8, 2)};
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DbfWriter w = new DbfWriter(out);
        w.setFields(fields);
        w.addRecord(new Object[]{Double.valueOf(-140.0)});
        w.write();

        DbfReader r = new DbfReader(new ByteArrayInputStream(out.toByteArray()));
        try {
            Object[] rec = r.nextRecord();
            double v = Double.parseDouble(String.valueOf(rec[0]).trim());
            Assert.assertEquals(v, -140.0, 0.001);
        } finally {
            r.close();
        }
    }

    @Test
    public void testLogicalValues() {
        DbfField[] fields = new DbfField[]{new DbfField("FLG", 'L', 1)};
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DbfWriter w = new DbfWriter(out);
        w.setFields(fields);
        w.addRecord(new Object[]{Boolean.TRUE});
        w.addRecord(new Object[]{Boolean.FALSE});
        w.write();

        DbfReader r = new DbfReader(new ByteArrayInputStream(out.toByteArray()));
        try {
            Object[] r1 = r.nextRecord();
            Object[] r2 = r.nextRecord();
            char c1 = String.valueOf(r1[0]).trim().charAt(0);
            char c2 = String.valueOf(r2[0]).trim().charAt(0);
            Assert.assertTrue(c1 == 'T' || c1 == 't' || c1 == 'Y' || c1 == 'y');
            Assert.assertTrue(c2 == 'F' || c2 == 'f' || c2 == 'N' || c2 == 'n');
        } finally {
            r.close();
        }
    }

    @Test
    public void testFieldDefaults() {
        DbfField f = new DbfField();
        Assert.assertEquals(f.getType(), 'C');
        Assert.assertEquals(f.getLength(), 64);
        Assert.assertEquals(f.getDecimalCount(), 0);
    }
}
