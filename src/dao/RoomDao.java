/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

import bean.RoomBean;
import java.sql.*;
import java.util.ArrayList;
import util.DBConnection;

import util.DBConnection;

/**
 *
 * @author User
 */
public class RoomDao {

    // READ: all available rooms
    public ArrayList<RoomBean> getAllRooms() {

        ArrayList<RoomBean> rooms = new ArrayList<RoomBean>();
        String query = "SELECT * FROM rooms WHERE room_status<> 'Removed' ORDER BY room_id";

        try (Connection conn = DBConnection.createConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                RoomBean room = new RoomBean();
                room.setId(rs.getInt("room_id"));
                room.setName(rs.getString("room_name"));
                room.setType(rs.getString("room_type"));
                room.setLocation(rs.getString("room_location"));
                room.setCapacity(rs.getInt("room_capacity"));
                room.setStatus(rs.getString("room_status"));
                room.setReason(rs.getString("room_status_reason"));
                rooms.add(room);
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    // READ: one room by its id
    public RoomBean getRoomById(int id) {
        for (RoomBean room : getAllRooms()) {
            if (room.getId() == id) {
                return room;
            }
        }
        return null;
    }

    // CREATE: add a new room
    public void addRoom(RoomBean room, String librarianId) {
        String sql = "INSERT INTO rooms(room_name, room_type, room_location, room_capacity, " + "room_status, updated_by) VALUES( ?,  ?,  ?,  ?, ‘Available', ?)";
        try (Connection conn = DBConnection.createConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, room.getName());
            stmt.setString(2, room.getType());
            stmt.setString(3, room.getLocation());
            stmt.setInt(4, room.getCapacity());
            stmt.setString(5, librarianId);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // UPDATE: change the status and reason of a room
    public void updateRoomStatus(int id, String status, String reason, String librarianId) {
        String sql = "UPDATE rooms SET room_status =  ?, room_status_reason =  ?, updated_by =  ? WHERE  room_id =  ?";
        try (Connection conn = DBConnection.createConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setString(2, reason);
            stmt.setString(3, librarianId);
            stmt.setInt(4, id);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
