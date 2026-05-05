package frontend;

import backend.Customer;
import backend.CustomerDAO;
import backend.Transaction;
import backend.TransactionDAO;
import frontend.components.RoundedButton;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CustomerFrame extends JFrame {
    private Customer customer;
    private CustomerDAO customerDAO;
    private TransactionDAO transactionDAO;
    private JPanel list;
    private JLabel topAmt, status;
    private EasyKhataUI parent;

    public CustomerFrame(Customer c, EasyKhataUI parent) {
        this.customer = c;
        this.parent = parent;
        this.customerDAO = new CustomerDAO();
        this.transactionDAO = new TransactionDAO();

        setTitle(c.getName() + " - Details");
        setSize(420, 700);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(67, 97, 238));
        header.setPreferredSize(new Dimension(420, 70));
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 20));

        JButton back = new JButton("←");
        back.setFont(new Font("Arial", Font.BOLD, 28));
        back.setForeground(Color.WHITE);
        back.setBackground(new Color(67, 97, 238));
        back.setBorderPainted(false);
        back.setFocusPainted(false);
        back.setContentAreaFilled(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> dispose());

        JLabel headerTitle = new JLabel(c.getName());
        headerTitle.setFont(new Font("Arial", Font.BOLD, 22));
        headerTitle.setForeground(Color.WHITE);
        headerTitle.setHorizontalAlignment(SwingConstants.CENTER);

        header.add(back, BorderLayout.WEST);
        header.add(headerTitle, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(248, 249, 252));

        // Top balance panel
        topAmt = new JLabel();
        topAmt.setFont(new Font("Arial", Font.BOLD, 32));

        status = new JLabel();
        status.setFont(new Font("Arial", Font.PLAIN, 15));
        status.setForeground(new Color(75, 85, 99));

        JPanel topContent = new JPanel(new BorderLayout());
        topContent.setOpaque(false);
        topContent.setBorder(BorderFactory.createEmptyBorder(25, 22, 25, 22));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(topAmt);
        left.add(Box.createVerticalStrut(6));
        left.add(status);

        topContent.add(left, BorderLayout.CENTER);
        contentPanel.add(topContent, BorderLayout.NORTH);

        // Transaction list
        list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(new Color(248, 249, 252));
        list.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        contentPanel.add(scroll, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

        // Bottom buttons
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(new Color(248, 249, 252));
        bottom.setBorder(BorderFactory.createEmptyBorder(15, 15, 20, 15));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 12));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        RoundedButton liye = new RoundedButton("↓ MAINE LIYE");
        liye.setBackground(new Color(76, 175, 80));
        liye.setForeground(Color.WHITE);
        liye.setFont(new Font("Arial", Font.BOLD, 14));
        liye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        RoundedButton diye = new RoundedButton("↑ MAINE DIYE");
        diye.setBackground(new Color(244, 67, 54));
        diye.setForeground(Color.WHITE);
        diye.setFont(new Font("Arial", Font.BOLD, 14));
        diye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        liye.addActionListener(e -> addTxn(-1));
        diye.addActionListener(e -> addTxn(1));

        buttonPanel.add(liye);
        buttonPanel.add(diye);

        bottom.add(buttonPanel);
        bottom.add(Box.createVerticalStrut(12));

        JPanel deletePanel = new JPanel();
        deletePanel.setOpaque(false);
        deletePanel.setLayout(new BoxLayout(deletePanel, BoxLayout.X_AXIS));
        deletePanel.add(Box.createHorizontalGlue());

        RoundedButton deleteBtn = new RoundedButton("DELETE CUSTOMER");
        deleteBtn.setBackground(new Color(244, 67, 54));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 14));
        deleteBtn.setPreferredSize(new Dimension(250, 50));
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.addActionListener(e -> deleteCustomer());

        deletePanel.add(deleteBtn);
        deletePanel.add(Box.createHorizontalGlue());

        bottom.add(deletePanel);

        add(bottom, BorderLayout.SOUTH);

        refresh();
        setVisible(true);
    }

    void addTxn(int type) {
        String a = JOptionPane.showInputDialog(this, "Enter Amount:");
        if (a == null || a.trim().isEmpty()) return;

        try {
            double amt = Double.parseDouble(a.trim());
            if (amt <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String n = JOptionPane.showInputDialog(this, "Enter Note (optional):");
            if (n == null) n = "";

            double newBalance = customer.getBalance() + (type * amt);
            customer.setBalance(newBalance);

            String d = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

            Transaction t = new Transaction(d, n.isEmpty() ? "No note" : n, type * amt, newBalance);
            t.setCustomerId(customer.getId());

            transactionDAO.addTransaction(t);
            customerDAO.updateBalance(customer.getId(), newBalance);

            refresh();
            parent.refreshList();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void deleteCustomer() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete " + customer.getName() + "?\nAll transaction history will be lost!",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                customerDAO.deleteCustomer(customer.getId());
                parent.refreshList();
                JOptionPane.showMessageDialog(this, "Customer deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    void refresh() {
        list.removeAll();
        try {
            List<Transaction> history = transactionDAO.getTransactionsByCustomerId(customer.getId());
            if (history.isEmpty()) {
                JPanel emptyPanel = new JPanel();
                emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
                emptyPanel.setBackground(new Color(248, 249, 252));
                emptyPanel.setBorder(BorderFactory.createEmptyBorder(80, 20, 80, 20));

                JLabel emptyIcon = new JLabel("📝");
                emptyIcon.setFont(new Font("Arial", Font.PLAIN, 48));
                emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel empty = new JLabel("No transactions yet");
                empty.setFont(new Font("Arial", Font.BOLD, 16));
                empty.setForeground(new Color(107, 114, 128));
                empty.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel hint = new JLabel("Click buttons below to add transactions");
                hint.setFont(new Font("Arial", Font.PLAIN, 13));
                hint.setForeground(new Color(156, 163, 175));
                hint.setAlignmentX(Component.CENTER_ALIGNMENT);

                emptyPanel.add(emptyIcon);
                emptyPanel.add(Box.createVerticalStrut(15));
                emptyPanel.add(empty);
                emptyPanel.add(Box.createVerticalStrut(8));
                emptyPanel.add(hint);

                list.add(emptyPanel);
            } else {
                for (Transaction t : history) {
                    list.add(transactionRow(t));
                    list.add(Box.createVerticalStrut(10));
                }
            }

            topAmt.setText("Rs. " + String.format("%.0f", Math.abs(customer.getBalance())));
            topAmt.setForeground(customer.getBalance() >= 0 ? new Color(244, 67, 54) : new Color(76, 175, 80));
            
            // Set background color of top section
            Container topSection = topAmt.getParent();
            if (topSection instanceof JPanel) {
                topSection.setBackground(customer.getBalance() >= 0 ? new Color(255, 235, 238) : new Color(232, 245, 233));
            }

            status.setText(customer.getBalance() > 0 ? "Maine lene hain" : customer.getBalance() < 0 ? "Maine dene hain" : "Settled");

        } catch (SQLException e) {
            e.printStackTrace();
        }

        list.revalidate();
        list.repaint();
    }

    JPanel transactionRow(Transaction t) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel date = new JLabel(t.getDate());
        date.setFont(new Font("Arial", Font.BOLD, 14));
        date.setForeground(new Color(55, 65, 81));

        JLabel note = new JLabel(t.getNote());
        note.setFont(new Font("Arial", Font.PLAIN, 13));
        note.setForeground(new Color(107, 114, 128));

        JLabel bal = new JLabel("Balance: Rs. " + String.format("%.0f", Math.abs(t.getBalanceAfter())));
        bal.setFont(new Font("Arial", Font.PLAIN, 12));
        bal.setForeground(new Color(156, 163, 175));

        leftPanel.add(date);
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(note);
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(bal);

        JLabel amount = new JLabel((t.getAmount() > 0 ? "+" : "") + "Rs. " + String.format("%.0f", Math.abs(t.getAmount())));
        amount.setFont(new Font("Arial", Font.BOLD, 18));
        amount.setForeground(t.getAmount() > 0 ? new Color(244, 67, 54) : new Color(76, 175, 80));

        row.add(leftPanel, BorderLayout.CENTER);
        row.add(amount, BorderLayout.EAST);

        return row;
    }
}
