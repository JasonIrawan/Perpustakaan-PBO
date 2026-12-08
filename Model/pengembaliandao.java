package dao;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;
import Model.Pengembalian;

public class pengembaliandao {

    // ===== Menampilkan semua pengembalian =====
    public static void tampilDataPengembalian(){
        System.out.printf(Pengembalian.FMT, "ID", "Tgl Kembali", "Terlambat", "ID Peminjaman", "Denda");
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.pengembalian ORDER BY id_penggembalian");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pengembalian p = new Pengembalian(
                        rs.getInt("id_penggembalian"),
                        rs.getDate("tanggal_kembali"),
                        rs.getInt("keterlambatan"),
                        rs.getInt("id_peminjaman"));
                p.setDenda(rs.getInt("denda"));
                System.out.print(p);
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Mengembalikan buku: status berubah, stok dan kuota bertambah =====
    public static void tambahPengembalian(int id_peminjaman){
        try (Connection con = DriverManager.getConnection(util.url)) {
            con.setAutoCommit(false);
            try (
                PreparedStatement status = con.prepareStatement(
            "UPDATE perpustakaan.peminjaman SET status_peminjaman = 'Dikembalikan' WHERE id_peminjaman = ? AND status_peminjaman = 'Dipinjam' "
          + "RETURNING id_mahasiswa, id_buku, tanggal_pengembalian");
                PreparedStatement simpan = con.prepareStatement(
            "INSERT INTO perpustakaan.pengembalian(id_peminjaman, tanggal_kembali, keterlambatan, denda) VALUES(?,?,?,?)");
                PreparedStatement stok = con.prepareStatement(
            "UPDATE perpustakaan.buku SET stok = stok + 1 WHERE id_buku = ?");
                PreparedStatement kuota = con.prepareStatement(
            "UPDATE perpustakaan.mahasiswa SET kuota_pinjam = kuota_pinjam + 1 WHERE id_mahasiswa = ?")) {

                status.setInt(1, id_peminjaman);
                ResultSet rs = status.executeQuery();
                if (!rs.next()) {
                    con.rollback();
                    System.out.println("Peminjaman tidak ditemukan atau sudah dikembalikan.");
                    return;
                }

                LocalDate hariIni = LocalDate.now();
                Date batas = rs.getDate("tanggal_pengembalian");
                int terlambat = batas == null ? 0
                        : (int) Math.max(0, ChronoUnit.DAYS.between(batas.toLocalDate(), hariIni));

                simpan.setInt(1, id_peminjaman);
                simpan.setDate(2, Date.valueOf(hariIni));
                simpan.setInt(3, terlambat);
                simpan.setInt(4, terlambat * 1000);
                simpan.executeUpdate();

                stok.setInt(1, rs.getInt("id_buku"));
                stok.executeUpdate();
                kuota.setInt(1, rs.getInt("id_mahasiswa"));
                kuota.executeUpdate();

                con.commit();
                System.out.println("Pengembalian berhasil. Terlambat " + terlambat + " hari.");
                new Pengembalian(0, Date.valueOf(hariIni), terlambat, id_peminjaman).hitungDenda();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== SUBMENU PENGEMBALIAN (dipanggil dari Main) =====
    public static void menuPengembalian(Scanner input){
        int pilihan;
        do {
            System.out.println("---------- PENGEMBALIAN ----------");
            System.out.println("1. Tampilkan semua pengembalian");
            System.out.println("2. Kembalikan buku");
            System.out.println("0. Kembali ke menu utama");
            System.out.print("Pilih : ");
            pilihan = util.bacaAngka(input);
            System.out.println();

            switch (pilihan) {
                case 1:
                    tampilDataPengembalian();
                    break;
                case 2:
                    System.out.print("ID peminjaman : ");
                    tambahPengembalian(util.bacaAngka(input));
                    break;
                case 0:
                    System.out.println("Kembali ke menu utama.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid, coba lagi.");
            }
            System.out.println();

        } while (pilihan != 0);
    }
}
