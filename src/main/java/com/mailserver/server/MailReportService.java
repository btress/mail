package com.mailserver.server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import com.mailserver.database.DatabaseConnection;

/** Read-only reports for a chosen inclusive date range. */
final class MailReportService {
    private MailReportService() {}

    record Row(String section, String label, long sent, long received, long bytes) {}
    record Report(LocalDate from, LocalDate to, long activeUsers, long totalBytes, List<Row> rows) {}

    static Report load(LocalDate from, LocalDate to) throws SQLException {
        if (from.isAfter(to)) throw new IllegalArgumentException("Start date must be before end date");
        List<Row> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            conn.setReadOnly(true);
            conn.setAutoCommit(false);
            // Each emails row is a delivery to one recipient. Sent counts are delivery counts.
            grouped(conn, "Daily", "DATE(sent_at)", from, to, rows);
            grouped(conn, "Monthly", "DATE_FORMAT(sent_at, '%Y-%m')", from, to, rows);
            top(conn, "Top senders", "sender", from, to, rows);
            top(conn, "Top recipients", "receiver", from, to, rows);

            long active = scalar(conn, """
                    SELECT COUNT(*) FROM users u WHERE EXISTS (
                      SELECT 1 FROM emails e WHERE (e.sender = u.email OR e.receiver = u.email)
                      AND e.sent_at >= ? AND e.sent_at < ?)
                    """, from, to);
            long bytes = scalar(conn, """
                    SELECT COALESCE((SELECT SUM(OCTET_LENGTH(COALESCE(subject, ''))
                           + OCTET_LENGTH(COALESCE(content, ''))) FROM emails), 0)
                         + COALESCE((SELECT SUM(file_size) FROM attachments), 0)
                    """, null, null);
            conn.commit();
            return new Report(from, to, active, bytes, List.copyOf(rows));
        }
    }

    private static void grouped(Connection conn, String section, String expression,
                                LocalDate from, LocalDate to, List<Row> rows) throws SQLException {
        String sql = "SELECT " + expression + " AS period, COUNT(*) AS amount FROM emails "
                + "WHERE sent_at >= ? AND sent_at < ? GROUP BY period ORDER BY period";
        try (PreparedStatement ps = dated(conn, sql, from, to); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long count = rs.getLong("amount");
                rows.add(new Row(section, rs.getString("period"), count, count, 0));
            }
        }
    }

    private static void top(Connection conn, String section, String column,
                            LocalDate from, LocalDate to, List<Row> rows) throws SQLException {
        String sql = "SELECT " + column + " AS address, COUNT(*) AS amount FROM emails "
                + "WHERE sent_at >= ? AND sent_at < ? GROUP BY address ORDER BY amount DESC, address LIMIT 10";
        try (PreparedStatement ps = dated(conn, sql, from, to); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long count = rs.getLong("amount");
                rows.add(new Row(section, rs.getString("address"),
                        section.equals("Top senders") ? count : 0,
                        section.equals("Top recipients") ? count : 0, 0));
            }
        }
    }

    private static long scalar(Connection conn, String sql, LocalDate from, LocalDate to) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (from != null) {
                ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
                ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            }
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : 0; }
        }
    }

    private static PreparedStatement dated(Connection conn, String sql, LocalDate from, LocalDate to)
            throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
        ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
        return ps;
    }

    static void writeCsv(Report report, Path path) throws IOException {
        StringBuilder csv = new StringBuilder("Section,Period or address,Sent deliveries,Received messages,Bytes\r\n");
        append(csv, "Summary", "From " + report.from() + " to " + report.to(), 0, 0, 0);
        append(csv, "Summary", "Active users", report.activeUsers(), 0, 0);
        append(csv, "Summary", "Stored bytes", 0, 0, report.totalBytes());
        for (Row row : report.rows()) append(csv, row.section(), row.label(), row.sent(), row.received(), row.bytes());
        Files.writeString(path, "\uFEFF" + csv, StandardCharsets.UTF_8);
    }

    private static void append(StringBuilder csv, String section, String label, long sent, long received, long bytes) {
        csv.append(quote(section)).append(',').append(quote(label)).append(',')
           .append(sent).append(',').append(received).append(',').append(bytes).append("\r\n");
    }

    private static String quote(String value) {
        String safe = value;
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    static void writePdf(Report report, Path path) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            List<String> lines = new ArrayList<>();
            lines.add("Mail server report: " + report.from() + " to " + report.to());
            lines.add("Active users: " + report.activeUsers());
            lines.add("Stored bytes: " + report.totalBytes());
            String current = "";
            for (Row row : report.rows()) {
                if (!row.section().equals(current)) { current = row.section(); lines.add(""); lines.add(current); }
                lines.add(row.label() + "    sent: " + row.sent() + "    received: " + row.received());
            }
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDPage page = null;
            PDPageContentStream stream = null;
            int y = 0;
            try {
                for (String line : lines) {
                    if (stream == null || y < 45) {
                        if (stream != null) stream.close();
                        page = new PDPage(PDRectangle.A4); doc.addPage(page);
                        stream = new PDPageContentStream(doc, page);
                        y = 790;
                    }
                    stream.beginText(); stream.setFont(font, 10);
                    stream.newLineAtOffset(40, y);
                    // Built-in Helvetica covers the ASCII report labels and common email addresses.
                    stream.showText(line.replaceAll("[^\\x20-\\x7E]", "?"));
                    stream.endText(); y -= 16;
                }
            } finally { if (stream != null) stream.close(); }
            doc.save(path.toFile());
        }
    }
}
