package com.mailserver.server;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.UUID;

import javax.imageio.ImageIO;

import com.mailserver.dao.UserDAO;

/** Stores normalized PNG avatars on the server; users.avatar_path holds a relative path. */
final class AvatarStorage {
    static final int MAX_UPLOAD_BYTES = 2 * 1024 * 1024;
    private static final Path ROOT = Path.of(System.getProperty("user.home"), ".mailserver", "avatars")
            .toAbsolutePath().normalize();

    private AvatarStorage() {}

    static void delete(String stored) {
        if (stored == null || stored.isBlank()) return;
        Path path = ROOT.resolve(stored).normalize();
        if (path.startsWith(ROOT)) {
            try { Files.deleteIfExists(path); } catch (IOException ignored) { }
        }
    }

    static byte[] get(int userId, UserDAO users) throws IOException, SQLException {
        String stored = users.getAvatarPath(userId);
        if (stored == null || stored.isBlank()) return null;
        Path path = ROOT.resolve(stored).normalize();
        if (!path.startsWith(ROOT)) throw new IOException("Invalid avatar path");
        return Files.isRegularFile(path) ? Files.readAllBytes(path) : null;
    }

    static void save(int userId, byte[] upload, UserDAO users) throws IOException, SQLException {
        if (upload.length == 0 || upload.length > MAX_UPLOAD_BYTES)
            throw new IOException("Avatar must be between 1 byte and 2 MB");
        BufferedImage source = ImageIO.read(new ByteArrayInputStream(upload));
        if (source == null || source.getWidth() > 5000 || source.getHeight() > 5000)
            throw new IOException("Invalid or oversized image");

        BufferedImage output = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = output.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.max(256.0 / source.getWidth(), 256.0 / source.getHeight());
            int width = (int) Math.ceil(source.getWidth() * scale);
            int height = (int) Math.ceil(source.getHeight() * scale);
            graphics.drawImage(source, (256 - width) / 2, (256 - height) / 2, width, height, null);
        } finally { graphics.dispose(); }

        Files.createDirectories(ROOT);
        String filename = userId + "-" + UUID.randomUUID() + ".png";
        Path temp = Files.createTempFile(ROOT, "avatar-", ".tmp");
        Path target = ROOT.resolve(filename);
        String previous;
        try {
            if (!ImageIO.write(output, "png", temp.toFile())) throw new IOException("PNG encoder unavailable");
            try { Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE); }
            catch (java.nio.file.AtomicMoveNotSupportedException ex) { Files.move(temp, target); }
            previous = users.getAvatarPath(userId);
            if (!users.setAvatarPath(userId, filename)) throw new IOException("Account no longer exists");
        } catch (IOException | SQLException ex) {
            Files.deleteIfExists(temp);
            Files.deleteIfExists(target);
            throw ex;
        }
        if (previous != null && !previous.isBlank()) {
            Path old = ROOT.resolve(previous).normalize();
            if (old.startsWith(ROOT)) {
                try { Files.deleteIfExists(old); } catch (IOException ignored) { }
            }
        }
    }
}
