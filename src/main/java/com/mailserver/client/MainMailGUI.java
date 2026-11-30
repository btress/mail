package com.mailserver.client;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.Timer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.mailserver.ServerConfig;
import com.mailserver.dao.EmailDAO;
import com.mailserver.model.Email;

public class MainMailGUI extends JFrame {

        private final EmailDAO emailDAO = new EmailDAO();
        private final ClientStore store;
        private Timer draftTimer;

        // =========================================================
        // COLORS
        // =========================================================

        private static final Color SIDEBAR = new Color(246, 248, 252);
        private static final Color MUTED = new Color(95, 99, 104);
        private static final Color SIDEBAR_HOVER = new Color(232, 234, 237);
        private static final Color PRIMARY = new Color(11, 87, 208);
        private static final Color PRIMARY_HOVER = new Color(8, 70, 170);
        private static final Color BACKGROUND = new Color(246, 248, 252);
        private static final Color WHITE = Color.WHITE;
        private static final Color TEXT = new Color(32, 33, 36);
        private static final Color TEXT_SECONDARY = new Color(95, 99, 104);
        private static final Color BORDER = new Color(218, 220, 224);

        // =========================================================
        // FIELDS
        // =========================================================

        private final String username;
        private final String password;

        private JPanel contentPanel;
        private JLabel pageTitle;
        private UserAvatar accountAvatar;
        private int avatarVersion;
        private final List<MailMenuButton> navigationButtons = new ArrayList<>();

        // Top search & advanced search components
        private JTextField topSearchField;
        private JButton clearSearchButton;
        private JPanel advancedSearchPanel;
        private boolean isAdvancedSearchVisible = false;

        private JTextField advFromField;
        private JTextField advToField;
        private JTextField advSubjectField;
        private JTextField advBodyField;
        private JTextField advAfterField;
        private JTextField advBeforeField;
        private JTextField advLabelField;
        private JComboBox<String> advAttachmentCombo;
        private JComboBox<String> advFolderCombo;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public MainMailGUI(String username, String password) {

                this.username = username;
                this.password = password;
                this.store = new ClientStore(username);

                setTitle("Mail Client - " + username);
                setSize(1320, 820);
                setMinimumSize(new Dimension(1000, 680));
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setLocationRelativeTo(null);

                createUI();
                loadAvatar();
        }

        // =========================================================
        // CREATE UI
        // =========================================================

        private void createUI() {

                JPanel root = new JPanel(new BorderLayout());
                root.setBackground(BACKGROUND);

                JPanel sidebar = createSidebar();
                root.add(sidebar, BorderLayout.WEST);

                JPanel rightPanel = new JPanel(new BorderLayout());
                rightPanel.setBackground(BACKGROUND);

                JPanel topContainer = new JPanel(new BorderLayout());
                topContainer.setOpaque(false);

                JPanel header = createHeader();
                topContainer.add(header, BorderLayout.NORTH);

                advancedSearchPanel = createTopAdvancedSearchPanel();
                advancedSearchPanel.setVisible(false);
                topContainer.add(advancedSearchPanel, BorderLayout.SOUTH);

                rightPanel.add(topContainer, BorderLayout.NORTH);

                contentPanel = new JPanel(new BorderLayout());
                contentPanel.setBackground(BACKGROUND);
                contentPanel.setBorder(new EmptyBorder(18, 24, 24, 24));

                rightPanel.add(contentPanel, BorderLayout.CENTER);
                root.add(rightPanel, BorderLayout.CENTER);

                add(root);

                showInbox();
        }

        // =========================================================
        // SIDEBAR
        // =========================================================

