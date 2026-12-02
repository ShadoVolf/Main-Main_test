package Utils.dbf;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Потоковый парсер DBF-файлов (dBase III/IV/V, Visual FoxPro) на чистой Java 7 без внешних JAR-библиотек.
 */
public class DbfReader {

    private final DataInputStream dis;
    private final List<DbfField> fields = new ArrayList<DbfField>();
    private int recordCount;
    private int headerLength;
    private int recordLength;
    private int recordsRead = 0;
    private Charset charset;
    private boolean closed = false;

    public DbfReader(File file) throws FileNotFoundException {
        this(new FileInputStream(file), "Cp1251");
    }

    public DbfReader(InputStream in) {
        this(in, null);
    }

    public DbfReader(InputStream in, String charsetName) {
        if (in == null) {
            throw new DbfException("Входной поток DBF равен null");
        }
        this.dis = new DataInputStream(new BufferedInputStream(in));
        if (charsetName != null && charsetName.trim().length() > 0) {
            setCharactersetName(charsetName);
        }
        readHeader();
    }

    public void setCharactersetName(String charsetName) {
        try {
            this.charset = Charset.forName(charsetName);
        } catch (UnsupportedCharsetException ex) {
            this.charset = Charset.forName("UTF-8");
        }
    }

    public int getFieldCount() {
        return fields.size();
    }

    public DbfField getField(int index) {
        return fields.get(index);
    }

    public int getRecordCount() {
        return recordCount;
    }

    private void readHeader() {
        try {
            byte[] header = new byte[32];
            dis.readFully(header);

            this.recordCount = toIntLE(header, 4);
            this.headerLength = toShortLE(header, 8);
            this.recordLength = toShortLE(header, 10);

            if (this.charset == null) {
                int ldid = header[29] & 0xFF;
                if (ldid == 0x26 || ldid == 0x65 || ldid == 0x66) {
                    setCharactersetName("Cp866");
                } else {
                    setCharactersetName("Cp1251");
                }
            }

            int bytesConsumed = 32;
            while (bytesConsumed < headerLength) {
                int first = dis.read();
                bytesConsumed++;
                if (first == -1) {
                    throw new DbfException("Неожиданный конец заголовка DBF");
                }
                if (first == 0x0D) {
                    break;
                }
                byte[] desc = new byte[32];
                desc[0] = (byte) first;
                dis.readFully(desc, 1, 31);
                bytesConsumed += 31;

                String name = decodeNullTerminated(desc, 0, 11);
                char type = (char) (desc[11] & 0xFF);
                int len = desc[16] & 0xFF;
                int dec = desc[17] & 0xFF;
                if (type == 'C' && dec > 0 && len == 0) {
                    len = dec * 256;
                    dec = 0;
                }
                fields.add(new DbfField(name, type, len, dec));
            }

            int remainingHeader = headerLength - bytesConsumed;
            while (remainingHeader > 0) {
                long skipped = dis.skip(remainingHeader);
                if (skipped <= 0) {
                    if (dis.read() == -1) {
                        break;
                    }
                    skipped = 1;
                }
                remainingHeader -= (int) skipped;
            }
        } catch (IOException ex) {
            throw new DbfException("Ошибка чтения заголовка DBF: " + ex.getMessage(), ex);
        }
    }

    public Object[] nextRecord() {
        if (closed) {
            return null;
        }
        try {
            while (true) {
                int flag = dis.read();
                if (flag == -1 || flag == 0x1A) {
                    return null;
                }
                if (flag == 0x2A) {
                    skipRecordPayload();
                    continue;
                }
                if (flag != 0x20 && recordCount > 0 && recordsRead >= recordCount) {
                    return null;
                }

                int payloadLen = Math.max(0, recordLength - 1);
                byte[] rec = new byte[payloadLen];
                try {
                    dis.readFully(rec);
                } catch (EOFException eof) {
                    return null;
                }
                recordsRead++;

                Object[] row = new Object[fields.size()];
                int pos = 0;
                for (int i = 0; i < fields.size(); i++) {
                    DbfField field = fields.get(i);
                    int len = field.getLength();
                    if (pos + len > rec.length) {
                        len = Math.max(0, rec.length - pos);
                    }
                    row[i] = parseField(field, rec, pos, len);
                    pos += field.getLength();
                }
                return row;
            }
        } catch (IOException ex) {
            throw new DbfException("Ошибка чтения записи DBF: " + ex.getMessage(), ex);
        }
    }

