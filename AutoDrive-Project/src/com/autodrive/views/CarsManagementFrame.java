package com.autodrive.views;

import com.autodrive.models.Car;
import com.autodrive.services.CarService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public class CarsManagementFrame extends JPanel {
    private final CarService carService = new CarService();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "VEHICLE", "PLATE", "DAILY RATE", "MILEAGE", "STATUS"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public CarsManagementFrame() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        add(UITheme.pageHeader("Fleet", "Manage vehicles, availability and daily rates"), BorderLayout.NORTH);

        JPanel content = UITheme.card(new BorderLayout(0, 14));
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel section = new JLabel("Vehicle inventory");
        section.setFont(UITheme.MEDIUM);
        section.setForeground(UITheme.TEXT);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton statusButton = UITheme.button("Update status", false);
        JButton addButton = UITheme.button("+ Add vehicle", true);
        JButton refreshButton = UITheme.button("Refresh", false);
        actions.add(statusButton);
        actions.add(addButton);
        actions.add(refreshButton);
        toolbar.add(section, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        UITheme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        content.add(toolbar, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        addButton.addActionListener(e -> addCar());
        statusButton.addActionListener(e -> updateStatus());
        refreshButton.addActionListener(e -> refresh());
    }

    public void refresh() {
        tableModel.setRowCount(0);
        try {
            for (Car car : carService.getCars()) {
                tableModel.addRow(new Object[]{car.getCarId(), car.getBrandModel(),
                        car.getPlateNumber(), car.getDailyRate().toPlainString() + " EGP",
                        String.format("%,d km", car.getCurrentMileage()), pretty(car.getStatus().name())});
            }
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void addCar() {
        JTextField plate = UITheme.textField(18);
        JTextField model = UITheme.textField(18);
        JTextField rate = UITheme.textField(18);
        JTextField mileage = UITheme.textField(18);
        JComboBox<Car.CarStatus> status = new JComboBox<>(new Car.CarStatus[]{
                Car.CarStatus.AVAILABLE, Car.CarStatus.MAINTENANCE, Car.CarStatus.RETIRED});
        JPanel form = formPanel(new String[]{"Plate number", "Brand / model",
                "Daily rate (EGP)", "Current mileage", "Status"},
                new JComponent[]{plate, model, rate, mileage, status});
        if (JOptionPane.showConfirmDialog(this, form, "Add vehicle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Car car = new Car(plate.getText(), model.getText(),
                    new BigDecimal(rate.getText().trim()), Integer.parseInt(mileage.getText().trim()),
                    (Car.CarStatus) status.getSelectedItem());
            if (carService.addCar(car)) {
                refresh();
                showSuccess("Vehicle added to your fleet.");
            } else {
                showError("The vehicle could not be saved. Check the database and ensure the plate is unique.");
            }
        } catch (NumberFormatException ex) {
            showError("Enter a valid daily rate and mileage.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateStatus() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            showError("Select a vehicle first.");
            return;
        }
        int row = table.convertRowIndexToModel(selected);
        int carId = (Integer) tableModel.getValueAt(row, 0);
        if ("Rented".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 5)))) {
            showError("A rented vehicle's status is managed by its active rental contract.");
            return;
        }
        JComboBox<Car.CarStatus> status = new JComboBox<>(new Car.CarStatus[]{
                Car.CarStatus.AVAILABLE, Car.CarStatus.MAINTENANCE, Car.CarStatus.RETIRED});
        int result = JOptionPane.showConfirmDialog(this, status, "Set vehicle status",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        if (carService.updateCarStatus(carId, (Car.CarStatus) status.getSelectedItem())) {
            refresh();
            showSuccess("Vehicle status updated.");
        } else {
            showError("The vehicle status could not be updated.");
        }
    }

    static JPanel formPanel(String[] labels, JComponent[] fields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            panel.add(UITheme.label(labels[i]), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            panel.add(fields[i], gbc);
        }
        return panel;
    }

    static void showSuccess(String message) {
        JOptionPane.showMessageDialog(null, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Action failed", JOptionPane.ERROR_MESSAGE);
    }

    static void showDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(null, "Could not load data from the database.\n" + ex.getMessage(),
                "Database unavailable", JOptionPane.ERROR_MESSAGE);
    }

    private String pretty(String value) {
        String lower = value.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
