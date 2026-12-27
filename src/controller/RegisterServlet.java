package controller;

import bean.RegisterBean;
import dao.RegisterDao;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import util.PasswordUtil;

public class RegisterServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String studentId = request.getParameter("studentId");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (password == null || !password.equals(confirmPassword)) {
            request.setAttribute("errMessage", "Passwords do not match");
            request.getRequestDispatcher("/student/register.jsp").forward(request, response);
            return;
        }

        RegisterBean registerBean = new RegisterBean();
        registerBean.setName(fullName);
        registerBean.setEmail(email);
        registerBean.setUsername(studentId);
        registerBean.setPassword(PasswordUtil.hashPassword(password));

        RegisterDao registerDao = new RegisterDao();
        String userRegistered = registerDao.registerUser(registerBean);

        if ("SUCCESS".equals(userRegistered)) {
            request.setAttribute("errMessage", "Account created. Please log in.");
            request.getRequestDispatcher("/student/student-login.jsp").forward(request, response);
        } else {
            request.setAttribute("errMessage", userRegistered);
            request.getRequestDispatcher("/student/register.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("student/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}