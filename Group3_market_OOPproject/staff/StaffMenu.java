package market.staff;

import market.game.ConsoleInput;
import java.util.List;

// Lets the player change the team before the store opens.
public class StaffMenu {
    private final StaffManager staff;
    private final ConsoleInput input;

    public StaffMenu(StaffManager staff, ConsoleInput input) {
        this.staff = staff;
        this.input = input;
    }

    public void show() {
        while (true) {
            List<Employee> team = staff.getEmployees();
            System.out.println("\nSTAFF");
            System.out.println("No  Name          Role          Daily pay");
            int number = 1;
            for (Employee e : team) {
                System.out.printf("%2d  %-12s  %-12s %5d TL%n",
                        number++, e.getName(), e.getRole(), e.calculatePay());
            }
            System.out.println("Wages due at closing: " + staff.dailyWages() + " TL");
            System.out.println("Cashiers: " + staff.cashierCount()
                    + (staff.cashierCount() >= 4 ? " - No checkout line" : " - Four cashiers eliminate the wait."));
            System.out.println("1 Hire    2 Dismiss    0 Back");
            int choice = input.number("Choice", 0, 2);
            if (choice == 0) return;
            if (choice == 1) hire();
            if (choice == 2) fire(team);
        }
    }

    private void hire() {
        System.out.println("1 Cashier 600 TL/day    2 Cleaner 400 TL/day    0 Back");
        int role = input.number("Role", 0, 2);
        if (role == 0) return;
        String name = input.name();
        if (role == 1) staff.hire(new Cashier(name));
        if (role == 2) staff.hire(new Cleaner(name));
    }

    private void fire(List<Employee> team) {
        if (team.isEmpty()) {
            System.out.println("No employees on staff.");
            return;
        }
        int number = input.number("Employee number (0 to go back)", 0, team.size());
        if (number == 0) return;
        Employee employee = team.get(number - 1);
        if (input.confirm("Dismiss " + employee.getName() + " from the team?")) {
            staff.fire(employee);
        }
    }
}
