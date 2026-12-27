package controller;

import bean.LoginBean;
import dao.LoginDao;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import util.PasswordUtil;

public class LoginServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");

        String userName = request.getParameter("username");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        LoginBean loginBean = new LoginBean();
        loginBean.setUsername(userName);
        loginBean.setPassword(PasswordUtil.hashPassword(password));

        LoginDao loginDao = new LoginDao();

        if ("librarian".equals(role)) {
            String userValidate = loginDao.authenticateLibrarian(loginBean);
            if ("SUCCESS".equals(userValidate)) {
                HttpSession session = request.getSession();
                session.setAttribute("librarianId", userName);
                response.sendRedirect("DashboardServlet");
            } else {
                request.setAttribute("errMessage", userValidate);
                request.getRequestDispatcher("/librarian/librarian-login.jsp").forward(request, response);
            }
        } else {
            try {
                String userValidate = loginDao.authenticateUser(loginBean);
                if ("SUCCESS".equals(userValidate)) {
                    HttpSession session = request.getSession();
                    session.setAttribute("studentId", userName);
                    response.sendRedirect("BrowseRoomServlet");
                } else {
                    request.setAttribute("errMessage", userValidate);
                    request.getRequestDispatcher("/student/student-login.jsp").forward(request, response);
                }
            } catch (SQLException ex) {
                Logger.getLogger(LoginServlet.class.getName()).log(Level.SEVERE, null, ex);
                request.setAttribute("errMessage", "Database error. Please try again.");
                request.getRequestDispatcher("/student/student-login.jsp").forward(request, response);
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("student/student-login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}