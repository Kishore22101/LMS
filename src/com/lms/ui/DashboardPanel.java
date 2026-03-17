package com.lms.ui;

import com.lms.dao.BookDAO;
import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
import com.lms.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final MainFrame frame;
    private final BookDAO        bookDAO        = new BookDAO();
    private final MemberDAO      memberDAO      = new MemberDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // stat card labels (updated on refresh)
    private JLabel lblBooks, lblMembers, lblActive, lblOverdue;

    // recent-transactions table
    private DefaultTableModel tableModel;
    private JTable            table;

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.CONTENT_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        build();
    }

    // ------------------------------------------------------------------ BUILD

    private void build() {
        // — page title
        JLabel title = new JLabel("Dashboard");
        title.setFont(MainFrame.TITLE_FONT);
        title.setForeground(MainFrame.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        add(title, BorderLayout.NORTH);

        // — centre column
        JPanel centre = new JPanel();
        centre.setOpaque(false);
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));

        centre.add(buildStatRow());
        centre.add(Box.createVerticalStrut(22));
        centre.add(buildRecentTable());

        add(centre, BorderLayout.CENTER);
    }

    // --------------------------------------------------------------- STAT ROW

    private JPanel buildStatRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        lblBooks   = new JLabel("0");
        lblMembers = new JLabel("0");
        lblActive  = new JLabel("0");
        lblOverdue = new JLabel("0");

        row.add(statCard("Total Books",    lblBooks,   MainFrame.ACCENT));
        row.add(statCard("Total Members",  lblMembers, MainFrame.SUCCESS_COLOR));
        row.add(statCard("Active Loans",   lblActive,  MainFrame.WARNING_COLOR));
        row.add(statCard("Overdue",        lblOverdue, MainFrame.DANGER_COLOR));

        return row;
    }

    private JPanel statCard(String label, JLabel valueLbl, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(MainFrame.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            new MainFrame.ShadowBorder(),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        // top accent bar
        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(0, 5));
        card.add(bar, BorderLayout.NORTH);

        // value
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLbl.setForeground(accent);
        valueLbl.setHorizontalAlignment(SwingConstants.CENTER);

        // label
        JLabel nameLbl = new JLabel(label, SwingConstants.CENTER);
        nameLbl.setFont(MainFrame.BODY_FONT);
        nameLbl.setForeground(MainFrame.TEXT_MUTED);

        JPanel body = new JPanel(new GridLayout(2, 1, 0, 4));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        body.add(valueLbl);
        body.add(nameLbl);
        card.add(body, BorderLayout.CENTER);

        return card;
    }

    // ----------------------------------------------------------- RECENT TABLE

    private JPanel buildRecentTable() {
        JPanel card = MainFrame.card(new BorderLayout(0, 10));

        JLabel hdr = new JLabel("Recent Transactions");
        hdr.setFont(MainFrame.HEADER_FONT);
        hdr.setForeground(MainFrame.TEXT_DARK);
        hdr.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        card.add(hdr, BorderLayout.NORTH);

        String[] cols = {"#", "Book", "Member", "Issue Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainFrame.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(5).setMaxWidth(100);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(228, 232, 245)));
        scroll.getViewport().setBackground(MainFrame.CARD_BG);
        card.add(scroll, BorderLayout.CENTER);

        // "View all" link
        JButton viewAll = new JButton("View All Transactions →");
        viewAll.setFont(MainFrame.SMALL_FONT);
        viewAll.setForeground(MainFrame.ACCENT);
        viewAll.setBorderPainted(false);
        viewAll.setContentAreaFilled(false);
        viewAll.setFocusPainted(false);
        viewAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAll.addActionListener(e -> frame.showPanel("TRANSACTIONS"));
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(viewAll);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    // ----------------------------------------------------------------- REFRESH

    public void refresh() {
        lblBooks.setText(String.valueOf(bookDAO.getTotalCount()));
        lblMembers.setText(String.valueOf(memberDAO.getTotalCount()));
        lblActive.setText(String.valueOf(transactionDAO.getActiveIssueCount()));
        lblOverdue.setText(String.valueOf(transactionDAO.getOverdueCount()));

        // load last 20 transactions
        tableModel.setRowCount(0);
        List<Transaction> list = transactionDAO.getAllTransactions();
        int limit = Math.min(list.size(), 20);
        for (int i = 0; i < limit; i++) {
            Transaction t = list.get(i);
            tableModel.addRow(new Object[]{
                t.getId(), t.getBookTitle(), t.getMemberName(),
                t.getIssueDate(), t.getDueDate(), t.getStatus()
            });
        }
    }

    // --------------------------------------------------------- STATUS RENDERER

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
            String v = val == null ? "" : val.toString();
            if ("ISSUED".equals(v)) {
                setForeground(MainFrame.WARNING_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
            } else if ("RETURNED".equals(v)) {
                setForeground(MainFrame.SUCCESS_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
            } else {
                setForeground(MainFrame.DANGER_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
            }
            setHorizontalAlignment(CENTER);
            return this;
        }
    }
}
