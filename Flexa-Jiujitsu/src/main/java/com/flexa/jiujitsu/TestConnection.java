/*package com.flexa.jiujitsu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/flexa_jiujitsu?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "mysql";

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("CONEXÃO BEM-SUCEDIDA!");
            conn.close();
        } catch (SQLException e) {
            System.err.println("ERRO NA CONEXÃO:");
            e.printStackTrace();
        }
    }
} 
*/