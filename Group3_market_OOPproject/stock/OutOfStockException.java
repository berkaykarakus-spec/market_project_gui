package market.stock;

// Indicates that the requested quantity exceeds the available stock.
public class OutOfStockException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public OutOfStockException(String code) {
        super(code + ": not enough stock.");
    }
}
