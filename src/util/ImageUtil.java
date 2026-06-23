package util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 * Kumpulan fungsi untuk menyimpan & menampilkan gambar game.
 *
 * Semua gambar game disimpan di folder "gambar_game" (sejajar dengan
 * folder src/build/dist, di root project). Folder ini dibuat otomatis
 * kalau belum ada.
 *
 * Nama file gambar disimpan di kolom `gambar` pada tabel `games`.
 */
public class ImageUtil {

    private static final String NAMA_FOLDER = "gambar_game";
    private static final Color WARNA_LATAR_PLACEHOLDER = new Color(235, 235, 238);
    private static final Color WARNA_BORDER_CARD = new Color(210, 212, 216);

    public static File getFolder() {
        File folder = new File(NAMA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return folder;
    }

    /**
     * Salin file gambar yang dipilih admin ke folder gambar_game,
     * dengan nama baru sesuai id_game (supaya tidak bentrok nama).
     * Mengembalikan nama file baru (untuk disimpan ke kolom `gambar`),
     * atau null kalau gagal menyalin.
     */
    public static String simpanGambar(File sumber, int idGame) {
        try {
            String namaAsli = sumber.getName();
            String ekstensi = "png";

            int titik = namaAsli.lastIndexOf('.');
            if (titik != -1 && titik < namaAsli.length() - 1) {
                ekstensi = namaAsli.substring(titik + 1).toLowerCase();
            }

            String namaBaru = idGame + "." + ekstensi;
            File tujuan = new File(getFolder(), namaBaru);

            java.nio.file.Files.copy(
                sumber.toPath(),
                tujuan.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            return namaBaru;

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Tampilkan gambar ke sebuah JLabel dalam ukuran persegi (ukuran x ukuran),
     * dipakai untuk kartu/thumbnail game.
     *
     * Gambar di-crop ke tengah (bukan dipaksa stretch) supaya rasio aslinya
     * tetap terjaga dan tidak gepeng/distorsi, persis seperti thumbnail di
     * Steam/toko game lain. Label juga diberi latar & border tipis yang
     * konsisten supaya kartu tetap rapi walau gambar belum ada/hilang.
     */
    public static void tampilkanKeLabel(JLabel label, String namaFile, int ukuran) {

        label.setHorizontalAlignment(JLabel.CENTER);
        label.setVerticalAlignment(JLabel.CENTER);
        label.setPreferredSize(new Dimension(ukuran, ukuran));
        label.setOpaque(true);
        label.setBackground(WARNA_LATAR_PLACEHOLDER);
        label.setBorder(BorderFactory.createLineBorder(WARNA_BORDER_CARD, 1));
        label.setFont(label.getFont().deriveFont(java.awt.Font.PLAIN, 11f));

        if (namaFile == null || namaFile.isEmpty()) {
            label.setIcon(null);
            label.setText("<html><center>Tidak ada<br>gambar</center></html>");
            return;
        }

        File file = new File(getFolder(), namaFile);

        if (!file.exists()) {
            label.setIcon(null);
            label.setText("<html><center>Gambar tidak<br>ditemukan</center></html>");
            return;
        }

        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        Image hasilCrop = cropToFill(icon.getImage(), ukuran, ukuran);

        label.setText("");
        label.setIcon(new ImageIcon(hasilCrop));
    }

    /**
     * Sama seperti tampilkanKeLabel, tapi mengembalikan ImageIcon saja
     * (tidak langsung dipasang ke JLabel). Dipakai oleh GambarRenderer
     * untuk menampilkan thumbnail gambar di dalam sel JTable.
     * Mengembalikan null kalau nama file kosong atau file tidak ditemukan
     * (pemanggil bisa menampilkan placeholder teks sendiri).
     */
    public static ImageIcon buatIcon(String namaFile, int ukuran) {

        if (namaFile == null || namaFile.isEmpty()) {
            return null;
        }

        File file = new File(getFolder(), namaFile);

        if (!file.exists()) {
            return null;
        }

        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        Image hasilCrop = cropToFill(icon.getImage(), ukuran, ukuran);

        return new ImageIcon(hasilCrop);
    }

    /**
     * Skala gambar secara proporsional sampai menutupi penuh kotak target,
     * lalu potong bagian tengahnya supaya hasil akhirnya pas (ukuran x ukuran)
     * tanpa membuat gambar gepeng. Mirip mode "cover" di CSS.
     */
    private static Image cropToFill(Image sumber, int targetW, int targetH) {

        int srcW = sumber.getWidth(null);
        int srcH = sumber.getHeight(null);

        if (srcW <= 0 || srcH <= 0) {
            return sumber;
        }

        double skala = Math.max((double) targetW / srcW, (double) targetH / srcH);
        int scaledW = Math.max(1, (int) Math.ceil(srcW * skala));
        int scaledH = Math.max(1, (int) Math.ceil(srcH * skala));

        BufferedImage hasil = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = hasil.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = (targetW - scaledW) / 2;
        int y = (targetH - scaledH) / 2;

        // Catatan: sebelumnya kode memanggil sumber.getScaledInstance() lalu
        // menggambar hasilnya dengan drawImage(scaled, x, y, null). Itu BUG:
        // getScaledInstance() memproses resize gambar secara ASYNC di thread
        // lain, sedangkan observer yang dikirim ke drawImage adalah null -
        // jadi kalau piksel hasil resize belum siap pas drawImage dipanggil
        // (yang hampir selalu terjadi karena drawImage dipanggil sepersekian
        // detik kemudian), tidak ada yang digambar SAMA SEKALI, dan karena
        // tidak ada observer, tidak pernah digambar ulang setelah resize
        // selesai. Hasilnya: gambar game hilang/blank seperti kotak abu-abu
        // kosong - persis seperti yang dilaporkan ("gambar tidak muncul").
        //
        // Perbaikannya: gambar langsung dari `sumber` (yang sudah PASTI
        // selesai di-load oleh ImageIcon sebelum method ini dipanggil) ke
        // ukuran target dalam SATU langkah sinkron, tanpa lewat
        // getScaledInstance() sama sekali.
        g2.drawImage(sumber, x, y, scaledW, scaledH, null);
        g2.dispose();

        return hasil;
    }

    /**
     * Tampilkan gambar banner/promosi ke JLabel TANPA mengubah ukuran
     * label (mengikuti ukuran label apa adanya di Form Designer).
     * Cocok untuk banner yang ukurannya diatur lewat drag-resize di NetBeans,
     * bukan lewat kode. Tetap proporsional (crop tengah), bukan stretch.
     */
    public static void tampilkanBanner(JLabel label, String namaFile) {

        if (namaFile == null || namaFile.isEmpty()) {
            label.setIcon(null);
            label.setText("Tidak ada gambar banner");
            return;
        }

        File file = new File(getFolder(), namaFile);

        if (!file.exists()) {
            label.setIcon(null);
            label.setText("Tidak ada gambar banner");
            return;
        }

        int w = label.getWidth() > 0 ? label.getWidth() : label.getPreferredSize().width;
        int h = label.getHeight() > 0 ? label.getHeight() : label.getPreferredSize().height;
        if (w <= 0) w = 150;
        if (h <= 0) h = 60;

        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        Image hasilCrop = cropToFill(icon.getImage(), w, h);

        label.setText("");
        label.setIcon(new ImageIcon(hasilCrop));
    }
}
