package controller;

import dao.BookingDao;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class MyBookingServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Semak sama ada pelajar sudah log masuk
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("student/student-login.jsp");
            return;
        }

        String studentId = (String) session.getAttribute("studentId");
        BookingDao bookingDao = new BookingDao();

        if ("POST".equals(request.getMethod())) {
            int bookingId = Integer.parseInt(request.getParameter("bookingId"));
            bookingDao.cancelBooking(bookingId, studentId);
            response.sendRedirect("MyBookingServlet");
            return;
        }

        LocalDate today = LocalDate.now();
        int hoursThisWeek = bookingDao.getWeeklyHours(
                studentId,
                today.with(DayOfWeek.MONDAY).toString(),
                today.with(DayOfWeek.SUNDAY).toString()
        );

        request.setAttribute("bookings", bookingDao.getBookingsByStudent(studentId));
        request.setAttribute("hoursThisWeek", hoursThisWeek);
        request.getRequestDispatcher("/student/booking-summary.jsp").forward(request, response);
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