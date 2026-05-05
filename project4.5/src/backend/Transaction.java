package backend;

public class Transaction {
    private int id;
    private int customerId;
    private String date;
    private String note;
    private double amount;
    private double balanceAfter;

    public Transaction(String date, String note, double amount, double balanceAfter) {
        this.date = date;
        this.note = note;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public Transaction(int id, int customerId, String date, String note, double amount, double balanceAfter) {
        this.id = id;
        this.customerId = customerId;
        this.date = date;
        this.note = note;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(double balanceAfter) { this.balanceAfter = balanceAfter; }
}
