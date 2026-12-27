package controller;

import bean.BookingBean;
import bean.RoomBean;
import dao.BookingDao;
import dao.RoomDao;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class BookRoomServlet extends HttpServlet {

    private static final int MAX_HOURS_PER_WEEK = 6;

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("student/student-login.jsp");
            return;
        }

        String studentId = (String) session.getAttribute("studentId");
        int roomId = Integer.parseInt(request.getParameter("roomId"));

        RoomDao roomDao = new RoomDao();
        BookingDao bookingDao = new BookingDao();

        RoomBean room = roomDao.getRoomById(roomId);
        if (room == null || !"Available".equals(room.getStatus())) {
            response.sendRedirect("BrowseRoomServlet");
            return;
        }

        if ("POST".equals(request.getMethod())) {
            String date = request.getParameter("bookingDate");
            String start = request.getParameter("startTime") + ":00";
            int duration = Integer.parseInt(request.getParameter("duration"));
            int startHour = Integer.parseInt(start.substring(0, 2));
            int endHour = startHour + duration;

            BookingBean booking = new BookingBean();
            booking.setStudentId(studentId);
            booking.setRoomId(roomId);
            booking.setDate(date);
            booking.setStartTime(start);
            booking.setEndTime(String.format("%02d:00:00", endHour));
            booking.setDuration(duration);
            booking.setPurpose(request.getParameter("purpose"));

            LocalDate day = LocalDate.parse(date);
            String monday = day.with(DayOfWeek.MONDAY).toString();
            String sunday = day.with(DayOfWeek.SUNDAY).toString();
            int usedHours = bookingDao.getWeeklyHours(studentId, monday, sunday);
            int dayNumber = day.getDayOfWeek().getValue();

            String today = LocalDate.now().toString();
            String now = LocalTime.now().toString();
            String errMessage = null;

            if (date.compareTo(today) < 0 || (date.equals(today) && start.compareTo(now) < 0)) {
                errMessage = "You cannot book a date or time that has already passed.";
            } else if (dayNumber > 5) {
                errMessage = "Rooms can only be booked from Monday to Friday.";
            } else if (duration < 1 || startHour < 9 || endHour > 17) {
                errMessage = "Bookings must be between 9:00 AM and 5:00 PM.";
            } else if (usedHours + duration > MAX_HOURS_PER_WEEK) {
                errMessage = "Weekly quota exceeded. You have already booked "
                        + usedHours + " of " + MAX_HOURS_PER_WEEK + " hours for that week.";
            } else if (bookingDao.hasRoomConflict(booking)) {
                errMessage = "This room is already booked at that time. Please choose another time.";
            }

            if (errMessage == null) {
                bookingDao.addBooking(booking);
                response.sendRedirect("MyBookingServlet");
                return;
            }

            request.setAttribute("errMessage", errMessage);
        }

        LocalDate thisDay = LocalDate.now();
        int hoursThisWeek = bookingDao.getWeeklyHours(
                studentId,
                thisDay.with(DayOfWeek.MONDAY).toString(),
                thisDay.with(DayOfWeek.SUNDAY).toString()
        );

        request.setAttribute("room", room);
        request.setAttribute("hoursThisWeek", hoursThisWeek);
        request.getRequestDispatcher("/student/book-room.jsp").forward(request, response);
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