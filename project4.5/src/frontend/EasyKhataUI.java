package frontend;

import backend.Customer;
import backend.CustomerDAO;
import backend.Transaction;
import backend.TransactionDAO;
import frontend.components.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class EasyKhataUI extends JFrame {

    CardLayout cardLayout;
    JPanel mainPanel, listPanel;
    JScrollPane scrollPane;
    JLabel totalReceiveLabel, totalGiveLabel;
    JTextField nameField, mobileField;

    CustomerDAO customerDAO = new CustomerDAO();
    TransactionDAO transactionDAO = new TransactionDAO();

    public EasyKhataUI() {
        setTitle("EasyKhata - Digital Khata Book");
        setSize(420, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(mainScreen(), "LIST");
        mainPanel.add(addCustomerScreen(), "ADD");

        add(mainPanel);
        setLocationRelativeTo(null);
        setVisible(true);
        refreshList();
    }

    // ================= MAIN SCREEN =================
    JPanel mainScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 252));

        // Header with app title
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(67, 97, 238));
        header.setPreferredSize(new Dimension(420, 70));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel appTitle = new JLabel("EasyKhata");
        appTitle.setFont(new Font("Arial", Font.BOLD, 22));
        appTitle.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Digital Khata Book");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(new Color(200, 210, 255));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(appTitle);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        panel.add(header, BorderLayout.NORTH);

        // Main content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(248, 249, 252));

        // Top summary panel
        JPanel top = new JPanel(new GridLayout(1, 2, 15, 15));
        top.setBorder(BorderFactory.createEmptyBorder(20, 15, 15, 15));
        top.setBackground(new Color(248, 249, 252));

        JPanel receiveBox = summaryBox("Rs. 0", "Maine lene hain", new Color(255, 235, 238), new Color(244, 67, 54));
        JPanel giveBox = summaryBox("Rs. 0", "Maine dene hain", new Color(232, 245, 233), new Color(76, 175, 80));

        // Extract labels for updating
        totalReceiveLabel = (JLabel) ((JPanel) receiveBox.getComponent(1)).getComponent(0);
        totalGiveLabel = (JLabel) ((JPanel) giveBox.getComponent(1)).getComponent(0);

        top.add(receiveBox);
        top.add(giveBox);

        contentPanel.add(top, BorderLayout.NORTH);

        // Customer list panel
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(new Color(248, 249, 252));
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(contentPanel, BorderLayout.CENTER);

        // Bottom buttons panel
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(new Color(248, 249, 252));
        bottom.setBorder(BorderFactory.createEmptyBorder(15, 15, 20, 15));

        // Two buttons row
        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonRow.setOpaque(false);
        buttonRow.setMaximumSize(new Dimension(380, 55));

        // Add customer button
        RectButton add = new RectButton("+ ADD CUSTOMER");
        add.setBackground(Color.BLACK);
        add.setForeground(Color.WHITE);
        add.setFont(new Font("Arial", Font.BOLD, 14));
        add.setFocusPainted(false);
        add.setBorderPainted(false);
        add.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        add.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                add.setBackground(new Color(40, 40, 40));
            }
            public void mouseExited(MouseEvent e) {
                add.setBackground(Color.BLACK);
            }
        });
        add.addActionListener(e -> {
            nameField.setText("");
            mobileField.setText("");
            cardLayout.show(mainPanel, "ADD");
        });

        // Calculator button
        RectButton calc = new RectButton("- SPLIT BILL");
        calc.setBackground(new Color(67, 97, 238));
        calc.setForeground(Color.WHITE);
        calc.setFont(new Font("Arial", Font.BOLD, 14));
        calc.setFocusPainted(false);
        calc.setBorderPainted(false);
        calc.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        calc.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                calc.setBackground(new Color(57, 87, 228));
            }
            public void mouseExited(MouseEvent e) {
                calc.setBackground(new Color(67, 97, 238));
            }
        });
        calc.addActionListener(e -> showBillSplitter());

        buttonRow.add(add);
        buttonRow.add(calc);

        bottom.add(buttonRow);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ================= BILL SPLITTER =================
    void showBillSplitter() {
        List<Customer> customers;
        try {
            customers = customerDAO.getAllCustomers();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (customers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No customers added yet!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Split Bill", true);
        dialog.setSize(400, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(67, 97, 238));
        header.setPreferredSize(new Dimension(400, 60));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Split Bill Equally");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        dialog.add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Amount input
        JLabel amtLabel = new JLabel("Total Bill Amount:");
        amtLabel.setFont(new Font("Arial", Font.BOLD, 14));
        amtLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField amtField = new JTextField();
        amtField.setFont(new Font("Arial", Font.PLAIN, 16));
        amtField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        amtField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 2),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        amtField.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(amtLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(amtField);
        content.add(Box.createVerticalStrut(20));

        // Customer selection
        JLabel custLabel = new JLabel("Select Customers:");
        custLabel.setFont(new Font("Arial", Font.BOLD, 14));
        custLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(custLabel);
        content.add(Box.createVerticalStrut(10));

        JPanel checkPanel = new JPanel();
        checkPanel.setLayout(new BoxLayout(checkPanel, BoxLayout.Y_AXIS));
        checkPanel.setBackground(Color.WHITE);

        ArrayList<JCheckBox> checkboxes = new ArrayList<>();
        ArrayList<Customer> currentCustomers = (ArrayList<Customer>) customers;
        for (Customer c : currentCustomers) {
            JCheckBox cb = new JCheckBox(c.getName() + " (" + c.getMobile() + ")");
            cb.setFont(new Font("Arial", Font.PLAIN, 14));
            cb.setBackground(Color.WHITE);
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            checkboxes.add(cb);
            checkPanel.add(cb);
            checkPanel.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(checkPanel);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(scroll);
        content.add(Box.createVerticalStrut(20));

        // Split button
        RoundedButton splitBtn = new RoundedButton("CALCULATE SPLIT", 0);
        splitBtn.setBackground(new Color(76, 175, 80));
        splitBtn.setForeground(Color.WHITE);
        splitBtn.setFont(new Font("Arial", Font.BOLD, 15));
        splitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        splitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        splitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        splitBtn.addActionListener(e -> {
            try {
                double total = Double.parseDouble(amtField.getText().trim());
                if (total <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Amount must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                ArrayList<Customer> selected = new ArrayList<>();
                for (int i = 0; i < checkboxes.size(); i++) {
                    if (checkboxes.get(i).isSelected()) {
                        selected.add(currentCustomers.get(i));
                    }
                }

                if (selected.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Select at least one customer!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                dialog.dispose();
                showBillReceipt(total, selected);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        content.add(splitBtn);
        dialog.add(content, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    // ================= BILL RECEIPT =================
    void showBillReceipt(double total, ArrayList<Customer> selected) {
        JDialog receipt = new JDialog(this, "Bill Receipt", true);
        receipt.setSize(420, 600);
        receipt.setLocationRelativeTo(this);
        receipt.setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(67, 97, 238));
        header.setPreferredSize(new Dimension(420, 60));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Bill Receipt");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        receipt.add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(248, 249, 252));
        content.setBorder(BorderFactory.createEmptyBorder(25, 20, 20, 20));

        // Receipt box
        JPanel receiptBox = new JPanel();
        receiptBox.setLayout(new BoxLayout(receiptBox, BoxLayout.Y_AXIS));
        receiptBox.setBackground(Color.WHITE);
        receiptBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        receiptBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Total amount
        JLabel totalLabel = new JLabel("TOTAL AMOUNT");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalLabel.setForeground(new Color(107, 114, 128));
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel totalAmt = new JLabel("Rs. " + String.format("%.2f", total));
        totalAmt.setFont(new Font("Arial", Font.BOLD, 32));
        totalAmt.setForeground(new Color(67, 97, 238));
        totalAmt.setAlignmentX(Component.CENTER_ALIGNMENT);

        receiptBox.add(totalLabel);
        receiptBox.add(Box.createVerticalStrut(8));
        receiptBox.add(totalAmt);
        receiptBox.add(Box.createVerticalStrut(20));

        // Divider
        JSeparator sep1 = new JSeparator();
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep1.setForeground(new Color(229, 231, 235));
        receiptBox.add(sep1);
        receiptBox.add(Box.createVerticalStrut(20));

        // Division info
        double perPerson = total / selected.size();

        JLabel divLabel = new JLabel("SPLIT AMONG " + selected.size() + " PEOPLE");
        divLabel.setFont(new Font("Arial", Font.BOLD, 12));
        divLabel.setForeground(new Color(107, 114, 128));
        divLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel perPersonAmt = new JLabel("Rs. " + String.format("%.2f", perPerson) + " per person");
        perPersonAmt.setFont(new Font("Arial", Font.BOLD, 20));
        perPersonAmt.setForeground(new Color(76, 175, 80));
        perPersonAmt.setAlignmentX(Component.CENTER_ALIGNMENT);

        receiptBox.add(divLabel);
        receiptBox.add(Box.createVerticalStrut(8));
        receiptBox.add(perPersonAmt);
        receiptBox.add(Box.createVerticalStrut(20));

        // Another divider
        JSeparator sep2 = new JSeparator();
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep2.setForeground(new Color(229, 231, 235));
        receiptBox.add(sep2);
        receiptBox.add(Box.createVerticalStrut(15));

        // Customer list
        JLabel custListLabel = new JLabel("CUSTOMERS:");
        custListLabel.setFont(new Font("Arial", Font.BOLD, 13));
        custListLabel.setForeground(new Color(55, 65, 81));
        custListLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        receiptBox.add(custListLabel);
        receiptBox.add(Box.createVerticalStrut(12));

        for (Customer c : selected) {
            JPanel custRow = new JPanel(new BorderLayout());
            custRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
            custRow.setOpaque(false);

            JLabel custName = new JLabel("• " + c.getName());
            custName.setFont(new Font("Arial", Font.PLAIN, 14));
            custName.setForeground(new Color(31, 41, 55));

            JLabel custAmt = new JLabel("Rs. " + String.format("%.2f", perPerson));
            custAmt.setFont(new Font("Arial", Font.BOLD, 14));
            custAmt.setForeground(new Color(244, 67, 54));

            custRow.add(custName, BorderLayout.WEST);
            custRow.add(custAmt, BorderLayout.EAST);

            receiptBox.add(custRow);
            receiptBox.add(Box.createVerticalStrut(8));
        }

        content.add(receiptBox);
        content.add(Box.createVerticalStrut(25));

        // Add to accounts button
        RoundedButton addBtn = new RoundedButton("ADD TO ACCOUNTS", 0);
        addBtn.setBackground(new Color(67, 97, 238));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Arial", Font.BOLD, 15));
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addBtn.addActionListener(e -> {
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

            try {
                for (Customer c : selected) {
                    double newBalance = c.getBalance() + perPerson;
                    c.setBalance(newBalance);
                    
                    Transaction t = new Transaction(date, "Split bill (Rs. " + String.format("%.0f", total) + " ÷ " + selected.size() + ")", perPerson, newBalance);
                    t.setCustomerId(c.getId());
                    
                    transactionDAO.addTransaction(t);
                    customerDAO.updateBalance(c.getId(), newBalance);
                }
                refreshList();
                receipt.dispose();
                JOptionPane.showMessageDialog(this, "Bill added to customer accounts!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        content.add(addBtn);

        receipt.add(content, BorderLayout.CENTER);
        receipt.setVisible(true);
    }

    // ================= ADD CUSTOMER SCREEN =================
    JPanel addCustomerScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 252));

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
        back.addActionListener(e -> cardLayout.show(mainPanel, "LIST"));

        JLabel title = new JLabel("Add New Customer");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        header.add(back, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(248, 249, 252));
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));

        // Customer Name
        JLabel nameLabel = new JLabel("Customer Name");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 15));
        nameLabel.setForeground(new Color(55, 65, 81));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 16));
        nameField.setMaximumSize(new Dimension(380, 50));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 2, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(nameLabel);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(25));

        // Mobile Number
        JLabel mobileLabel = new JLabel("Mobile Number");
        mobileLabel.setFont(new Font("Arial", Font.BOLD, 15));
        mobileLabel.setForeground(new Color(55, 65, 81));
        mobileLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mobileField = new JTextField();
        mobileField.setFont(new Font("Arial", Font.PLAIN, 16));
        mobileField.setMaximumSize(new Dimension(380, 50));
        mobileField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 2, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        mobileField.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(mobileLabel);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(mobileField);
        formPanel.add(Box.createVerticalStrut(40));

        // Save button
        RoundedButton save = new RoundedButton("SAVE CUSTOMER", 0);
        save.setFont(new Font("Arial", Font.BOLD, 16));
        save.setBackground(new Color(76, 175, 80));
        save.setForeground(Color.WHITE);
        save.setFocusPainted(false);
        save.setBorderPainted(false);
        save.setMaximumSize(new Dimension(380, 55));
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        save.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                save.setBackground(new Color(56, 142, 60));
            }
            public void mouseExited(MouseEvent e) {
                save.setBackground(new Color(76, 175, 80));
            }
        });
        save.addActionListener(e -> saveCustomer());

        formPanel.add(save);

        panel.add(formPanel, BorderLayout.CENTER);

        return panel;
    }

    // ================= SAVE CUSTOMER =================
    void saveCustomer() {
        String name = nameField.getText().trim();
        String mobile = mobileField.getText().trim();

        if (name.isEmpty() || mobile.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!name.matches("[a-zA-Z ]+")) {
            JOptionPane.showMessageDialog(this, "Invalid name! Only alphabets allowed.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!mobile.matches("\\d{10,15}")) {
            JOptionPane.showMessageDialog(this, "Mobile must be 10-15 digits!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            customerDAO.addCustomer(new Customer(name, mobile));
            JOptionPane.showMessageDialog(this, "Customer added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            nameField.setText("");
            mobileField.setText("");

            refreshList();
            cardLayout.show(mainPanel, "LIST");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= REFRESH LIST =================
    public void refreshList() {
        listPanel.removeAll();
        double receive = 0, give = 0;

        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer c : customers) {
                listPanel.add(customerRow(c));
                listPanel.add(Box.createVerticalStrut(10));
                if (c.getBalance() > 0) receive += c.getBalance();
                else give += Math.abs(c.getBalance());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        totalReceiveLabel.setText("Rs. " + String.format("%.0f", receive));
        totalGiveLabel.setText("Rs. " + String.format("%.0f", give));

        listPanel.revalidate();
        listPanel.repaint();
    }

    // ================= CUSTOMER ROW =================
    JPanel customerRow(Customer c) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        // Left side - Avatar and Info
        JPanel leftPanel = new JPanel(new BorderLayout(12, 0));
        leftPanel.setOpaque(false);

        // Circular Avatar with initials
        CircularAvatar avatar = new CircularAvatar(getInitials(c.getName()));
        avatar.setPreferredSize(new Dimension(50, 50));

        // Info panel
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel name = new JLabel(c.getName());
        name.setFont(new Font("Arial", Font.BOLD, 16));
        name.setForeground(new Color(31, 41, 55));

        JLabel mobile = new JLabel(c.getMobile());
        mobile.setFont(new Font("Arial", Font.PLAIN, 13));
        mobile.setForeground(new Color(107, 114, 128));

        info.add(name);
        info.add(Box.createVerticalStrut(3));
        info.add(mobile);

        leftPanel.add(avatar, BorderLayout.WEST);
        leftPanel.add(info, BorderLayout.CENTER);

        // Right side - Balance in rounded label
        RoundedLabel balance = new RoundedLabel("Rs. " + String.format("%.0f", Math.abs(c.getBalance())));
        balance.setFont(new Font("Arial", Font.BOLD, 15));

        if (c.getBalance() > 0) {
            balance.setForeground(Color.WHITE);
            balance.setBackground(new Color(244, 67, 54));
        } else if (c.getBalance() < 0) {
            balance.setForeground(Color.WHITE);
            balance.setBackground(new Color(76, 175, 80));
        } else {
            balance.setForeground(new Color(107, 114, 128));
            balance.setBackground(new Color(238, 238, 238));
        }

        row.add(leftPanel, BorderLayout.CENTER);
        row.add(balance, BorderLayout.EAST);

        // Click handler
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    new CustomerFrame(c, EasyKhataUI.this);
                }
            }
            public void mouseEntered(MouseEvent e) {
                row.setBackground(new Color(249, 250, 251));
            }
            public void mouseExited(MouseEvent e) {
                row.setBackground(Color.WHITE);
            }
        });

        return row;
    }

    // ================= GET INITIALS =================
    String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        } else {
            return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
    }

    // ================= SUMMARY BOX =================
    JPanel summaryBox(String amt, String text, Color bg, Color iconColor) {
        // Create custom rounded panel
        RoundedPanel p = new RoundedPanel(20);
        p.setLayout(new BorderLayout(10, 10));
        p.setBackground(bg);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Circular icon with filled background
        FilledCircularIcon icon = new FilledCircularIcon(text.contains("lene") ? "↓" : "↑", iconColor);
        icon.setPreferredSize(new Dimension(45, 45));

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);

        JLabel a = new JLabel(amt);
        a.setFont(new Font("Arial", Font.BOLD, 20));
        a.setForeground(iconColor);

        JLabel t = new JLabel(text);
        t.setFont(new Font("Arial", Font.BOLD, 13));
        t.setForeground(iconColor);

        rightPanel.add(a);
        rightPanel.add(Box.createVerticalStrut(3));
        rightPanel.add(t);

        p.add(icon, BorderLayout.WEST);
        p.add(rightPanel, BorderLayout.CENTER);

        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new AuthFrame();
        });
    }
}
