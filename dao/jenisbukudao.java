package dao;
import java.sql.*;
import java.util.Scanner;
import Model.JenisBuku;

public class jenisbukudao {

    // ===== Menampilkan semua jenis buku =====
    public static void tampilDataJenisBuku(){
        System.out.printf(JenisBuku.FMT, "ID", "Nama Jenis", "Keterangan");
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.jenis_buku ORDER BY id_jenis_buku");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JenisBuku data = new JenisBuku(
                        rs.getInt("id_jenis_buku"),
                        rs.getString("nama_jenis_buku"),
                        rs.getString("keterangan"));
                System.out.print(data);
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Mencari jenis buku berdasarkan ID =====
    public static void cariJenisBukuById(int id_jenis_buku){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.jenis_buku WHERE id_jenis_buku = ?")) {
            ps.setInt(1, id_jenis_buku);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                JenisBuku data = new JenisBuku(
                        rs.getInt("id_jenis_buku"),
                        rs.getString("nama_jenis_buku"),
                        rs.getString("keterangan"));
                System.out.printf(JenisBuku.FMT, "ID", "Nama Jenis", "Keterangan");
                System.out.print(data);
            } else {
                System.out.println("Data jenis buku tidak ditemukan.");
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Menambah jenis buku =====
    public static void tambahJenisBuku(String nama_jenis_buku, String keterangan){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "INSERT INTO perpustakaan.jenis_buku(nama_jenis_buku, keterangan) VALUES(?,?)")) {
            ps.setString(1, nama_jenis_buku);
            ps.setString(2, keterangan);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data jenis buku berhasil ditambahkan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Mengubah jenis buku =====
    public static void updateJenisBuku(int id_jenis_buku, String nama_jenis_buku, String keterangan){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "UPDATE perpustakaan.jenis_buku SET nama_jenis_buku = ?, keterangan = ? WHERE id_jenis_buku = ?")) {
            ps.setString(1, nama_jenis_buku);
            ps.setString(2, keterangan);
            ps.setInt(3, id_jenis_buku);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data jenis buku berhasil diubah.");
            else System.out.println("Data jenis buku tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Menghapus jenis buku =====
    public static void hapusJenisBuku(int id_jenis_buku){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("DELETE FROM perpustakaan.jenis_buku WHERE id_jenis_buku = ?")) {
            ps.setInt(1, id_jenis_buku);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data jenis buku berhasil dihapus.");
            else System.out.println("Data jenis buku tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== SUBMENU (dipanggil dari Main) =====
    public static void menuJenisBuku(Scanner input){
        int pilihan;
        do {
            System.out.println("---------- DATA JENIS BUKU ----------");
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
                    tampilDataJenisBuku();
                    break;
                case 2:
                    System.out.print("ID jenis buku : ");
                    cariJenisBukuById(util.bacaAngka(input));
                    break;
                case 3: {
                    System.out.print("Nama jenis : ");
                    String nama_jenis_buku = input.nextLine();
                    System.out.print("Keterangan : ");
                    String keterangan = input.nextLine();
                    tambahJenisBuku(nama_jenis_buku, keterangan);
                    break;
                }
                case 4: {
                    System.out.print("ID jenis buku yang diubah : ");
                    int id_jenis_buku = util.bacaAngka(input);
                    System.out.print("Nama jenis : ");
                    String nama_jenis_buku = input.nextLine();
                    System.out.print("Keterangan : ");
                    String keterangan = input.nextLine();
                    updateJenisBuku(id_jenis_buku, nama_jenis_buku, keterangan);
                    break;
                }
                case 5:
                    System.out.print("ID jenis buku yang dihapus : ");
                    hapusJenisBuku(util.bacaAngka(input));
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
