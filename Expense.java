public class Expense implements Comparable<Expense> {

    private String name;
    private String category;
    private double amount;

    public Expense(String name, String category, double amount) {
        this.name = name;
        this.category = category;
        this.amount = amount;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public int compareTo(Expense other) {
        return Double.compare(other.amount, this.amount);
    }

    public void displayExpense() {
        System.out.printf(
            "Expense: %s | Category: %s | Amount: %.2f%n",
            name,
            category,
            amount
        );
    }
}
