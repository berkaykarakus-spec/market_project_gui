package market.staff;

// Shares the name and role across employees. Subclasses provide their own daily pay.
public abstract class Employee implements Payable {
    private final String name;
    private final String role;

    protected Employee(String name, String role) {
        this.name = name;
        this.role = role;
    }

    public String getName() { return name; }
    public String getRole() { return role; }

    @Override
    public abstract int calculatePay();
}
