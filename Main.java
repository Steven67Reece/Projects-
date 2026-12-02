import java.io.IOException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scan = new Scanner(System.in);
        ExpenseTracker tracker = new ExpenseTracker();
        boolean running = true;

        System.out.println("Welcome to Expense & Budget Manager");

        while (running) {

            showMenu();

            int choice = readMenuChoice(scan);

            switch (choice) {
                case 1:
                    addNewExpense(scan, tracker);
                    break;

                case 2:
                    tracker.displayExpenses();
                    break;

                case 3:
                    showSummary(tracker);
                    break;

                case 4:
                    setBudget(scan, tracker);
                    break;

                case 5:
                    tracker.displayBudgetStatus();
                    break;

                case 6:
                    tracker.displayTop3BiggestDrains();
                    break;

                case 7:
                    saveExpenses(tracker);
                    break;

                case 8:
                    loadExpenses(tracker);
                    break;

                case 9:
                    running = false;
                    System.out.println("Thank you for using Expense & Budget Manager");
                    break;

                default:
                    System.out.println("Please select a valid option");
            }
        }

        scan.close();
    }

    private static void showMenu() {
        System.out.println("\n==== EXPENSE & BUDGET MANAGER ====");
        System.out.println("1. Add an Expense");
        System.out.println("2. View all Expenses");
        System.out.println("3. View spending summary");
        System.out.println("4. Set category budget");
        System.out.println("5. View category budget report");
        System.out.println("6. View Top 3 biggest budget drains");
        System.out.println("7. Save expenses");
        System.out.println("8. Load Expenses");
        System.out.println("9. Exit");
    }

    private static int readMenuChoice(Scanner scan) {
        System.out.print("Choose an option: ");

        try {
            return Integer.parseInt(scan.nextLine().trim());
        } catch (NumberFormatException error) {
            return -1;
        }
    }

    private static void addNewExpense(
            Scanner scan,
            ExpenseTracker tracker) {

        System.out.print("Expense name: ");
        String name = scan.nextLine().trim();

        System.out.print("Category: ");
        String category = scan.nextLine().trim();

        if (name.isEmpty() ||
                category.isEmpty() ||
                name.contains("\t") ||
                category.contains("\t")) {

            System.out.println("Enter a valid name and category");
            return;
        }

        System.out.print("Amount in USD: ");

        try {
            double amount =
                    Double.parseDouble(
                            scan.nextLine().trim());

            if (!Double.isFinite(amount) || amount <= 0) {
                System.out.println(
                        "Amount must be greater than zero");
                return;
            }

            Expense expense =
                    new Expense(name, category, amount);

            tracker.addExpense(expense);

        } catch (NumberFormatException error) {
            System.out.println(
                    "Please enter a valid number");
        }
    }

    private static void setBudget(
            Scanner scan,
            ExpenseTracker tracker) {

        System.out.print("Category name: ");
        String category = scan.nextLine().trim();

        if (category.isEmpty()) {
            System.out.println("Enter a valid category");
            return;
        }

        System.out.print("Budget limit in USD: ");

        try {
            double limit =
                    Double.parseDouble(
                            scan.nextLine().trim());

            if (!Double.isFinite(limit) || limit <= 0) {
                System.out.println(
                        "Budget limit must be greater than zero");
                return;
            }

            tracker.setCategoryBudget(category, limit);

        } catch (NumberFormatException error) {
            System.out.println(
                    "Please enter a valid number");
        }
    }

    private static void showSummary(
            ExpenseTracker tracker) {

        System.out.printf(
                "Total Spending: %.2f%n",
                tracker.calculateTotal());

        System.out.printf(
                "Average Expense: %.2f%n",
                tracker.calculateAverage());

        Expense highest =
                tracker.findHighestExpense();

        if (highest != null) {
            System.out.println(
                    "Highest Expense:");
            highest.displayExpense();
        }
    }

    private static void saveExpenses(
            ExpenseTracker tracker) {

        try {
            tracker.saveExpenses();
        } catch (IOException error) {
            System.out.println(
                    "Error saving expenses.");
        }
    }

    private static void loadExpenses(
            ExpenseTracker tracker) {

        try {
            tracker.loadExpenses();
        } catch (IOException error) {
            System.out.println(
                    "Error loading expenses.");
        }
    }
}
