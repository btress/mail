package com.mailserver.server;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.mailserver.database.DatabaseConnection;

public class ServerGUI extends JFrame {

        // =========================================================
        // COLORS
        // =========================================================

        private final Color HEADER = Color.WHITE;

        private final Color BLUE = new Color(11, 87, 208);

        private final Color GREEN = new Color(26, 115, 232);

        private final Color RED = new Color(217, 48, 37);

        private final Color BG = new Color(246, 248, 252);

        private final Color WHITE = Color.WHITE;

        // =========================================================
        // COMPONENTS
        // =========================================================

        private JTextArea logArea;

        private JCheckBox autoRefreshCheckBox;

        private Timer logTimer;

        private JLabel accountCountLabel;
        private JLabel emailCountLabel;
        private JLabel serverStatusLabel;

        private JTable accountTable;
        private JTable emailTable;

        private DefaultTableModel accountModel;
        private DefaultTableModel emailModel;
        private DefaultTableModel reportModel;
        private JLabel reportSummary;
        private JTextField reportFrom;
        private JTextField reportTo;
        private MailReportService.Report currentReport;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public ServerGUI() {

                setTitle("Mail Server - Administration");

                setSize(1320, 820);

                setMinimumSize(
                                new Dimension(1000, 650));

                setDefaultCloseOperation(
                                JFrame.EXIT_ON_CLOSE);

                setLocationRelativeTo(null);

                createUI();

                loadAccounts();

                loadEmails();

                updateStatistics();
        }

        // =========================================================
        // MAIN UI
        // =========================================================

