package controller;

import dao.BookingDao;
import java.io.IOException;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ScheduleServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //  Check if the librarian is logged in 
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("librarianId") == null) {
            response.sendRedirect("librarian/librarian-login.jsp");
            return;
        }

        LocalDate date = LocalDate.now();
        String selected = request.getParameter("scheduleDate");
        if (selected != null && !selected.isEmpty()) {
            date = LocalDate.parse(selected);
        }

        BookingDao bookingDao = new BookingDao();
        request.setAttribute("scheduleDate", date.toString());
        request.setAttribute("bookings", bookingDao.getBookingsByDate(date.toString()));
        request.getRequestDispatcher("/librarian/schedule.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}