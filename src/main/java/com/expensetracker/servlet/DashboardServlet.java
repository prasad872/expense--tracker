package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private ExpenseDAO expenseDAO;

    @Override
    public void init() {
        expenseDAO = new ExpenseDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        User user = (User) session.getAttribute("user");
        int userId = user.getUserId();

        // Get all expenses
        List<Expense> expenses = expenseDAO.getExpensesByUserId(userId);
        double totalExpenses = expenseDAO.getTotalExpenses(userId);

        request.setAttribute("expenses", expenses);
        request.setAttribute("totalExpenses", totalExpenses);
        request.setAttribute("expenseCount", expenses.size());

        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }
}
