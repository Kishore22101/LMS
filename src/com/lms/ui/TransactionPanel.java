package com.lms.ui;

import com.lms.dao.BookDAO;
import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
import com.lms.model.Book;
import com.lms.model.Member;
import com.lms.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class TransactionPanel extends JPanel {

    private final MainFrame      frame;
    private final BookDAO        bookDAO        = new BookDAO();
    private final MemberDAO      memberDAO      = new MemberDAO();
    private final TransactionDAO txDAO          = new TransactionDAO();

    // ——— Issue tab
    private JComboBox<Member> memberBox;
    private JComboBox<Book>   bookBox;
    private JTextField        dueDateField;

    // ——— Return tab
    private DefaultTableModel issuedModel;
    private JTable            issuedTable;
    private JLabel            finePreviewLbl;

    // ——— History tab
    private DefaultTableModel historyModel;
    private JTable            historyTable;
    private JComboBox<String> filterBox;

    public TransactionPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.CONTENT_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        build();
    }

    // ------------------------------------------------------------------- BUILD

    private void build() {
        JLabel title = new JLabel("Borrowing Management");
        title.setFont(MainFrame.TITLE_FONT);
        title.setForeground(MainFrame.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(MainFrame.HEADER_FONT);
        tabs.setBackground(MainFrame.CONTENT_BG);

        tabs.addTab("  Issue Book  ",  buildIssueTab());
        tabs.addTab("  Return Book  ", buildReturnTab());
        tabs.addTab("  History  ",     buildHistoryTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ============================================================= ISSUE TAB

    private JPanel buildIssueTab() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(MainFrame.CONTENT_BG);

        JPanel card = MainFrame.card(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new MainFrame.ShadowBorder(),
            BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(10, 8, 10, 8);
        gc.fill    = GridBagConstraints.HORIZONTAL;

        // ——— Member selector
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        card.add(formLabel("Select Member *"), gc);
        memberBox = new JComboBox<>();
        memberBox.setFont(MainFrame.BODY_FONT);
        gc.gridx = 1; gc.weightx = 1;
        card.add(memberBox, gc);

        // ——— Book selector
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        card.add(formLabel("Select Book *"), gc);
        bookBox = new JComboBox<>();
        bookBox.setFont(MainFrame.BODY_FONT);
        gc.gridx = 1; gc.weightx = 1;
        card.add(bookBox, gc);

        // ——— Due date
        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        card.add(formLabel("Due Date (yyyy-MM-dd) *"), gc);
        dueDateField = new JTextField(
            LocalDate.now().plusDays(TransactionDAO.LOAN_DAYS).toString());
        dueDateField.setFont(MainFrame.BODY_FONT);
        dueDateField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 235)),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        gc.gridx = 1; gc.weightx = 1;
        card.add(dueDateField, gc);

        // ——— Issue button
        JButton issueBtn = MainFrame.styledButton("Issue Book", MainFrame.SUCCESS_COLOR);
        issueBtn.setPreferredSize(new Dimension(160, 40));
        issueBtn.addActionListener(e -> issueBook());
        gc.gridx = 1; gc.gridy = 3; gc.anchor = GridBagConstraints.EAST;
        card.add(issueBtn, gc);

        // hint
        JLabel hint = new JLabel(
            "<html><i>Fine rate: ₹" + TransactionDAO.FINE_PER_DAY +
            " per day after the due date</i></html>");
        hint.setFont(MainFrame.SMALL_FONT);
        hint.setForeground(MainFrame.TEXT_MUTED);
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.WEST;
        card.add(hint, gc);

        outer.add(card, BorderLayout.NORTH);
        return outer;
    }

    private void issueBook() {
        Member m = (Member) memberBox.getSelectedItem();
        Book   b = (Book)   bookBox.getSelectedItem();
        String d = dueDateField.getText().trim();

        if (m == null || b == null) { warn("Please select both a member and a book."); return; }
        if (d.isEmpty()) { warn("Please enter a due date."); return; }
        if (!d.matches("\\d{4}-\\d{2}-\\d{2}")) {
            warn("Due date must be in yyyy-MM-dd format."); return;
        }
        if (LocalDate.parse(d).isBefore(LocalDate.now())) {
            warn("Due date cannot be in the past."); return;
        }

        boolean ok = txDAO.issueBook(b.getId(), m.getId(), d);
        if (ok) {
            JOptionPane.showMessageDialog(frame,
                "<html>Book <b>" + b.getTitle() + "</b> issued to <b>" + m.getName() +
                "</b>.<br>Due: " + d + "</html>",
                "Book Issued", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } else {
            warn("Could not issue book — no available copies.");
        }
    }

    // ============================================================= RETURN TAB

    private JPanel buildReturnTab() {
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setBackground(MainFrame.CONTENT_BG);

        // table of currently issued books
        String[] cols = {"Txn #", "Book", "Member", "Issue Date", "Due Date", "Days Overdue"};
        issuedModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        issuedTable = new JTable(issuedModel);
        MainFrame.styleTable(issuedTable);
        issuedTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        issuedTable.getColumnModel().getColumn(0).setMaxWidth(55);

        // highlight overdue rows
        issuedTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                int days = v == null ? 0 : Integer.parseInt(v.toString());
                setForeground(days > 0 ? MainFrame.DANGER_COLOR : MainFrame.SUCCESS_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(CENTER);
                setText(days > 0 ? days + " days late" : "On time");
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(issuedTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(228, 232, 245)));
        scroll.getViewport().setBackground(Color.WHITE);

        // bottom action bar
        JPanel actionBar = MainFrame.card(new FlowLayout(FlowLayout.LEFT, 12, 0));
        finePreviewLbl = new JLabel("Select a transaction to see the fine.");
        finePreviewLbl.setFont(MainFrame.BODY_FONT);
        finePreviewLbl.setForeground(MainFrame.TEXT_MUTED);

        JButton returnBtn = MainFrame.styledButton("Return Selected Book", MainFrame.ACCENT);
        returnBtn.addActionListener(e -> returnBook());

        // update fine preview on row selection
        issuedTable.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) updateFinePreview();
        });

        actionBar.add(returnBtn);
        actionBar.add(finePreviewLbl);
        actionBar.setBorder(BorderFactory.createCompoundBorder(
            new MainFrame.ShadowBorder(),
            BorderFactory.createEmptyBorder(10, 18, 10, 18)));

        outer.add(scroll,    BorderLayout.CENTER);
        outer.add(actionBar, BorderLayout.SOUTH);
        return outer;
    }

    private void updateFinePreview() {
        int row = issuedTable.getSelectedRow();
        if (row < 0) { finePreviewLbl.setText("Select a transaction to see the fine."); return; }
        int txnId = (int) issuedModel.getValueAt(row, 0);
        Transaction t = txDAO.getById(txnId);
        if (t == null) return;
        double fine = txDAO.calculateFine(t.getDueDate(), LocalDate.now().toString());
        if (fine > 0) {
            finePreviewLbl.setText(String.format(
                "  ⚠  Late fee applicable: ₹%.2f", fine));
            finePreviewLbl.setForeground(MainFrame.DANGER_COLOR);
        } else {
            finePreviewLbl.setText("  ✔  No late fee.");
            finePreviewLbl.setForeground(MainFrame.SUCCESS_COLOR);
        }
    }

    private void returnBook() {
        int row = issuedTable.getSelectedRow();
        if (row < 0) { warn("Please select a transaction to return."); return; }
        int txnId = (int) issuedModel.getValueAt(row, 0);
        Transaction t = txDAO.getById(txnId);
        if (t == null) { warn("Transaction not found."); return; }

        double fine = txDAO.calculateFine(t.getDueDate(), LocalDate.now().toString());
        String msg = String.format(
            "<html>Return <b>%s</b>?<br>Member: %s<br>Due: %s<br><br>" +
            "<b>Late Fine: ₹%.2f</b></html>",
            t.getBookTitle(), t.getMemberName(), t.getDueDate(), fine);

        int confirm = JOptionPane.showConfirmDialog(frame, msg,
            "Confirm Return", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (txDAO.returnBook(txnId)) {
            JOptionPane.showMessageDialog(frame,
                String.format("Book returned successfully. Fine collected: ₹%.2f", fine),
                "Returned", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } else {
            warn("Return failed — please try again.");
        }
    }

    // ============================================================= HISTORY TAB

    private JPanel buildHistoryTab() {
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setBackground(MainFrame.CONTENT_BG);

        // filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setOpaque(false);
        filterBox = new JComboBox<>(new String[]{"All", "Issued", "Returned"});
        filterBox.setFont(MainFrame.BODY_FONT);
        filterBox.addActionListener(e -> refreshHistory());
        JButton refreshBtn = MainFrame.styledButton("⟳  Refresh", MainFrame.ACCENT);
        refreshBtn.addActionListener(e -> refreshHistory());
        filterBar.add(new JLabel("  Filter: "));
        filterBar.add(filterBox);
        filterBar.add(Box.createHorizontalStrut(10));
        filterBar.add(refreshBtn);

        // table
        String[] cols = {"#", "Book", "Member", "Issued", "Due", "Returned", "Fine (₹)", "Status"};
        historyModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(historyModel);
        MainFrame.styleTable(historyTable);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(45);
        historyTable.getColumnModel().getColumn(7).setMaxWidth(90);
        historyTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = v == null ? "" : v.toString();
                setForeground("ISSUED".equals(s) ? MainFrame.WARNING_COLOR : MainFrame.SUCCESS_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(CENTER);
                return this;
            }
        });
        // right-align fine column
        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        historyTable.getColumnModel().getColumn(6).setCellRenderer(rightAlign);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(228, 232, 245)));
        scroll.getViewport().setBackground(Color.WHITE);

        outer.add(filterBar, BorderLayout.NORTH);
        outer.add(scroll,    BorderLayout.CENTER);
        return outer;
    }

    private void refreshHistory() {
        String filter = filterBox == null ? "All" : (String) filterBox.getSelectedItem();
        List<Transaction> list;
        switch (filter) {
            case "Issued":   list = txDAO.getIssuedTransactions();   break;
            case "Returned": list = txDAO.getReturnedTransactions(); break;
            default:         list = txDAO.getAllTransactions();      break;
        }
        historyModel.setRowCount(0);
        for (Transaction t : list) {
            historyModel.addRow(new Object[]{
                t.getId(), t.getBookTitle(), t.getMemberName(),
                t.getIssueDate(), t.getDueDate(),
                t.getReturnDate() != null ? t.getReturnDate() : "—",
                String.format("%.2f", t.getFineAmount()),
                t.getStatus()
            });
        }
    }

    // ----------------------------------------------------------------- REFRESH

    public void refresh() {
        // reload dropdowns
        memberBox.removeAllItems();
        for (Member m : memberDAO.getActiveMembers()) memberBox.addItem(m);

        bookBox.removeAllItems();
        for (Book b : bookDAO.getAvailableBooks()) bookBox.addItem(b);

        // reset due date
        dueDateField.setText(
            LocalDate.now().plusDays(TransactionDAO.LOAN_DAYS).toString());

        // reload issued table
        issuedModel.setRowCount(0);
        for (Transaction t : txDAO.getIssuedTransactions()) {
            long overdue = java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.parse(t.getDueDate()), LocalDate.now());
            issuedModel.addRow(new Object[]{
                t.getId(), t.getBookTitle(), t.getMemberName(),
                t.getIssueDate(), t.getDueDate(), Math.max(0, overdue)
            });
        }
        finePreviewLbl.setText("Select a transaction to see the fine.");
        finePreviewLbl.setForeground(MainFrame.TEXT_MUTED);

        refreshHistory();
    }

    // ---------------------------------------------------------------- HELPERS

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(MainFrame.BODY_FONT);
        l.setForeground(MainFrame.TEXT_MUTED);
        return l;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(frame, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
}
