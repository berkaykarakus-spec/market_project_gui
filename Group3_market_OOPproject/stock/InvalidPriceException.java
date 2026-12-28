package market.stock;

// Rejects an invalid selling price before the old price can be overwritten.
public class InvalidPriceException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InvalidPriceException() {
        super("Price must be between 1 and 999 TL.");
    }
}
