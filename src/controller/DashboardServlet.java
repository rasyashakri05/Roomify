package controller;

import bean.BookingBean;
import bean.RoomBean;
import dao.DashboardDao;
import dao.RoomDao;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class DashboardServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check if the librarian is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("librarianId") == null) {
            response.sendRedirect("librarian/librarian-login.jsp");
            return;
        }

        // This week, Monday to Friday
        LocalDate today = LocalDate.now();
        String monday = today.with(DayOfWeek.MONDAY).toString();
        String friday = today.with(DayOfWeek.FRIDAY).toString();

        ArrayList<BookingBean> bookings = new DashboardDao().getConfirmedBookings(monday, friday);
        ArrayList<RoomBean> rooms = new RoomDao().getAllRooms();

        if (bookings == null) {
            bookings = new ArrayList<>();
        }
        if (rooms == null) {
            rooms = new ArrayList<>();
        }

        int[][] heatmap = new int[8][5];          // 8 hours (9 AM to 4 PM) x 5 days
        int[] startCount = new int[8];            // bookings that start at each hour
        int[] roomHours = new int[rooms.size()];  // booked hours of each room

        for (BookingBean booking : bookings) {
            if (booking == null || booking.getDate() == null || booking.getStartTime() == null) {
                continue;
            }

            int day = LocalDate.parse(booking.getDate()).getDayOfWeek().getValue() - 1;
            if (day < 0 || day >= 5) {
                continue;
            }

            int firstSlot;
            try {
                firstSlot = Integer.parseInt(booking.getStartTime().substring(0, 2)) - 9;
            } catch (IndexOutOfBoundsException | NumberFormatException ex) {
                continue;
            }

            if (firstSlot >= 0 && firstSlot < 8) {
                startCount[firstSlot]++;
                int endSlot = Math.min(firstSlot + booking.getDuration(), 8);
                for (int slot = firstSlot; slot < endSlot; slot++) {
                    heatmap[slot][day]++;
                }
            }

            for (int i = 0; i < rooms.size(); i++) {
                RoomBean room = rooms.get(i);
                if (room != null && room.getId() == booking.getRoomId()) {
                    roomHours[i] += booking.getDuration();
                }
            }
        }

        int peakSlot = 0;
        for (int i = 1; i < 8; i++) {
            if (startCount[i] > startCount[peakSlot]) {
                peakSlot = i;
            }
        }

        int totalHours = 0;
        for (int hours : roomHours) {
            totalHours += hours;
        }

        int average = 0;
        if (rooms.size() > 0) {
            average = totalHours * 100 / (rooms.size() * 40);  // each room is open 40 hours a week
        }

        request.setAttribute("totalBookings", bookings.size());
        request.setAttribute("average", average);
        request.setAttribute("peakSlot", peakSlot);
        request.setAttribute("heatmap", heatmap);
        request.setAttribute("startCount", startCount);
        request.setAttribute("rooms", rooms);
        request.setAttribute("roomHours", roomHours);
        request.getRequestDispatcher("/librarian/dashboard.jsp").forward(request, response);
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