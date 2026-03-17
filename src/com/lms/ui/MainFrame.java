package com.lms.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    // ------------------------------------------------------------ THEME COLOURS
    public static final Color SIDEBAR_BG       = new Color(22, 33, 62);
    public static final Color SIDEBAR_HOVER    = new Color(35, 50, 90);
    public static final Color SIDEBAR_ACTIVE   = new Color(52, 100, 180);
    public static final Color ACCENT           = new Color(52, 152, 219);
    public static final Color CONTENT_BG       = new Color(242, 245, 251);
    public static final Color CARD_BG          = Color.WHITE;
    public static final Color TEXT_DARK        = new Color(30, 39, 73);
    public static final Color TEXT_MUTED       = new Color(120, 130, 155);
    public static final Color SUCCESS_COLOR    = new Color(39, 174, 96);
    public static final Color WARNING_COLOR    = new Color(230, 126, 34);
    public static final Color DANGER_COLOR     = new Color(192, 57, 43);
    public static final Color HEADER_LINE      = new Color(220, 225, 235);

    // -------------------------------------------------------------- THEME FONTS
    public static final Font TITLE_FONT   = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font HEADER_FONT  = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SMALL_FONT   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font BUTTON_FONT  = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font NAV_FONT     = new Font("Segoe UI", Font.BOLD, 13);

    // --------------------------------------------------------------- CARD NAMES
    private static final String[] PANEL_NAMES  = {"DASHBOARD", "BOOKS", "MEMBERS", "TRANSACTIONS"};
    private static final String[] NAV_LABELS   = {"  Dashboard", "  Books", "  Members", "  Borrowing"};
    private static final String[] NAV_ICONS    = {"\u2302", "\u25A6", "\u25A1\u25A0", "\u21C4"};

    private CardLayout cardLayout;
    private JPanel     contentPanel;
    private JButton[]  navButtons;

    private DashboardPanel   dashboardPanel;
    private BookPanel        bookPanel;
    private MemberPanel      memberPanel;
    private TransactionPanel transactionPanel;

    public MainFrame() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(CONTENT_BG);

        dashboardPanel   = new DashboardPanel(this);
        bookPanel        = new BookPanel(this);
        memberPanel      = new MemberPanel(this);
        transactionPanel = new TransactionPanel(this);

        contentPanel.add(dashboardPanel,   "DASHBOARD");
        contentPanel.add(bookPanel,        "BOOKS");
        contentPanel.add(memberPanel,      "MEMBERS");
        contentPanel.add(transactionPanel, "TRANSACTIONS");

        add(contentPanel, BorderLayout.CENTER);
        showPanel("DASHBOARD");
    }

    // -------------------------------------------------------------- SIDEBAR BUILD

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));

        // — logo block
        JPanel logo = new JPanel();
        logo.setOpaque(false);
        logo.setLayout(new BoxLayout(logo, BoxLayout.Y_AXIS));
        logo.setBorder(BorderFactory.createEmptyBorder(28, 20, 22, 20));
        logo.setMaximumSize(new Dimension(220, 120));

        JLabel iconLbl = new JLabel("\uD83D\uDCDA");           // 📚
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel("Library Manager");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel("Management System");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLbl.setForeground(new Color(160, 180, 220));
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        logo.add(iconLbl);
        logo.add(Box.createVerticalStrut(6));
        logo.add(titleLbl);
        logo.add(subLbl);
        sidebar.add(logo);

        // — thin separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(50, 65, 105));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(14));

        // — nav buttons
        navButtons = new JButton[PANEL_NAMES.length];
        for (int i = 0; i < PANEL_NAMES.length; i++) {
            JButton btn = buildNavButton(NAV_ICONS[i] + NAV_LABELS[i], PANEL_NAMES[i]);
            navButtons[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(3));
        }

        sidebar.add(Box.createVerticalGlue());

        // — footer
        JLabel ver = new JLabel("  v1.0  \u2022  SQLite");
        ver.setFont(SMALL_FONT);
        ver.setForeground(new Color(100, 120, 165));
        ver.setBorder(BorderFactory.createEmptyBorder(0, 15, 16, 0));
        sidebar.add(ver);

        return sidebar;
    }

    private JButton buildNavButton(String text, String panelName) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getBackground();
                if (bg.equals(SIDEBAR_ACTIVE)) {
                    g2.setColor(SIDEBAR_ACTIVE);
                } else if (getModel().isRollover()) {
                    g2.setColor(SIDEBAR_HOVER);
                } else {
                    g2.setColor(SIDEBAR_BG);
                }
                g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(NAV_FONT);
        btn.setForeground(new Color(185, 205, 240));
        btn.setBackground(SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(220, 46));
        btn.setPreferredSize(new Dimension(220, 46));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showPanel(panelName));
        return btn;
    }

    // ---------------------------------------------------------------- NAVIGATION

    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
        for (int i = 0; i < PANEL_NAMES.length; i++) {
            boolean active = PANEL_NAMES[i].equals(name);
            navButtons[i].setBackground(active ? SIDEBAR_ACTIVE : SIDEBAR_BG);
            navButtons[i].setForeground(active ? Color.WHITE : new Color(185, 205, 240));
        }
        switch (name) {
            case "DASHBOARD":    dashboardPanel.refresh();   break;
            case "BOOKS":        bookPanel.refresh();        break;
            case "MEMBERS":      memberPanel.refresh();      break;
            case "TRANSACTIONS": transactionPanel.refresh(); break;
        }
    }

    // ---------------------------------------------------------- SHARED HELPERS

    /** Flat rounded button with a solid colour background. */
    public static JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed()  ? bg.darker()
                        : getModel().isRollover() ? bg.brighter()
                        : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(BUTTON_FONT);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Insets in = btn.getInsets();
        btn.setPreferredSize(new Dimension(
            btn.getFontMetrics(BUTTON_FONT).stringWidth(text) + 36,
            34));
        return btn;
    }

    /** Apply consistent styling to every JTable. */
    public static void styleTable(JTable tbl) {
        tbl.setFont(BODY_FONT);
        tbl.setRowHeight(30);
        tbl.setShowVerticalLines(false);
        tbl.setGridColor(new Color(230, 235, 245));
        tbl.setSelectionBackground(new Color(52, 152, 219, 60));
        tbl.setSelectionForeground(TEXT_DARK);
        tbl.setIntercellSpacing(new Dimension(10, 1));
        tbl.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tbl.getTableHeader().setBackground(new Color(235, 240, 252));
        tbl.getTableHeader().setForeground(TEXT_DARK);
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tbl.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, HEADER_LINE));
    }

    /** Panel-level card (white, rounded-shadow look). */
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            new ShadowBorder(),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return p;
    }

    /** Lightweight drop-shadow border. */
    public static class ShadowBorder extends AbstractBorder {
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(200, 210, 230, 80));
            g2.fillRoundRect(x + 2, y + 2, w - 3, h - 3, 12, 12);
            g2.setColor(new Color(215, 220, 235));
            g2.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(4, 4, 6, 6); }
    }
}
