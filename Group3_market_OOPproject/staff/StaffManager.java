package market.staff;

import java.util.ArrayList;
import java.util.List;

// Keeps both staff roles in one list and counts them separately for the simulation.
public class StaffManager {
    private final List<Employee> employees = new ArrayList<>();

    public StaffManager() {
        employees.add(new Cashier("Ahmet"));
        employees.add(new Cleaner("Ayşe"));
    }

    public void hire(Employee employee) {
        employees.add(employee);
    }

    public void fire(Employee employee) {
        employees.remove(employee);
    }

    public List<Employee> getEmployees() {
        return List.copyOf(employees);
    }

    public int cashierCount() {
        int count = 0;
        for (Employee employee : employees) {
            if (employee instanceof Cashier) count++;
        }
        return count;
    }

    public int cleanerCount() {
        int count = 0;
        for (Employee employee : employees) {
            if (employee instanceof Cleaner) count++;
        }
        return count;
    }

    // Java calls the correct calculatePay method for each employee in the list.
    public int dailyWages() {
        int total = 0;
        for (Employee employee : employees) {
            total += employee.calculatePay();
        }
        return total;
    }
}
