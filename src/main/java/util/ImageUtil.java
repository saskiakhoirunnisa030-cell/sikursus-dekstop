package util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** Utilitas untuk foto profil: baca file, potong persegi, perkecil, simpan sebagai PNG. */
public final class ImageUtil {
    public static final int UKURAN_FOTO = 256;
    private static final long MAKS_BYTES = 5L * 1024 * 1024; // 5 MB

    private ImageUtil() {}

    /** Membaca file gambar dan mengubahnya menjadi PNG persegi 256x256 (byte array). */
    public static byte[] toProfilePng(File file) throws IOException {
        if (file == null || !file.isFile()) {
            throw new IOException("File foto tidak ditemukan.");
        }
        if (file.length() > MAKS_BYTES) {
            throw new IOException("Ukuran foto maksimal 5 MB.");
        }
        BufferedImage src = ImageIO.read(file);
        if (src == null) {
            throw new IOException("File bukan gambar yang valid (gunakan JPG, PNG, atau GIF).");
        }

        // Potong bagian tengah menjadi persegi, lalu perkecil.
        int sisi = Math.min(src.getWidth(), src.getHeight());
        int x = (src.getWidth() - sisi) / 2;
        int y = (src.getHeight() - sisi) / 2;
        BufferedImage persegi = src.getSubimage(x, y, sisi, sisi);

        BufferedImage hasil = new BufferedImage(UKURAN_FOTO, UKURAN_FOTO, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = hasil.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(persegi, 0, 0, UKURAN_FOTO, UKURAN_FOTO, null);
        } finally {
            g.dispose();
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(hasil, "png", out);
        return out.toByteArray();
    }

    /** Mengubah byte array gambar menjadi ImageIcon berukuran tertentu; null jika gagal. */
    public static ImageIcon toIcon(byte[] data, int ukuran) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
            if (img == null) {
                return null;
            }
            return new ImageIcon(img.getScaledInstance(ukuran, ukuran, java.awt.Image.SCALE_SMOOTH));
        } catch (IOException ex) {
            return null;
        }
    }
}
