/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

import bean.LoginBean;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import util.DBConnection;

/**
 *
 * @author User
 */
public class authenticateUser {

    public String authenticateUser(LoginBean loginBean) throws SQLException {

        String username = loginBean.getUsername();
        String password = loginBean.getPassword();

        Connection con = null;
        Statement statement = null;
        ResultSet resultSet = null;
        String usernameDB = "";
        String passwordDB = "";

        try {
            con = DBConnection.createConnection(); 
            statement = con.createStatement();
            resultSet = statement.executeQuery("select student_id, student_password from students");
            while (resultSet.next()) {
                usernameDB = resultSet.getString("student_id");
                passwordDB = resultSet.getString("student_password");
                if (username.equals(usernameDB) && password.equals(passwordDB)) {
                    return "SUCCESS";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Invalid user credentials";
    }

    //method to authenticate librarian login
    public String authenticateLibrarian(LoginBean loginBean) {

        String username = loginBean.getUsername();
        String password = loginBean.getPassword();

        Connection con = null;
        Statement statement = null;
        ResultSet resultSet = null;
        String usernameDB = "";
        String passwordDB = "";

        try {
            con = DBConnection.createConnection();
            statement = con.createStatement();
            resultSet = statement.executeQuery("select librarian_id, librarian_password from librarians");
            while (resultSet.next()) {
                usernameDB = resultSet.getString("librarian_id");
                passwordDB = resultSet.getString("ibrarianl_password");
                if (username.equals(usernameDB) && password.equals(passwordDB)) {
                    return "SUCCESS";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Invalid user credentials";
    }

}
