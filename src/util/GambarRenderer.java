package util;

import java.awt.Component;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Renderer untuk menampilkan thumbnail gambar game di dalam sel JTable.
 *
 * Cara pakai (di kolom yang isinya nama file gambar, BUKAN ImageIcon):
 *
 *   jTable1.getColumnModel().getColumn(0).setCellRenderer(new GambarRenderer(48));
 *   jTable1.setRowHeight(56); // beri sedikit ruang ekstra dari ukuran ikon
 *
 * Dipakai bersama oleh GameUser.java dan DashboardUser.java supaya
 * tampilan thumbnail di tabel konsisten dan logic-nya tidak ditulis dua kali.
 */
public class GambarRenderer extends DefaultTableCellRenderer {

    private final int ukuran;

    public GambarRenderer(int ukuran) {
        this.ukuran = ukuran;
        setHorizontalAlignment(JLabel.CENTER);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        String namaFile = (value == null) ? null : value.toString();
        ImageIcon icon = ImageUtil.buatIcon(namaFile, ukuran);

        setIcon(icon);
        setText(icon == null ? "-" : "");

        return this;
    }
}
