import dao.*;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Cek koneksi sekali di awal supaya masalah driver/URL langsung terlihat
        try {
            util.getConnection();
            System.out.println("Koneksi database berhasil!\n");
        } catch (SQLException ex) {
            System.out.println("Gagal terhubung ke database: " + util.pesanError(ex));
            input.close();
            return;
        }

        int pilihan;
        do {
            // ===== Tampilan menu =====
            System.out.println("==================================");
            System.out.println("   SISTEM INFORMASI PERPUSTAKAAN  ");
            System.out.println("==================================");
            System.out.println("1. Data Buku");
            System.out.println("2. Data Jenis Buku");
            System.out.println("3. Data Mahasiswa");
            System.out.println("4. Peminjaman Buku");
            System.out.println("5. Pengembalian Buku");
            System.out.println("0. Keluar");
            System.out.println("----------------------------------");
            System.out.print("Pilih menu : ");
            pilihan = util.bacaAngka(input);
            System.out.println();

            // ===== Proses pilihan =====
            switch (pilihan) {
                case 1:
                    bukudao.menuBuku(input);
                    break;
                case 2:
                    jenisbukudao.menuJenisBuku(input);
                    break;
                case 3:
                    mahasiswadao.menuMahasiswa(input);
                    break;
                case 4:
                    peminjamandao.menuPeminjaman(input);
                    break;
                case 5:
                    pengembaliandao.menuPengembalian(input);
                    break;
                case 0:
                    System.out.println("Terima kasih, program selesai.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid, coba lagi.");
            }
            System.out.println();

        } while (pilihan != 0);

        util.tutup();
        input.close();
    }
}
