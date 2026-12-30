
package com.pcia.util;

import java.sql.Connection;

public class TestDBConnection {

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("PCIA Database is Ready!");
        } else {
            System.out.println("Connection Failed!");
        }
    }
}

