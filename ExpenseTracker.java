import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class ExpenseTracker {

    private final ArrayList<Expense> expenses = new ArrayList<>();
    
    // Hash Tables: One tracks money spent per category, one tracks budget limits
    private final HashMap<String, Double> categoryTotals = new HashMap<>();
    private final HashMap<String, Double> categoryBudgets = new HashMap<>();
    
    // Priority Queue (Max-Heap): Keeps the biggest budget-draining expenses at the top
    private final PriorityQueue<Expense> maxHeap = new PriorityQueue<>();
    
    private final Path filePath = Path.of("data", "expenses.txt");

    public void addExpense(Expense expense) {
        expenses.add(expense);
        maxHeap.offer(expense);

        String cat = expense.getCategory().trim().toLowerCase();
        double newTotal = categoryTotals.getOrDefault(cat, 0.0) + expense.getAmount();
        categoryTotals.put(cat, newTotal);

        System.out.println("Expense added");
        checkBudgetAlert(cat, newTotal);
    }

    public void setCategoryBudget(String category, double limit) {
        String cat = category.trim().toLowerCase();
        categoryBudgets.put(cat, limit);
        System.out.printf("Budget for '%s' set to $%.2f%n", cat, limit);

        double currentSpent = categoryTotals.getOrDefault(cat, 0.0);
        checkBudgetAlert(cat, currentSpent);
    }

    // O(1) HashMap lookup to check if a category is close to or over its budget
    private void checkBudgetAlert(String cat, double spent) {
        if (!categoryBudgets.containsKey(cat)) {
            return;
        }

        double limit = categoryBudgets.get(cat);
        double remaining = limit - spent;

        if (remaining < 0) {
            System.out.printf("ALERT: Over '%s' budget by $%.2f! (Spent: $%.2f / Limit: $%.2f)%n",
                    cat, Math.abs(remaining), spent, limit);
        } else if (remaining <= limit * 0.2) {
            System.out.printf("WARNING: Only $%.2f left in '%s' budget! (Spent: $%.2f / Limit: $%.2f)%n",
                    remaining, cat, spent, limit);
        } else {
            System.out.printf("Budget status for '%s': $%.2f remaining.%n", cat, remaining);
        }
    }

    public void displayBudgetStatus() {
        if (categoryTotals.isEmpty() && categoryBudgets.isEmpty()) {
            System.out.println("No expenses or budgets recorded yet.");
            return;
        }

        List<String> categories = new ArrayList<>(categoryTotals.keySet());

        System.out.println("\nCategory Budget Report");
        System.out.println("--------------------------------");
        for (int i = 0; i < categories.size(); i++) {
            String cat = categories.get(i);
            double spent = categoryTotals.get(cat);

            if (categoryBudgets.containsKey(cat)) {
                double limit = categoryBudgets.get(cat);
                double remaining = limit - spent;
                String status = remaining < 0 ? "OVER BUDGET" : String.format("$%.2f left", remaining);
                System.out.printf("%-12s | Spent: $%-7.2f | Limit: $%-7.2f | %s%n",
                        cat, spent, limit, status);
            } else {
                System.out.printf("%-12s | Spent: $%-7.2f | No budget set%n", cat, spent);
            }
        }
    }

    public void displayTop3BiggestDrains() {
        if (maxHeap.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }

        PriorityQueue<Expense> copy = new PriorityQueue<>(maxHeap);
        int count = Math.min(3, copy.size());

        System.out.println("\nTop " + count + " Biggest Budget Drains");
        System.out.println("--------------------------------");
        for (int i = 1; i <= count; i++) {
            System.out.print(i + ". ");
            copy.poll().displayExpense();
        }
    }

    public Expense findHighestExpense() {
        return maxHeap.peek();
    }

    public void displayExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }

        System.out.println("\nYour Expenses");
        System.out.println("--------------------------------");

        for (int i = 0; i < expenses.size(); i++) {
            expenses.get(i).displayExpense();
        }
    }

    public double calculateTotal() {
        double total = 0;

        for (int i = 0; i < expenses.size(); i++) {
            total += expenses.get(i).getAmount();
        }

        return total;
    }

    public double calculateAverage() {
        if (expenses.isEmpty()) {
            return 0;
        }

        return calculateTotal() / expenses.size();
    }

    public void saveExpenses() throws IOException {
        Files.createDirectories(filePath.getParent());
        List<String> lines = new ArrayList<>();

        for (int i = 0; i < expenses.size(); i++) {
            Expense expense = expenses.get(i);

            String line =
                    expense.getName() + "\t" +
                    expense.getCategory() + "\t" +
                    expense.getAmount();

            lines.add(line);
        }

        Files.write(filePath, lines);
        System.out.println("Expenses saved successfully");
    }

    public void loadExpenses() throws IOException {
        if (!Files.exists(filePath)) {
            System.out.println("No saved expenses found");
            return;
        }

        List<String> lines = Files.readAllLines(filePath);
        expenses.clear();
        categoryTotals.clear();
        maxHeap.clear();

        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("\t", -1);

            if (parts.length != 3) {
                System.out.println("Skipping an invalid record");
                continue;
            }

            try {
                String name = parts[0];
                String category = parts[1];
                double amount = Double.parseDouble(parts[2]);

                addExpense(new Expense(name, category, amount));
            } catch (NumberFormatException error) {
                System.out.println("Skipping an invalid amount");
            }
        }
        System.out.println("Expenses loaded successfully");
    }
}
