package market.stock;

// Defines the date check used when removing unsold stock at closing.
public interface Expirable {
    boolean expiresOnOrBefore(int day);
}
