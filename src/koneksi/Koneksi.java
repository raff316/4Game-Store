package koneksi;

import java.sql.Connection;
import java.sql.DriverManager;

public class Koneksi {

    private static Connection conn;

    public static Connection getKoneksi() {

        try {

            if(conn == null){

                conn =
                DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/db_steam",
                "root",
                "");

            }

        } catch(Exception e){

            System.out.println(e.getMessage());

        } 

        return conn;

    }

}

