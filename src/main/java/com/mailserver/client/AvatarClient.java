package com.mailserver.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.mailserver.ServerConfig;

/** Authenticated avatar operations against the mail server. */
final class AvatarClient {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private final String username;
    private final String password;

    AvatarClient(String username, String password) {
        this.username = username;
        this.password = password;
    }

    byte[] download() throws IOException {
        try (Session session = new Session()) {
            session.writer.println("GETAVATAR");
            String first = session.reader.readLine();
            if ("-ERR No avatar".equals(first)) return null;
            if (first == null || !first.startsWith("+OK ")) throw new IOException("Avatar download failed: " + first);
            int size;
            try { size = Integer.parseInt(first.substring(4).trim()); }
            catch (NumberFormatException ex) { throw new IOException("Invalid avatar size", ex); }
            if (size < 0 || size > MAX_BYTES) throw new IOException("Avatar too large");
            StringBuilder encoded = new StringBuilder();
            String line;
            while ((line = session.reader.readLine()) != null && !line.equals(".")) {
                if (encoded.length() + line.length() > ((MAX_BYTES + 2) / 3) * 4)
                    throw new IOException("Avatar too large");
                encoded.append(line);
            }
            if (line == null) throw new IOException("Avatar download interrupted");
            try {
                byte[] image = Base64.getDecoder().decode(encoded.toString());
                if (image.length != size) throw new IOException("Avatar size mismatch");
                return image;
            } catch (IllegalArgumentException ex) { throw new IOException("Invalid avatar data", ex); }
        }
    }

    void upload(byte[] image) throws IOException {
        if (image.length == 0 || image.length > MAX_BYTES) throw new IOException("Choose an image smaller than 2 MB");
        try (Session session = new Session()) {
            session.writer.println("PUTAVATAR " + image.length);
            String ready = session.reader.readLine();
            if (ready == null || !ready.startsWith("+OK")) throw new IOException("Avatar upload refused: " + ready);
            String encoded = Base64.getEncoder().encodeToString(image);
            for (int i = 0; i < encoded.length(); i += 76)
                session.writer.println(encoded.substring(i, Math.min(i + 76, encoded.length())));
            session.writer.println(".");
            String response = session.reader.readLine();
            if (response == null || !response.startsWith("+OK")) throw new IOException("Avatar upload failed: " + response);
        }
    }

    private final class Session implements AutoCloseable {
        final Socket socket = new Socket();
        final BufferedReader reader;
        final PrintWriter writer;

        Session() throws IOException {
            socket.connect(new InetSocketAddress(ServerConfig.getServerHost(), ServerConfig.POP3_PORT), 5000);
            socket.setSoTimeout(15000);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            expect("+OK", reader.readLine());
            writer.println("USER " + username);
            expect("+OK", reader.readLine());
            writer.println("PASS " + password);
            expect("+OK", reader.readLine());
        }

        @Override public void close() throws IOException { socket.close(); }
    }

    private static void expect(String prefix, String response) throws IOException {
        if (response == null || !response.startsWith(prefix)) throw new IOException("Server authentication failed: " + response);
    }
}
