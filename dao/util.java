package dao;

import java.sql.*;
import java.util.Scanner;

public class util {
    public static String url = "jdbc:postgresql://pgsql-dbas-jkt1-006.sumobase.my.id:6432/db6c78b45dc098e018?user=uIc5dgICS2yNG52Og.jkt1_006&password=d6f48a618753914c03af736a";

    private static Connection koneksi;

    // ===== Dipakai Main untuk cek koneksi di awal =====
    public static Connection getConnection() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            koneksi = DriverManager.getConnection(url);
        }
        return koneksi;
    }

    public static String pesanError(SQLException ex) {
        return ex.getSQLState() + " - " + ex.getMessage();
    }

    // ===== Membaca angka, diulang kalau yang diketik bukan angka =====
    public static int bacaAngka(Scanner input) {
        while (input.hasNextLine()) {
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.print("Harus angka, ulangi : ");
            }
        }
        return 0;
    }

    public static void tutup() {
        try {
            if (koneksi != null) koneksi.close();
        } catch (SQLException ex) {
            System.err.println("Gagal menutup koneksi: " + pesanError(ex));
        }
    }
}
