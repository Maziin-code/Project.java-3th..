package com.autodrive.views;

import com.autodrive.dao.DashboardDAO;
import com.autodrive.models.Customer;
import com.autodrive.models.Payment;
import com.autodrive.models.User;
import com.autodrive.services.CustomerService;
import com.autodrive.services.DatabaseBackupService;
import com.autodrive.services.DashboardService;
import com.autodrive.services.PaymentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MainDashboardFrame extends JFrame {
    private final User user;
    private final DashboardService dashboardService = new DashboardService();
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final List<JButton> navigationButtons = new ArrayList<>();
    private final CarsManagementFrame carsPage = new CarsManagementFrame();
    private final RentalContractFrame rentalsPage;
    private final CustomerPage customersPage = new CustomerPage();
    private final PaymentPage paymentsPage = new PaymentPage();
    private final OverviewPage overviewPage;
    private JLabel pageTitle;
    private JButton backupButton;

    public MainDashboardFrame(User user) {
        this.user = user;
        rentalsPage = new RentalContractFrame(user);
        overviewPage = new OverviewPage();
        setTitle("AutoDrive | Operations");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 700));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildWorkspace(), BorderLayout.CENTER);
        showPage("overview", "Overview");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.NAVY);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("AutoDrive");
        name.setForeground(UITheme.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 25));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tagline = new JLabel("RENTAL MANAGEMENT");
        tagline.setForeground(new Color(142, 155, 181));
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 9));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(name);
        brand.add(Box.createVerticalStrut(5));
        brand.add(tagline);
        top.add(brand);
        top.add(Box.createVerticalStrut(31));

        JLabel section = new JLabel("WORKSPACE");
        section.setForeground(new Color(142, 155, 181));
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setBorder(BorderFactory.createEmptyBorder(0, 10, 11, 0));
        top.add(section);

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 7));
        nav.setOpaque(false);
        addNavButton(nav, "Overview", "overview");
        addNavButton(nav, "Fleet", "cars");
        addNavButton(nav, "Customers", "customers");
        addNavButton(nav, "Rentals", "rentals");
        addNavButton(nav, "Payments", "payments");
        top.add(nav);
        sidebar.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        JPanel userCard = new JPanel(new BorderLayout(10, 2));
        userCard.setBackground(UITheme.NAVY_LIGHT);
        userCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 10));
        JLabel avatar = new JLabel(initials(user.getUsername()), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(57, 75, 111));
        avatar.setForeground(UITheme.WHITE);
        avatar.setFont(UITheme.MEDIUM);
        avatar.setPreferredSize(new Dimension(37, 37));
        JPanel userInfo = new JPanel();
        userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        JLabel username = new JLabel(user.getUsername());
        username.setForeground(UITheme.WHITE);
        username.setFont(UITheme.MEDIUM);
        JLabel role = new JLabel(user.getRole());
        role.setForeground(new Color(174, 185, 204));
        role.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        userInfo.add(username);
        userInfo.add(Box.createVerticalStrut(3));
        userInfo.add(role);
        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userInfo, BorderLayout.CENTER);
        JButton logout = new JButton("Sign out");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setForeground(new Color(198, 208, 225));
        logout.setBackground(UITheme.NAVY);
        logout.setFont(UITheme.REGULAR);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(13, 9, 5, 9));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> signOut());
        bottom.add(userCard);
        bottom.add(logout);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel nav, String label, String key) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UITheme.REGULAR);
        button.setForeground(new Color(190, 201, 219));
        button.setBackground(UITheme.NAVY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showPage(key, label));
        navigationButtons.add(button);
        nav.add(button);
    }

    private JPanel buildWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(UITheme.BACKGROUND);

        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(UITheme.WHITE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(15, 28, 15, 28)));
        pageTitle = new JLabel("Overview");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pageTitle.setForeground(UITheme.TEXT);
        JLabel account = new JLabel("Signed in as " + user.getUsername());
        account.setFont(UITheme.REGULAR);
        account.setForeground(UITheme.MUTED);
        JPanel topbarActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        topbarActions.setOpaque(false);
        backupButton = UITheme.button("Back up database", false);
        backupButton.addActionListener(e -> backupDatabase());
        topbarActions.add(backupButton);
        topbarActions.add(account);
        topbar.add(pageTitle, BorderLayout.WEST);
        topbar.add(topbarActions, BorderLayout.EAST);

        pages.setBackground(UITheme.BACKGROUND);
        pages.setBorder(BorderFactory.createEmptyBorder(26, 28, 28, 28));
        pages.add(overviewPage, "overview");
        pages.add(carsPage, "cars");
        pages.add(customersPage, "customers");
        pages.add(rentalsPage, "rentals");
        pages.add(paymentsPage, "payments");
        workspace.add(topbar, BorderLayout.NORTH);
        workspace.add(pages, BorderLayout.CENTER);
        return workspace;
    }

    private void showPage(String key, String title) {
        pageTitle.setText(title);
        pageLayout.show(pages, key);
        for (JButton button : navigationButtons) {
            boolean selected = button.getText().equals(title);
            button.setBackground(selected ? UITheme.NAVY_LIGHT : UITheme.NAVY);
            button.setForeground(selected ? UITheme.WHITE : new Color(190, 201, 219));
        }
        if ("overview".equals(key)) {
            overviewPage.refresh();
        } else if ("cars".equals(key)) {
            carsPage.refresh();
        } else if ("customers".equals(key)) {
            customersPage.refresh();
        } else if ("rentals".equals(key)) {
            rentalsPage.refresh();
        } else if ("payments".equals(key)) {
            paymentsPage.refresh();
        }
    }

    private void signOut() {
        int answer = JOptionPane.showConfirmDialog(this, "Sign out of AutoDrive?",
                "Confirm sign out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void backupDatabase() {
        Path backupDirectory = Path.of(System.getProperty("user.home"), "Documents",
                "AutoDriveBackups");
        try {
            Files.createDirectories(backupDirectory);
        } catch (IOException ex) {
            CarsManagementFrame.showError("Could not create the default backup folder:\n"
                    + ex.getMessage());
            return;
        }

        JFileChooser chooser = new JFileChooser(backupDirectory.toFile());
        chooser.setDialogTitle("Choose a folder for the database backup");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destination = chooser.getSelectedFile().toPath();
        backupButton.setEnabled(false);
        backupButton.setText("Creating backup...");
        new SwingWorker<Path, Void>() {
            @Override
            protected Path doInBackground() throws IOException, InterruptedException {
                return new DatabaseBackupService().createBackup(destination);
            }

            @Override
            protected void done() {
                backupButton.setEnabled(true);
                backupButton.setText("Back up database");
                try {
                    Path backupFile = get();
                    JOptionPane.showMessageDialog(MainDashboardFrame.this,
                            "Database backup created successfully:\n" + backupFile,
                            "Backup complete", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    CarsManagementFrame.showError("Backup was interrupted. Please try again.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    CarsManagementFrame.showError("Could not create the database backup.\n"
                            + (cause == null ? "Unknown error." : cause.getMessage()));
                }
            }
        }.execute();
    }

    private String initials(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "AD";
        }
        String trimmed = value.trim();
        return trimmed.substring(0, Math.min(2, trimmed.length())).toUpperCase();
    }

    private final class OverviewPage extends JPanel {
        private final JLabel[] values = new JLabel[5];
        private final DefaultTableModel recentModel = new DefaultTableModel(
                new Object[]{"CONTRACT", "CUSTOMER", "VEHICLE", "RETURN DUE", "STATUS"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        private final JTable recentTable = new JTable(recentModel);

        OverviewPage() {
            setLayout(new BorderLayout(0, 20));
            setOpaque(false);
            JPanel intro = new JPanel(new BorderLayout());
            intro.setOpaque(false);
            JPanel copy = new JPanel();
            copy.setOpaque(false);
            copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
            JLabel title = new JLabel("Good to see you, " + user.getUsername());
            title.setFont(UITheme.TITLE);
            title.setForeground(UITheme.TEXT);
            JLabel subtitle = new JLabel("Here is what is happening with your fleet today.");
            subtitle.setFont(UITheme.REGULAR);
            subtitle.setForeground(UITheme.MUTED);
            copy.add(title);
            copy.add(Box.createVerticalStrut(6));
            copy.add(subtitle);
            JButton newRental = UITheme.button("+ New rental", true);
            newRental.addActionListener(e -> showPage("rentals", "Rentals"));
            intro.add(copy, BorderLayout.WEST);
            intro.add(newRental, BorderLayout.EAST);

            JPanel metrics = new JPanel(new GridLayout(1, 5, 12, 0));
            metrics.setOpaque(false);
            addMetric(metrics, "TOTAL VEHICLES", "0", "in your fleet", UITheme.BLUE);
            addMetric(metrics, "AVAILABLE NOW", "0", "ready to rent", new Color(29, 160, 112));
            addMetric(metrics, "ACTIVE RENTALS", "0", "on the road", new Color(224, 148, 48));
            addMetric(metrics, "CUSTOMERS", "0", "registered profiles", new Color(135, 96, 220));
            addMetric(metrics, "PAID REVENUE", "0 EGP", "collected to date", new Color(30, 157, 177));

            JPanel recent = UITheme.card(new BorderLayout(0, 12));
            JPanel recentHeader = new JPanel(new BorderLayout());
            recentHeader.setOpaque(false);
            JLabel recentTitle = new JLabel("Recent rental activity");
            recentTitle.setFont(UITheme.MEDIUM);
            recentTitle.setForeground(UITheme.TEXT);
            JButton viewAll = new JButton("View all rentals");
            viewAll.setFont(new Font("Segoe UI", Font.BOLD, 12));
            viewAll.setForeground(UITheme.BLUE);
            viewAll.setBorderPainted(false);
            viewAll.setContentAreaFilled(false);
            viewAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            viewAll.addActionListener(e -> showPage("rentals", "Rentals"));
            recentHeader.add(recentTitle, BorderLayout.WEST);
            recentHeader.add(viewAll, BorderLayout.EAST);
            UITheme.styleTable(recentTable);
            recentTable.setAutoCreateRowSorter(true);
            recent.add(recentHeader, BorderLayout.NORTH);
            recent.add(new JScrollPane(recentTable), BorderLayout.CENTER);

            add(intro, BorderLayout.NORTH);
            JPanel center = new JPanel(new BorderLayout(0, 18));
            center.setOpaque(false);
            center.add(metrics, BorderLayout.NORTH);
            center.add(recent, BorderLayout.CENTER);
            add(center, BorderLayout.CENTER);
        }

        private void addMetric(JPanel panel, String label, String initialValue,
                               String detail, Color accent) {
            JPanel metric = UITheme.card(new BorderLayout(0, 8));
            JPanel accentLine = new JPanel();
            accentLine.setBackground(accent);
            accentLine.setPreferredSize(new Dimension(34, 3));
            JLabel name = new JLabel(label);
            name.setFont(new Font("Segoe UI", Font.BOLD, 10));
            name.setForeground(UITheme.MUTED);
            JPanel heading = new JPanel(new BorderLayout());
            heading.setOpaque(false);
            heading.add(name, BorderLayout.WEST);
            heading.add(accentLine, BorderLayout.EAST);
            JLabel value = new JLabel(initialValue);
            value.setFont(new Font("Segoe UI", Font.BOLD, 27));
            value.setForeground(UITheme.TEXT);
            JLabel caption = new JLabel(detail);
            caption.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            caption.setForeground(UITheme.MUTED);
            metric.add(heading, BorderLayout.NORTH);
            metric.add(value, BorderLayout.CENTER);
            metric.add(caption, BorderLayout.SOUTH);
            values[panel.getComponentCount()] = value;
            panel.add(metric);
        }

        void refresh() {
            try {
                DashboardDAO.Summary summary = dashboardService.getSummary();
                values[0].setText(Integer.toString(summary.cars()));
                values[1].setText(Integer.toString(summary.availableCars()));
                values[2].setText(Integer.toString(summary.activeRentals()));
                values[3].setText(Integer.toString(summary.customers()));
                values[4].setText(summary.paidRevenue().toPlainString() + " EGP");
                recentModel.setRowCount(0);
                List<DashboardDAO.RentalRow> rentals = dashboardService.getRentals();
                for (int i = 0; i < Math.min(rentals.size(), 8); i++) {
                    DashboardDAO.RentalRow rental = rentals.get(i);
                    recentModel.addRow(new Object[]{"#" + rental.id(), rental.customer(), rental.car(),
                            rental.due(), rental.status()});
                }
            } catch (SQLException ex) {
                CarsManagementFrame.showDatabaseError(ex);
            }
        }
    }

    private final class CustomerPage extends JPanel {
        private final CustomerService customerService = new CustomerService();
        private final DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "FULL NAME", "NATIONAL ID", "PHONE", "LICENSE"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        private final JTable table = new JTable(model);

        CustomerPage() {
            setLayout(new BorderLayout());
            setOpaque(false);
            add(UITheme.pageHeader("Customers", "Keep customer records organized and ready for rental contracts"),
                    BorderLayout.NORTH);
            JPanel content = UITheme.card(new BorderLayout(0, 14));
            JPanel toolbar = new JPanel(new BorderLayout());
            toolbar.setOpaque(false);
            JLabel heading = new JLabel("Customer directory");
            heading.setFont(UITheme.MEDIUM);
            heading.setForeground(UITheme.TEXT);
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            JButton refresh = UITheme.button("Refresh", false);
            JButton add = UITheme.button("+ Add customer", true);
            actions.add(refresh);
            actions.add(add);
            toolbar.add(heading, BorderLayout.WEST);
            toolbar.add(actions, BorderLayout.EAST);
            UITheme.styleTable(table);
            table.setAutoCreateRowSorter(true);
            content.add(toolbar, BorderLayout.NORTH);
            content.add(new JScrollPane(table), BorderLayout.CENTER);
            add(content, BorderLayout.CENTER);
            refresh.addActionListener(e -> refresh());
            add.addActionListener(e -> addCustomer());
        }

        void refresh() {
            model.setRowCount(0);
            try {
                for (Customer customer : customerService.getCustomers()) {
                    model.addRow(new Object[]{customer.getCustomerId(), customer.getFullName(),
                            customer.getNationalId(), customer.getPhone(), customer.getLicenseNumber()});
                }
            } catch (SQLException ex) {
                CarsManagementFrame.showDatabaseError(ex);
            }
        }

        private void addCustomer() {
            JTextField name = UITheme.textField(18);
            JTextField nationalId = UITheme.textField(18);
            JTextField phone = UITheme.textField(18);
            JTextField license = UITheme.textField(18);
            JPanel form = CarsManagementFrame.formPanel(
                    new String[]{"Full name", "National ID (14 digits)", "Phone (01xxxxxxxxx)", "License number"},
                    new JComponent[]{name, nationalId, phone, license});
            if (JOptionPane.showConfirmDialog(this, form, "Add customer",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                Customer customer = new Customer(nationalId.getText().trim(), name.getText().trim(),
                        phone.getText().trim(), license.getText().trim());
                if (customerService.registerCustomer(customer)) {
                    refresh();
                    CarsManagementFrame.showSuccess("Customer profile created.");
                } else {
                    CarsManagementFrame.showError("Customer could not be saved. Check that the ID and phone are unique.");
                }
            } catch (IllegalArgumentException ex) {
                CarsManagementFrame.showError(ex.getMessage());
            }
        }
    }

    private final class PaymentPage extends JPanel {
        private final PaymentService paymentService = new PaymentService();
        private final DefaultTableModel model = new DefaultTableModel(
                new Object[]{"PAYMENT", "RENTAL", "AMOUNT", "LATE FEE", "DATE", "METHOD", "STATUS"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        private final JTable table = new JTable(model);

        PaymentPage() {
            setLayout(new BorderLayout());
            setOpaque(false);
            add(UITheme.pageHeader("Payments", "Review transactions and record payments against rental contracts"),
                    BorderLayout.NORTH);
            JPanel content = UITheme.card(new BorderLayout(0, 14));
            JPanel toolbar = new JPanel(new BorderLayout());
            toolbar.setOpaque(false);
            JLabel heading = new JLabel("Transaction history");
            heading.setFont(UITheme.MEDIUM);
            heading.setForeground(UITheme.TEXT);
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            JButton refresh = UITheme.button("Refresh", false);
            JButton add = UITheme.button("+ Record payment", true);
            actions.add(refresh);
            actions.add(add);
            toolbar.add(heading, BorderLayout.WEST);
            toolbar.add(actions, BorderLayout.EAST);
            UITheme.styleTable(table);
            table.setAutoCreateRowSorter(true);
            content.add(toolbar, BorderLayout.NORTH);
            content.add(new JScrollPane(table), BorderLayout.CENTER);
            add(content, BorderLayout.CENTER);
            refresh.addActionListener(e -> refresh());
            add.addActionListener(e -> recordPayment());
        }

        void refresh() {
            model.setRowCount(0);
            try {
                for (DashboardDAO.PaymentRow payment : dashboardService.getPayments()) {
                    model.addRow(new Object[]{"#" + payment.id(), "#" + payment.rentalId(),
                            payment.amount().toPlainString() + " EGP",
                            payment.lateFee().toPlainString() + " EGP",
                            payment.date(), payment.method(), payment.status()});
                }
            } catch (SQLException ex) {
                CarsManagementFrame.showDatabaseError(ex);
            }
        }

        private void recordPayment() {
            JTextField rentalId = UITheme.textField(18);
            JTextField amount = UITheme.textField(18);
            JTextField lateFee = UITheme.textField(18);
            lateFee.setText("0");
            JTextField date = UITheme.textField(18);
            date.setText(LocalDate.now().toString());
            JComboBox<Payment.PaymentMethod> method = new JComboBox<>(Payment.PaymentMethod.values());
            JComboBox<Payment.PaymentStatus> status = new JComboBox<>(Payment.PaymentStatus.values());
            status.setSelectedItem(Payment.PaymentStatus.PAID);
            JPanel form = CarsManagementFrame.formPanel(
                    new String[]{"Rental ID", "Amount (EGP)", "Late fee (EGP)",
                            "Payment date (YYYY-MM-DD)", "Method", "Status"},
                    new JComponent[]{rentalId, amount, lateFee, date, method, status});
            if (JOptionPane.showConfirmDialog(this, form, "Record payment",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                Payment payment = new Payment(Integer.parseInt(rentalId.getText().trim()),
                        new BigDecimal(amount.getText().trim()), new BigDecimal(lateFee.getText().trim()),
                        Date.valueOf(date.getText().trim()),
                        (Payment.PaymentMethod) method.getSelectedItem(),
                        (Payment.PaymentStatus) status.getSelectedItem());
                if (paymentService.processPayment(payment)) {
                    refresh();
                    CarsManagementFrame.showSuccess("Payment recorded successfully.");
                } else {
                    CarsManagementFrame.showError("Payment could not be recorded. Verify the rental is active and the amount is valid.");
                }
            } catch (IllegalArgumentException ex) {
                CarsManagementFrame.showError("Enter a valid rental ID, amount, late fee and date.");
            }
        }
    }
}
