package com.mailserver.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/** Per-account client preferences. No password or message attachment data is stored. */
final class ClientStore {
    private final Path root;

    ClientStore(String account) {
        root = Path.of(System.getProperty("user.home"), ".mailserver-client",
                java.util.HexFormat.of().formatHex(account.toLowerCase().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }

    private Path file(String category) { return root.resolve(category + ".properties"); }

    private Properties read(String category) {
        Properties p = new Properties();
        if (Files.isRegularFile(file(category))) {
            try (InputStream in = Files.newInputStream(file(category))) { p.load(in); }
            catch (IOException ex) { throw new IllegalStateException("Cannot read " + category, ex); }
        }
        return p;
    }

    private void write(String category, Properties p) {
        try {
            Files.createDirectories(root);
            Path temp = Files.createTempFile(root, category, ".tmp");
            try (OutputStream out = Files.newOutputStream(temp)) { p.store(out, "Mail client " + category); }
            try { Files.move(temp, file(category), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE); }
            catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(temp, file(category), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) { throw new IllegalStateException("Cannot save " + category, ex); }
    }

    synchronized String newDraft() { return UUID.randomUUID().toString(); }

    synchronized void saveDraft(String id, String to, String cc, String bcc, String subject, String body) {
        Properties p = read("drafts");
        String prefix = id + ".";
        p.setProperty(prefix + "to", to);
        p.setProperty(prefix + "cc", cc);
        p.setProperty(prefix + "bcc", bcc);
        p.setProperty(prefix + "subject", subject);
        p.setProperty(prefix + "body", body);
        p.setProperty(prefix + "updated", Long.toString(System.currentTimeMillis()));
        write("drafts", p);
    }

    synchronized List<Draft> drafts() {
        Properties p = read("drafts");
        List<Draft> result = new ArrayList<>();
        for (String key : p.stringPropertyNames()) {
            if (!key.endsWith(".updated")) continue;
            String id = key.substring(0, key.length() - 8);
            result.add(new Draft(id, p.getProperty(id + ".to", ""), p.getProperty(id + ".cc", ""),
                    p.getProperty(id + ".bcc", ""), p.getProperty(id + ".subject", ""),
                    p.getProperty(id + ".body", ""), Long.parseLong(p.getProperty(key))));
        }
        result.sort((a, b) -> Long.compare(b.updated(), a.updated()));
        return result;
    }

    synchronized void deleteDraft(String id) {
        Properties p = read("drafts");
        for (String suffix : List.of("to", "cc", "bcc", "subject", "body", "updated")) p.remove(id + "." + suffix);
        write("drafts", p);
    }

    synchronized Properties contacts() { return read("contacts"); }

    synchronized void saveContact(String email, String name) {
        Properties p = read("contacts");
        p.setProperty(email.toLowerCase(), name);
        write("contacts", p);
    }

    synchronized void deleteContact(String email) {
        Properties p = read("contacts");
        p.remove(email.toLowerCase());
        write("contacts", p);
    }

    synchronized String label(int messageId) { return read("labels").getProperty(Integer.toString(messageId), ""); }

    synchronized void setLabel(int messageId, String label) {
        Properties p = read("labels");
        if (label.isBlank()) p.remove(Integer.toString(messageId));
        else p.setProperty(Integer.toString(messageId), label.trim());
        write("labels", p);
    }

    record Draft(String id, String to, String cc, String bcc, String subject, String body, long updated) {}
}
