package controller;

import bean.RoomBean;
import dao.RoomDao;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ManageRoomServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //  Check if the librarian is logged in 
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("librarianId") == null) {
            response.sendRedirect("librarian/librarian-login.jsp");
            return;
        }

        String librarianId = (String) session.getAttribute("librarianId");
        RoomDao roomDao = new RoomDao();

        if ("POST".equals(request.getMethod())) {
            String action = request.getParameter("action");

            if ("add".equals(action)) {
                RoomBean room = new RoomBean();
                room.setName(request.getParameter("roomName"));
                room.setType(request.getParameter("roomType"));
                room.setLocation(request.getParameter("roomLocation"));
                room.setCapacity(Integer.parseInt(request.getParameter("roomCapacity")));
                roomDao.addRoom(room, librarianId);
            } else if ("update".equals(action)) {
                int roomId = Integer.parseInt(request.getParameter("roomId"));
                String status = request.getParameter("newStatus");
                String reason = request.getParameter("reason");
                if ("Available".equals(status)) {
                    reason = "";
                }
                roomDao.updateRoomStatus(roomId, status, reason, librarianId);
            } else if ("remove".equals(action)) {
                int roomId = Integer.parseInt(request.getParameter("roomId"));
                roomDao.updateRoomStatus(roomId, "Removed", "", librarianId);
            }

            response.sendRedirect("ManageRoomServlet");
            return;
        }

        request.setAttribute("rooms", roomDao.getAllRooms());
        request.getRequestDispatcher("/librarian/manage-room.jsp").forward(request, response);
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