    private void skipRecordPayload() throws IOException {
        int toSkip = Math.max(0, recordLength - 1);
        while (toSkip > 0) {
            long s = dis.skip(toSkip);
            if (s <= 0) {
                if (dis.read() == -1) {
                    break;
                }
                s = 1;
            }
            toSkip -= (int) s;
        }
    }

    private Object parseField(DbfField field, byte[] rec, int offset, int len) {
        if (len <= 0) {
            return null;
        }
        char type = field.getType();
        switch (type) {
            case 'C': {
                return new String(rec, offset, len, charset).trim();
            }
            case 'N':
            case 'F': {
                String raw = new String(rec, offset, len, Charset.forName("US-ASCII")).trim();
                if (raw.length() == 0 || raw.indexOf('*') >= 0) {
                    return null;
                }
                String norm = raw.replace(',', '.');
                try {
                    if (field.getDecimalCount() > 0 || norm.indexOf('.') >= 0) {
                        return Double.valueOf(norm);
                    }
                    return Long.valueOf(norm);
                } catch (NumberFormatException ex) {
                    try {
                        return Double.valueOf(norm);
                    } catch (NumberFormatException ignored) {
                        return null;
                    }
                }
            }
            case 'L': {
                char c = (char) (rec[offset] & 0xFF);
                if (c == 'T' || c == 't' || c == 'Y' || c == 'y') {
                    return Boolean.TRUE;
                }
                if (c == 'F' || c == 'f' || c == 'N' || c == 'n') {
                    return Boolean.FALSE;
                }
                return null;
            }
            case 'D': {
                String raw = new String(rec, offset, len, Charset.forName("US-ASCII")).trim();
                if (raw.length() < 8) {
                    return null;
                }
                try {
                    int year = Integer.parseInt(raw.substring(0, 4));
                    int month = Integer.parseInt(raw.substring(4, 6)) - 1;
                    int day = Integer.parseInt(raw.substring(6, 8));
                    Calendar cal = Calendar.getInstance();
                    cal.clear();
                    cal.set(year, month, day);
                    return cal.getTime();
                } catch (NumberFormatException ex) {
                    return null;
                }
            }
            case 'I': {
                if (len < 4) {
                    return null;
                }
                return Integer.valueOf(ByteBuffer.wrap(rec, offset, 4).order(ByteOrder.LITTLE_ENDIAN).getInt());
            }
            case 'B': {
                if (len < 8) {
                    return null;
                }
                return Double.valueOf(ByteBuffer.wrap(rec, offset, 8).order(ByteOrder.LITTLE_ENDIAN).getDouble());
            }
            case 'Y': {
                if (len < 8) {
                    return null;
                }
                long raw = ByteBuffer.wrap(rec, offset, 8).order(ByteOrder.LITTLE_ENDIAN).getLong();
                return Double.valueOf(raw / 10000.0);
            }
            case 'T':
            case '@': {
                if (len < 8) {
                    return null;
                }
                int julianDays = ByteBuffer.wrap(rec, offset, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
                int millis = ByteBuffer.wrap(rec, offset + 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
                if (julianDays == 0 && millis == 0) {
                    return null;
                }
                long unixDays = julianDays - 2440588L;
                return new Date(unixDays * 86400000L + millis);
            }
            default:
                return new String(rec, offset, len, charset).trim();
        }
    }

    private String decodeNullTerminated(byte[] buf, int offset, int maxLen) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(maxLen);
        for (int i = 0; i < maxLen; i++) {
            byte b = buf[offset + i];
            if (b == 0) {
                break;
            }
            baos.write(b);
        }
        return new String(baos.toByteArray(), charset).trim();
    }

    private int toShortLE(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private int toIntLE(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }

    public void close() {
        if (!closed) {
            closed = true;
            try {
                dis.close();
            } catch (IOException ignored) {
            }
        }
    }
}
