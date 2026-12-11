package com.autodrive.services;

import com.autodrive.dao.DashboardDAO;

import java.sql.SQLException;
import java.util.List;

public class DashboardService {
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    public DashboardDAO.Summary getSummary() throws SQLException {
        return dashboardDAO.getSummary();
    }

    public List<DashboardDAO.RentalRow> getRentals() throws SQLException {
        return dashboardDAO.getRentals();
    }

    public List<DashboardDAO.PaymentRow> getPayments() throws SQLException {
        return dashboardDAO.getPayments();
    }
}
