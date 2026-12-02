package Utils.dbf;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Генератор и запись DBF-файлов (dBase III) на чистой Java 7 без внешних JAR-библиотек.
 */
public class DbfWriter {

    private DbfField[] fields = new DbfField[0];
    private final List<Object[]> records = new ArrayList<Object[]>();
    private Charset charset = Charset.forName("Cp1251");
    private File targetFile;
    private OutputStream targetStream;

    public DbfWriter() {
    }

    public DbfWriter(File file) {
        this.targetFile = file;
    }

    public DbfWriter(OutputStream out) {
        this.targetStream = out;
    }

    public void setCharactersetName(String charsetName) {
        try {
            this.charset = Charset.forName(charsetName);
        } catch (UnsupportedCharsetException ex) {
            this.charset = Charset.forName("Cp1251");
        }
    }

    public void setFields(DbfField[] fields) {
        if (fields == null || fields.length == 0) {
            throw new DbfException("Список полей DBF не может быть пустым");
        }
        this.fields = fields;
    }

    public void addRecord(Object[] values) {
        if (fields.length == 0) {
            throw new DbfException("Сначала задайте поля через setFields()");
        }
        if (values == null || values.length != fields.length) {
            throw new DbfException("Количество значений в записи не совпадает с числом полей");
        }
        records.add(values);
    }

    public void write() {
        if (targetFile != null) {
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(targetFile);
                write(fos);
            } catch (IOException ex) {
                throw new DbfException("Ошибка записи DBF-файла: " + ex.getMessage(), ex);
            } finally {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException ignored) {
                    }
                }
            }
        } else if (targetStream != null) {
            write(targetStream);
        } else {
            throw new DbfException("Не указан поток или файл для записи DBF");
        }
    }

    public void write(OutputStream out) {
        if (fields.length == 0) {
            throw new DbfException("Невозможно записать DBF без описания полей");
        }
        try {
            BufferedOutputStream bos = new BufferedOutputStream(out);

            int headerLen = 32 + fields.length * 32 + 1;
            int recordLen = 1;
            for (int i = 0; i < fields.length; i++) {
                recordLen += fields[i].getLength();
            }

            byte[] header = new byte[32];
            header[0] = 0x03; // dBase III without memo
            Calendar cal = Calendar.getInstance();
            header[1] = (byte) (cal.get(Calendar.YEAR) - 1900);
            header[2] = (byte) (cal.get(Calendar.MONTH) + 1);
            header[3] = (byte) cal.get(Calendar.DAY_OF_MONTH);
            putIntLE(header, 4, records.size());
            putShortLE(header, 8, headerLen);
            putShortLE(header, 10, recordLen);
            String csName = charset.name().toUpperCase(Locale.US);
            header[29] = csName.contains("866") ? (byte) 0x65 : (byte) 0xC9;
            bos.write(header);

            for (int i = 0; i < fields.length; i++) {
                DbfField f = fields[i];
                byte[] desc = new byte[32];
                byte[] nameBytes = (f.getName() != null ? f.getName() : "FIELD" + i).getBytes(charset);
                int copyLen = Math.min(nameBytes.length, 10);
                System.arraycopy(nameBytes, 0, desc, 0, copyLen);
                desc[11] = (byte) f.getType();
                desc[16] = (byte) (f.getLength() & 0xFF);
                desc[17] = (byte) (f.getDecimalCount() & 0xFF);
                bos.write(desc);
            }
            bos.write(0x0D); // Terminator

            SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd", Locale.US);
            DecimalFormatSymbols dfs = new DecimalFormatSymbols(Locale.US);

            for (int r = 0; r < records.size(); r++) {
                Object[] row = records.get(r);
                bos.write(0x20); // Active record
                for (int c = 0; c < fields.length; c++) {
                    DbfField f = fields[c];
                    Object val = row[c];
                    byte[] cell = new byte[f.getLength()];
                    Arrays.fill(cell, (byte) ' ');

                    if (val != null) {
                        char t = f.getType();
                        if (t == 'C') {
                            byte[] raw = String.valueOf(val).getBytes(charset);
                            System.arraycopy(raw, 0, cell, 0, Math.min(raw.length, cell.length));
                        } else if (t == 'N' || t == 'F') {
                            String formatted = formatNumber(val, f.getDecimalCount(), dfs);
                            byte[] raw = formatted.getBytes(Charset.forName("US-ASCII"));
                            int start = Math.max(0, cell.length - raw.length);
                            int count = Math.min(raw.length, cell.length);
                            System.arraycopy(raw, raw.length - count, cell, start, count);
                        } else if (t == 'L') {
                            boolean b = val instanceof Boolean ? ((Boolean) val).booleanValue()
                                    : Boolean.parseBoolean(String.valueOf(val));
                            cell[0] = (byte) (b ? 'T' : 'F');
                        } else if (t == 'D') {
                            String s = val instanceof Date ? df.format((Date) val) : String.valueOf(val);
                            byte[] raw = s.getBytes(Charset.forName("US-ASCII"));
                            System.arraycopy(raw, 0, cell, 0, Math.min(raw.length, cell.length));
                        } else {
                            byte[] raw = String.valueOf(val).getBytes(charset);
                            System.arraycopy(raw, 0, cell, 0, Math.min(raw.length, cell.length));
                        }
                    }
                    bos.write(cell);
                }
            }

            bos.write(0x1A); // EOF marker
            bos.flush();
        } catch (IOException ex) {
            throw new DbfException("Ошибка записи потока DBF: " + ex.getMessage(), ex);
        }
    }

    private String formatNumber(Object val, int decimals, DecimalFormatSymbols dfs) {
        if (val instanceof Number) {
            if (decimals <= 0 && (val instanceof Long || val instanceof Integer)) {
                return String.valueOf(((Number) val).longValue());
            }
            StringBuilder pattern = new StringBuilder("0");
            if (decimals > 0) {
                pattern.append('.');
                for (int i = 0; i < decimals; i++) {
                    pattern.append('0');
                }
            }
            DecimalFormat decFmt = new DecimalFormat(pattern.toString(), dfs);
            return decFmt.format(((Number) val).doubleValue());
        }
        return String.valueOf(val).replace(',', '.').trim();
    }

    private void putShortLE(byte[] buf, int off, int v) {
        buf[off] = (byte) (v & 0xFF);
        buf[off + 1] = (byte) ((v >>> 8) & 0xFF);
    }

    private void putIntLE(byte[] buf, int off, int v) {
        buf[off] = (byte) (v & 0xFF);
        buf[off + 1] = (byte) ((v >>> 8) & 0xFF);
        buf[off + 2] = (byte) ((v >>> 16) & 0xFF);
        buf[off + 3] = (byte) ((v >>> 24) & 0xFF);
    }

    public void close() {
        if (targetStream != null) {
            try {
                targetStream.close();
            } catch (IOException ignored) {
            }
        }
    }
}
