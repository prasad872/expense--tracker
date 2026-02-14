package com.expensetracker.servlet;

import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.util.List;

@WebServlet("/addExpense")
public class AddExpenseServlet extends HttpServlet {
    private ExpenseDAO expenseDAO;
    private CategoryDAO categoryDAO;

    @Override
    public void init() {
        expenseDAO = new ExpenseDAO();
        categoryDAO = new CategoryDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        // Get all categories for dropdown
        List<Category> categories = categoryDAO.getAllCategories();
        request.setAttribute("categories", categories);
        request.getRequestDispatcher("addExpense.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        try {
            User user = (User) session.getAttribute("user");
            int userId = user.getUserId();
            
            int categoryId = Integer.parseInt(request.getParameter("categoryId"));
            double amount = Double.parseDouble(request.getParameter("amount"));
            String description = request.getParameter("description");
            Date expenseDate = Date.valueOf(request.getParameter("expenseDate"));

            Expense expense = new Expense(userId, categoryId, amount, description, expenseDate);
            boolean isAdded = expenseDAO.addExpense(expense);

            if (isAdded) {
                session.setAttribute("successMessage", "Expense added successfully!");
                response.sendRedirect("dashboard");
            } else {
                request.setAttribute("errorMessage", "Failed to add expense!");
                List<Category> categories = categoryDAO.getAllCategories();
                request.setAttribute("categories", categories);
                request.getRequestDispatcher("addExpense.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Invalid input data!");
            List<Category> categories = categoryDAO.getAllCategories();
            request.setAttribute("categories", categories);
            request.getRequestDispatcher("addExpense.jsp").forward(request, response);
        }
    }
}
