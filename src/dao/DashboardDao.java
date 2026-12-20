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
 * @author User
 */
public class DashboardDao {

    //Display all confirmed bookings between two dates 
    public ArrayList<BookingBean> getConfirmedBookings(String from, String to) {

        ArrayList<BookingBean> bookings = new ArrayList<BookingBean>();
        String query = "SELECT * FROM bookings WHERE status = 'Confirmed' AND booking_date BETWEEN ? AND ?";

        try (Connection conn = DBConnection.createConnection()) {

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, from);
            stmt.setString(2, to);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                BookingBean booking = new BookingBean();
                booking.setRoomId(rs.getInt("room_id"));
                booking.setDate(rs.getString("booking_date"));
                booking.setStartTime(rs.getString("start_time"));
                booking.setDuration(rs.getInt("duration_hours"));
                bookings.add(booking);
            }

            conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
}
