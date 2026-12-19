/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

import bean.RegisterBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import util.DBConnection;

/**
 *
 * @author User
 */
public class RegisterDao {

    public String registerUser(RegisterBean registerBean) {

        String sql = "INSERT INTO students (student_id, student_name, student_email, student_password) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.createConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, registerBean.getUsername());
            stmt.setString(2, registerBean.getName());
            stmt.setString(3, registerBean.getEmail());
            stmt.setString(4, registerBean.getPassword());
            stmt.executeUpdate();
            conn.close();
            return "SUCCESS";
        } 
        catch (SQLException e) {
            e.printStackTrace();
        }
        
        return "Registration failed. This Student ID may already be registered.";
    }

}
