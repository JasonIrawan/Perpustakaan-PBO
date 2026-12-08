package dao;
import java.sql.*;
import java.time.LocalDate;
import java.util.Scanner;
import Model.Peminjaman;

public class peminjamandao {

    public static final int LAMA_PINJAM_HARI = 7;

    // ===== Menampilkan semua peminjaman =====
    public static void tampilDataPeminjaman(){
        System.out.printf(Peminjaman.FMT, "ID", "ID Mahasiswa", "ID Buku", "Tgl Pinjam", "Harus Kembali", "Status");
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.peminjaman ORDER BY id_peminjaman");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Peminjaman p = new Peminjaman(
                        rs.getInt("id_peminjaman"),
                        rs.getInt("id_mahasiswa"),
                        rs.getInt("id_buku"),
                        rs.getDate("tanggal_peminjaman"),
                        rs.getDate("tanggal_pengembalian"),
                        rs.getString("status_peminjaman"));
                System.out.print(p);
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Meminjam buku: stok dan kuota ikut berkurang =====
    public static void tambahPeminjaman(int id_mahasiswa, int id_buku){
        try (Connection con = DriverManager.getConnection(util.url)) {
            // Transaksi: semua perubahan disimpan, atau tidak sama sekali.
            // Kalau koneksi ditutup tanpa commit, kita rollback dulu.
            con.setAutoCommit(false);
            try (
                PreparedStatement stok = con.prepareStatement(
            "UPDATE perpustakaan.buku SET stok = stok - 1 WHERE id_buku = ? AND stok > 0");
                PreparedStatement kuota = con.prepareStatement(
            "UPDATE perpustakaan.mahasiswa SET kuota_pinjam = kuota_pinjam - 1 WHERE id_mahasiswa = ? AND kuota_pinjam > 0");
                PreparedStatement simpan = con.prepareStatement(
            "INSERT INTO perpustakaan.peminjaman(id_mahasiswa, id_buku, tanggal_peminjaman, tanggal_pengembalian, status_peminjaman) VALUES(?,?,?,?,'Dipinjam') RETURNING id_peminjaman");
                PreparedStatement detail = con.prepareStatement(
            "INSERT INTO perpustakaan.detail_peminjaman(id_peminjaman, id_buku, jumlah) VALUES(?,?,1)")) {

                stok.setInt(1, id_buku);
                if (stok.executeUpdate() == 0) {
                    con.rollback();
                    System.out.println("Buku tidak ditemukan atau stok habis.");
                    return;
                }

                kuota.setInt(1, id_mahasiswa);
                if (kuota.executeUpdate() == 0) {
                    con.rollback();
                    System.out.println("Mahasiswa tidak ditemukan atau kuota pinjam habis.");
                    return;
                }

                LocalDate hariIni = LocalDate.now();
                LocalDate batas = hariIni.plusDays(LAMA_PINJAM_HARI);
                simpan.setInt(1, id_mahasiswa);
                simpan.setInt(2, id_buku);
                simpan.setDate(3, Date.valueOf(hariIni));
                simpan.setDate(4, Date.valueOf(batas));
                ResultSet rs = simpan.executeQuery();
                rs.next();

                detail.setInt(1, rs.getInt("id_peminjaman"));
                detail.setInt(2, id_buku);
                detail.executeUpdate();

                con.commit();
                System.out.println("Peminjaman berhasil. Harus kembali tanggal " + batas);
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== SUBMENU PEMINJAMAN (dipanggil dari Main) =====
    public static void menuPeminjaman(Scanner input){
        int pilihan;
        do {
            System.out.println("---------- PEMINJAMAN ----------");
            System.out.println("1. Tampilkan semua peminjaman");
            System.out.println("2. Pinjam buku");
            System.out.println("0. Kembali ke menu utama");
            System.out.print("Pilih : ");
            pilihan = util.bacaAngka(input);
            System.out.println();

            switch (pilihan) {
                case 1:
                    tampilDataPeminjaman();
                    break;
                case 2:
                    System.out.print("ID mahasiswa : ");
                    int idMahasiswa = util.bacaAngka(input);
                    System.out.print("ID buku      : ");
                    int idBuku = util.bacaAngka(input);
                    tambahPeminjaman(idMahasiswa, idBuku);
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