        private JPanel createSidebar() {

                JPanel sidebar = new JPanel();
                sidebar.setPreferredSize(new Dimension(252, 820));
                sidebar.setBackground(SIDEBAR);
                sidebar.setBorder(new EmptyBorder(18, 12, 16, 12));
                sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
                sidebar.setAlignmentX(Component.LEFT_ALIGNMENT);

                JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
                logoPanel.setOpaque(false);
                logoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                logoPanel.setPreferredSize(new Dimension(200, 40));
                logoPanel.setMinimumSize(new Dimension(200, 40));
                logoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

                MailLogo logo = new MailLogo();
                logoPanel.add(logo);

                JLabel logoText = new JLabel("Mail");
                logoText.setForeground(TEXT);
                logoText.setFont(new Font("Segoe UI", Font.PLAIN, 25));
                logoPanel.add(logoText);

                sidebar.add(logoPanel);
                sidebar.add(Box.createVerticalStrut(12));

                JPanel userCard = new JPanel(new BorderLayout(8, 0));
                userCard.setBackground(Color.WHITE);
                userCard.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(BORDER), new EmptyBorder(7, 9, 7, 9)));
                userCard.setPreferredSize(new Dimension(228, 62));
                userCard.setMinimumSize(new Dimension(228, 62));
                userCard.setMaximumSize(new Dimension(228, 62));
                userCard.setAlignmentX(Component.LEFT_ALIGNMENT);

                UserAvatar avatar = new UserAvatar();
                accountAvatar = avatar;
                avatar.setPreferredSize(new Dimension(40, 40));
                avatar.setMinimumSize(new Dimension(40, 40));
                avatar.setMaximumSize(new Dimension(40, 40));
                userCard.add(avatar, BorderLayout.WEST);

                JPanel userInfo = new JPanel();
                userInfo.setOpaque(false);
                userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
                userInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel name = new JLabel(username);
                name.setForeground(TEXT);
                name.setFont(new Font("Segoe UI", Font.BOLD, 14));

                JLabel status = new JLabel("Online");
                status.setForeground(TEXT_SECONDARY);
                status.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                userInfo.add(name);
                userInfo.add(Box.createVerticalStrut(2));
                userInfo.add(status);

                userCard.add(userInfo, BorderLayout.CENTER);

                sidebar.add(userCard);
                sidebar.add(Box.createVerticalStrut(10));

                MailMenuButton inbox = new MailMenuButton("Inbox", MailMenuButton.INBOX);
                MailMenuButton starred = new MailMenuButton("Starred", MailMenuButton.STARRED);
                MailMenuButton compose = new MailMenuButton("Compose", MailMenuButton.COMPOSE);
                MailMenuButton sent = new MailMenuButton("Sent", MailMenuButton.SENT);
                MailMenuButton trash = new MailMenuButton("Trash", MailMenuButton.TRASH);
                MailMenuButton drafts = new MailMenuButton("Drafts", MailMenuButton.DRAFTS);
                MailMenuButton contacts = new MailMenuButton("Contacts", MailMenuButton.CONTACTS);
                navigationButtons.clear();
                navigationButtons.addAll(List.of(inbox, starred, compose, sent, trash, drafts, contacts));

                inbox.setAlignmentX(Component.LEFT_ALIGNMENT);
                starred.setAlignmentX(Component.LEFT_ALIGNMENT);
                compose.setAlignmentX(Component.LEFT_ALIGNMENT);
                sent.setAlignmentX(Component.LEFT_ALIGNMENT);
                trash.setAlignmentX(Component.LEFT_ALIGNMENT);
                for (MailMenuButton button : List.of(inbox, starred, compose, sent, trash, drafts, contacts)) {
                        button.setAlignmentX(Component.LEFT_ALIGNMENT);
                }

                sidebar.add(inbox);
                sidebar.add(Box.createVerticalStrut(6));
                sidebar.add(starred);
                sidebar.add(Box.createVerticalStrut(6));
                sidebar.add(compose);
                sidebar.add(Box.createVerticalStrut(6));
                sidebar.add(sent);
                sidebar.add(Box.createVerticalStrut(6));
                sidebar.add(trash);
                sidebar.add(Box.createVerticalStrut(4));
                sidebar.add(drafts);
                sidebar.add(Box.createVerticalStrut(4));
                sidebar.add(contacts);

                sidebar.add(Box.createVerticalGlue());

                MailMenuButton logout = new MailMenuButton("Logout", MailMenuButton.LOGOUT);
                logout.setAlignmentX(Component.LEFT_ALIGNMENT);
                sidebar.add(logout);

                inbox.addActionListener(e -> showInbox());
                starred.addActionListener(e -> showStarred());
                compose.addActionListener(e -> showCompose());
                sent.addActionListener(e -> showSent());
                trash.addActionListener(e -> showTrash());
                drafts.addActionListener(e -> showDrafts());
                contacts.addActionListener(e -> showContacts());

                logout.addActionListener(e -> {
                        dispose();
                        SwingUtilities.invokeLater(() -> {
                                new MailClientGUI().setVisible(true);
                        });
                });

                return sidebar;
        }

        // =========================================================
        // HEADER
        // =========================================================

        private JPanel createHeader() {

                JPanel header = new JPanel(new BorderLayout(16, 0));
                header.setBackground(BACKGROUND);
                header.setBorder(new EmptyBorder(14, 24, 10, 24));

                pageTitle = new JLabel("Inbox");
                pageTitle.setForeground(TEXT);
                pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
                pageTitle.setPreferredSize(new Dimension(160, 44));

                header.add(pageTitle, BorderLayout.WEST);

                JPanel searchContainer = createTopSearchBar();
                header.add(searchContainer, BorderLayout.CENTER);

                JPanel accountPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                accountPanel.setOpaque(false);
                accountPanel.setPreferredSize(new Dimension(200, 44));

                JLabel account = new JLabel(username);
                JButton changeAvatar = new JButton("Avatar");
                changeAvatar.addActionListener(e -> chooseAvatar());
                account.setForeground(TEXT_SECONDARY);
                account.setFont(new Font("Segoe UI", Font.BOLD, 14));

                StatusDot dot = new StatusDot();

                accountPanel.add(account);
                accountPanel.add(changeAvatar);
                changeAvatar.setFocusPainted(false);
                changeAvatar.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                changeAvatar.setBackground(new Color(232, 240, 254));
                changeAvatar.setForeground(PRIMARY);
                changeAvatar.setOpaque(true);
                changeAvatar.setCursor(new Cursor(Cursor.HAND_CURSOR));
                accountPanel.add(dot);

                header.add(accountPanel, BorderLayout.EAST);

                return header;
        }

        // =========================================================
        // INBOX
        // =========================================================

        private void showInbox() {

                setPageTitle("Inbox");
                contentPanel.removeAll();
                contentPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 16, 12));

                JPanel card = createCard();

                JPanel cardHeader = new JPanel(new BorderLayout());
                cardHeader.setOpaque(false);

                JLabel title = new JLabel("Inbox");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 24));

                RoundedButton refresh = new RoundedButton(
                                "REFRESH",
                                new Color(239, 246, 255),
                                new Color(219, 234, 254));
                refresh.setForeground(PRIMARY);
                refresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
                refresh.setPreferredSize(new Dimension(110, 38));
                refresh.setMaximumSize(new Dimension(110, 38));
                refresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

                cardHeader.add(title, BorderLayout.WEST);
                cardHeader.add(refresh, BorderLayout.EAST);
                card.add(cardHeader, BorderLayout.NORTH);

                JPanel emailList = new JPanel();
                emailList.setOpaque(true);
                emailList.setBackground(WHITE);
                emailList.setLayout(new BoxLayout(emailList, BoxLayout.Y_AXIS));

                try {
                        List<Email> emails = fetchInboxViaPOP3();

                        if (emails == null || emails.isEmpty()) {
                                JPanel empty = createEmptyPanel(
                                                "Your inbox is empty",
                                                "Received emails will appear here.");
                                emailList.add(empty);
                        } else {
                                for (Email email : emails) {
                                        JPanel emailItem = createEmailItem(email);
                                        emailList.add(emailItem);
                                }
                        }
                } catch (Exception e) {
                        JLabel error = new JLabel(
                                        "Cannot load inbox: " + e.getMessage());
                        error.setForeground(new Color(220, 38, 38));
                        error.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        emailList.add(error);
                        e.printStackTrace();
                }

                JScrollPane scroll = new JScrollPane(emailList);
                scroll.setBorder(null);
                scroll.setBackground(WHITE);
                scroll.getViewport().setBackground(WHITE);
                scroll.getVerticalScrollBar().setUnitIncrement(16);
                card.add(scroll, BorderLayout.CENTER);

                refresh.addActionListener(e -> showInbox());

                contentPanel.add(card, BorderLayout.CENTER);
                refreshUI();
        }

        private String getUserEmail() {

                if (username.equalsIgnoreCase("thanh")) {
                        return "thanh@mail.local";
                }

                if (username.equalsIgnoreCase("admin")) {
                        return "admin@mail.local";
                }

                if (username.contains("@")) {
                        return username;
                }

                return username + "@mail.local";
        }

        private JPanel createEmailItem(Email email) {

                JPanel item = new JPanel(new BorderLayout(15, 0));

                boolean read = emailDAO.isRead(
                                email.getId(),
                                getUserEmail());

                final Color NORMAL_BG = read ? Color.WHITE : new Color(248, 250, 255);
                final Color HOVER_BG = new Color(241, 243, 244);

                item.setBackground(NORMAL_BG);
                item.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                                new EmptyBorder(10, 14, 10, 14)));
                item.setPreferredSize(new Dimension(600, 86));
                item.setMinimumSize(new Dimension(0, 86));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));

                UserAvatar avatar = new UserAvatar();
                JPanel avatarWrapper = new JPanel(new GridBagLayout());
                avatarWrapper.setOpaque(false);
                avatarWrapper.add(avatar);
                item.add(avatarWrapper, BorderLayout.WEST);

                JPanel information = new JPanel();
                information.setOpaque(false);
                information.setLayout(new BoxLayout(information, BoxLayout.Y_AXIS));

                JLabel sender = new JLabel(email.getSender());
                sender.setFont(new Font(
                                "Segoe UI",
                                read ? Font.PLAIN : Font.BOLD,
                                14));
                sender.setForeground(read
                                ? new Color(148, 163, 184)
                                : new Color(30, 41, 59));
                sender.setAlignmentX(Component.LEFT_ALIGNMENT);

                String subjectText = email.getSubject();
                if (subjectText == null || subjectText.trim().isEmpty()) {
                        subjectText = "(No subject)";
                }

                JLabel subject = new JLabel(subjectText);
                subject.setFont(new Font(
                                "Segoe UI",
                                read ? Font.PLAIN : Font.BOLD,
                                13));
                subject.setForeground(read
                                ? new Color(148, 163, 184)
                                : new Color(37, 99, 235));
                subject.setAlignmentX(Component.LEFT_ALIGNMENT);
                subject.setToolTipText(subjectText);

                String content = email.getContent();
                if (content == null)
                        content = "";
                content = content.replace("\n", " ").trim();
                if (content.length() > 95) {
                        content = content.substring(0, 95) + "...";
                }

                JLabel preview = new JLabel(content);
                preview.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                preview.setForeground(read
                                ? new Color(203, 213, 225)
                                : new Color(100, 116, 139));
                preview.setAlignmentX(Component.LEFT_ALIGNMENT);
                if (email.getContent() != null && !email.getContent().isBlank()) {
                        preview.setToolTipText(email.getContent());
                }

                information.add(sender);
                information.add(Box.createVerticalStrut(2));
                information.add(subject);
                information.add(Box.createVerticalStrut(2));
                information.add(preview);

                item.add(information, BorderLayout.CENTER);

                JPanel right = new JPanel(new GridBagLayout());
                right.setOpaque(false);
                JPanel rightBox = new JPanel();
                rightBox.setOpaque(false);
                rightBox.setLayout(new BoxLayout(rightBox, BoxLayout.Y_AXIS));

                boolean starred = emailDAO.isStarred(
                                email.getId(),
                                getUserEmail());

                JButton starButton = new JButton(
                                starred ? "★" : "☆");

                starButton.setFont(
                                new Font("Segoe UI Symbol", Font.PLAIN, 22));

                starButton.setForeground(
                                starred
                                                ? new Color(234, 179, 8)
                                                : new Color(148, 163, 184));

                starButton.setFocusPainted(false);
                starButton.setBorderPainted(false);
                starButton.setContentAreaFilled(false);
                starButton.setCursor(
                                new Cursor(Cursor.HAND_CURSOR));

                starButton.addActionListener(e -> {

                        boolean success;

                        if (emailDAO.isStarred(
                                        email.getId(),
                                        getUserEmail())) {

                                success = emailDAO.unstarEmail(
                                                email.getId(),
                                                getUserEmail());

                                if (success) {
                                        starButton.setText("☆");
                                        starButton.setForeground(
                                                        new Color(148, 163, 184));
                                }

                        } else {

                                success = emailDAO.starEmail(
                                                email.getId(),
                                                getUserEmail());

                                if (success) {
                                        starButton.setText("★");
                                        starButton.setForeground(
                                                        new Color(234, 179, 8));
                                }
                        }
                });

                starButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
                rightBox.add(starButton);
                rightBox.add(Box.createVerticalStrut(3));

                JLabel id = new JLabel(displayMailDate(email));
                id.setForeground(TEXT_SECONDARY);
                id.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                id.setAlignmentX(Component.RIGHT_ALIGNMENT);
                rightBox.add(id);

                right.add(rightBox);
                item.add(right, BorderLayout.EAST);

                item.setCursor(new Cursor(Cursor.HAND_CURSOR));

                MouseAdapter openEmailAdapter = new MouseAdapter() {

                        @Override
                        public void mouseEntered(MouseEvent e) {
                                item.setBackground(HOVER_BG);
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                                item.setBackground(NORMAL_BG);
                        }

                        @Override
                        public void mouseClicked(MouseEvent e) {
                                emailDAO.markAsRead(
                                                email.getId(),
                                                getUserEmail());

                                showEmailDetail(email);
                        }
                };

                information.addMouseListener(openEmailAdapter);
                sender.addMouseListener(openEmailAdapter);
                subject.addMouseListener(openEmailAdapter);
                preview.addMouseListener(openEmailAdapter);
                avatar.addMouseListener(openEmailAdapter);

                item.addMouseListener(new MouseAdapter() {

                        @Override
                        public void mouseEntered(MouseEvent e) {
                                item.setBackground(HOVER_BG);
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                                item.setBackground(NORMAL_BG);
                        }
                });

                return item;
        }

        // =========================================================
        // SHOW EMAIL / CONVERSATION
        // =========================================================

        private void showEmailDetail(Email email) {

                List<Email> conversation = new ArrayList<>();

                try {
                        int threadId = email.getThreadId();

                        if (threadId > 0) {
                                POP3Client client = new POP3Client(username, password);
                                List<POP3Client.RawMessage> raws = client.fetchConversation(threadId);

                                for (POP3Client.RawMessage raw : raws) {
                                        conversation.add(rawToEmail(raw));
                                }
                        }
                } catch (Exception ex) {
                        System.err.println("[Conversation] " + ex.getMessage());
                        ex.printStackTrace();
                }

                if (conversation.isEmpty()) {
                        conversation.add(email);
                }

                contentPanel.removeAll();
                contentPanel.setBorder(new EmptyBorder(8, 12, 16, 12));

                String myEmail = getUserEmail();

                JPanel main = createCard();

                JPanel header = new JPanel(new BorderLayout(15, 0));
                header.setOpaque(false);
                header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

                RoundedButton back = new RoundedButton(
                                "← BACK",
                                new Color(241, 245, 249),
                                new Color(226, 232, 240));
                back.setForeground(new Color(51, 65, 85));
                back.setFont(new Font("Segoe UI", Font.BOLD, 12));
                back.setPreferredSize(new Dimension(90, 38));
                back.setCursor(new Cursor(Cursor.HAND_CURSOR));
                back.addActionListener(e -> showInbox());

                String conversationSubject = conversation.get(0).getSubject() == null
                                || conversation.get(0).getSubject().isEmpty()
                                                ? "(No subject)"
                                                : conversation.get(0).getSubject();

                JLabel title = new JLabel(conversationSubject);
                title.setFont(new Font("Segoe UI", Font.BOLD, 22));
                title.setForeground(TEXT);

                JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
                leftHeader.setOpaque(false);
                leftHeader.add(back);
                leftHeader.add(title);
                header.add(leftHeader, BorderLayout.WEST);

                JPanel chatPanel = new JPanel();
                chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
                chatPanel.setOpaque(false);
                chatPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                chatPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

                for (Email message : conversation) {
                        boolean isMine = message.getSender() != null
                                        && message.getSender().equalsIgnoreCase(myEmail);
                        JPanel bubble = createChatBubble(message, isMine);
                        chatPanel.add(bubble);

                        // ⭐ HIỂN THỊ ATTACHMENTS
                        if (message.getAttachments() != null
                                        && !message.getAttachments().isEmpty()) {
                                JPanel attPanel = createAttachmentsPanel(
                                                message.getAttachments(), isMine);
                                chatPanel.add(attPanel);
                        }

                        chatPanel.add(Box.createVerticalStrut(14));
                }

                JScrollPane scroll = new JScrollPane(chatPanel);
                scroll.setBorder(null);
                scroll.setOpaque(false);
                scroll.getViewport().setOpaque(false);
                scroll.getVerticalScrollBar().setUnitIncrement(16);

                JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                bottom.setOpaque(false);
                bottom.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

                Email replyTarget = conversation.get(conversation.size() - 1);

                RoundedButton reply = new RoundedButton("REPLY", PRIMARY, PRIMARY_HOVER);
                reply.setFont(new Font("Segoe UI", Font.BOLD, 12));
                reply.setPreferredSize(new Dimension(110, 40));
                reply.addActionListener(e -> showReplyCompose(replyTarget));

                RoundedButton delete = new RoundedButton(
                                "DELETE",
                                new Color(220, 38, 38),
                                new Color(185, 28, 28));
                delete.setFont(new Font("Segoe UI", Font.BOLD, 12));
                delete.setPreferredSize(new Dimension(110, 40));

                delete.addActionListener(e -> {
                        int result = JOptionPane.showConfirmDialog(
                                        this,
                                        "Delete this email?",
                                        "Confirm Delete",
                                        JOptionPane.YES_NO_OPTION);

                        if (result != JOptionPane.YES_OPTION)
                                return;

                        new Thread(() -> {
                                boolean success = false;
                                String errorMsg = null;
                                try {
                                        success = emailDAO.deleteMail(
                                                        email.getId(),
                                                        getUserEmail());
                                } catch (Exception ex) {
                                        errorMsg = ex.getMessage();
                                        ex.printStackTrace();
                                }

                                final boolean ok = success;
                                final String err = errorMsg;

                                SwingUtilities.invokeLater(() -> {
                                        if (ok) {
                                                JOptionPane.showMessageDialog(this, "Email deleted.");
                                                showInbox();
                                        } else {
                                                JOptionPane.showMessageDialog(
                                                                this,
                                                                "Cannot delete email."
                                                                                + (err != null ? "\n" + err : ""),
                                                                "Error",
                                                                JOptionPane.ERROR_MESSAGE);
                                        }
                                });
                        }).start();
                });

                bottom.add(reply);
                bottom.add(delete);

                JPanel centerWrapper = new JPanel(new BorderLayout());
                centerWrapper.setOpaque(false);
                centerWrapper.setBorder(new EmptyBorder(0, 4, 0, 4));
                centerWrapper.add(scroll, BorderLayout.CENTER);
                centerWrapper.add(bottom, BorderLayout.SOUTH);

                main.add(header, BorderLayout.NORTH);
                main.add(centerWrapper, BorderLayout.CENTER);

                contentPanel.add(main, BorderLayout.CENTER);
                refreshUI();
        }

        private JPanel createChatBubble(Email email, boolean isMine) {

                JPanel wrapper = new JPanel(new FlowLayout(
                                isMine ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
                wrapper.setOpaque(false);
                wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

                JPanel column = new JPanel();
                column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
                column.setOpaque(false);

                String headText;
                if (isMine) {
                        headText = "You → " + safeText(email.getReceiver());
                } else {
                        headText = safeText(email.getSender());
                }

                JLabel headLabel = new JLabel(headText);
                headLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                headLabel.setForeground(isMine
                                ? new Color(30, 64, 175)
                                : new Color(71, 85, 105));
                headLabel.setAlignmentX(isMine
                                ? Component.RIGHT_ALIGNMENT
                                : Component.LEFT_ALIGNMENT);
                headLabel.setBorder(BorderFactory.createEmptyBorder(0, 6, 4, 6));

                JPanel bubble = new JPanel();
                bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
                bubble.setBackground(isMine
                                ? new Color(219, 234, 254)
                                : Color.WHITE);
                bubble.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                                isMine ? new Color(191, 219, 254) : new Color(226, 232, 240),
                                                1, true),
                                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                bubble.setAlignmentX(isMine
                                ? Component.RIGHT_ALIGNMENT
                                : Component.LEFT_ALIGNMENT);

                String subject = email.getSubject();
                if (subject != null && !subject.trim().isEmpty()
                                && !subject.equalsIgnoreCase("(No subject)")) {
                        JLabel subjectLabel = new JLabel(subject);
                        subjectLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                        subjectLabel.setForeground(isMine
                                        ? new Color(30, 64, 175)
                                        : new Color(15, 23, 42));
                        subjectLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                        bubble.add(subjectLabel);
                        bubble.add(Box.createVerticalStrut(6));
                }

                String content = email.getContent() == null ? "" : email.getContent();
                JTextArea body = new JTextArea(content);
                body.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                body.setForeground(new Color(30, 41, 59));
                body.setOpaque(false);
                body.setEditable(false);
                body.setLineWrap(true);
                body.setWrapStyleWord(true);
                body.setAlignmentX(Component.LEFT_ALIGNMENT);
                body.setBorder(null);
                body.setColumns(68);
                body.setRows(estimateWrappedRows(content, 68));

                bubble.add(body);

                JLabel timeLabel = new JLabel(displayMailDate(email));
                timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                timeLabel.setForeground(new Color(148, 163, 184));
                timeLabel.setAlignmentX(isMine
                                ? Component.RIGHT_ALIGNMENT
                                : Component.LEFT_ALIGNMENT);
                timeLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 0, 6));

                column.add(headLabel);
                column.add(bubble);
                column.add(timeLabel);

                wrapper.add(column);
                Dimension bubbleSize = wrapper.getPreferredSize();
                wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, bubbleSize.height));
                return wrapper;
        }

        private String safeText(String value) {
                return value == null || value.isEmpty() ? "-" : value;
        }

        private int estimateWrappedRows(String text, int columns) {
                if (text == null || text.isEmpty())
                        return 1;
                int rows = 0;
                for (String line : text.split("\\R", -1)) {
                        rows += Math.max(1, (line.length() + columns - 1) / columns);
                }
                return Math.max(1, rows);
        }

        private Email rawToEmail(POP3Client.RawMessage raw) {
                Email e = new Email();
                e.setSender(raw.sender);
                e.setReceiver(raw.receiver);
                e.setSubject(raw.subject);
                e.setContent(raw.content);
                e.setId(raw.messageId > 0 ? raw.messageId : raw.number);
                e.setThreadId(raw.threadId);
                e.setInReplyTo(raw.inReplyTo);
                e.setRead(raw.isRead);
                e.setAttachments(raw.attachments);
                return e;
        }

        // =========================================================
        // REPLY COMPOSE
        // =========================================================

        private void showReplyCompose(Email target) {
                String originalSubject = target.getSubject() == null ? "" : target.getSubject().trim();
                String sub = originalSubject.toLowerCase().startsWith("re:") ? originalSubject
                                : "Re: " + originalSubject;
                ClientStore.Draft draft = new ClientStore.Draft(
                                store.newDraft(),
                                target.getSender() == null ? "" : target.getSender().trim(),
                                "",
                                "",
                                sub,
                                "",
                                System.currentTimeMillis());
                showCompose(draft, target);
        }

        // =========================================================
        // COMPOSE
        // =========================================================

        private void showCompose() {
                showCompose(null, null);
        }

        private void showCompose(ClientStore.Draft draft) {
                showCompose(draft, null);
        }

        private void showCompose(ClientStore.Draft draft, Email replyTarget) {
                setPageTitle(replyTarget != null ? "Reply" : "Compose");
                contentPanel.removeAll();

                JPanel card = new JPanel(new BorderLayout());
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
                                new EmptyBorder(0, 0, 0, 0)));

                // ============ 1. HEADER (Gmail style) ============
                JPanel header = new JPanel(new BorderLayout(12, 0));
                header.setBackground(new Color(242, 246, 252));
                header.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(222, 226, 230)),
                                new EmptyBorder(10, 20, 10, 16)));
                header.setPreferredSize(new Dimension(0, 48));

                String headerTitleText = replyTarget != null
                                ? "Trả lời: " + (replyTarget.getSubject() == null ? "(Không có chủ đề)"
                                                : replyTarget.getSubject())
                                : "Thư mới";
                JLabel title = new JLabel(headerTitleText);
                title.setFont(new Font("Segoe UI", Font.BOLD, 15));
                title.setForeground(new Color(32, 33, 36));
                header.add(title, BorderLayout.WEST);

                JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
                headerRight.setOpaque(false);

                JLabel headerDraftStatus = new JLabel(draft != null ? "Bản nháp đã lưu" : "Bản nháp mới");
                headerDraftStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                headerDraftStatus.setForeground(new Color(110, 115, 122));
                headerRight.add(headerDraftStatus);

                VectorCloseButton closeBtn = new VectorCloseButton(28, 8, new Color(100, 116, 139),
                                new Color(30, 41, 59));
                closeBtn.setToolTipText("Đóng");
                closeBtn.addActionListener(e -> {
                        if (replyTarget != null) {
                                showEmailDetail(replyTarget);
                        } else {
                                showInbox();
                        }
                });
                headerRight.add(closeBtn);
                header.add(headerRight, BorderLayout.EAST);
                card.add(header, BorderLayout.NORTH);

                // ============ 2. FIELDS PANEL (To, Cc, Bcc, Subject) ============
                JPanel fieldsPanel = new JPanel();
                fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
                fieldsPanel.setBackground(Color.WHITE);

                // --- To row ---
                JPanel toRow = new JPanel(new BorderLayout(10, 0));
                toRow.setBackground(Color.WHITE);
                toRow.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 238, 242)),
                                new EmptyBorder(5, 20, 5, 16)));

                JLabel toLabel = new JLabel("Đến");
                toLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                toLabel.setForeground(new Color(75, 85, 99));
                toLabel.setPreferredSize(new Dimension(60, 34));
                toRow.add(toLabel, BorderLayout.WEST);

                PlaceholderTextField receiver = new PlaceholderTextField(
                                "Người nhận (phân cách bằng dấu phẩy hoặc chấm phẩy)...");
                toRow.add(receiver, BorderLayout.CENTER);

                JPanel toToggles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
                toToggles.setOpaque(false);
                JButton ccToggle = createInlineToggleBtn("Cc");
                JButton bccToggle = createInlineToggleBtn("Bcc");
                toToggles.add(ccToggle);
                toToggles.add(bccToggle);
                toRow.add(toToggles, BorderLayout.EAST);
                fieldsPanel.add(toRow);

                // --- Cc row (collapsible) ---
                JPanel ccRow = new JPanel(new BorderLayout(10, 0));
                ccRow.setBackground(Color.WHITE);
                ccRow.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 238, 242)),
                                new EmptyBorder(5, 20, 5, 16)));

                JLabel ccLabel = new JLabel("Cc");
                ccLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                ccLabel.setForeground(new Color(75, 85, 99));
                ccLabel.setPreferredSize(new Dimension(60, 34));
                ccRow.add(ccLabel, BorderLayout.WEST);

                PlaceholderTextField cc = new PlaceholderTextField("Địa chỉ Cc...");
                ccRow.add(cc, BorderLayout.CENTER);

                VectorCloseButton ccClose = new VectorCloseButton(24, 7, new Color(156, 163, 175),
                                new Color(220, 38, 38));
                ccClose.setToolTipText("Xóa Cc");
                JPanel ccActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
                ccActions.setOpaque(false);
                ccActions.add(ccClose);
                ccRow.add(ccActions, BorderLayout.EAST);

                boolean hasCc = draft != null && draft.cc() != null && !draft.cc().isBlank();
                ccRow.setVisible(hasCc);
                ccToggle.setVisible(!hasCc);
                fieldsPanel.add(ccRow);

                ccToggle.addActionListener(e -> {
                        ccRow.setVisible(true);
                        ccToggle.setVisible(false);
                        card.revalidate();
                        cc.requestFocus();
                });
                ccClose.addActionListener(e -> {
                        cc.setText("");
                        ccRow.setVisible(false);
                        ccToggle.setVisible(true);
                        card.revalidate();
                });

                // --- Bcc row (collapsible) ---
                JPanel bccRow = new JPanel(new BorderLayout(10, 0));
                bccRow.setBackground(Color.WHITE);
                bccRow.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 238, 242)),
                                new EmptyBorder(5, 20, 5, 16)));

                JLabel bccLabel = new JLabel("Bcc");
                bccLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                bccLabel.setForeground(new Color(75, 85, 99));
                bccLabel.setPreferredSize(new Dimension(60, 34));
                bccRow.add(bccLabel, BorderLayout.WEST);

                PlaceholderTextField bcc = new PlaceholderTextField("Địa chỉ Bcc...");
                bccRow.add(bcc, BorderLayout.CENTER);

                VectorCloseButton bccClose = new VectorCloseButton(24, 7, new Color(156, 163, 175),
                                new Color(220, 38, 38));
                bccClose.setToolTipText("Xóa Bcc");
                JPanel bccActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
                bccActions.setOpaque(false);
                bccActions.add(bccClose);
                bccRow.add(bccActions, BorderLayout.EAST);

                boolean hasBcc = draft != null && draft.bcc() != null && !draft.bcc().isBlank();
                bccRow.setVisible(hasBcc);
                bccToggle.setVisible(!hasBcc);
                fieldsPanel.add(bccRow);

                bccToggle.addActionListener(e -> {
                        bccRow.setVisible(true);
                        bccToggle.setVisible(false);
                        card.revalidate();
                        bcc.requestFocus();
                });
                bccClose.addActionListener(e -> {
                        bcc.setText("");
                        bccRow.setVisible(false);
                        bccToggle.setVisible(true);
                        card.revalidate();
                });

                // --- Subject row ---
                JPanel subRow = new JPanel(new BorderLayout(10, 0));
                subRow.setBackground(Color.WHITE);
                subRow.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                                new EmptyBorder(5, 20, 5, 16)));

                JLabel subLabel = new JLabel("Tiêu đề");
                subLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                subLabel.setForeground(new Color(75, 85, 99));
                subLabel.setPreferredSize(new Dimension(60, 34));
                subRow.add(subLabel, BorderLayout.WEST);

                PlaceholderTextField subject = new PlaceholderTextField("Chủ đề thư...");
                subRow.add(subject, BorderLayout.CENTER);
                fieldsPanel.add(subRow);

                // ============ 3. MESSAGE BODY ============
                PlaceholderTextArea message = new PlaceholderTextArea("Nhập nội dung thư của bạn ở đây...");
                message.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                message.setForeground(TEXT);
                message.setLineWrap(true);
                message.setWrapStyleWord(true);
                message.setBorder(new EmptyBorder(14, 20, 14, 20));

                JScrollPane messageScroll = new JScrollPane(message);
                messageScroll.setBorder(null);
                messageScroll.getViewport().setBackground(Color.WHITE);
                messageScroll.getVerticalScrollBar().setUnitIncrement(16);

                // ============ 4. ATTACHMENT CHIPS PANEL ============
                List<java.io.File> selectedFiles = new ArrayList<>();
                JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
                chipsPanel.setBackground(new Color(248, 250, 252));
                chipsPanel.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(241, 243, 244)),
                                new EmptyBorder(6, 16, 6, 16)));
                chipsPanel.setVisible(false);

                Runnable[] refreshChips = new Runnable[1];
                refreshChips[0] = () -> {
                        chipsPanel.removeAll();
                        for (java.io.File f : new ArrayList<>(selectedFiles)) {
                                JPanel chip = createAttachmentChip(f, () -> {
                                        selectedFiles.remove(f);
                                        refreshChips[0].run();
                                });
                                chipsPanel.add(chip);
                        }
                        chipsPanel.setVisible(!selectedFiles.isEmpty());
                        card.revalidate();
                        card.repaint();
                };

                JPanel centerPanel = new JPanel(new BorderLayout());
                centerPanel.setBackground(Color.WHITE);
                centerPanel.add(fieldsPanel, BorderLayout.NORTH);
                centerPanel.add(messageScroll, BorderLayout.CENTER);
                centerPanel.add(chipsPanel, BorderLayout.SOUTH);
                card.add(centerPanel, BorderLayout.CENTER);

                // ============ 5. FOOTER TOOLBAR ============
                JPanel footer = new JPanel(new BorderLayout(12, 0));
                footer.setBackground(Color.WHITE);
                footer.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                                new EmptyBorder(12, 20, 12, 20)));
                footer.setPreferredSize(new Dimension(0, 60));

                JPanel footerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                footerLeft.setOpaque(false);

                SendPillButton sendBtn = new SendPillButton("Gửi");
                JButton attachBtn = createToolbarButton("Đính kèm", new PaperclipIcon(new Color(68, 71, 70)));
                attachBtn.setToolTipText("Đính kèm tệp tin (tối đa 10MB)");

                JButton saveDraftBtn = createToolbarButton("Lưu nháp", new SaveDraftIcon(new Color(68, 71, 70)));
                saveDraftBtn.setToolTipText("Lưu thư vào danh sách Nháp");

                footerLeft.add(sendBtn);
                footerLeft.add(attachBtn);
                footerLeft.add(saveDraftBtn);
                footer.add(footerLeft, BorderLayout.WEST);

                JPanel footerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
                footerRight.setOpaque(false);

                JLabel bottomStatus = new JLabel("");
                bottomStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                bottomStatus.setForeground(new Color(100, 116, 139));
                footerRight.add(bottomStatus);

                TrashIconButton discardBtn = new TrashIconButton();
                discardBtn.setToolTipText("Hủy thư nháp");
                footerRight.add(discardBtn);

                footer.add(footerRight, BorderLayout.EAST);
                card.add(footer, BorderLayout.SOUTH);

                // ============ 6. EVENT LOGIC ============
                attachBtn.addActionListener(e -> {
                        JFileChooser chooser = new JFileChooser();
                        chooser.setMultiSelectionEnabled(true);
                        chooser.setDialogTitle("Chọn tệp đính kèm");

                        int result = chooser.showOpenDialog(this);
                        if (result != JFileChooser.APPROVE_OPTION)
                                return;

                        java.io.File[] files = chooser.getSelectedFiles();
                        for (java.io.File f : files) {
                                if (f.length() > 10 * 1024 * 1024) {
                                        JOptionPane.showMessageDialog(this,
                                                        "Tệp quá lớn (tối đa 10MB): " + f.getName(),
                                                        "File quá lớn",
                                                        JOptionPane.WARNING_MESSAGE);
                                        continue;
                                }
                                if (!selectedFiles.contains(f)) {
                                        selectedFiles.add(f);
                                }
                        }
                        refreshChips[0].run();
                });

                String draftId = draft == null ? store.newDraft() : draft.id();
                final boolean[] sentDone = { false };
                if (draft != null) {
                        receiver.setText(draft.to() == null ? "" : draft.to());
                        cc.setText(draft.cc() == null ? "" : draft.cc());
                        bcc.setText(draft.bcc() == null ? "" : draft.bcc());
                        subject.setText(draft.subject() == null ? "" : draft.subject());
                        message.setText(draft.body() == null ? "" : draft.body());
                }

                Runnable saveDraft = () -> {
                        if (sentDone[0])
                                return;
                        try {
                                if (!receiver.getText().isBlank() || !cc.getText().isBlank()
                                                || !bcc.getText().isBlank() || !subject.getText().isBlank()
                                                || !message.getText().isBlank()) {
                                        store.saveDraft(draftId, receiver.getText(), cc.getText(), bcc.getText(),
                                                        subject.getText(), message.getText());
                                        java.time.LocalTime now = java.time.LocalTime.now();
                                        String timeStr = String.format("%02d:%02d:%02d", now.getHour(), now.getMinute(),
                                                        now.getSecond());
                                        bottomStatus.setText("Đã lưu nháp lúc " + timeStr);
                                        headerDraftStatus.setText("Đã lưu nháp (" + timeStr + ")");
                                }
                        } catch (Exception ex) {
                                bottomStatus.setText("Lỗi lưu nháp: " + ex.getMessage());
                        }
                };

                Timer autosave = new Timer(800, e -> saveDraft.run());
                autosave.setRepeats(false);

                for (javax.swing.text.JTextComponent field : List.of(receiver, cc, bcc, subject, message)) {
                        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                                        bottomStatus.setText("Đang lưu...");
                                        autosave.restart();
                                }

                                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                                        bottomStatus.setText("Đang lưu...");
                                        autosave.restart();
                                }

                                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                                        bottomStatus.setText("Đang lưu...");
                                        autosave.restart();
                                }
                        });
                }

                saveDraftBtn.addActionListener(e -> {
                        autosave.stop();
                        saveDraft.run();
                        showDrafts();
                });

                discardBtn.addActionListener(e -> {
                        autosave.stop();
                        if (!receiver.getText().isBlank() || !subject.getText().isBlank()
                                        || !message.getText().isBlank()) {
                                int confirm = JOptionPane.showConfirmDialog(
                                                this,
                                                "Bạn có chắc muốn hủy thư này không?",
                                                "Hủy thư nháp",
                                                JOptionPane.YES_NO_OPTION,
                                                JOptionPane.QUESTION_MESSAGE);
                                if (confirm != JOptionPane.YES_OPTION)
                                        return;
                        }
                        sentDone[0] = true;
                        store.deleteDraft(draftId);
                        if (replyTarget != null) {
                                showEmailDetail(replyTarget);
                        } else {
                                showInbox();
                        }
                });

                sendBtn.addActionListener(e -> {
                        List<String> toRecipients = parseRecipients(receiver.getText());
                        List<String> ccRecipients = parseRecipients(cc.getText());
                        List<String> bccRecipients = parseRecipients(bcc.getText());
                        LinkedHashSet<String> uniqueRecipients = new LinkedHashSet<>();
                        uniqueRecipients.addAll(toRecipients);
                        uniqueRecipients.addAll(ccRecipients);
                        uniqueRecipients.addAll(bccRecipients);
                        List<String> recipients = new ArrayList<>(uniqueRecipients);
                        String sub = subject.getText().trim();
                        String msg = message.getText().trim();

                        if (toRecipients.isEmpty()) {
                                JOptionPane.showMessageDialog(this,
                                                "Vui lòng nhập ít nhất một địa chỉ email người nhận.\n"
                                                                + "Các địa chỉ phân cách nhau bởi dấu phẩy (,) hoặc chấm phẩy (;).",
                                                "Thiếu người nhận",
                                                JOptionPane.WARNING_MESSAGE);
                                receiver.requestFocus();
                                return;
                        }

                        for (String address : recipients) {
                                if (!address.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                                        JOptionPane.showMessageDialog(this,
                                                        "Địa chỉ email không hợp lệ: " + address,
                                                        "Email không hợp lệ",
                                                        JOptionPane.WARNING_MESSAGE);
                                        receiver.requestFocus();
                                        return;
                                }
                        }

                        if (sub.isEmpty()) {
                                JOptionPane.showMessageDialog(this,
                                                "Vui lòng nhập tiêu đề email.",
                                                "Thiếu tiêu đề",
                                                JOptionPane.WARNING_MESSAGE);
                                subject.requestFocus();
                                return;
                        }

                        if (msg.isEmpty()) {
                                JOptionPane.showMessageDialog(this,
                                                "Vui lòng nhập nội dung email.",
                                                "Thiếu nội dung",
                                                JOptionPane.WARNING_MESSAGE);
                                message.requestFocus();
                                return;
                        }

                        sendBtn.setEnabled(false);
                        sendBtn.setText("Đang gửi...");
                        bottomStatus.setText("Đang gửi thư qua máy chủ SMTP...");

                        List<java.io.File> filesToSend = new ArrayList<>(selectedFiles);

                        new Thread(() -> {
                                boolean success;
                                if (replyTarget != null) {
                                        success = sendSMTPMailWithAttachments(
                                                        recipients, sub, msg, filesToSend,
                                                        replyTarget.getThreadId(), replyTarget.getId());
                                } else {
                                        success = sendSMTPMailWithAttachments(
                                                        recipients, sub, msg, filesToSend);
                                }

                                SwingUtilities.invokeLater(() -> {
                                        sendBtn.setEnabled(true);
                                        sendBtn.setText("Gửi");

                                        if (success) {
                                                autosave.stop();
                                                sentDone[0] = true;
                                                store.deleteDraft(draftId);
                                                JOptionPane.showMessageDialog(this,
                                                                "Email đã được gửi thành công!",
                                                                "Gửi thành công",
                                                                JOptionPane.INFORMATION_MESSAGE);
                                                if (replyTarget != null) {
                                                        showEmailDetail(replyTarget);
                                                } else {
                                                        showInbox();
                                                }
                                        } else {
                                                bottomStatus.setText("Lỗi gửi email");
                                                JOptionPane.showMessageDialog(this,
                                                                "Không thể gửi email. Vui lòng kiểm tra SMTP Server.",
                                                                "Lỗi SMTP", JOptionPane.ERROR_MESSAGE);
                                        }
                                });
                        }).start();
                });

                contentPanel.add(card, BorderLayout.CENTER);
                contentPanel.revalidate();
                contentPanel.repaint();
        }

        private JButton createInlineToggleBtn(String text) {
                JButton btn = new JButton(text);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setForeground(new Color(90, 100, 115));
                btn.setFocusPainted(false);
                btn.setBorder(new EmptyBorder(4, 10, 4, 10));
                btn.setContentAreaFilled(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btn.addMouseListener(new MouseAdapter() {
                        public void mouseEntered(MouseEvent e) {
                                btn.setForeground(PRIMARY);
                        }

                        public void mouseExited(MouseEvent e) {
                                btn.setForeground(new Color(90, 100, 115));
                        }
                });
                return btn;
        }

        private JButton createToolbarButton(String text, javax.swing.Icon icon) {
                JButton btn = new JButton(text);
                if (icon != null) {
                        btn.setIcon(icon);
                        btn.setIconTextGap(8);
                }
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                btn.setForeground(new Color(51, 65, 85));
                btn.setBackground(new Color(248, 250, 252));
                btn.setFocusPainted(false);
                btn.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                                new EmptyBorder(7, 14, 7, 14)));
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btn.addMouseListener(new MouseAdapter() {
                        public void mouseEntered(MouseEvent e) {
                                btn.setBackground(new Color(241, 245, 249));
                        }

                        public void mouseExited(MouseEvent e) {
                                btn.setBackground(new Color(248, 250, 252));
                        }
                });
                return btn;
        }

        private JPanel createAttachmentChip(java.io.File file, Runnable onRemove) {
                JPanel chip = new JPanel(new BorderLayout(8, 0));
                chip.setBackground(new Color(238, 242, 255));
                chip.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(199, 210, 254), 1),
                                new EmptyBorder(4, 10, 4, 8)));

                JLabel nameLabel = new JLabel(file.getName() + " (" + (file.length() / 1024) + " KB)");
                nameLabel.setIcon(new PaperclipIcon(new Color(67, 56, 202)));
                nameLabel.setIconTextGap(6);
                nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                nameLabel.setForeground(new Color(30, 41, 59));
                nameLabel.setToolTipText(file.getAbsolutePath());
                chip.add(nameLabel, BorderLayout.CENTER);

                VectorCloseButton remove = new VectorCloseButton(18, 5, new Color(156, 163, 175),
                                new Color(220, 38, 38));
                remove.setToolTipText("Xóa tệp đính kèm");
                remove.addActionListener(e -> onRemove.run());
                chip.add(remove, BorderLayout.EAST);
                return chip;
        }

        // =========================================================
        // SMTP SEND - SINGLE RECIPIENT
        // =========================================================

        private boolean sendSMTPMail(String receiver, String subject, String content) {
                if (receiver == null || receiver.trim().isEmpty()) {
                        return false;
                }

                return sendSMTPMail(
                                List.of(receiver.trim()),
                                subject,
                                content,
                                0,
                                null);
        }

        // =========================================================
        // SMTP SEND - MULTIPLE RECIPIENTS
        // =========================================================

        private boolean sendSMTPMail(
                        List<String> receivers,
                        String subject,
                        String content) {

                return sendSMTPMail(
                                receivers,
                                subject,
                                content,
                                0,
                                null);
        }

        // =========================================================
        // SMTP SEND - WITH ATTACHMENTS (⭐ FIX: Attachment TRƯỚC blank line)
        // =========================================================

        private boolean sendSMTPMailWithAttachments(
                        List<String> receivers,
                        String subject,
                        String content,
                        List<File> files) {
                return sendSMTPMailWithAttachments(receivers, subject, content, files, 0, null);
        }

        private boolean sendSMTPMailWithAttachments(
                        List<String> receivers,
                        String subject,
                        String content,
                        List<File> files,
                        int threadId,
                        Integer inReplyTo) {

                if (receivers == null || receivers.isEmpty())
                        return false;

                final String SMTP_HOST = ServerConfig.getServerHost();
                final int SMTP_PORT = ServerConfig.SMTP_PORT;
                String sender = getUserEmail();

                // ============ BƯỚC 1: UPLOAD TẤT CẢ FILE ============
                List<POP3Client.AttachmentMeta> uploaded = new ArrayList<>();
                try {
                        POP3Client uploader = new POP3Client(username, password);
                        for (File f : files) {
                                String ct = Files.probeContentType(f.toPath());
                                if (ct == null)
                                        ct = "application/octet-stream";

                                byte[] data = Files.readAllBytes(f.toPath());
                                int attId = uploader.uploadAttachment(f.getName(), ct, data);

                                uploaded.add(new POP3Client.AttachmentMeta(
                                                attId, f.getName(), ct, data.length));
                        }
                } catch (Exception ex) {
                        System.err.println("Upload attachment failed: " + ex.getMessage());
                        ex.printStackTrace();
                        return false;
                }

                // ============ BƯỚC 2: GỬI SMTP ============
                try (
                                Socket socket = new Socket(SMTP_HOST, SMTP_PORT);
                                BufferedReader reader = new BufferedReader(
                                                new InputStreamReader(socket.getInputStream()));
                                PrintWriter writer = new PrintWriter(
                                                socket.getOutputStream(), true)) {

                        String response = reader.readLine();
                        if (response == null || !response.startsWith("220"))
                                return false;

                        writer.println("HELO localhost");
                        response = reader.readLine();
                        if (response == null || !response.startsWith("250"))
                                return false;

                        writer.println("MAIL FROM: " + sender);
                        response = reader.readLine();
                        if (response == null || !response.startsWith("250"))
                                return false;

                        for (String receiver : receivers) {
                                writer.println("RCPT TO: " + receiver);
                                response = reader.readLine();
                                if (response == null || !response.startsWith("250"))
                                        return false;
                        }

                        writer.println("DATA");
                        response = reader.readLine();
                        if (response == null || !response.startsWith("354"))
                                return false;

                        // ⭐⭐ HEADERS — GỬI TRƯỚC BLANK LINE ⭐⭐
                        writer.println("Subject: " + subject);

                        if (threadId > 0) {
                                writer.println("Thread-ID: " + threadId);
                        }

                        if (inReplyTo != null && inReplyTo > 0) {
                                writer.println("In-Reply-To: " + inReplyTo);
                        }

                        for (POP3Client.AttachmentMeta att : uploaded) {
                                writer.println("Attachment: " + att.id
                                                + "|" + att.filename
                                                + "|" + att.contentType
                                                + "|" + att.size);
                        }

                        writer.println(); // ← blank line SAU KHI đã gửi hết header

                        // ============ BODY ============
                        String[] lines = content.split("\\R", -1);
                        for (String line : lines) {
                                writer.println(line.startsWith(".") ? "." + line : line);
                        }

                        writer.println("<END>");
                        response = reader.readLine();
                        if (response == null || !response.startsWith("250"))
                                return false;

                        writer.println("QUIT");
                        response = reader.readLine();
                        return response != null && response.startsWith("221");

                } catch (Exception e) {
                        System.out.println("SMTP connection error: " + e.getMessage());
                        e.printStackTrace();
                        return false;
                }
        }

        // =========================================================
        // SMTP SEND - THREAD / REPLY
        // =========================================================

        private boolean sendSMTPMail(
                        String receiver,
                        String subject,
                        String content,
                        int threadId,
                        Integer inReplyTo) {

                if (receiver == null || receiver.trim().isEmpty()) {
                        return false;
                }

                return sendSMTPMail(
                                List.of(receiver.trim()),
                                subject,
                                content,
                                threadId,
                                inReplyTo);
        }

        private boolean sendSMTPMail(
                        List<String> receivers,
                        String subject,
                        String content,
                        int threadId,
                        Integer inReplyTo) {

                if (receivers == null || receivers.isEmpty()) {
                        return false;
                }

                final String SMTP_HOST = ServerConfig.getServerHost();
                final int SMTP_PORT = ServerConfig.SMTP_PORT;
                String sender = getUserEmail();

                try (
                                Socket socket = new Socket(SMTP_HOST, SMTP_PORT);
                                BufferedReader reader = new BufferedReader(
                                                new InputStreamReader(socket.getInputStream()));
                                PrintWriter writer = new PrintWriter(
                                                socket.getOutputStream(), true)) {

                        String response = reader.readLine();
                        if (response == null || !response.startsWith("220"))
                                return false;

                        writer.println("HELO localhost");
                        response = reader.readLine();
                        if (response == null || !response.startsWith("250"))
                                return false;

                        writer.println("MAIL FROM: " + sender);
                        response = reader.readLine();
                        if (response == null || !response.startsWith("250"))
                                return false;

                        for (String receiver : receivers) {
                                writer.println("RCPT TO: " + receiver);
                                response = reader.readLine();
                                if (response == null || !response.startsWith("250")) {
                                        return false;
                                }
                        }

                        writer.println("DATA");
                        response = reader.readLine();
                        if (response == null || !response.startsWith("354"))
                                return false;

                        writer.println("Subject: " + subject);

                        if (threadId > 0) {
                                writer.println("Thread-ID: " + threadId);
                        }

                        if (inReplyTo != null && inReplyTo > 0) {
                                writer.println("In-Reply-To: " + inReplyTo);
                        }

                        writer.println();

                        String[] lines = content.split("\\R", -1);
                        for (String line : lines) {
                                if (line.startsWith(".")) {
                                        writer.println("." + line);
                                } else {
                                        writer.println(line);
                                }
                        }

                        writer.println("<END>");
                        response = reader.readLine();
                        if (response == null || !response.startsWith("250"))
                                return false;

                        writer.println("QUIT");
                        response = reader.readLine();
                        return response != null && response.startsWith("221");

                } catch (Exception e) {
                        System.out.println("SMTP connection error: " + e.getMessage());
                        e.printStackTrace();
                        return false;
                }
        }

        // =========================================================
        // PARSE MULTIPLE RECIPIENTS
        // =========================================================

        private List<String> parseRecipients(String text) {

                List<String> recipients = new ArrayList<>();

                if (text == null || text.trim().isEmpty()) {
                        return recipients;
                }

                String[] parts = text.split("[,;]+");

                for (String part : parts) {
                        String email = part.trim();

                        if (!email.isEmpty() && !recipients.contains(email)) {
                                recipients.add(email);
                        }
                }

                return recipients;
        }

        private List<Email> fetchInboxViaPOP3() {
                List<Email> result = new ArrayList<>();

                try {
                        POP3Client client = new POP3Client(username, password);
                        List<POP3Client.RawMessage> raws = client.fetchInbox();

                        for (POP3Client.RawMessage raw : raws) {
                                result.add(rawToEmail(raw));
                        }
                } catch (Exception ex) {
                        System.err.println("[POP3 Client] " + ex.getMessage());
                        ex.printStackTrace();
                }

                return result;
        }

        private List<Email> fetchSentViaPOP3() {
                List<Email> result = new ArrayList<>();

                try {
                        POP3Client client = new POP3Client(username, password);
                        List<POP3Client.RawMessage> raws = client.fetchSent();

                        for (POP3Client.RawMessage raw : raws) {
                                result.add(rawToEmail(raw));
                        }
                } catch (Exception ex) {
                        System.err.println("[POP3 Client - Sent] " + ex.getMessage());
                        ex.printStackTrace();
                }

                return result;
        }

        private void showStarred() {

                setPageTitle("Starred");
                contentPanel.removeAll();

                JPanel card = createCard();

                JPanel cardHeader = new JPanel(new BorderLayout());
                cardHeader.setOpaque(false);

                JLabel title = new JLabel("Starred");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 21));

                RoundedButton refresh = new RoundedButton(
                                "REFRESH",
                                new Color(239, 246, 255),
                                new Color(219, 234, 254));

                refresh.setForeground(PRIMARY);
                refresh.setPreferredSize(new Dimension(100, 36));
                refresh.setMaximumSize(new Dimension(100, 36));

                cardHeader.add(title, BorderLayout.WEST);
                cardHeader.add(refresh, BorderLayout.EAST);

                card.add(cardHeader, BorderLayout.NORTH);

                JPanel emailList = new JPanel();
                emailList.setOpaque(true);
                emailList.setBackground(WHITE);
                emailList.setLayout(new BoxLayout(emailList, BoxLayout.Y_AXIS));

                try {

                        List<Email> emails = fetchStarredEmails();

                        if (emails == null || emails.isEmpty()) {

                                JPanel empty = createEmptyPanel(
                                                "No starred emails",
                                                "Emails you star will appear here.");

                                emailList.add(empty);

                        } else {

                                for (Email email : emails) {

                                        JPanel item = createStarredEmailItem(email);

                                        emailList.add(item);
                                }
                        }

                } catch (Exception e) {

                        JLabel error = new JLabel(
                                        "Cannot load starred emails: " + e.getMessage());

                        error.setForeground(new Color(220, 38, 38));
                        error.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                        emailList.add(error);

                        e.printStackTrace();
                }

                JScrollPane scroll = new JScrollPane(emailList);

                scroll.setBorder(null);
                scroll.setBackground(WHITE);
                scroll.getVerticalScrollBar().setUnitIncrement(16);

                card.add(scroll, BorderLayout.CENTER);

                refresh.addActionListener(e -> showStarred());

                contentPanel.add(card, BorderLayout.CENTER);

                refreshUI();
        }

        private JPanel createStarredEmailItem(Email email) {

                JPanel panel = new JPanel(new BorderLayout(15, 0));

                panel.setBackground(Color.WHITE);

                panel.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(BORDER),
                                BorderFactory.createEmptyBorder(
                                                8, 12, 8, 12)));

                panel.setMaximumSize(
                                new Dimension(Integer.MAX_VALUE, 90));

                JButton starButton = new JButton("★");

                starButton.setFont(
                                new Font("Segoe UI Symbol", Font.PLAIN, 24));

                starButton.setForeground(
                                new Color(234, 179, 8));

                starButton.setFocusPainted(false);
                starButton.setBorderPainted(false);
                starButton.setContentAreaFilled(false);
                starButton.setCursor(
                                new Cursor(Cursor.HAND_CURSOR));

                starButton.addActionListener(e -> {

                        boolean success = emailDAO.unstarEmail(
                                        email.getId(),
                                        getUserEmail());

                        if (success) {
                                showStarred();
                        }
                });

                panel.add(starButton, BorderLayout.WEST);

                JPanel info = new JPanel();

                info.setOpaque(false);
                info.setLayout(
                                new BoxLayout(info, BoxLayout.Y_AXIS));

                JLabel sender = new JLabel(
                                email.getSender());

                sender.setFont(
                                new Font("Segoe UI", Font.BOLD, 14));

                sender.setForeground(TEXT);

                String subjectText = email.getSubject();

                if (subjectText == null ||
                                subjectText.trim().isEmpty()) {

                        subjectText = "(No subject)";
                }

                JLabel subject = new JLabel(
                                subjectText);

                subject.setFont(
                                new Font("Segoe UI", Font.BOLD, 13));

                subject.setForeground(PRIMARY);

                String preview = email.getContent() == null
                                ? ""
                                : email.getContent()
                                                .replace("\n", " ");

                if (preview.length() > 70) {
                        preview = preview.substring(0, 70)
                                        + "...";
                }

                JLabel content = new JLabel(preview);

                content.setFont(
                                new Font("Segoe UI", Font.PLAIN, 12));

                content.setForeground(TEXT_SECONDARY);

                info.add(sender);
                info.add(Box.createVerticalStrut(4));
                info.add(subject);
                info.add(Box.createVerticalStrut(4));
                info.add(content);

                panel.add(info, BorderLayout.CENTER);

                JLabel id = new JLabel(displayMailDate(email));

                id.setFont(
                                new Font("Segoe UI", Font.PLAIN, 11));

                id.setForeground(
                                new Color(148, 163, 184));

                panel.add(id, BorderLayout.EAST);

                MouseAdapter adapter = new MouseAdapter() {

                        @Override
                        public void mouseEntered(MouseEvent e) {
                                panel.setBackground(
                                                new Color(248, 250, 252));
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                                panel.setBackground(Color.WHITE);
                        }

                        @Override
                        public void mouseClicked(MouseEvent e) {

                                if (e.getSource() != starButton) {
                                        showEmailDetail(email);
                                }
                        }
                };

                panel.addMouseListener(adapter);
                info.addMouseListener(adapter);
                sender.addMouseListener(adapter);
                subject.addMouseListener(adapter);
                content.addMouseListener(adapter);
                id.addMouseListener(adapter);

                return panel;
        }

        private List<Email> fetchStarredEmails() {

                try {
                        return emailDAO.getStarredEmails(getUserEmail());
                } catch (Exception e) {
                        e.printStackTrace();
                        return new ArrayList<>();
                }
        }

        // =========================================================
        // SENT
        // =========================================================

        private void showSent() {

                setPageTitle("Sent");
                contentPanel.removeAll();

                JPanel card = createCard();

                JPanel cardHeader = new JPanel(new BorderLayout());
                cardHeader.setOpaque(false);

                JLabel title = new JLabel("Sent Mail");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 21));

                RoundedButton refresh = new RoundedButton(
                                "REFRESH",
                                new Color(239, 246, 255),
                                new Color(219, 234, 254));
                refresh.setForeground(PRIMARY);
                refresh.setPreferredSize(new Dimension(100, 36));
                refresh.setMaximumSize(new Dimension(100, 36));

                cardHeader.add(title, BorderLayout.WEST);
                cardHeader.add(refresh, BorderLayout.EAST);
                card.add(cardHeader, BorderLayout.NORTH);

                JPanel emailList = new JPanel();
                emailList.setOpaque(true);
                emailList.setBackground(WHITE);
                emailList.setLayout(new BoxLayout(emailList, BoxLayout.Y_AXIS));

                try {
                        List<Email> emails = fetchSentViaPOP3();

                        if (emails == null || emails.isEmpty()) {
                                JPanel empty = createEmptyPanel(
                                                "No sent emails",
                                                "Emails you send will appear here.");
                                emailList.add(empty);
                        } else {
                                for (Email email : emails) {
                                        JPanel emailItem = createSentEmailItem(email);
                                        emailList.add(emailItem);
                                }
                        }

                } catch (Exception e) {
                        JLabel error = new JLabel(
                                        "Cannot load sent emails: " + e.getMessage());
                        error.setForeground(new Color(220, 38, 38));
                        error.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        emailList.add(error);
                        e.printStackTrace();
                }

                JScrollPane scroll = new JScrollPane(emailList);
                scroll.setBorder(null);
                scroll.setBackground(WHITE);
                scroll.getViewport().setBackground(WHITE);
                scroll.getVerticalScrollBar().setUnitIncrement(16);
                card.add(scroll, BorderLayout.CENTER);

                refresh.addActionListener(e -> showSent());

                contentPanel.add(card, BorderLayout.CENTER);
                refreshUI();
        }

        private JPanel createSentEmailItem(Email email) {
                JPanel panel = new JPanel(new BorderLayout(20, 0));
                panel.setBackground(Color.WHITE);
                panel.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                panel.setPreferredSize(new Dimension(600, 86));
                panel.setMinimumSize(new Dimension(0, 86));
                panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));

                JPanel info = new JPanel();
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
                info.setOpaque(false);

                JLabel receiverLabel = new JLabel("To: " + email.getReceiver());
                receiverLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                receiverLabel.setForeground(new Color(15, 23, 42));
                receiverLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                String sub = email.getSubject() == null || email.getSubject().isEmpty()
                                ? "(No subject)"
                                : email.getSubject();
                JLabel subjectLabel = new JLabel(sub);
                subjectLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                subjectLabel.setForeground(new Color(37, 99, 235));
                subjectLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                subjectLabel.setToolTipText(sub);

                String preview = email.getContent() == null
                                ? ""
                                : email.getContent().replace("\n", " ").trim();

                if (preview.length() > 95) {
                        preview = preview.substring(0, 95) + "...";
                }

                JLabel contentLabel = new JLabel(preview);
                contentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                contentLabel.setForeground(new Color(100, 116, 139));
                contentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                if (email.getContent() != null && !email.getContent().isBlank()) {
                        contentLabel.setToolTipText(email.getContent());
                }

                info.add(receiverLabel);
                info.add(Box.createVerticalStrut(2));
                info.add(subjectLabel);
                info.add(Box.createVerticalStrut(2));
                info.add(contentLabel);

                JLabel idLabel = new JLabel(displayMailDate(email));
                idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                idLabel.setForeground(new Color(148, 163, 184));

                panel.add(info, BorderLayout.CENTER);
                panel.add(idLabel, BorderLayout.EAST);

                MouseAdapter adapter = new MouseAdapter() {

                        @Override
                        public void mouseEntered(MouseEvent e) {
                                panel.setBackground(new Color(248, 250, 252));
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                                panel.setBackground(Color.WHITE);
                        }

                        @Override
                        public void mouseClicked(MouseEvent e) {
                                showSentEmailDetail(email);
                        }
                };

                panel.addMouseListener(adapter);
                info.addMouseListener(adapter);
                receiverLabel.addMouseListener(adapter);
                subjectLabel.addMouseListener(adapter);
                contentLabel.addMouseListener(adapter);
                idLabel.addMouseListener(adapter);

                return panel;
        }

        private void showSentEmailDetail(Email email) {

                setPageTitle("Sent Mail");
                contentPanel.removeAll();

                JPanel card = createCard();

                String subjectText = email.getSubject();
                if (subjectText == null || subjectText.trim().isEmpty()) {
                        subjectText = "(No subject)";
                }

                JLabel subject = new JLabel(subjectText);
                subject.setForeground(TEXT);
                subject.setFont(new Font("Segoe UI", Font.BOLD, 22));
                JPanel subjectHeader = new JPanel(new BorderLayout());
                subjectHeader.setOpaque(false);
                subjectHeader.setBorder(new EmptyBorder(0, 0, 14, 0));
                subjectHeader.add(subject, BorderLayout.CENTER);
                card.add(subjectHeader, BorderLayout.NORTH);

                JPanel body = new JPanel();
                body.setOpaque(false);
                body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

                JLabel from = new JLabel("From: " + email.getSender());
                from.setForeground(TEXT_SECONDARY);
                from.setFont(new Font("Segoe UI", Font.BOLD, 13));

                JLabel to = new JLabel("To: " + email.getReceiver());
                to.setForeground(TEXT_SECONDARY);
                to.setFont(new Font("Segoe UI", Font.BOLD, 13));

                body.add(from);
                body.add(Box.createVerticalStrut(5));
                body.add(to);
                body.add(Box.createVerticalStrut(20));

                JTextArea content = new JTextArea(email.getContent());
                content.setEditable(false);
                content.setLineWrap(true);
                content.setWrapStyleWord(true);
                content.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                content.setForeground(TEXT);
                content.setBackground(WHITE);
                content.setBorder(new EmptyBorder(5, 0, 5, 0));

                body.add(content);
                card.add(body, BorderLayout.CENTER);

                RoundedButton back = new RoundedButton(
                                "BACK TO SENT",
                                PRIMARY,
                                PRIMARY_HOVER);
                back.setPreferredSize(new Dimension(150, 40));
                back.addActionListener(e -> showSent());

                card.add(back, BorderLayout.SOUTH);

                contentPanel.add(card, BorderLayout.CENTER);
                refreshUI();
        }

        // =========================================================
        // TRASH
        // =========================================================

        private void showTrash() {
                setPageTitle("Trash");
                contentPanel.removeAll();
                contentPanel.setBorder(new EmptyBorder(8, 12, 16, 12));

                JPanel card = createCard();

                JPanel header = new JPanel(new BorderLayout());
                header.setOpaque(false);
                header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

                JLabel title = new JLabel("Trash");
                title.setFont(new Font("Segoe UI", Font.BOLD, 28));
                title.setForeground(TEXT);

                RoundedButton refresh = new RoundedButton("REFRESH", PRIMARY, Color.WHITE);
                refresh.setPreferredSize(new Dimension(100, 35));
                refresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
                refresh.addActionListener(e -> showTrash());

                header.add(title, BorderLayout.WEST);
                header.add(refresh, BorderLayout.EAST);

                JPanel emailList = new JPanel();
                emailList.setLayout(new BoxLayout(emailList, BoxLayout.Y_AXIS));
                emailList.setBackground(BACKGROUND);

                try {
                        List<Email> emails = emailDAO.getTrash(getUserEmail());

                        if (emails.isEmpty()) {
                                JPanel emptyPanel = new JPanel();
                                emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
                                emptyPanel.setOpaque(false);
                                emptyPanel.add(Box.createVerticalStrut(50));

                                JLabel emptyIcon = new JLabel("Trash is empty");
                                emptyIcon.setFont(new Font("Segoe UI", Font.BOLD, 18));
                                emptyIcon.setForeground(new Color(148, 163, 184));
                                emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
                                emptyPanel.add(emptyIcon);

                                emailList.add(emptyPanel);
                        } else {
                                for (Email email : emails) {
                                        JPanel item = createTrashEmailItem(email);
                                        emailList.add(item);
                                }
                        }

                } catch (Exception e) {
                        e.printStackTrace();
                        JLabel error = new JLabel("Cannot load Trash: " + e.getMessage());
                        error.setForeground(Color.RED);
                        emailList.add(error);
                }

                JScrollPane scrollPane = new JScrollPane(emailList);
                scrollPane.setBorder(null);
                scrollPane.getVerticalScrollBar().setUnitIncrement(16);
                scrollPane.getViewport().setBackground(BACKGROUND);

                card.add(header, BorderLayout.NORTH);
                card.add(scrollPane, BorderLayout.CENTER);
                contentPanel.add(card, BorderLayout.CENTER);

                refreshUI();
                contentPanel.revalidate();
                contentPanel.repaint();
        }

        private JPanel createTrashEmailItem(Email email) {

                JPanel panel = new JPanel(new BorderLayout(15, 0));
                panel.setBackground(Color.WHITE);
                panel.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                panel.setPreferredSize(new Dimension(600, 86));
                panel.setMinimumSize(new Dimension(0, 86));
                panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));

                JPanel info = new JPanel();
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
                info.setOpaque(false);

                JLabel sender = new JLabel("From: " + email.getSender());
                sender.setFont(new Font("Segoe UI", Font.BOLD, 14));
                sender.setForeground(new Color(15, 23, 42));
                sender.setAlignmentX(Component.LEFT_ALIGNMENT);

                String sub = email.getSubject() == null || email.getSubject().isEmpty()
                                ? "(No subject)"
                                : email.getSubject();
                JLabel subject = new JLabel(sub);
                subject.setFont(new Font("Segoe UI", Font.BOLD, 13));
                subject.setForeground(new Color(100, 116, 139));
                subject.setAlignmentX(Component.LEFT_ALIGNMENT);
                subject.setToolTipText(sub);

                String preview = email.getContent() == null
                                ? ""
                                : email.getContent().replace("\n", " ").trim();

                if (preview.length() > 95) {
                        preview = preview.substring(0, 95) + "...";
                }

                JLabel content = new JLabel(preview);
                content.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                content.setForeground(new Color(148, 163, 184));
                content.setAlignmentX(Component.LEFT_ALIGNMENT);
                if (email.getContent() != null && !email.getContent().isBlank()) {
                        content.setToolTipText(email.getContent());
                }

                info.add(sender);
                info.add(Box.createVerticalStrut(2));
                info.add(subject);
                info.add(Box.createVerticalStrut(2));
                info.add(content);

                RoundedButton restore = new RoundedButton(
                                "RESTORE",
                                new Color(22, 163, 74),
                                Color.WHITE);

                restore.addActionListener(e -> {
                        try {
                                boolean success = emailDAO.restoreMail(
                                                email.getId(),
                                                getUserEmail());

                                if (success) {
                                        JOptionPane.showMessageDialog(this, "Email restored.");
                                        showTrash();
                                } else {
                                        JOptionPane.showMessageDialog(this,
                                                        "Cannot restore email.",
                                                        "Error",
                                                        JOptionPane.ERROR_MESSAGE);
                                }
                        } catch (Exception ex) {
                                ex.printStackTrace();
                                JOptionPane.showMessageDialog(this,
                                                "Error: " + ex.getMessage(),
                                                "Database Error",
                                                JOptionPane.ERROR_MESSAGE);
                        }
                });

                panel.add(info, BorderLayout.CENTER);
                JPanel actionsWrapper = new JPanel(new GridBagLayout());
                actionsWrapper.setOpaque(false);
                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                actions.setOpaque(false);
                actions.add(restore);
                JButton permanent = new JButton("Delete forever");
                permanent.addActionListener(e -> {
                        if (JOptionPane.showConfirmDialog(this, "Permanently delete this email?",
                                        "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                                if (emailDAO.permanentlyDelete(email.getId(), getUserEmail()))
                                        showTrash();
                                else
                                        JOptionPane.showMessageDialog(this, "Could not delete email.");
                        }
                });
                actions.add(permanent);
                actionsWrapper.add(actions);
                panel.add(actionsWrapper, BorderLayout.EAST);

                return panel;
        }

        // =========================================================
        private void chooseAvatar() {
                JFileChooser chooser = new JFileChooser();
                if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
                        return;
                File selected = chooser.getSelectedFile();
                int version = ++avatarVersion;
                new javax.swing.SwingWorker<java.awt.image.BufferedImage, Void>() {
                        @Override
                        protected java.awt.image.BufferedImage doInBackground() throws Exception {
                                byte[] upload = Files.readAllBytes(selected.toPath());
                                AvatarClient client = new AvatarClient(username, password);
                                client.upload(upload);
                                byte[] saved = client.download();
                                return saved == null ? null
                                                : javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(saved));
                        }

                        @Override
                        protected void done() {
                                try {
                                        if (version == avatarVersion)
                                                accountAvatar.setImage(get());
                                } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(MainMailGUI.this,
                                                        "Cannot save avatar: " + errorMessage(ex));
                                        loadAvatar();
                                }
                        }
                }.execute();
        }

        private void loadAvatar() {
                int version = avatarVersion;
                new javax.swing.SwingWorker<java.awt.image.BufferedImage, Void>() {
                        @Override
                        protected java.awt.image.BufferedImage doInBackground() throws Exception {
                                byte[] data = new AvatarClient(username, password).download();
                                return data == null ? null
                                                : javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(data));
                        }

                        @Override
                        protected void done() {
                                try {
                                        if (version == avatarVersion)
                                                accountAvatar.setImage(get());
                                } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(MainMailGUI.this,
                                                        "Cannot load avatar: " + errorMessage(ex));
                                }
                        }
                }.execute();
        }

        private String errorMessage(Exception ex) {
                return ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage();
        }

        private void showDrafts() {
                setPageTitle("Drafts");
                contentPanel.removeAll();
                contentPanel.setBorder(new EmptyBorder(8, 12, 16, 12));
                JPanel card = createCard();
                JPanel header = new JPanel(new BorderLayout());
                header.setOpaque(false);
                JLabel title = new JLabel("Drafts");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 23));
                header.add(title, BorderLayout.WEST);
                card.add(header, BorderLayout.NORTH);
                JPanel list = new JPanel();
                list.setOpaque(false);
                list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
                List<ClientStore.Draft> drafts = store.drafts();
                if (drafts.isEmpty()) {
                        list.add(createEmptyPanel("No drafts", "Messages you save will appear here."));
                } else {
                        for (ClientStore.Draft draft : drafts) {
                                JPanel row = new JPanel(new BorderLayout(12, 0));
                                row.setBackground(WHITE);
                                row.setBorder(BorderFactory.createCompoundBorder(
                                                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                                                new EmptyBorder(10, 12, 10, 12)));
                                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
                                JPanel details = new JPanel();
                                details.setOpaque(false);
                                details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
                                JLabel subject = new JLabel(
                                                draft.subject().isBlank() ? "(No subject)" : draft.subject());
                                subject.setFont(new Font("Segoe UI", Font.BOLD, 14));
                                subject.setForeground(TEXT);
                                JLabel recipient = new JLabel(
                                                draft.to().isBlank() ? "Draft message" : "To: " + draft.to());
                                recipient.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                                recipient.setForeground(TEXT_SECONDARY);
                                details.add(subject);
                                details.add(Box.createVerticalStrut(4));
                                details.add(recipient);
                                JButton open = new JButton("Continue");
                                open.addActionListener(e -> showCompose(draft));
                                JButton delete = new JButton("Delete");
                                delete.addActionListener(e -> {
                                        store.deleteDraft(draft.id());
                                        showDrafts();
                                });
                                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                                actions.setOpaque(false);
                                actions.add(open);
                                actions.add(delete);
                                row.add(details, BorderLayout.CENTER);
                                row.add(actions, BorderLayout.EAST);
                                list.add(row);
                        }
                }
                JScrollPane scroll = new JScrollPane(list);
                scroll.setBorder(null);
                scroll.getVerticalScrollBar().setUnitIncrement(16);
                card.add(scroll, BorderLayout.CENTER);
                contentPanel.add(card, BorderLayout.CENTER);
                refreshUI();
        }

        private void showContacts() {
                setPageTitle("Contacts");
                contentPanel.removeAll();
                contentPanel.setBorder(new EmptyBorder(8, 12, 16, 12));
                JPanel root = createCard();
                root.setLayout(new BorderLayout(0, 16));
                JPanel top = new JPanel(new BorderLayout(0, 12));
                top.setOpaque(false);
                JLabel heading = new JLabel("Contacts");
                heading.setFont(new Font("Segoe UI", Font.BOLD, 23));
                heading.setForeground(TEXT);
                top.add(heading, BorderLayout.NORTH);
                JPanel form = new JPanel(new GridLayout(1, 5, 10, 0));
                form.setOpaque(false);
                JTextField email = createTextField();
                JTextField name = createTextField();
                email.setPreferredSize(new Dimension(220, 42));
                name.setPreferredSize(new Dimension(180, 42));
                form.add(createLabel("Email"));
                form.add(email);
                form.add(createLabel("Name"));
                form.add(name);
                JButton add = new JButton("Save contact");
                add.addActionListener(e -> {
                        String address = email.getText().trim();
                        if (!address.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                                JOptionPane.showMessageDialog(this, "Enter a valid email address.");
                                return;
                        }
                        store.saveContact(address, name.getText().trim());
                        showContacts();
                });
                form.add(add);
                top.add(form, BorderLayout.CENTER);
                root.add(top, BorderLayout.NORTH);
                JPanel list = new JPanel();
                list.setOpaque(false);
                list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
                Properties contacts = store.contacts();
                contacts.stringPropertyNames().stream().sorted().forEach(address -> {
                        JPanel row = new JPanel(new BorderLayout());
                        row.setOpaque(true);
                        row.setBackground(WHITE);
                        row.setBorder(BorderFactory.createCompoundBorder(
                                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                                        new EmptyBorder(9, 12, 9, 12)));
                        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
                        row.add(new JLabel(contacts.getProperty(address) + "  <" + address + ">"), BorderLayout.CENTER);
                        JButton compose = new JButton("Write");
                        compose.addActionListener(e -> showCompose(new ClientStore.Draft(
                                        store.newDraft(), address, "", "", "", "", System.currentTimeMillis())));
                        JButton remove = new JButton("Remove");
                        remove.addActionListener(e -> {
                                store.deleteContact(address);
                                showContacts();
                        });
                        JPanel buttons = new JPanel();
                        buttons.add(compose);
                        buttons.add(remove);
                        row.add(buttons, BorderLayout.EAST);
                        list.add(row);
                });
                JScrollPane scroll = new JScrollPane(list);
                scroll.setBorder(null);
                scroll.getVerticalScrollBar().setUnitIncrement(16);
                root.add(scroll, BorderLayout.CENTER);
                contentPanel.add(root, BorderLayout.CENTER);
                refreshUI();
        }

        private JPanel createTopSearchBar() {
                final JPanel searchBar = new JPanel(new BorderLayout(6, 0)) {
                        @Override
                        protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                boolean isFocus = topSearchField != null && topSearchField.isFocusOwner();
                                if (isFocus) {
                                        g2.setColor(Color.WHITE);
                                        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                                        g2.setColor(PRIMARY);
                                        g2.setStroke(new BasicStroke(1.6f));
                                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                                } else {
                                        g2.setColor(new Color(234, 241, 251)); // Gmail light theme search bar
                                                                               // background
                                        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                                        g2.setColor(new Color(220, 226, 235));
                                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
                                }
                                g2.dispose();
                        }
                };
                searchBar.setOpaque(false);
                searchBar.setPreferredSize(new Dimension(680, 44));
                searchBar.setMinimumSize(new Dimension(300, 44));
                searchBar.setBorder(new EmptyBorder(0, 14, 0, 8));

                // Left: Search icon (magnifying glass)
                JComponent searchIcon = new JComponent() {
                        @Override
                        protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(new Color(95, 99, 104));
                                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                                int cx = 10, cy = getHeight() / 2 - 2;
                                g2.drawOval(cx - 6, cy - 6, 12, 12);
                                g2.drawLine(cx + 3, cy + 3, cx + 8, cy + 8);
                                g2.dispose();
                        }
                };
                searchIcon.setPreferredSize(new Dimension(28, 44));
                searchBar.add(searchIcon, BorderLayout.WEST);

                // Center: Text field with Gmail placeholder "Tìm kiếm trong thư"
                topSearchField = new JTextField() {
                        @Override
                        protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                if (getText().isEmpty() && !isFocusOwner()) {
                                        Graphics2D g2 = (Graphics2D) g.create();
                                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                                        RenderingHints.VALUE_ANTIALIAS_ON);
                                        g2.setColor(new Color(110, 115, 122));
                                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                                        FontMetrics fm = g2.getFontMetrics();
                                        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                                        g2.drawString("Tìm kiếm trong thư", 4, y);
                                        g2.dispose();
                                }
                        }
                };
                topSearchField.setOpaque(false);
                topSearchField.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                topSearchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                topSearchField.setForeground(TEXT);

                topSearchField.addFocusListener(new FocusAdapter() {
                        @Override
                        public void focusGained(FocusEvent e) {
                                searchBar.repaint();
                        }

                        @Override
                        public void focusLost(FocusEvent e) {
                                searchBar.repaint();
                        }
                });

                topSearchField.addKeyListener(new KeyAdapter() {
                        @Override
                        public void keyReleased(KeyEvent e) {
                                if (clearSearchButton != null) {
                                        clearSearchButton.setVisible(!topSearchField.getText().isEmpty());
                                }
                                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                                        executeQuickSearch(topSearchField.getText());
                                }
                        }
                });

                searchBar.add(topSearchField, BorderLayout.CENTER);

                // Right actions: Clear button and Gmail Sliders/Filter button
                JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4));
                rightActions.setOpaque(false);

                // Clear button drawn with Graphics2D (no unicode missing glyph bug)
                clearSearchButton = new JButton() {
                        @Override
                        protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                if (getModel().isRollover()) {
                                        g2.setColor(new Color(225, 230, 238));
                                        g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                                }
                                g2.setColor(new Color(95, 99, 104));
                                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                                int pad = 8;
                                g2.drawLine(pad, pad, getWidth() - pad, getHeight() - pad);
                                g2.drawLine(getWidth() - pad, pad, pad, getHeight() - pad);
                                g2.dispose();
                        }
                };
                clearSearchButton.setPreferredSize(new Dimension(28, 28));
                clearSearchButton.setFocusPainted(false);
                clearSearchButton.setBorderPainted(false);
                clearSearchButton.setContentAreaFilled(false);
                clearSearchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                clearSearchButton.setVisible(false);
                clearSearchButton.setToolTipText("Xóa tìm kiếm");
                clearSearchButton.addActionListener(e -> {
                        topSearchField.setText("");
                        clearSearchButton.setVisible(false);
                        showInbox();
                });
                rightActions.add(clearSearchButton);

                // Exact Gmail sliders / tune icon button
                JButton filterButton = new JButton() {
                        @Override
                        protected void paintComponent(Graphics g) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                if (getModel().isRollover() || isAdvancedSearchVisible) {
                                        g2.setColor(new Color(220, 227, 237));
                                        g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                                }
                                g2.setColor(new Color(95, 99, 104));
                                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                                // 3 horizontal sliders
                                // Slider 1 (top): knob at left
                                g2.drawLine(9, 11, 27, 11);
                                g2.fillOval(13, 9, 5, 5);
                                // Slider 2 (middle): knob at right
                                g2.drawLine(9, 18, 27, 18);
                                g2.fillOval(23, 16, 5, 5);
                                // Slider 3 (bottom): knob near center-left
                                g2.drawLine(9, 25, 27, 25);
                                g2.fillOval(17, 23, 5, 5);
                                g2.dispose();
                        }
                };
                filterButton.setPreferredSize(new Dimension(36, 36));
                filterButton.setFocusPainted(false);
                filterButton.setBorderPainted(false);
                filterButton.setContentAreaFilled(false);
                filterButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                filterButton.setToolTipText("Tùy chọn tìm kiếm nâng cao");
                filterButton.addActionListener(e -> toggleAdvancedSearch());
                rightActions.add(filterButton);

                searchBar.add(rightActions, BorderLayout.EAST);
                return searchBar;
        }

        private JPanel createTopAdvancedSearchPanel() {
                JPanel container = new JPanel(new BorderLayout(16, 0));
                container.setOpaque(false);
                container.setBorder(new EmptyBorder(0, 24, 12, 24)); // Matches header horizontal margins

                // WEST spacer matching pageTitle (160px)
                JPanel westSpacer = new JPanel();
                westSpacer.setOpaque(false);
                westSpacer.setPreferredSize(new Dimension(160, 0));
                container.add(westSpacer, BorderLayout.WEST);

                // EAST spacer matching accountPanel (200px)
                JPanel eastSpacer = new JPanel();
                eastSpacer.setOpaque(false);
                eastSpacer.setPreferredSize(new Dimension(200, 0));
                container.add(eastSpacer, BorderLayout.EAST);

                // CENTER card: stretches to exact same width and position as searchBar
                JPanel card = new JPanel(new BorderLayout(0, 8)) {
                        @Override
                        protected void paintComponent(Graphics g) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(Color.WHITE);
                                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                                g2.setColor(BORDER);
                                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                                g2.dispose();
                                super.paintComponent(g);
                        }
                };
                card.setOpaque(false);
                card.setPreferredSize(new Dimension(0, 335));
                card.setBorder(new EmptyBorder(14, 20, 14, 20));

                // Title row
                JPanel titleRow = new JPanel(new BorderLayout());
                titleRow.setOpaque(false);

                JLabel title = new JLabel("Tìm kiếm nâng cao");
                title.setFont(new Font("Segoe UI", Font.BOLD, 16));
                title.setForeground(TEXT);

                // Close button drawn with Graphics2D (no missing glyph box)
                JButton closeBtn = new JButton() {
                        @Override
                        protected void paintComponent(Graphics g) {
                                super.paintComponent(g);
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                if (getModel().isRollover()) {
                                        g2.setColor(new Color(241, 243, 244));
                                        g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                                }
                                g2.setColor(new Color(95, 99, 104));
                                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                                int pad = 8;
                                g2.drawLine(pad, pad, getWidth() - pad, getHeight() - pad);
                                g2.drawLine(getWidth() - pad, pad, pad, getHeight() - pad);
                                g2.dispose();
                        }
                };
                closeBtn.setPreferredSize(new Dimension(28, 28));
                closeBtn.setFocusPainted(false);
                closeBtn.setBorderPainted(false);
                closeBtn.setContentAreaFilled(false);
                closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                closeBtn.setToolTipText("Đóng");
                closeBtn.addActionListener(e -> toggleAdvancedSearch(false));

                titleRow.add(title, BorderLayout.WEST);
                titleRow.add(closeBtn, BorderLayout.EAST);
                card.add(titleRow, BorderLayout.NORTH);

                // Grid form
                JPanel form = new JPanel(new GridBagLayout());
                form.setOpaque(false);
                form.setBorder(new EmptyBorder(6, 0, 10, 0));

                advFromField = createSearchField();
                advToField = createSearchField();
                advSubjectField = createSearchField();
                advBodyField = createSearchField();
                advAfterField = createSearchField();
                advBeforeField = createSearchField();
                advLabelField = createSearchField();

                advFolderCombo = new JComboBox<>(
                                new String[] { "Tất cả thư", "Hộp thư đến", "Đã gửi", "Thùng rác", "Bản nháp" });
                advFolderCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                advFolderCombo.setForeground(TEXT);
                advFolderCombo.setBackground(Color.WHITE);
                advFolderCombo.setPreferredSize(new Dimension(180, 34));

                advAttachmentCombo = new JComboBox<>(
                                new String[] { "Bất kỳ", "Có tệp đính kèm", "Không có tệp đính kèm" });
                advAttachmentCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                advAttachmentCombo.setForeground(TEXT);
                advAttachmentCombo.setBackground(Color.WHITE);
                advAttachmentCombo.setPreferredSize(new Dimension(180, 34));

                KeyAdapter enterSearch = new KeyAdapter() {
                        @Override
                        public void keyPressed(KeyEvent e) {
                                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                                        executeAdvancedSearch();
                                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                                        toggleAdvancedSearch(false);
                                }
                        }
                };
                advFromField.addKeyListener(enterSearch);
                advToField.addKeyListener(enterSearch);
                advSubjectField.addKeyListener(enterSearch);
                advBodyField.addKeyListener(enterSearch);
                advAfterField.addKeyListener(enterSearch);
                advBeforeField.addKeyListener(enterSearch);
                advLabelField.addKeyListener(enterSearch);

                addFormField(form, "Từ", advFromField, 0, 0);
                addFormField(form, "Đến", advToField, 2, 0);

                addFormField(form, "Tiêu đề", advSubjectField, 0, 1);
                addFormField(form, "Có các từ", advBodyField, 2, 1);

                addFormField(form, "Từ ngày", advAfterField, 0, 2);
                addFormField(form, "Đến ngày", advBeforeField, 2, 2);

                addFormField(form, "Thư mục", advFolderCombo, 0, 3);
                addFormField(form, "Đính kèm", advAttachmentCombo, 2, 3);

                addFormField(form, "Nhãn", advLabelField, 0, 4);

                card.add(form, BorderLayout.CENTER);

                // Action buttons row
                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                actions.setOpaque(false);

                JButton resetBtn = new JButton("Đặt lại");
                resetBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                resetBtn.setForeground(TEXT_SECONDARY);
                resetBtn.setFocusPainted(false);
                resetBtn.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(BORDER),
                                new EmptyBorder(7, 16, 7, 16)));
                resetBtn.setBackground(Color.WHITE);
                resetBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                resetBtn.addActionListener(e -> {
                        advFromField.setText("");
                        advToField.setText("");
                        advSubjectField.setText("");
                        advBodyField.setText("");
                        advAfterField.setText("");
                        advBeforeField.setText("");
                        advLabelField.setText("");
                        advFolderCombo.setSelectedIndex(0);
                        advAttachmentCombo.setSelectedIndex(0);
                        topSearchField.setText("");
                        if (clearSearchButton != null)
                                clearSearchButton.setVisible(false);
                });

                RoundedButton searchBtn = new RoundedButton(
                                "Tìm kiếm",
                                PRIMARY,
                                PRIMARY_HOVER);
                searchBtn.setForeground(Color.WHITE);
                searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
                searchBtn.setPreferredSize(new Dimension(110, 36));
                searchBtn.setMaximumSize(new Dimension(110, 36));
                searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                searchBtn.addActionListener(e -> executeAdvancedSearch());

                actions.add(resetBtn);
                actions.add(searchBtn);
                card.add(actions, BorderLayout.SOUTH);

                container.add(card, BorderLayout.CENTER);
                return container;
        }

        private JTextField createSearchField() {
                JTextField field = new JTextField();
                field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                field.setForeground(TEXT);
                field.setBackground(Color.WHITE);
                field.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(218, 220, 224)),
                                new EmptyBorder(6, 10, 6, 10)));
                field.setPreferredSize(new Dimension(180, 34));
                return field;
        }

        private void addFormField(JPanel form, String labelText, Component comp, int gridx, int gridy) {
                GridBagConstraints labelCell = new GridBagConstraints();
                labelCell.gridx = gridx;
                labelCell.gridy = gridy;
                labelCell.anchor = GridBagConstraints.WEST;
                labelCell.insets = new Insets(5, 4, 5, 10);
                JLabel label = new JLabel(labelText);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                label.setForeground(new Color(60, 64, 67));
                form.add(label, labelCell);

                GridBagConstraints inputCell = new GridBagConstraints();
                inputCell.gridx = gridx + 1;
                inputCell.gridy = gridy;
                inputCell.weightx = 1.0;
                inputCell.fill = GridBagConstraints.HORIZONTAL;
                inputCell.insets = new Insets(5, 0, 5, 16);
                form.add(comp, inputCell);
        }

        private void showAdvancedSearch() {
                toggleAdvancedSearch(true);
        }

        private void toggleAdvancedSearch() {
                toggleAdvancedSearch(!isAdvancedSearchVisible);
        }

        private void toggleAdvancedSearch(boolean show) {
                isAdvancedSearchVisible = show;
                if (advancedSearchPanel != null) {
                        advancedSearchPanel.setVisible(show);
                        if (show) {
                                SwingUtilities.invokeLater(() -> {
                                        if (advFromField != null) {
                                                advFromField.requestFocusInWindow();
                                        }
                                });
                        }
                        revalidate();
                        repaint();
                }
        }

        private void executeQuickSearch(String text) {
                if (text == null || text.trim().isEmpty()) {
                        showInbox();
                        return;
                }
                toggleAdvancedSearch(false);
                String q = text.trim();
                performSearch(q, q, q, q, null, null, "", 0, "Tất cả thư", true);
        }

        private void executeAdvancedSearch() {
                String fromText = advFromField.getText().trim();
                String toText = advToField.getText().trim();
                String subjectText = advSubjectField.getText().trim();
                String bodyText = advBodyField.getText().trim();
                String afterText = advAfterField.getText().trim();
                String beforeText = advBeforeField.getText().trim();
                String labelText = advLabelField.getText().trim();
                int attachIdx = advAttachmentCombo.getSelectedIndex();
                String folder = (String) advFolderCombo.getSelectedItem();

                LocalDate start = null, end = null;
                try {
                        if (!afterText.isBlank())
                                start = LocalDate.parse(afterText);
                        if (!beforeText.isBlank())
                                end = LocalDate.parse(beforeText);
                } catch (DateTimeParseException ex) {
                        JOptionPane.showMessageDialog(this, "Vui lòng nhập định dạng ngày YYYY-MM-DD (VD: 2026-10-18).",
                                        "Lỗi định dạng ngày", JOptionPane.WARNING_MESSAGE);
                        return;
                }

                toggleAdvancedSearch(false);

                // Build search bar text representation
                StringBuilder summary = new StringBuilder();
                if (!fromText.isBlank())
                        summary.append("from:").append(fromText).append(" ");
                if (!toText.isBlank())
                        summary.append("to:").append(toText).append(" ");
                if (!subjectText.isBlank())
                        summary.append("subject:\"").append(subjectText).append("\" ");
                if (!bodyText.isBlank())
                        summary.append(bodyText).append(" ");
                if (start != null)
                        summary.append("after:").append(afterText).append(" ");
                if (end != null)
                        summary.append("before:").append(beforeText).append(" ");
                if (!labelText.isBlank())
                        summary.append("label:").append(labelText).append(" ");

                topSearchField.setText(summary.toString().trim());
                if (clearSearchButton != null) {
                        clearSearchButton.setVisible(!topSearchField.getText().isEmpty());
                }

                performSearch(fromText, toText, subjectText, bodyText, start, end, labelText, attachIdx, folder, false);
        }

        private void performSearch(String fromText, String toText, String subjectText, String bodyText,
                        LocalDate start, LocalDate end, String labelText, int attachIdx,
                        String folder, boolean isQuickSearch) {
                setPageTitle("Kết quả tìm kiếm");
                contentPanel.removeAll();
                contentPanel.setBorder(new EmptyBorder(8, 12, 16, 12));

                JPanel card = createCard();

                JPanel cardHeader = new JPanel(new BorderLayout());
                cardHeader.setOpaque(false);

                JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
                titleGroup.setOpaque(false);

                JLabel title = new JLabel("Kết quả tìm kiếm");
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 22));
                titleGroup.add(title);

                RoundedButton backInbox = new RoundedButton(
                                "HỘP THƯ ĐẾN",
                                new Color(239, 246, 255),
                                new Color(219, 234, 254));
                backInbox.setForeground(PRIMARY);
                backInbox.setFont(new Font("Segoe UI", Font.BOLD, 12));
                backInbox.setPreferredSize(new Dimension(130, 38));
                backInbox.setCursor(new Cursor(Cursor.HAND_CURSOR));
                backInbox.addActionListener(e -> {
                        topSearchField.setText("");
                        if (clearSearchButton != null)
                                clearSearchButton.setVisible(false);
                        showInbox();
                });

                cardHeader.add(titleGroup, BorderLayout.WEST);
                cardHeader.add(backInbox, BorderLayout.EAST);
                card.add(cardHeader, BorderLayout.NORTH);

                JPanel resultsList = new JPanel();
                resultsList.setOpaque(true);
                resultsList.setBackground(WHITE);
                resultsList.setLayout(new BoxLayout(resultsList, BoxLayout.Y_AXIS));

                String me = getUserEmail();
                int count = 0;

                boolean includeDrafts = "Tất cả thư".equals(folder) || "All folders".equals(folder)
                                || "Bản nháp".equals(folder) || "Drafts".equals(folder);

                if (includeDrafts) {
                        for (ClientStore.Draft draft : store.drafts()) {
                                if (isQuickSearch) {
                                        String q = fromText;
                                        if (!contains(draft.to() + " " + draft.cc() + " " + draft.bcc(), q)
                                                        && !contains(draft.subject(), q)
                                                        && !contains(draft.body(), q)) {
                                                continue;
                                        }
                                } else {
                                        if (!contains(draft.to() + " " + draft.cc() + " " + draft.bcc(), toText)
                                                        || !contains(draft.subject(), subjectText)
                                                        || !contains(draft.body(), bodyText)) {
                                                continue;
                                        }
                                        LocalDate day = java.time.Instant.ofEpochMilli(draft.updated())
                                                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                                        if ((start != null && day.isBefore(start)) || (end != null && day.isAfter(end)))
                                                continue;
                                        if (!fromText.isBlank() || !labelText.isBlank() || attachIdx == 1)
                                                continue;
                                }

                                JPanel draftRow = new JPanel(new BorderLayout());
                                draftRow.setBackground(WHITE);
                                draftRow.setBorder(BorderFactory.createCompoundBorder(
                                                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                                                new EmptyBorder(10, 12, 10, 12)));
                                draftRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

                                JLabel draftTitle = new JLabel(
                                                draft.subject().isBlank() ? "(No subject)" : draft.subject());
                                draftTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
                                draftTitle.setForeground(TEXT);

                                JLabel draftTo = new JLabel("Bản nháp  ·  "
                                                + (draft.to().isBlank() ? "Không có người nhận" : draft.to()));
                                draftTo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                                draftTo.setForeground(TEXT_SECONDARY);

                                JPanel draftInfo = new JPanel();
                                draftInfo.setOpaque(false);
                                draftInfo.setLayout(new BoxLayout(draftInfo, BoxLayout.Y_AXIS));
                                draftInfo.add(draftTitle);
                                draftInfo.add(Box.createVerticalStrut(4));
                                draftInfo.add(draftTo);

                                draftRow.add(draftInfo, BorderLayout.CENTER);
                                draftRow.setCursor(new Cursor(Cursor.HAND_CURSOR));
                                draftRow.addMouseListener(new MouseAdapter() {
                                        @Override
                                        public void mouseClicked(MouseEvent event) {
                                                showCompose(draft);
                                        }

                                        @Override
                                        public void mouseEntered(MouseEvent event) {
                                                draftRow.setBackground(new Color(248, 250, 252));
                                        }

                                        @Override
                                        public void mouseExited(MouseEvent event) {
                                                draftRow.setBackground(WHITE);
                                        }
                                });
                                resultsList.add(draftRow);
                                count++;
                        }
                }

                boolean isDraftsOnly = "Bản nháp".equals(folder) || "Drafts".equals(folder);
                if (!isDraftsOnly) {
                        boolean isInboxOnly = "Hộp thư đến".equals(folder) || "Inbox".equals(folder);
                        boolean isSentOnly = "Đã gửi".equals(folder) || "Sent".equals(folder);
                        boolean isTrashOnly = "Thùng rác".equals(folder) || "Trash".equals(folder);

                        for (Email mail : emailDAO.getAllEmails()) {
                                boolean incoming = me.equalsIgnoreCase(mail.getReceiver());
                                boolean outgoing = me.equalsIgnoreCase(mail.getSender());
                                if (!incoming && !outgoing)
                                        continue;

                                if (isInboxOnly && (!incoming || mail.isDeleted()))
                                        continue;
                                if (isSentOnly && (!outgoing || mail.isDeleted()))
                                        continue;
                                if (isTrashOnly && (!incoming || !mail.isDeleted()))
                                        continue;

                                if (isQuickSearch) {
                                        String q = fromText;
                                        boolean match = contains(mail.getSender(), q)
                                                        || contains(mail.getReceiver(), q)
                                                        || contains(mail.getSubject(), q)
                                                        || contains(mail.getContent(), q);
                                        if (!match)
                                                continue;
                                } else {
                                        if (!contains(mail.getSender(), fromText)
                                                        || !contains(mail.getReceiver(), toText)
                                                        || !contains(mail.getSubject(), subjectText)
                                                        || !contains(mail.getContent(), bodyText)
                                                        || !contains(store.label(mail.getId()), labelText))
                                                continue;

                                        if (mail.getSentAt() != null && ((start != null
                                                        && mail.getSentAt().toLocalDate().isBefore(start))
                                                        || (end != null && mail.getSentAt().toLocalDate()
                                                                        .isAfter(end))))
                                                continue;
                                        if ((start != null || end != null) && mail.getSentAt() == null)
                                                continue;

                                        boolean hasFile = !new com.mailserver.dao.AttachmentDAO()
                                                        .getAttachmentsMeta(mail.getId()).isEmpty();
                                        if (attachIdx == 1 && !hasFile)
                                                continue;
                                        if (attachIdx == 2 && hasFile)
                                                continue;
                                }

                                JPanel emailRow = createEmailItem(mail);
                                resultsList.add(emailRow);
                                count++;
                        }
                }

                JLabel countBadge = new JLabel(count + " kết quả");
                countBadge.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                countBadge.setForeground(TEXT_SECONDARY);
                titleGroup.add(countBadge);

                if (count == 0) {
                        JPanel empty = createEmptyPanel("Không tìm thấy thư phù hợp",
                                        "Thử thay đổi từ khóa hoặc điều chỉnh các tiêu chí tìm kiếm.");
                        empty.setPreferredSize(new Dimension(600, 180));
                        resultsList.add(empty);
                }

                JScrollPane resultScroll = new JScrollPane(resultsList);
                resultScroll.setBorder(null);
                resultScroll.setBackground(WHITE);
                resultScroll.getViewport().setBackground(WHITE);
                resultScroll.getVerticalScrollBar().setUnitIncrement(16);
                card.add(resultScroll, BorderLayout.CENTER);

                contentPanel.add(card, BorderLayout.CENTER);
                refreshUI();
        }

        private boolean contains(String value, String query) {
                return query.isBlank() || (value != null && value.toLowerCase().contains(query.trim().toLowerCase()));
        }

        private String displayMailDate(Email email) {
                if (email.getSentAt() == null)
                        return "";
                LocalDate date = email.getSentAt().toLocalDate();
                if (date.equals(LocalDate.now())) {
                        return email.getSentAt().format(DateTimeFormatter.ofPattern("h:mm a"));
                }
                DateTimeFormatter format = date.getYear() == LocalDate.now().getYear()
                                ? DateTimeFormatter.ofPattern("MMM d")
                                : DateTimeFormatter.ofPattern("MMM d, yyyy");
                return date.format(format);
        }

        // EMPTY PANEL
        // =========================================================

        private JPanel createEmptyPanel(String titleText, String description) {

                JPanel panel = new JPanel();
                panel.setOpaque(false);
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

                MailLargeIcon icon = new MailLargeIcon();
                icon.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel title = new JLabel(titleText);
                title.setForeground(TEXT);
                title.setFont(new Font("Segoe UI", Font.BOLD, 19));
                title.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel text = new JLabel(description);
                text.setForeground(TEXT_SECONDARY);
                text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                text.setAlignmentX(Component.CENTER_ALIGNMENT);

                panel.add(Box.createVerticalGlue());
                panel.add(icon);
                panel.add(Box.createVerticalStrut(15));
                panel.add(title);
                panel.add(Box.createVerticalStrut(7));
                panel.add(text);
                panel.add(Box.createVerticalGlue());

                return panel;
        }

        // =========================================================
        // CARD
        // =========================================================

        private JPanel createCard() {

                JPanel card = new JPanel(new BorderLayout(0, 12));
                card.setBackground(WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(232, 234, 237)),
                                new EmptyBorder(18, 20, 18, 20)));

                return card;
        }

        // =========================================================
        // LABEL
        // =========================================================

        private JLabel createLabel(String text) {

                JLabel label = new JLabel(text);
                label.setForeground(TEXT);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));

                return label;
        }

        // =========================================================
        // TEXT FIELD
        // =========================================================

        private JTextField createTextField() {

                JTextField field = new JTextField();
                field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                field.setForeground(TEXT);
                field.setBackground(Color.WHITE);
                field.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(218, 220, 224)),
                                new EmptyBorder(10, 12, 10, 12)));
                field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

                return field;
        }

        // =========================================================
        // SMALL BUTTON
        // =========================================================

        private JButton createSmallButton(String text) {

                JButton button = new JButton(text);
                button.setFocusPainted(false);
                button.setBorderPainted(false);
                button.setBackground(new Color(239, 246, 255));
                button.setForeground(PRIMARY);
                button.setFont(new Font("Segoe UI", Font.BOLD, 12));
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));

                return button;
        }

        // =========================================================
        // PAGE TITLE
        // =========================================================

        private void setPageTitle(String title) {
                if (pageTitle != null) {
                        pageTitle.setText(title);
                }
                int active = switch (title) {
                        case "Inbox", "Email Details" -> MailMenuButton.INBOX;
                        case "Starred" -> MailMenuButton.STARRED;
                        case "Compose", "Reply" -> MailMenuButton.COMPOSE;
                        case "Sent", "Sent Mail" -> MailMenuButton.SENT;
                        case "Trash" -> MailMenuButton.TRASH;
                        case "Drafts" -> MailMenuButton.DRAFTS;
                        case "Contacts" -> MailMenuButton.CONTACTS;
                        case "Advanced search" -> MailMenuButton.SEARCH;
                        default -> -1;
                };
                for (MailMenuButton button : navigationButtons)
                        button.setSelectedNav(button.getIconType() == active);
        }

        // =========================================================
        // REFRESH UI
        // =========================================================

        private void refreshUI() {
                styleControls(contentPanel);
                contentPanel.revalidate();
                contentPanel.repaint();
        }

        private void styleControls(java.awt.Container parent) {
                for (Component component : parent.getComponents()) {
                        if (component instanceof JTextField field) {
                                field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                                field.setBackground(Color.WHITE);
                                field.setForeground(TEXT);
                                field.setBorder(BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(BORDER),
                                                new EmptyBorder(9, 11, 9, 11)));
                        } else if (component instanceof JTextArea area) {
                                area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                                area.setForeground(TEXT);
                                area.setBackground(Color.WHITE);
                        } else if (component instanceof JComboBox<?> combo) {
                                combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                                combo.setBackground(Color.WHITE);
                                combo.setForeground(TEXT);
                        } else if (component instanceof JButton button
                                        && !(button instanceof RoundedButton)
                                        && !(button instanceof MailMenuButton)) {
                                String label = button.getText();
                                button.setFocusPainted(false);
                                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                                if ("☆".equals(label) || "★".equals(label)) {
                                        button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 22));
                                        button.setBorderPainted(false);
                                        button.setContentAreaFilled(false);
                                } else {
                                        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                                        button.setForeground(TEXT);
                                        button.setBackground(Color.WHITE);
                                        button.setBorder(BorderFactory.createCompoundBorder(
                                                        BorderFactory.createLineBorder(BORDER),
                                                        new EmptyBorder(7, 12, 7, 12)));
                                }
                        }
                        if (component instanceof java.awt.Container child)
                                styleControls(child);
                }
        }

        // =========================================================
        // LOGOUT
        // =========================================================

        private void logout() {

                int result = JOptionPane.showConfirmDialog(
                                this,
                                "Do you want to logout?",
                                "Logout",
                                JOptionPane.YES_NO_OPTION);

                if (result == JOptionPane.YES_OPTION) {
                        new MailClientGUI().setVisible(true);
                        dispose();
                }
        }

        // =========================================================
        // ATTACHMENTS PANEL
        // =========================================================

        private JPanel createAttachmentsPanel(
                        List<POP3Client.AttachmentMeta> attachments,
                        boolean isMine) {

                JPanel panel = new JPanel();
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.setOpaque(false);
                panel.setAlignmentX(isMine ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
                panel.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));

                for (POP3Client.AttachmentMeta att : attachments) {

                        JPanel row = new JPanel(new BorderLayout(10, 0));
                        row.setBackground(new Color(248, 250, 252));
                        row.setBorder(BorderFactory.createCompoundBorder(
                                        BorderFactory.createLineBorder(BORDER),
                                        new EmptyBorder(9, 12, 9, 12)));
                        row.setPreferredSize(new Dimension(580, 62));
                        row.setMinimumSize(new Dimension(0, 62));
                        row.setMaximumSize(new Dimension(680, 62));
                        row.setAlignmentX(isMine
                                        ? Component.RIGHT_ALIGNMENT
                                        : Component.LEFT_ALIGNMENT);

                        JComponent iconLbl = new AttachmentFileIcon(fileIconColor(att.contentType));
                        iconLbl.setPreferredSize(new Dimension(28, 34));
                        iconLbl.setMinimumSize(new Dimension(28, 34));
                        iconLbl.setMaximumSize(new Dimension(28, 34));

                        JLabel nameLbl = new JLabel(
                                        att.filename + "  (" + att.getReadableSize() + ")");
                        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                        nameLbl.setForeground(TEXT);
                        nameLbl.setPreferredSize(new Dimension(340, 24));

                        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                        left.setOpaque(false);
                        left.add(iconLbl);
                        left.add(nameLbl);

                        RoundedButton downloadBtn = new RoundedButton(
                                        "Download",
                                        PRIMARY,
                                        PRIMARY_HOVER);
                        downloadBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
                        downloadBtn.setIcon(new DownloadGlyph());
                        downloadBtn.setIconTextGap(7);
                        downloadBtn.setPreferredSize(new Dimension(118, 36));
                        downloadBtn.setMinimumSize(new Dimension(118, 36));
                        downloadBtn.setMaximumSize(new Dimension(118, 36));

                        downloadBtn.addActionListener(e -> downloadAttachment(att));

                        row.add(left, BorderLayout.CENTER);
                        row.add(downloadBtn, BorderLayout.EAST);

                        panel.add(row);
                        panel.add(Box.createVerticalStrut(6));
                }

                Dimension panelSize = panel.getPreferredSize();
                panel.setMaximumSize(new Dimension(700, panelSize.height));
                return panel;
        }

        // =========================================================
        // ICON THEO LOẠI FILE
        // =========================================================

        private Color fileIconColor(String contentType) {
                if (contentType == null)
                        return new Color(95, 99, 104);
                if (contentType.contains("pdf"))
                        return new Color(217, 48, 37);
                if (contentType.startsWith("image/"))
                        return new Color(26, 115, 232);
                if (contentType.contains("word") || contentType.contains("document"))
                        return new Color(66, 133, 244);
                if (contentType.contains("excel") || contentType.contains("spreadsheet"))
                        return new Color(24, 128, 56);
                if (contentType.contains("zip") || contentType.contains("rar") || contentType.contains("tar")) {
                        return new Color(241, 143, 1);
                }
                return new Color(95, 99, 104);
        }

        // =========================================================
        // DOWNLOAD ATTACHMENT
        // =========================================================

        private void downloadAttachment(POP3Client.AttachmentMeta att) {

                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Lưu file: " + att.filename);
                chooser.setSelectedFile(new File(att.filename));

                int result = chooser.showSaveDialog(this);
                if (result != JFileChooser.APPROVE_OPTION)
                        return;

                File target = chooser.getSelectedFile();

                new Thread(() -> {

                        try {
                                POP3Client client = new POP3Client(username, password);
                                byte[] data = client.downloadAttachment(att.id);

                                Files.write(target.toPath(), data);

                                SwingUtilities.invokeLater(() -> {
                                        JOptionPane.showMessageDialog(
                                                        this,
                                                        "Đã lưu file:\n" + target.getAbsolutePath(),
                                                        "Download thành công",
                                                        JOptionPane.INFORMATION_MESSAGE);
                                });

                        } catch (Exception ex) {

                                ex.printStackTrace();

                                SwingUtilities.invokeLater(() -> {
                                        JOptionPane.showMessageDialog(
                                                        this,
                                                        "Lỗi tải file:\n" + ex.getMessage(),
                                                        "Download lỗi",
                                                        JOptionPane.ERROR_MESSAGE);
                                });
                        }

                }).start();
        }

        // =========================================================
        // ROUNDED BUTTON
        // =========================================================

        static class RoundedButton extends JButton {

                private final Color normalColor;
                private final Color hoverColor;

                public RoundedButton(String text, Color normalColor, Color hoverColor) {

                        super(text);
                        this.normalColor = normalColor;
                        this.hoverColor = hoverColor;

                        setForeground(Color.WHITE);
                        setFont(new Font("Segoe UI", Font.BOLD, 13));
                        setFocusPainted(false);
                        setBorderPainted(false);
                        setContentAreaFilled(false);
                        setOpaque(false);
                        setBackground(normalColor);
                        setCursor(new Cursor(Cursor.HAND_CURSOR));

                        addMouseListener(new MouseAdapter() {

                                @Override
                                public void mouseEntered(MouseEvent e) {
                                        setBackground(hoverColor);
                                        repaint();
                                }

                                @Override
                                public void mouseExited(MouseEvent e) {
                                        setBackground(normalColor);
                                        repaint();
                                }
                        });
                }

                @Override
                protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(getBackground());
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                        g2.setColor(getForeground());

                        FontMetrics fm = g2.getFontMetrics();
                        int x = (getWidth() - fm.stringWidth(getText())) / 2;
                        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(getText(), x, y);

                        g2.dispose();
                }
        }

        // =========================================================
        // SIDEBAR MENU BUTTON
        // =========================================================

        static class MailMenuButton extends JButton {

                public static final int INBOX = 1;
                public static final int STARRED = 2;
                public static final int COMPOSE = 3;
                public static final int SENT = 4;
                public static final int TRASH = 5;
                public static final int LOGOUT = 6;
                public static final int DRAFTS = 7;
                public static final int SEARCH = 8;
                public static final int CONTACTS = 9;

                private final int iconType;
                private boolean hovered = false;
                private boolean selected = false;

                public MailMenuButton(String text, int iconType) {

                        super(text);
                        this.iconType = iconType;

                        setForeground(TEXT);
                        setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        setHorizontalAlignment(SwingConstants.LEFT);
                        setBorderPainted(false);
                        setFocusPainted(false);
                        setContentAreaFilled(false);
                        setOpaque(false);
                        setPreferredSize(new Dimension(224, iconType == COMPOSE ? 48 : 42));
                        setMaximumSize(new Dimension(Integer.MAX_VALUE, iconType == COMPOSE ? 48 : 42));
                        setCursor(new Cursor(Cursor.HAND_CURSOR));

                        addMouseListener(new MouseAdapter() {

                                @Override
                                public void mouseEntered(MouseEvent e) {
                                        hovered = true;
                                        repaint();
                                }

                                @Override
                                public void mouseExited(MouseEvent e) {
                                        hovered = false;
                                        repaint();
                                }
                        });
                }

                int getIconType() {
                        return iconType;
                }

                void setSelectedNav(boolean selected) {
                        this.selected = selected;
                        setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 14));
                        repaint();
                }

                @Override
                protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);

                        if (iconType == COMPOSE) {
                                g2.setColor(hovered ? new Color(174, 203, 250) : new Color(194, 231, 255));
                                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                        } else if (selected || hovered) {
                                g2.setColor(selected ? new Color(211, 227, 253) : SIDEBAR_HOVER);
                                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                        }

                        drawIcon(g2, iconType, 17, getHeight() / 2);

                        g2.setColor(getForeground());
                        g2.setFont(getFont());

                        FontMetrics fm = g2.getFontMetrics();
                        int textX = 47;
                        int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(getText(), textX, textY);

                        g2.dispose();
                }

                private void drawIcon(Graphics2D g2, int type, int x, int y) {

                        Color iconColor = selected || type == COMPOSE ? PRIMARY : new Color(95, 99, 104);
                        g2.setColor(iconColor);
                        g2.setStroke(new java.awt.BasicStroke(
                                        2.0f,
                                        java.awt.BasicStroke.CAP_ROUND,
                                        java.awt.BasicStroke.JOIN_ROUND));

                        if (type == INBOX) {
                                g2.drawRoundRect(x, y - 7, 18, 14, 3, 3);
                                g2.drawLine(x, y - 6, x + 9, y + 1);
                                g2.drawLine(x + 18, y - 6, x + 9, y + 1);
                        } else if (type == STARRED) {
                                g2.drawOval(x + 3, y - 9, 16, 16);
                                g2.drawLine(x + 11, y - 12, x + 13, y - 9);
                                g2.drawLine(x + 15, y - 8, x + 18, y - 6);
                        } else if (type == COMPOSE) {
                                g2.drawLine(x + 3, y + 7, x + 16, y - 6);
                                g2.drawLine(x + 2, y + 9, x + 7, y + 8);
                                g2.drawLine(x + 2, y + 9, x + 3, y + 4);
                                g2.drawLine(x + 13, y - 9, x + 17, y - 5);
                        } else if (type == SENT) {
                                g2.drawLine(x + 2, y, x + 17, y - 7);
                                g2.drawLine(x + 17, y - 7, x + 13, y + 8);
                                g2.drawLine(x + 13, y + 8, x + 9, y + 3);
                                g2.drawLine(x + 9, y + 3, x + 2, y);
                        } else if (type == TRASH) {
                                g2.drawRoundRect(x + 3, y - 5, 13, 15, 2, 2);
                                g2.drawLine(x + 1, y - 8, x + 18, y - 8);
                                g2.drawLine(x + 7, y - 11, x + 13, y - 11);
                                g2.drawLine(x + 7, y - 2, x + 7, y + 6);
                                g2.drawLine(x + 12, y - 2, x + 12, y + 6);
                        } else if (type == LOGOUT) {
                                g2.drawRoundRect(x + 1, y - 9, 10, 18, 2, 2);
                                g2.drawLine(x + 8, y, x + 18, y);
                                g2.drawLine(x + 14, y - 4, x + 18, y);
                                g2.drawLine(x + 14, y + 4, x + 18, y);
                        } else if (type == SEARCH) {
                                g2.drawOval(x + 2, y - 8, 13, 13);
                                g2.drawLine(x + 14, y + 4, x + 20, y + 10);
                        } else if (type == DRAFTS) {
                                g2.drawRoundRect(x + 3, y - 10, 15, 20, 2, 2);
                                g2.drawLine(x + 6, y - 4, x + 15, y - 4);
                                g2.drawLine(x + 6, y, x + 15, y);
                        } else if (type == CONTACTS) {
                                g2.drawOval(x + 6, y - 10, 9, 9);
                                g2.drawArc(x + 2, y - 1, 18, 14, 0, 180);
                        }
                }
        }

        // =========================================================
        // MAIL LOGO
        // =========================================================

        static class MailLogo extends JComponent {

                public MailLogo() {
                        setPreferredSize(new Dimension(35, 35));
                }

                @Override
                protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);

                        g2.setColor(new Color(59, 130, 246));
                        g2.fillRoundRect(2, 5, 30, 23, 6, 6);

                        g2.setColor(Color.WHITE);
                        g2.setStroke(new java.awt.BasicStroke(
                                        2.2f,
                                        java.awt.BasicStroke.CAP_ROUND,
                                        java.awt.BasicStroke.JOIN_ROUND));
                        g2.drawLine(5, 8, 17, 18);
                        g2.drawLine(17, 18, 29, 8);

                        g2.dispose();
                }
        }

        private static class AttachmentFileIcon extends JComponent {
                private final Color accent;

                AttachmentFileIcon(Color accent) {
                        this.accent = accent;
                        setPreferredSize(new Dimension(28, 34));
                }

                @Override
                protected void paintComponent(Graphics graphics) {
                        Graphics2D g = (Graphics2D) graphics.create();
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(new Color(255, 255, 255));
                        g.fillRoundRect(5, 2, 18, 27, 3, 3);
                        g.setColor(accent);
                        g.setStroke(new java.awt.BasicStroke(1.7f));
                        g.drawRoundRect(5, 2, 18, 27, 3, 3);
                        g.drawLine(9, 13, 19, 13);
                        g.drawLine(9, 17, 19, 17);
                        g.drawLine(9, 21, 16, 21);
                        g.dispose();
                }
        }

        private static class DownloadGlyph implements javax.swing.Icon {
                @Override
                public int getIconWidth() {
                        return 15;
                }

                @Override
                public int getIconHeight() {
                        return 15;
                }

                @Override
                public void paintIcon(Component component, Graphics graphics, int x, int y) {
                        Graphics2D g = (Graphics2D) graphics.create();
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(Color.WHITE);
                        g.setStroke(new java.awt.BasicStroke(1.8f,
                                        java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                        g.drawLine(x + 7, y + 1, x + 7, y + 9);
                        g.drawLine(x + 4, y + 6, x + 7, y + 9);
                        g.drawLine(x + 10, y + 6, x + 7, y + 9);
                        g.drawLine(x + 2, y + 12, x + 12, y + 12);
                        g.dispose();
                }
        }

        // =========================================================
        // USER AVATAR
        // =========================================================

        static class UserAvatar extends JComponent {

                private java.awt.image.BufferedImage image;

                public UserAvatar() {
                        setPreferredSize(new Dimension(38, 38));
                }

                public void setImage(java.awt.image.BufferedImage image) {
                        this.image = image;
                        repaint();
                }

                @Override
                protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);

                        if (image != null) {
                                java.awt.Shape old = g2.getClip();
                                g2.setClip(new java.awt.geom.Ellipse2D.Double(1, 1, 36, 36));
                                g2.drawImage(image, 1, 1, 36, 36, null);
                                g2.setClip(old);
                                g2.dispose();
                                return;
                        }

                        g2.setColor(new Color(59, 130, 246));
                        g2.fillOval(1, 1, 36, 36);

                        g2.setColor(Color.WHITE);
                        g2.fillOval(13, 7, 12, 12);
                        g2.fillRoundRect(9, 20, 20, 12, 8, 8);

                        g2.dispose();
                }
        }

        // =========================================================
        // STATUS DOT
        // =========================================================

        static class StatusDot extends JComponent {

                public StatusDot() {
                        setPreferredSize(new Dimension(10, 10));
                }

                @Override
                protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);

                        g2.setColor(new Color(34, 197, 94));
                        g2.fillOval(1, 1, 8, 8);

                        g2.dispose();
                }
        }

        // =========================================================
        // LARGE MAIL ICON
        // =========================================================

        static class MailLargeIcon extends JComponent {

                public MailLargeIcon() {
                        setPreferredSize(new Dimension(80, 70));
                        setMaximumSize(new Dimension(80, 70));
                }

                @Override
                protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);

                        int x = 10;
                        int y = 12;

                        g2.setColor(new Color(219, 234, 254));
                        g2.fillRoundRect(x, y, 60, 45, 10, 10);

                        g2.setColor(PRIMARY);
                        g2.setStroke(new java.awt.BasicStroke(
                                        2.5f,
                                        java.awt.BasicStroke.CAP_ROUND,
                                        java.awt.BasicStroke.JOIN_ROUND));

                        g2.drawRoundRect(x + 8, y + 10, 44, 28, 5, 5);
                        g2.drawLine(x + 8, y + 11, x + 30, y + 27);
                        g2.drawLine(x + 52, y + 11, x + 30, y + 27);

                        g2.dispose();
                }
        }

        // =========================================================
        // COMPOSE HELPER COMPONENTS
        // =========================================================

        static class VectorCloseButton extends JButton {
                private final int iconPad;
                private final Color normalColor;
                private final Color hoverColor;

                public VectorCloseButton(int size, int pad, Color normalColor, Color hoverColor) {
                        this.iconPad = pad;
                        this.normalColor = normalColor;
                        this.hoverColor = hoverColor;
                        setPreferredSize(new Dimension(size, size));
                        setMinimumSize(new Dimension(size, size));
                        setMaximumSize(new Dimension(size, size));
                        setFocusPainted(false);
                        setBorderPainted(false);
                        setContentAreaFilled(false);
                        setOpaque(false);
                        setCursor(new Cursor(Cursor.HAND_CURSOR));
                }

                @Override
                protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

                        int w = getWidth();
                        int h = getHeight();
                        int side = Math.min(w, h);
                        int cx = w / 2;
                        int cy = h / 2;

                        if (getModel().isRollover()) {
                                int circleSize = Math.max(12, side - 2);
                                g2.setColor(new Color(230, 235, 245));
                                g2.fillOval(cx - circleSize / 2, cy - circleSize / 2, circleSize, circleSize);
                                g2.setColor(hoverColor);
                        } else {
                                g2.setColor(normalColor);
                        }

                        // Always draw a 1:1 square cross centered in the button
                        int crossSize = Math.max(6, side - 2 * iconPad);
                        int half = crossSize / 2;

                        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.drawLine(cx - half, cy - half, cx + half, cy + half);
                        g2.drawLine(cx + half, cy - half, cx - half, cy + half);
                        g2.dispose();
                }
        }

        static class PaperclipIcon implements javax.swing.Icon {
                private final Color color;

                public PaperclipIcon(Color color) {
                        this.color = color;
                }

                @Override
                public int getIconWidth() {
                        return 16;
                }

                @Override
                public int getIconHeight() {
                        return 16;
                }

                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(color != null ? color : new Color(90, 100, 115));
                        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.drawLine(x + 4, y + 5, x + 4, y + 11);
                        g2.drawArc(x + 4, y + 8, 8, 6, 180, 180);
                        g2.drawLine(x + 12, y + 11, x + 12, y + 4);
                        g2.drawArc(x + 6, y + 1, 6, 6, 0, 180);
                        g2.drawLine(x + 6, y + 4, x + 6, y + 9);
                        g2.drawArc(x + 6, y + 7, 4, 4, 180, 180);
                        g2.drawLine(x + 10, y + 9, x + 10, y + 5);
                        g2.dispose();
                }
        }

        static class SaveDraftIcon implements javax.swing.Icon {
                private final Color color;

                public SaveDraftIcon(Color color) {
                        this.color = color;
                }

                @Override
                public int getIconWidth() {
                        return 16;
                }

                @Override
                public int getIconHeight() {
                        return 16;
                }

                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(color != null ? color : new Color(90, 100, 115));
                        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.drawRoundRect(x + 2, y + 1, 12, 13, 2, 2);
                        g2.fillRect(x + 5, y + 2, 6, 4);
                        g2.drawLine(x + 4, y + 9, x + 12, y + 9);
                        g2.drawLine(x + 4, y + 11, x + 10, y + 11);
                        g2.dispose();
                }
        }

        static class PlaceholderTextField extends JTextField {
                private final String placeholder;

                public PlaceholderTextField(String placeholder) {
                        this.placeholder = placeholder;
                        setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        setForeground(TEXT);
                        setBackground(Color.WHITE);
                        setBorder(new EmptyBorder(7, 6, 7, 6));
                        addFocusListener(new FocusAdapter() {
                                @Override
                                public void focusGained(FocusEvent e) {
                                        repaint();
                                }

                                @Override
                                public void focusLost(FocusEvent e) {
                                        repaint();
                                }
                        });
                }

                @Override
                protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (getText().isEmpty() && !isFocusOwner()) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                                g2.setColor(new Color(156, 163, 175));
                                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                                Insets insets = getInsets();
                                FontMetrics fm = g2.getFontMetrics();
                                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                                g2.drawString(placeholder, insets.left + 2, y);
                                g2.dispose();
                        }
                }
        }

        static class PlaceholderTextArea extends JTextArea {
                private final String placeholder;

                public PlaceholderTextArea(String placeholder) {
                        this.placeholder = placeholder;
                        setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        setForeground(TEXT);
                        addFocusListener(new FocusAdapter() {
                                @Override
                                public void focusGained(FocusEvent e) {
                                        repaint();
                                }

                                @Override
                                public void focusLost(FocusEvent e) {
                                        repaint();
                                }
                        });
                }

                @Override
                protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (getText().isEmpty() && !isFocusOwner()) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                                g2.setColor(new Color(156, 163, 175));
                                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                                Insets insets = getInsets();
                                FontMetrics fm = g2.getFontMetrics();
                                g2.drawString(placeholder, insets.left, insets.top + fm.getAscent());
                                g2.dispose();
                        }
                }
        }

        static class SendPillButton extends JButton {
                private final Color normalColor = new Color(11, 87, 208);
                private final Color hoverColor = new Color(24, 90, 188);
                private final Color disabledColor = new Color(147, 197, 253);

                public SendPillButton(String text) {
                        super(text);
                        setForeground(Color.WHITE);
                        setFont(new Font("Segoe UI", Font.BOLD, 13));
                        setFocusPainted(false);
                        setBorderPainted(false);
                        setContentAreaFilled(false);
                        setOpaque(false);
                        setBackground(normalColor);
                        setPreferredSize(new Dimension(105, 36));
                        setCursor(new Cursor(Cursor.HAND_CURSOR));

                        addMouseListener(new MouseAdapter() {
                                @Override
                                public void mouseEntered(MouseEvent e) {
                                        if (isEnabled()) {
                                                setBackground(hoverColor);
                                                repaint();
                                        }
                                }

                                @Override
                                public void mouseExited(MouseEvent e) {
                                        if (isEnabled()) {
                                                setBackground(normalColor);
                                                repaint();
                                        }
                                }
                        });
                }

                @Override
                protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                        g2.setColor(isEnabled() ? getBackground() : disabledColor);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());

                        FontMetrics fm = g2.getFontMetrics(getFont());
                        int iconW = 12;
                        int gap = 8;
                        int totalW = iconW + gap + fm.stringWidth(getText());
                        int startX = (getWidth() - totalW) / 2;

                        // Draw paper airplane icon
                        g2.setColor(Color.WHITE);
                        int iconY = (getHeight() - 12) / 2;
                        int[] px = { startX, startX + iconW, startX, startX + 3 };
                        int[] py = { iconY, iconY + 6, iconY + 12, iconY + 6 };
                        g2.fillPolygon(px, py, 4);

                        // Draw text
                        int textX = startX + iconW + gap;
                        int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.setFont(getFont());
                        g2.drawString(getText(), textX, textY);

                        g2.dispose();
                }
        }

        static class TrashIconButton extends JButton {
                private boolean hover = false;

                public TrashIconButton() {
                        setFocusPainted(false);
                        setBorderPainted(false);
                        setContentAreaFilled(false);
                        setOpaque(false);
                        setPreferredSize(new Dimension(36, 36));
                        setCursor(new Cursor(Cursor.HAND_CURSOR));

                        addMouseListener(new MouseAdapter() {
                                @Override
                                public void mouseEntered(MouseEvent e) {
                                        hover = true;
                                        repaint();
                                }

                                @Override
                                public void mouseExited(MouseEvent e) {
                                        hover = false;
                                        repaint();
                                }
                        });
                }

                @Override
                protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        if (hover) {
                                g2.setColor(new Color(254, 242, 242));
                                g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                        }
                        g2.setColor(hover ? new Color(220, 38, 38) : new Color(100, 116, 139));
                        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        // Trash lid
                        g2.drawLine(cx - 7, cy - 5, cx + 7, cy - 5);
                        g2.drawLine(cx - 3, cy - 7, cx + 3, cy - 7);
                        // Trash body
                        g2.drawRoundRect(cx - 5, cy - 4, 10, 12, 2, 2);
                        // Vertical lines inside body
                        g2.drawLine(cx - 2, cy - 1, cx - 2, cy + 5);
                        g2.drawLine(cx + 2, cy - 1, cx + 2, cy + 5);
                        g2.dispose();
                }
        }

        // =========================================================
        // MAIN
        // =========================================================

        public static void main(String[] args) {

                SwingUtilities.invokeLater(() -> {
                        MainMailGUI gui = new MainMailGUI("thanh", "123456");
                        gui.setVisible(true);
                });
        }
}
