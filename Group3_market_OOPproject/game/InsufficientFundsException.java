package market.game;

// Signals that the store cannot afford an order. The stock menu handles this error.
public class InsufficientFundsException extends IllegalStateException {
    public InsufficientFundsException() {
        super("Insufficient funds. The order was not placed.");
    }
}
