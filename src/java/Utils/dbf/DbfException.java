package Utils.dbf;

/**
 * Исключение при чтении или записи DBF-файлов (Java 7, без внешних библиотек).
 */
public class DbfException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DbfException(String message) {
        super(message);
    }

    public DbfException(String message, Throwable cause) {
        super(message, cause);
    }

    public DbfException(Throwable cause) {
        super(cause);
    }
}