        private void createUI() {

                UIManager.put("TabbedPane.selected", Color.WHITE);
                UIManager.put("TabbedPane.background", BG);
                UIManager.put("TabbedPane.foreground", new Color(60, 64, 67));
                UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
                UIManager.put("TabbedPane.focus", new Color(218, 220, 224));

                JPanel root = new JPanel(new BorderLayout());

                root.setBackground(BG);

                // =====================================================
                // HEADER
                // =====================================================

                JPanel header = new JPanel(new BorderLayout());

                header.setBackground(HEADER);

                header.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(218, 220, 224)),
                                BorderFactory.createEmptyBorder(15, 26, 15, 26)));

                JLabel title = new JLabel("MAIL SERVER");

                title.setForeground(new Color(32, 33, 36));

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                25));

                JLabel subtitle = new JLabel(
                                "Administration Dashboard");

                subtitle.setForeground(
                                new Color(95, 99, 104));

                subtitle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                JPanel titlePanel = new JPanel();

                titlePanel.setOpaque(false);

                titlePanel.setLayout(
                                new javax.swing.BoxLayout(
                                                titlePanel,
                                                javax.swing.BoxLayout.Y_AXIS));

                titlePanel.add(title);

                titlePanel.add(subtitle);

                header.add(
                                titlePanel,
                                BorderLayout.WEST);

                JLabel status = new JLabel("● SERVER ADMIN");

                status.setForeground(
                                new Color(74, 222, 128));

                status.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                header.add(
                                status,
                                BorderLayout.EAST);

                root.add(
                                header,
                                BorderLayout.NORTH);

                // =====================================================
                // TABS
                // =====================================================

                JTabbedPane tabs = new JTabbedPane();

                tabs.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                14));
                tabs.setBackground(BG);
                tabs.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));

                tabs.addTab(
                                "Dashboard",
                                createDashboard());

                tabs.addTab(
                                "Accounts",
                                createAccountsPanel());

                tabs.addTab(
                                "Emails",
                                createEmailsPanel());

                tabs.addTab("Reports", createReportsPanel());

                tabs.addTab(
                                "Server Status",
                                createServerPanel());

                tabs.addTab(
                                "Server Logs",
                                createLogsPanel());
                root.add(
                                tabs,
                                BorderLayout.CENTER);

                setContentPane(root);
        }

        // =========================================================
        // DASHBOARD
        // =========================================================

        private JPanel createDashboard() {

                JPanel panel = new JPanel(new BorderLayout());

                panel.setBackground(BG);

                panel.setBorder(
                                BorderFactory.createEmptyBorder(
                                                25, 25, 25, 25));

                JLabel title = new JLabel("Dashboard");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                28));

                title.setForeground(
                                new Color(15, 23, 42));


                JPanel cards = new JPanel(
                                new GridLayout(
                                                1,
                                                3,
                                                20,
                                                20));

                cards.setOpaque(false);

                cards.setBorder(
                                BorderFactory.createEmptyBorder(
                                                25, 0, 25, 0));

                // ACCOUNT CARD

                JPanel accountCard = createCard(
                                "USERS",
                                "0",
                                BLUE);

                accountCountLabel = getCardNumber(accountCard);

                cards.add(accountCard);

                // EMAIL CARD

                JPanel emailCard = createCard(
                                "EMAILS",
                                "0",
                                GREEN);

                emailCountLabel = getCardNumber(emailCard);

                cards.add(emailCard);

                // SERVER CARD

                JPanel serverCard = createCard(
                                "SERVER",
                                "RUNNING",
                                RED);

                serverStatusLabel = getCardNumber(serverCard);

                cards.add(serverCard);

                JPanel dashboardTop = new JPanel(new BorderLayout());
                dashboardTop.setOpaque(false);
                dashboardTop.add(title, BorderLayout.NORTH);
                dashboardTop.add(cards, BorderLayout.CENTER);
                panel.add(dashboardTop, BorderLayout.NORTH);

                JPanel info = new JPanel(
                                new BorderLayout());

                info.setBackground(Color.WHITE);

                info.setBorder(
                                BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(new Color(232, 234, 237)),
                                                BorderFactory.createEmptyBorder(
                                                                25, 25, 25, 25)));

                JLabel infoTitle = new JLabel(
                                "Mail Server Information");

                infoTitle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                20));

                info.add(
                                infoTitle,
                                BorderLayout.NORTH);

                JLabel infoText = new JLabel(
                                "<html>"
                                                + "This dashboard allows the administrator "
                                                + "to monitor the mail server.<br><br>"
                                                + "• View user accounts<br>"
                                                + "• View stored emails<br>"
                                                + "• Monitor server status<br>"
                                                + "• Refresh database information"
                                                + "</html>");

                infoText.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                15));

                infoText.setForeground(
                                new Color(71, 85, 105));

                info.add(
                                infoText,
                                BorderLayout.CENTER);

                panel.add(
                                info,
                                BorderLayout.CENTER);

                return panel;
        }

        // =========================================================
        // CARD
        // =========================================================

        private JPanel createCard(
                        String title,
                        String number,
                        Color color) {

                JPanel card = new JPanel(
                                new BorderLayout());

                card.setBackground(Color.WHITE);

                card.setBorder(
                                BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(new Color(232, 234, 237)),
                                                BorderFactory.createEmptyBorder(
                                                                22, 22, 22, 22)));

                JLabel titleLabel = new JLabel(title);

                titleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                titleLabel.setForeground(new Color(95, 99, 104));

                JLabel numberLabel = new JLabel(number);

                numberLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                30));

                numberLabel.setForeground(color);

                card.add(
                                titleLabel,
                                BorderLayout.NORTH);

                card.add(
                                numberLabel,
                                BorderLayout.CENTER);

                return card;
        }

        private JLabel getCardNumber(
                        JPanel card) {

                for (Component component : card.getComponents()) {

                        if (component instanceof JLabel) {

                                JLabel label = (JLabel) component;

                                if (label.getFont().getSize() >= 25) {
                                        return label;
                                }
                        }
                }

                return null;
        }

        // =========================================================
        // ACCOUNTS
        // =========================================================

        private JPanel createAccountsPanel() {

                JPanel panel = new JPanel(new BorderLayout());

                panel.setBackground(BG);

                panel.setBorder(
                                BorderFactory.createEmptyBorder(
                                                20, 20, 20, 20));

                JLabel title = new JLabel("User Accounts");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                25));

                title.setBorder(
                                BorderFactory.createEmptyBorder(
                                                0, 0, 15, 0));

                panel.add(
                                title,
                                BorderLayout.NORTH);

                accountModel = new DefaultTableModel(
                                new String[] {
                                                "ID",
                                                "Username",
                                                "Email"
                                }, 0) {

                        @Override
                        public boolean isCellEditable(
                                        int row,
                                        int column) {

                                return false;
                        }
                };

                accountTable = new JTable(accountModel);

                styleTable(accountTable);

                JScrollPane scrollPane = new JScrollPane(accountTable);

                panel.add(
                                scrollPane,
                                BorderLayout.CENTER);

                JButton refresh = createButton(
                                "REFRESH ACCOUNTS",
                                BLUE);

                JButton deleteAccount = createButton("DELETE ACCOUNT", RED);
                deleteAccount.addActionListener(e -> deleteSelectedAccount());

                refresh.addActionListener(
                                e -> {

                                        loadAccounts();

                                        updateStatistics();
                                });

                JPanel bottom = new JPanel(
                                new BorderLayout());

                bottom.setOpaque(false);

                bottom.setBorder(
                                BorderFactory.createEmptyBorder(
                                                15, 0, 0, 0));

                JPanel accountActions = new JPanel();
                accountActions.setOpaque(false);
                accountActions.add(deleteAccount);
                accountActions.add(refresh);
                bottom.add(accountActions, BorderLayout.EAST);

                panel.add(
                                bottom,
                                BorderLayout.SOUTH);

                return panel;
        }

        // =========================================================
        // EMAILS
        // =========================================================

        private JPanel createEmailsPanel() {

                JPanel panel = new JPanel(new BorderLayout());

                panel.setBackground(BG);

                panel.setBorder(
                                BorderFactory.createEmptyBorder(
                                                20, 20, 20, 20));

                JLabel title = new JLabel("Stored Emails");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                25));

                title.setBorder(
                                BorderFactory.createEmptyBorder(
                                                0, 0, 15, 0));

                panel.add(
                                title,
                                BorderLayout.NORTH);

                emailModel = new DefaultTableModel(
                                new String[] {
                                                "ID",
                                                "Sender",
                                                "Receiver",
                                                "Subject",
                                                "Read",
                                                "Deleted",
                                                "Sent At"
                                }, 0) {

                        @Override
                        public boolean isCellEditable(
                                        int row,
                                        int column) {

                                return false;
                        }
                };

                emailTable = new JTable(emailModel);

                styleTable(emailTable);

                emailTable
                                .getColumnModel()
                                .getColumn(3)
                                .setPreferredWidth(250);

                JScrollPane scrollPane = new JScrollPane(emailTable);

                panel.add(
                                scrollPane,
                                BorderLayout.CENTER);

                JButton refresh = createButton(
                                "REFRESH EMAILS",
                                GREEN);

                JButton deleteEmail = createButton("DELETE EMAIL", RED);
                deleteEmail.addActionListener(e -> deleteSelectedEmail());

                refresh.addActionListener(
                                e -> {

                                        loadEmails();

                                        updateStatistics();
                                });

                JPanel bottom = new JPanel(
                                new BorderLayout());

                bottom.setOpaque(false);

                bottom.setBorder(
                                BorderFactory.createEmptyBorder(
                                                15, 0, 0, 0));

                JPanel emailActions = new JPanel();
                emailActions.setOpaque(false);
                emailActions.add(deleteEmail);
                emailActions.add(refresh);
                bottom.add(emailActions, BorderLayout.EAST);

                panel.add(
                                bottom,
                                BorderLayout.SOUTH);

                return panel;
        }

        // =========================================================
        private void deleteSelectedAccount() {
                int row = accountTable.getSelectedRow();
                if (row < 0) { JOptionPane.showMessageDialog(this, "Select an account first."); return; }
                int modelRow = accountTable.convertRowIndexToModel(row);
                int id = (Integer) accountModel.getValueAt(modelRow, 0);
                String name = String.valueOf(accountModel.getValueAt(modelRow, 1));
                int confirm = JOptionPane.showConfirmDialog(this,
                                "Delete account '" + name + "' and its inbox messages?\n"
                                + "Messages delivered to other accounts will remain.",
                                "Delete account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) return;
                try {
                        if (!AdminDataService.deleteAccount(id)) JOptionPane.showMessageDialog(this, "Account was not found.");
                        loadAccounts(); loadEmails(); updateStatistics();
                } catch (Exception ex) { showDatabaseError(ex); }
        }

        private void deleteSelectedEmail() {
                int row = emailTable.getSelectedRow();
                if (row < 0) { JOptionPane.showMessageDialog(this, "Select an email first."); return; }
                int modelRow = emailTable.convertRowIndexToModel(row);
                int id = (Integer) emailModel.getValueAt(modelRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this,
                                "Permanently delete email #" + id + " and its attachments?",
                                "Delete email", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) return;
                try {
                        if (!AdminDataService.deleteEmail(id)) JOptionPane.showMessageDialog(this, "Email was not found.");
                        loadEmails(); updateStatistics();
                } catch (Exception ex) { showDatabaseError(ex); }
        }

        private JPanel createReportsPanel() {
                JPanel panel = new JPanel(new BorderLayout(0, 12));
                panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                panel.setBackground(BG);
                JPanel controls = new JPanel();
                controls.setOpaque(false);
                reportFrom = new JTextField(LocalDate.now().minusMonths(1).toString(), 10);
                reportTo = new JTextField(LocalDate.now().toString(), 10);
                controls.add(new JLabel("From (YYYY-MM-DD)")); controls.add(reportFrom);
                controls.add(new JLabel("To (YYYY-MM-DD)")); controls.add(reportTo);
                JButton run = createButton("GENERATE", BLUE);
                run.addActionListener(e -> generateReport());
                controls.add(run);
                reportSummary = new JLabel("Choose a date range and generate a report.");
                JPanel top = new JPanel(new BorderLayout());
                top.setOpaque(false); top.add(controls, BorderLayout.NORTH);
                top.add(reportSummary, BorderLayout.SOUTH);
                panel.add(top, BorderLayout.NORTH);
                reportModel = new DefaultTableModel(
                                new String[] {"Section", "Period / Address", "Sent deliveries", "Received messages"}, 0) {
                        @Override public boolean isCellEditable(int row, int column) { return false; }
                };
                JTable table = new JTable(reportModel);
                styleTable(table);
                panel.add(new JScrollPane(table), BorderLayout.CENTER);
                JPanel exports = new JPanel(); exports.setOpaque(false);
                JButton csv = createButton("EXPORT CSV", GREEN);
                JButton pdf = createButton("EXPORT PDF", BLUE);
                csv.addActionListener(e -> exportReport("csv"));
                pdf.addActionListener(e -> exportReport("pdf"));
                exports.add(csv); exports.add(pdf);
                panel.add(exports, BorderLayout.SOUTH);
                return panel;
        }

        private void generateReport() {
                try {
                        LocalDate from = LocalDate.parse(reportFrom.getText().trim());
                        LocalDate to = LocalDate.parse(reportTo.getText().trim());
                        currentReport = MailReportService.load(from, to);
                        reportModel.setRowCount(0);
                        for (MailReportService.Row row : currentReport.rows()) {
                                reportModel.addRow(new Object[] {row.section(), row.label(), row.sent(), row.received()});
                        }
                        reportSummary.setText("Active users: " + currentReport.activeUsers()
                                        + "    Storage: " + currentReport.totalBytes() + " bytes"
                                        + "    (sent counts are recipient deliveries)");
                } catch (DateTimeParseException | IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(this, "Enter valid dates in YYYY-MM-DD order.");
                } catch (Exception ex) { showDatabaseError(ex); }
        }

        private void exportReport(String type) {
                if (currentReport == null) { JOptionPane.showMessageDialog(this, "Generate a report first."); return; }
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new java.io.File("mail-report-" + currentReport.from() + "-" + currentReport.to() + "." + type));
                if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
                Path path = chooser.getSelectedFile().toPath();
                if (!path.toString().toLowerCase().endsWith("." + type)) path = Path.of(path + "." + type);
                if (Files.exists(path) && JOptionPane.showConfirmDialog(this, "Overwrite existing file?",
                                "Export report", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                try {
                        if (type.equals("csv")) MailReportService.writeCsv(currentReport, path);
                        else MailReportService.writePdf(currentReport, path);
                        JOptionPane.showMessageDialog(this, "Report saved: " + path);
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage()); }
        }

        // SERVER STATUS
        // =========================================================

        private JPanel createServerPanel() {

                JPanel panel = new JPanel();

                panel.setBackground(BG);

                panel.setBorder(
                                BorderFactory.createEmptyBorder(
                                                30, 30, 30, 30));

                panel.setLayout(
                                new GridLayout(
                                                5,
                                                1,
                                                0,
                                                15));

                JLabel title = new JLabel("Server Services");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                25));

                panel.add(title);

                panel.add(
                                createStatusRow(
                                                "Main Mail Server",
                                                "TCP",
                                                "2525"));

                panel.add(
                                createStatusRow(
                                                "SMTP Server",
                                                "SMTP",
                                                "2526"));

                panel.add(
                                createStatusRow(
                                                "POP3 Server",
                                                "POP3",
                                                "1110"));

                panel.add(
                                createStatusRow(
                                                "IMAP Server",
                                                "IMAP",
                                                "1430"));

                return panel;
        }

        // =========================================================
        // SERVER LOGS
        // =========================================================

        private JPanel createLogsPanel() {

                JPanel panel = new JPanel(
                                new BorderLayout());

                panel.setBackground(BG);

                panel.setBorder(
                                BorderFactory.createEmptyBorder(
                                                20, 20, 20, 20));

                // =====================================================
                // TITLE
                // =====================================================

                JLabel title = new JLabel(
                                "Server Logs");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                25));

                title.setBorder(
                                BorderFactory.createEmptyBorder(
                                                0, 0, 15, 0));

                panel.add(
                                title,
                                BorderLayout.NORTH);

                // =====================================================
                // LOG AREA
                // =====================================================

                logArea = new JTextArea();

                logArea.setEditable(false);

                logArea.setFont(
                                new Font(
                                                "Consolas",
                                                Font.PLAIN,
                                                13));

                logArea.setBackground(
                                new Color(15, 23, 42));

                logArea.setForeground(
                                new Color(226, 232, 240));

                logArea.setLineWrap(false);

                logArea.setBorder(
                                BorderFactory.createEmptyBorder(
                                                10, 10, 10, 10));

                JScrollPane scrollPane = new JScrollPane(logArea);

                panel.add(
                                scrollPane,
                                BorderLayout.CENTER);

                // =====================================================
                // BUTTONS
                // =====================================================

                JButton refreshButton = createButton(
                                "REFRESH",
                                BLUE);

                refreshButton.addActionListener(
                                e -> loadServerLogs());

                JButton clearButton = createButton(
                                "CLEAR LOG",
                                RED);

                clearButton.addActionListener(
                                e -> {

                                        int result = JOptionPane.showConfirmDialog(
                                                        this,
                                                        "Bạn có chắc muốn xóa toàn bộ log?",
                                                        "Clear Server Log",
                                                        JOptionPane.YES_NO_OPTION);

                                        if (result == JOptionPane.YES_OPTION) {

                                                ServerLogger.clearLog();

                                                loadServerLogs();
                                        }
                                });

                autoRefreshCheckBox = new JCheckBox(
                                "Auto Refresh");

                autoRefreshCheckBox.setOpaque(false);

                autoRefreshCheckBox.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                autoRefreshCheckBox.setSelected(true);

                JPanel buttonPanel = new JPanel();

                buttonPanel.setOpaque(false);

                buttonPanel.setLayout(
                                new javax.swing.BoxLayout(
                                                buttonPanel,
                                                javax.swing.BoxLayout.X_AXIS));

                buttonPanel.add(refreshButton);

                buttonPanel.add(
                                javax.swing.Box.createHorizontalStrut(
                                                10));

                buttonPanel.add(clearButton);

                buttonPanel.add(
                                javax.swing.Box.createHorizontalStrut(
                                                15));

                buttonPanel.add(autoRefreshCheckBox);

                JPanel bottom = new JPanel(
                                new BorderLayout());

                bottom.setOpaque(false);

                bottom.setBorder(
                                BorderFactory.createEmptyBorder(
                                                15, 0, 0, 0));

                bottom.add(
                                buttonPanel,
                                BorderLayout.WEST);

                panel.add(
                                bottom,
                                BorderLayout.SOUTH);

                // =====================================================
                // INITIAL LOAD
                // =====================================================

                loadServerLogs();

                // =====================================================
                // AUTO REFRESH
                // =====================================================

                logTimer = new Timer(
                                1000,
                                e -> {

                                        if (autoRefreshCheckBox != null
                                                        && autoRefreshCheckBox.isSelected()) {

                                                loadServerLogs();
                                        }
                                });

                logTimer.start();

                return panel;
        }

        // =========================================================
        // LOAD SERVER LOGS
        // =========================================================

        private void loadServerLogs() {

                if (logArea == null) {
                        return;
                }

                Path logPath = Paths.get(
                                ServerLogger.getLogFilePath());

                if (!Files.exists(logPath)) {

                        logArea.setText(
                                        "Chưa có server log.\n\n"
                                                        + "Hãy khởi động MailServer.");

                        return;
                }

                try {

                        List<String> lines = Files.readAllLines(logPath);

                        StringBuilder builder = new StringBuilder();

                        for (String line : lines) {

                                builder
                                                .append(line)
                                                .append("\n");
                        }

                        logArea.setText(
                                        builder.toString());

                        // Scroll xuống cuối
                        logArea.setCaretPosition(
                                        logArea.getDocument().getLength());

                } catch (IOException e) {

                        logArea.setText(
                                        "Không thể đọc server log:\n"
                                                        + e.getMessage());
                }
        }

        // =========================================================
        // STATUS ROW
        // =========================================================

        private JPanel createStatusRow(
                        String name,
                        String protocol,
                        String port) {

                JPanel row = new JPanel(
                                new BorderLayout());

                row.setBackground(Color.WHITE);

                row.setBorder(
                                BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(
                                                                new Color(226, 232, 240)),
                                                BorderFactory.createEmptyBorder(
                                                                12, 15, 12, 15)));

                JLabel service = new JLabel(
                                "●  " + name);

                service.setForeground(GREEN);

                service.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                15));

                JLabel detail = new JLabel(
                                protocol
                                                + "   |   Port "
                                                + port);

                detail.setForeground(
                                new Color(71, 85, 105));

                detail.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                14));

                row.add(
                                service,
                                BorderLayout.WEST);

                row.add(
                                detail,
                                BorderLayout.EAST);

                return row;
        }

        // =========================================================
        // LOAD USERS
        // =========================================================

        private void loadAccounts() {

                if (accountModel == null) {
                        return;
                }

                accountModel.setRowCount(0);

                String sql = "SELECT id, username, email "
                                + "FROM users ORDER BY id";

                try (
                                Connection connection = getConnection();

                                Statement statement = connection.createStatement();

                                ResultSet result = statement.executeQuery(sql)) {

                        while (result.next()) {

                                accountModel.addRow(
                                                new Object[] {
                                                                result.getInt("id"),
                                                                result.getString("username"),
                                                                result.getString("email")
                                                });
                        }

                } catch (Exception e) {

                        showDatabaseError(e);
                }
        }

        // =========================================================
        // LOAD EMAILS
        // =========================================================

        private void loadEmails() {

                if (emailModel == null) {
                        return;
                }

                emailModel.setRowCount(0);

                String sql = "SELECT id, sender, receiver, subject, "
                                + "is_read, is_deleted, sent_at "
                                + "FROM emails ORDER BY id DESC";

                try (
                                Connection connection = getConnection();

                                Statement statement = connection.createStatement();

                                ResultSet result = statement.executeQuery(sql)) {

                        while (result.next()) {

                                emailModel.addRow(
                                                new Object[] {
                                                                result.getInt("id"),
                                                                result.getString("sender"),
                                                                result.getString("receiver"),
                                                                result.getString("subject"),
                                                                result.getBoolean("is_read"),
                                                                result.getBoolean("is_deleted"),
                                                                result.getTimestamp("sent_at")
                                                });
                        }

                } catch (Exception e) {

                        showDatabaseError(e);
                }
        }

        // =========================================================
        // STATISTICS
        // =========================================================

        private void updateStatistics() {

                try (
                                Connection connection = getConnection();

                                Statement statement = connection.createStatement()) {

                        ResultSet users = statement.executeQuery(
                                        "SELECT COUNT(*) FROM users");

                        if (users.next()
                                        && accountCountLabel != null) {

                                accountCountLabel.setText(
                                                String.valueOf(
                                                                users.getInt(1)));
                        }

                        ResultSet emails = statement.executeQuery(
                                        "SELECT COUNT(*) FROM emails");

                        if (emails.next()
                                        && emailCountLabel != null) {

                                emailCountLabel.setText(
                                                String.valueOf(
                                                                emails.getInt(1)));
                        }

                } catch (Exception e) {

                        System.out.println(
                                        "Cannot update statistics: "
                                                        + e.getMessage());
                }
        }

        // =========================================================
        // DATABASE CONNECTION
        // =========================================================

        private Connection getConnection()
                        throws Exception {
                return DatabaseConnection.getConnection();
        }

        // =========================================================
        // TABLE STYLE
        // =========================================================

        private void styleTable(
                        JTable table) {

                table.setRowHeight(35);
                table.setBackground(Color.WHITE);
                table.setFillsViewportHeight(true);
                table.setIntercellSpacing(new Dimension(0, 1));

                table.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                table.setSelectionBackground(
                                new Color(211, 227, 253));

                table.setSelectionForeground(
                                new Color(15, 23, 42));

                table.setGridColor(
                                new Color(232, 234, 237));

                table.setShowVerticalLines(false);

                table.setShowHorizontalLines(true);

                table.getTableHeader()
                                .setFont(
                                                new Font(
                                                                "Segoe UI",
                                                                Font.BOLD,
                                                                13));

                table.getTableHeader()
                                .setBackground(
                                                new Color(248, 249, 250));

                table.getTableHeader()
                                .setForeground(
                                                new Color(30, 41, 59));

                table.getTableHeader()
                                .setPreferredSize(
                                                new Dimension(
                                                                0,
                                                                40));
                table.getTableHeader().setReorderingAllowed(false);

                DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();

                renderer.setBorder(
                                BorderFactory.createEmptyBorder(
                                                0, 8, 0, 8));

                table.setDefaultRenderer(
                                Object.class,
                                renderer);
        }

        // =========================================================
        // BUTTON
        // =========================================================

        private JButton createButton(
                        String text,
                        Color color) {

                JButton button = new JButton(text);

                button.setForeground(Color.WHITE);

                button.setBackground(color);

                button.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                button.setFocusPainted(false);

                button.setBorderPainted(false);
                button.setOpaque(true);

                button.setCursor(
                                new Cursor(
                                                Cursor.HAND_CURSOR));

                button.setMargin(
                                new Insets(
                                                10,
                                                18,
                                                10,
                                                18));

                return button;
        }

        // =========================================================
        // DATABASE ERROR
        // =========================================================

        private void showDatabaseError(
                        Exception e) {

                e.printStackTrace();

                JOptionPane.showMessageDialog(
                                this,
                                "Không thể đọc dữ liệu MySQL.\n\n"
                                                + e.getMessage()
                                                + "\n\n"
                                                + "Kiểm tra cấu hình trong DatabaseConnection.java.",
                                "Database Error",
                                JOptionPane.ERROR_MESSAGE);
        }

        // =========================================================
        // MAIN
        // =========================================================

        public static void main(
                        String[] args) {

                SwingUtilities.invokeLater(() -> {

                        ServerGUI gui = new ServerGUI();

                        gui.setVisible(true);
                });
        }
}
