package dao;
import java.sql.*;
import java.util.Scanner;
import Model.Mahasiswa;

public class mahasiswadao {

    // ===== Menampilkan semua mahasiswa =====
    public static void tampilDataMahasiswa(){
        System.out.printf(Mahasiswa.FMT, "ID", "Nama Mahasiswa", "NIM", "Jurusan", "Kuota");
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.mahasiswa ORDER BY id_mahasiswa");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mahasiswa data = new Mahasiswa(
                        rs.getInt("id_mahasiswa"),
                        rs.getString("nama_mahasiswa"),
                        rs.getString("nim"),
                        rs.getString("jurusan"),
                        rs.getInt("kuota_pinjam"));
                System.out.print(data);
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Mencari mahasiswa berdasarkan ID =====
    public static void cariMahasiswaById(int id_mahasiswa){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.mahasiswa WHERE id_mahasiswa = ?")) {
            ps.setInt(1, id_mahasiswa);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Mahasiswa data = new Mahasiswa(
                        rs.getInt("id_mahasiswa"),
                        rs.getString("nama_mahasiswa"),
                        rs.getString("nim"),
                        rs.getString("jurusan"),
                        rs.getInt("kuota_pinjam"));
                System.out.printf(Mahasiswa.FMT, "ID", "Nama Mahasiswa", "NIM", "Jurusan", "Kuota");
                System.out.print(data);
            } else {
                System.out.println("Data mahasiswa tidak ditemukan.");
            }
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Menambah mahasiswa =====
    public static void tambahMahasiswa(String nama_mahasiswa, String nim, String jurusan, int kuota_pinjam){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "INSERT INTO perpustakaan.mahasiswa(nama_mahasiswa, nim, jurusan, kuota_pinjam) VALUES(?,?,?,?)")) {
            ps.setString(1, nama_mahasiswa);
            ps.setString(2, nim);
            ps.setString(3, jurusan);
            ps.setInt(4, kuota_pinjam);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data mahasiswa berhasil ditambahkan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Mengubah mahasiswa =====
    public static void updateMahasiswa(int id_mahasiswa, String nama_mahasiswa, String nim, String jurusan, int kuota_pinjam){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement(
        "UPDATE perpustakaan.mahasiswa SET nama_mahasiswa = ?, nim = ?, jurusan = ?, kuota_pinjam = ? WHERE id_mahasiswa = ?")) {
            ps.setString(1, nama_mahasiswa);
            ps.setString(2, nim);
            ps.setString(3, jurusan);
            ps.setInt(4, kuota_pinjam);
            ps.setInt(5, id_mahasiswa);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data mahasiswa berhasil diubah.");
            else System.out.println("Data mahasiswa tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== Menghapus mahasiswa =====
    public static void hapusMahasiswa(int id_mahasiswa){
        try (
            Connection con = DriverManager.getConnection(util.url);
            PreparedStatement ps = con.prepareStatement("DELETE FROM perpustakaan.mahasiswa WHERE id_mahasiswa = ?")) {
            ps.setInt(1, id_mahasiswa);
            int affected = ps.executeUpdate();
            if (affected > 0) System.out.println("Data mahasiswa berhasil dihapus.");
            else System.out.println("Data mahasiswa tidak ditemukan.");
        } catch (SQLException ex) {
            System.err.println("Akses database gagal: " + util.pesanError(ex));
        }
    }

    // ===== SUBMENU (dipanggil dari Main) =====
    public static void menuMahasiswa(Scanner input){
        int pilihan;
        do {
            System.out.println("---------- DATA MAHASISWA ----------");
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
                    tampilDataMahasiswa();
                    break;
                case 2:
                    System.out.print("ID mahasiswa : ");
                    cariMahasiswaById(util.bacaAngka(input));
                    break;
                case 3: {
                    System.out.print("Nama : ");
                    String nama_mahasiswa = input.nextLine();
                    System.out.print("NIM : ");
                    String nim = input.nextLine();
                    System.out.print("Jurusan : ");
                    String jurusan = input.nextLine();
                    System.out.print("Kuota pinjam : ");
                    int kuota_pinjam = util.bacaAngka(input);
                    tambahMahasiswa(nama_mahasiswa, nim, jurusan, kuota_pinjam);
                    break;
                }
                case 4: {
                    System.out.print("ID mahasiswa yang diubah : ");
                    int id_mahasiswa = util.bacaAngka(input);
                    System.out.print("Nama : ");
                    String nama_mahasiswa = input.nextLine();
                    System.out.print("NIM : ");
                    String nim = input.nextLine();
                    System.out.print("Jurusan : ");
                    String jurusan = input.nextLine();
                    System.out.print("Kuota pinjam : ");
                    int kuota_pinjam = util.bacaAngka(input);
                    updateMahasiswa(id_mahasiswa, nama_mahasiswa, nim, jurusan, kuota_pinjam);
                    break;
                }
                case 5:
                    System.out.print("ID mahasiswa yang dihapus : ");
                    hapusMahasiswa(util.bacaAngka(input));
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
