package exceptions;

public class WarehouseOverflowException extends RuntimeException {
    public WarehouseOverflowException(String message) {
        super(message);
    }
}
