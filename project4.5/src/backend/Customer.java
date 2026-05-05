package backend;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private int id;
    private String name;
    private String mobile;
    private double balance;
    private List<Transaction> history;

    public Customer(String name, String mobile) {
        this.name = name;
        this.mobile = mobile;
        this.balance = 0;
        this.history = new ArrayList<>();
    }

    public Customer(int id, String name, String mobile, double balance) {
        this.id = id;
        this.name = name;
        this.mobile = mobile;
        this.balance = balance;
        this.history = new ArrayList<>();
    }

    // Getters and Setters (Encapsulation)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public List<Transaction> getHistory() { return history; }
    public void setHistory(List<Transaction> history) { this.history = history; }
}
