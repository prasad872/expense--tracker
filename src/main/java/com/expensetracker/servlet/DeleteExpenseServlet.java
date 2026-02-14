package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/deleteExpense")
public class DeleteExpenseServlet extends HttpServlet {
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

        try {
            int expenseId = Integer.parseInt(request.getParameter("id"));
            boolean isDeleted = expenseDAO.deleteExpense(expenseId);

            if (isDeleted) {
                session.setAttribute("successMessage", "Expense deleted successfully!");
            } else {
                session.setAttribute("errorMessage", "Failed to delete expense!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("errorMessage", "Invalid request!");
        }

        response.sendRedirect("dashboard");
    }
}
