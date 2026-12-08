package dao;
import java.sql.*;
import java.util.Scanner;
import Model.Buku;

public class bukudao {

    // ===== Menampilkan semua buku =====
    public static void tampilDataBuku(){
        System.out.printf(Buku.FMT, "ID", "Judul Buku", "Pengarang", "ISBN", "Stok", "Jenis");
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.buku ORDER BY id_buku");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Buku data = new Buku(
                        rs.getInt("id_buku"),
                        rs.getString("judul_buku"),
                        rs.getString("pengarang"),
                        rs.getString("isbn"),
                        rs.getInt("stok"),
                        rs.getInt("id_jenis"));
                System.out.print(data);
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Mencari buku berdasarkan ID =====
    public static void cariBukuById(int id_buku){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.buku WHERE id_buku = ?")) {
            ps.setInt(1, id_buku);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Buku data = new Buku(
                        rs.getInt("id_buku"),
                        rs.getString("judul_buku"),
                        rs.getString("pengarang"),
                        rs.getString("isbn"),
                        rs.getInt("stok"),
                        rs.getInt("id_jenis"));
                System.out.printf(Buku.FMT, "ID", "Judul Buku", "Pengarang", "ISBN", "Stok", "Jenis");
                System.out.print(data);
            } else {
                System.out.println("Data buku tidak ditemukan.");
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Menambah buku =====
    public static void tambahBuku(String judul_buku, String pengarang, String isbn, int stok, int id_jenis){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "INSERT INTO perpustakaan.buku(judul_buku, pengarang, isbn, stok, id_jenis) VALUES(?,?,?,?,?)")) {
            ps.setString(1, judul_buku);
            ps.setString(2, pengarang);
            ps.setString(3, isbn);
            ps.setInt(4, stok);
            ps.setInt(5, id_jenis);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data buku berhasil ditambahkan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Mengubah buku =====
    public static void updateBuku(int id_buku, String judul_buku, String pengarang, String isbn, int stok, int id_jenis){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "UPDATE perpustakaan.buku SET judul_buku = ?, pengarang = ?, isbn = ?, stok = ?, id_jenis = ? WHERE id_buku = ?")) {
            ps.setString(1, judul_buku);
            ps.setString(2, pengarang);
            ps.setString(3, isbn);
            ps.setInt(4, stok);
            ps.setInt(5, id_jenis);
            ps.setInt(6, id_buku);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data buku berhasil diubah.");
            else System.out.println("Data buku tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Menghapus buku =====
    public static void hapusBuku(int id_buku){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("DELETE FROM perpustakaan.buku WHERE id_buku = ?")) {
            ps.setInt(1, id_buku);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data buku berhasil dihapus.");
            else System.out.println("Data buku tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== SUBMENU (dipanggil dari Main) =====
    public static void menuBuku(Scanner input){
        int pilihan;
        do {
            System.out.println("---------- DATA BUKU ----------");
            System.out.println("1. Tampilkan semua");
            System.out.println("2. Cari berdasarkan ID");
            System.out.println("3. Tambah");
            System.out.println("4. Ubah");
            System.out.println("5. Hapus");
            System.out.println("0. Kembali ke menu utama");
            System.out.print("Pilih : ");
            pilihan = util.bacaAngka(input);
            System.out.println();

            switch (pilihan) {
                case 1:
                    tampilDataBuku();
                    break;
                case 2:
                    System.out.print("ID buku : ");
                    cariBukuById(util.bacaAngka(input));
                    break;
                case 3: {
                    System.out.print("Judul : ");
                    String judul_buku = input.nextLine();
                    System.out.print("Pengarang : ");
                    String pengarang = input.nextLine();
                    System.out.print("ISBN : ");
                    String isbn = input.nextLine();
                    System.out.print("Stok : ");
                    int stok = util.bacaAngka(input);
                    System.out.print("ID jenis : ");
                    int id_jenis = util.bacaAngka(input);
                    tambahBuku(judul_buku, pengarang, isbn, stok, id_jenis);
                    break;
                }
                case 4: {
                    System.out.print("ID buku yang diubah : ");
                    int id_buku = util.bacaAngka(input);
                    System.out.print("Judul : ");
                    String judul_buku = input.nextLine();
                    System.out.print("Pengarang : ");
                    String pengarang = input.nextLine();
                    System.out.print("ISBN : ");
                    String isbn = input.nextLine();
                    System.out.print("Stok : ");
                    int stok = util.bacaAngka(input);
                    System.out.print("ID jenis : ");
                    int id_jenis = util.bacaAngka(input);
                    updateBuku(id_buku, judul_buku, pengarang, isbn, stok, id_jenis);
                    break;
                }
                case 5:
                    System.out.print("ID buku yang dihapus : ");
                    hapusBuku(util.bacaAngka(input));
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
