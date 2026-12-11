package com.autodrive.views;

import com.autodrive.dao.DashboardDAO;
import com.autodrive.models.Car;
import com.autodrive.models.Customer;
import com.autodrive.models.User;
import com.autodrive.services.CarService;
import com.autodrive.services.CustomerService;
import com.autodrive.services.DashboardService;
import com.autodrive.services.RentalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class RentalContractFrame extends JPanel {
    private final User user;
    private final RentalService rentalService = new RentalService();
    private final DashboardService dashboardService = new DashboardService();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "CUSTOMER", "VEHICLE", "PICKUP", "RETURN DUE", "START KM", "STATUS"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public RentalContractFrame(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        add(UITheme.pageHeader("Rentals", "Create contracts, track active rentals and record returns"),
                BorderLayout.NORTH);

        JPanel content = UITheme.card(new BorderLayout(0, 14));
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel section = new JLabel("Rental contracts");
        section.setFont(UITheme.MEDIUM);
        section.setForeground(UITheme.TEXT);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton returnButton = UITheme.button("Record return", false);
        JButton createButton = UITheme.button("+ New rental", true);
        JButton refreshButton = UITheme.button("Refresh", false);
        actions.add(returnButton);
        actions.add(createButton);
        actions.add(refreshButton);
        toolbar.add(section, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        UITheme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        content.add(toolbar, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
        createButton.addActionListener(e -> createRental());
        returnButton.addActionListener(e -> closeRental());
        refreshButton.addActionListener(e -> refresh());
    }

    public void refresh() {
        tableModel.setRowCount(0);
        try {
            for (DashboardDAO.RentalRow rental : dashboardService.getRentals()) {
                tableModel.addRow(new Object[]{rental.id(), rental.customer(), rental.car(),
                        rental.pickup(), rental.due(), String.format("%,d km", rental.startMileage()),
                        rental.status()});
            }
        } catch (SQLException ex) {
            CarsManagementFrame.showDatabaseError(ex);
        }
    }

    private void createRental() {
        try {
            List<Customer> customers = new CustomerService().getCustomers();
            List<Car> cars = new CarService().getCars().stream()
                    .filter(car -> car.getStatus() == Car.CarStatus.AVAILABLE)
                    .collect(Collectors.toList());
            if (customers.isEmpty() || cars.isEmpty()) {
                CarsManagementFrame.showError("Add at least one customer and one available vehicle before creating a rental.");
                return;
            }

            JComboBox<Customer> customerBox = new JComboBox<>(customers.toArray(new Customer[0]));
            JComboBox<Car> carBox = new JComboBox<>(cars.toArray(new Car[0]));
            setRenderer(customerBox);
            setRenderer(carBox);
            JTextField mileage = UITheme.textField(18);
            mileage.setText(Integer.toString(cars.get(0).getCurrentMileage()));
            JTextField pickup = UITheme.textField(18);
            pickup.setText(LocalDate.now().toString());
            JTextField due = UITheme.textField(18);
            due.setText(LocalDate.now().plusDays(1).toString());
            carBox.addActionListener(e -> {
                Car selected = (Car) carBox.getSelectedItem();
                if (selected != null) {
                    mileage.setText(Integer.toString(selected.getCurrentMileage()));
                }
            });
            JPanel form = CarsManagementFrame.formPanel(
                    new String[]{"Customer", "Available vehicle", "Pickup mileage", "Pickup date (YYYY-MM-DD)",
                            "Planned return (YYYY-MM-DD)"},
                    new JComponent[]{customerBox, carBox, mileage, pickup, due});
            int result = JOptionPane.showConfirmDialog(this, form, "Create rental contract",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }
            Customer customer = (Customer) customerBox.getSelectedItem();
            Car car = (Car) carBox.getSelectedItem();
            boolean created = rentalService.createNewRental(customer.getCustomerId(), car.getCarId(),
                    user.getId(), Integer.parseInt(mileage.getText().trim()), car.getDailyRate(),
                    Date.valueOf(pickup.getText().trim()), Date.valueOf(due.getText().trim()));
            if (created) {
                refresh();
                CarsManagementFrame.showSuccess("Rental contract created.");
            } else {
                CarsManagementFrame.showError("Rental could not be created. The vehicle may no longer be available.");
            }
        } catch (IllegalArgumentException ex) {
            CarsManagementFrame.showError("Check the mileage and enter valid dates in YYYY-MM-DD format.");
        } catch (SQLException ex) {
            CarsManagementFrame.showDatabaseError(ex);
        }
    }

    private void closeRental() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            CarsManagementFrame.showError("Select an active rental first.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        if (!"Active".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 6)))) {
            CarsManagementFrame.showError("Only active rentals can be returned.");
            return;
        }
        int rentalId = (Integer) tableModel.getValueAt(row, 0);
        JTextField mileage = UITheme.textField(18);
        JTextField date = UITheme.textField(18);
        date.setText(LocalDate.now().toString());
        JPanel form = CarsManagementFrame.formPanel(
                new String[]{"Return mileage", "Return date (YYYY-MM-DD)"},
                new JComponent[]{mileage, date});
        if (JOptionPane.showConfirmDialog(this, form, "Record vehicle return",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            boolean closed = rentalService.closeRentalContract(rentalId,
                    Integer.parseInt(mileage.getText().trim()), Date.valueOf(date.getText().trim()));
            if (closed) {
                refresh();
                CarsManagementFrame.showSuccess("Rental closed and vehicle returned to the fleet.");
            } else {
                CarsManagementFrame.showError("The rental could not be closed. Verify the return mileage and date.");
            }
        } catch (IllegalArgumentException ex) {
            CarsManagementFrame.showError("Enter a valid return mileage and date in YYYY-MM-DD format.");
        }
    }

    private void setRenderer(JComboBox<?> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Customer) {
                    Customer customer = (Customer) value;
                    setText(customer.getFullName() + "  ·  #" + customer.getCustomerId());
                } else if (value instanceof Car) {
                    Car car = (Car) value;
                    setText(car.getBrandModel() + " (" + car.getPlateNumber() + ")  ·  "
                            + car.getDailyRate().toPlainString() + " EGP/day");
                }
                return this;
            }
        });
    }
}
