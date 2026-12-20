/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

import bean.BookingBean;
import java.sql.*;
import java.util.ArrayList;
import util.DBConnection;

/**
 *
 * @author refer to Lab 5
 */
public class BookingDao {

    //method to save a new booking
    public void addBooking(BookingBean booking) {

        String sql = "INSERT INTO bookings (student_id, room_id, booking_date, start_time, " + "end_time, duration_hours, purpose, status) " + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Confirmed')";

        try (Connection conn = DBConnection.createConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, booking.getStudentId());
            stmt.setInt(2, booking.getRoomId());
            stmt.setString(3, booking.getDate());
            stmt.setString(4, booking.getStartTime());
            stmt.setString(5, booking.getEndTime());
            stmt.setInt(6, booking.getDuration());
            stmt.setString(7, booking.getPurpose());
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Display all bookings of one student 
    public ArrayList<BookingBean> getBookingsByStudent(String studentId) {

        ArrayList<BookingBean> bookings = new ArrayList<BookingBean>();

        String query = "SELECT * FROM bookings "
                + "JOIN rooms ON bookings.room_id = rooms.room_id "
                + "WHERE bookings.student_id = ? ORDER BY bookings.booking_date, bookings.start_time";

        try (Connection conn = DBConnection.createConnection()) {

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                int id = rs.getInt("booking_id");
                String student = rs.getString("student_id");
                int roomId = rs.getInt("room_id");
                String roomName = rs.getString("room_name");
                String date = rs.getString("booking_date");
                String startTime = rs.getString("start_time");
                String endTime = rs.getString("end_time");
                int duration = rs.getInt("duration_hours");
                String purpose = rs.getString("purpose");
                String status = rs.getString("status");

                BookingBean booking = new BookingBean();

                booking.setId(id);
                booking.setStudentId(student);
                booking.setRoomId(roomId);
                booking.setRoomName(roomName);
                booking.setDate(date);
                booking.setStartTime(startTime);
                booking.setEndTime(endTime);
                booking.setDuration(duration);
                booking.setPurpose(purpose);
                booking.setStatus(status);
                bookings.add(booking);
            }
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    //Display all bookings for librarian daily schedule (CRUD 2)
    public ArrayList<BookingBean> getBookingsByDate(String date) {

        ArrayList<BookingBean> bookings = new ArrayList<BookingBean>();

        String query = "SELECT * FROM bookings "
                + "JOIN rooms ON bookings.room_id = rooms.room_id "
                + "WHERE bookings.booking_date = ? ORDER BY bookings.start_time";

        try (Connection conn = DBConnection.createConnection()) {

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, date);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                
                int id = rs.getInt("booking_id");
                String student = rs.getString("student_id");
                int roomId = rs.getInt("room_id");
                String roomName = rs.getString("room_name");
                String bookingDate = rs.getString("booking_date");
                String startTime = rs.getString("start_time");
                String endTime = rs.getString("end_time");
                int duration = rs.getInt("duration_hours");
                String purpose = rs.getString("purpose");
                String status = rs.getString("status");

                BookingBean booking = new BookingBean();
                
                booking.setId(id);
                booking.setStudentId(student);
                booking.setRoomId(roomId);
                booking.setRoomName(roomName);
                booking.setDate(bookingDate);
                booking.setStartTime(startTime);
                booking.setEndTime(endTime);
                booking.setDuration(duration);
                booking.setPurpose(purpose);
                booking.setStatus(status);
                bookings.add(booking);
            }
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // Update booking status to 'cancelled' when student cancel booking
    public void cancelBooking(int bookingId, String studentId) {

        String sql = "UPDATE bookings SET status = 'Cancelled' WHERE booking_id = ? AND student_id = ?";

        try (Connection conn = DBConnection.createConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, bookingId);
            stmt.setString(2, studentId);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //Business Logic (Quota Enforcement): total hours a student has booked between Monday and Sunday 
    public int getWeeklyHours(String studentId, String monday, String sunday) {

        int total = 0;

        String query = "SELECT SUM(duration_hours) FROM bookings "
                + "WHERE student_id = ? AND status = 'Confirmed' AND booking_date BETWEEN ? AND ?";

        try (Connection conn = DBConnection.createConnection()) {

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, studentId);
            stmt.setString(2, monday);
            stmt.setString(3, sunday);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                total = rs.getInt(1);
            }
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return total;
    }

    // Method to check if the room has been booked at the time
    public boolean hasRoomConflict(BookingBean booking) {

        String query = "SELECT booking_id FROM bookings WHERE room_id = ? AND booking_date = ? "
                + "AND status = 'Confirmed' AND start_time < ? AND end_time > ?";

        try (Connection conn = DBConnection.createConnection()) {

            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setInt(1, booking.getRoomId());
            stmt.setString(2, booking.getDate());
            stmt.setString(3, booking.getEndTime());
            stmt.setString(4, booking.getStartTime());

            ResultSet rs = stmt.executeQuery();
            boolean found = rs.next();
            conn.close();
            return found;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true;
    }

}
