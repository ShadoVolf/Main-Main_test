package Utils.dbf;

/**
 * Описание столбца (поля) файла формата dBase (.DBF) для Java 7.
 */
public class DbfField {

    public static final char TYPE_CHARACTER = 'C';
    public static final char TYPE_NUMERIC = 'N';
    public static final char TYPE_FLOAT = 'F';
    public static final char TYPE_LOGICAL = 'L';
    public static final char TYPE_DATE = 'D';
    public static final char TYPE_INTEGER = 'I';
    public static final char TYPE_DOUBLE = 'B';
    public static final char TYPE_CURRENCY = 'Y';
    public static final char TYPE_MEMO = 'M';

    private String name;
    private char type;
    private int length;
    private int decimalCount;

    public DbfField() {
        this.type = TYPE_CHARACTER;
        this.length = 64;
        this.decimalCount = 0;
    }

    public DbfField(String name, char type, int length) {
        this(name, type, length, 0);
    }

    public DbfField(String name, char type, int length, int decimalCount) {
        this.name = name;
        this.type = Character.toUpperCase(type);
        this.length = length;
        this.decimalCount = decimalCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public char getType() {
        return type;
    }

    public void setType(char type) {
        this.type = Character.toUpperCase(type);
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public int getDecimalCount() {
        return decimalCount;
    }

    public void setDecimalCount(int decimalCount) {
        this.decimalCount = decimalCount;
    }
}
