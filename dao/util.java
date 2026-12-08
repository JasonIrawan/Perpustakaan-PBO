package dao;

import java.sql.*;
import java.util.Scanner;

public class util {
    public static String url = "jdbc:postgresql://pgsqlyoonndaktau";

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
