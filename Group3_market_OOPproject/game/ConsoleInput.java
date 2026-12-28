package market.game;

import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public int number(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " > ");
            String line = scanner.nextLine().trim();
            try {
                // not numeric input triggers the catch block and the player can try again.
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
                continue;
            }
            System.out.println("Enter a number between " + min + " and " + max + ".");
        }
    }

    public boolean confirm(String question) {
        return number(question + " (1 Yes, 0 No)", 0, 1) == 1;
    }

    public String name() {
        while (true) {
            System.out.print("Name (1-12 characters) > ");
            String value = scanner.nextLine().trim();
            if (!value.isEmpty() && value.length() <= 12) return value;
        }
    }
}
