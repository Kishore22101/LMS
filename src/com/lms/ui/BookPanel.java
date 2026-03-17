package com.lms.ui;

import com.lms.dao.BookDAO;
import com.lms.model.Book;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookPanel extends JPanel {

    private static final String[] CATEGORIES = {
        "Fiction", "Non-Fiction", "Science", "Technology",
        "History", "Biography", "Self-Help", "Other"
    };

    private final MainFrame frame;
    private final BookDAO   bookDAO = new BookDAO();

    private DefaultTableModel tableModel;
    private JTable            table;
    private JTextField        searchField;

    public BookPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.CONTENT_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        build();
    }

    // ------------------------------------------------------------------- BUILD

    private void build() {
        // — page title
        JLabel title = new JLabel("Book Inventory");
        title.setFont(MainFrame.TITLE_FONT);
        title.setForeground(MainFrame.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        // — main card
        JPanel card = MainFrame.card(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createCompoundBorder(
            new MainFrame.ShadowBorder(),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        card.add(buildToolbar(), BorderLayout.NORTH);
        card.add(buildTable(),   BorderLayout.CENTER);
        card.add(buildButtons(), BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);

        searchField = new JTextField();
        searchField.setFont(MainFrame.BODY_FONT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 235)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        searchField.putClientProperty("JTextField.placeholderText", "Search by title, author, ISBN or category…");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { search(); }
            public void removeUpdate(DocumentEvent e)  { search(); }
            public void changedUpdate(DocumentEvent e) { search(); }
        });

        JButton addBtn = MainFrame.styledButton("+ Add Book", MainFrame.SUCCESS_COLOR);
        addBtn.addActionListener(e -> openDialog(null));

        bar.add(new JLabel("  \uD83D\uDD0D  "), BorderLayout.WEST);
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(addBtn,      BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buildTable() {
        String[] cols = {"ID", "Title", "Author", "ISBN", "Category", "Total", "Available"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainFrame.styleTable(table);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // column widths
        int[] widths = {40, 260, 160, 110, 100, 55, 75};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // colour "Available" column green/red
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                int val = v == null ? 0 : Integer.parseInt(v.toString());
                setForeground(val > 0 ? MainFrame.SUCCESS_COLOR : MainFrame.DANGER_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(CENTER);
                return this;
            }
        });
        // center numeric columns
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(228, 232, 245)));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private JPanel buildButtons() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);

        JButton editBtn   = MainFrame.styledButton("✎  Edit",   MainFrame.ACCENT);
        JButton deleteBtn = MainFrame.styledButton("✕  Delete", MainFrame.DANGER_COLOR);

        editBtn.addActionListener(e -> {
            Book b = selectedBook();
            if (b != null) openDialog(b);
            else warn("Please select a book to edit.");
        });
        deleteBtn.addActionListener(e -> {
            Book b = selectedBook();
            if (b == null) { warn("Please select a book to delete."); return; }
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Delete \"" + b.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                if (bookDAO.deleteBook(b.getId())) refresh();
                else warn("Cannot delete — the book may have active loan records.");
            }
        });

        row.add(editBtn);
        row.add(deleteBtn);
        return row;
    }

    // --------------------------------------------------------------- DIALOG

    private void openDialog(Book book) {
        boolean isEdit = (book != null);
        JDialog dlg = new JDialog(frame, isEdit ? "Edit Book" : "Add Book", true);
        dlg.setSize(420, 360);
        dlg.setLocationRelativeTo(frame);
        dlg.setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        JTextField titleF    = field(isEdit ? book.getTitle()    : "");
        JTextField authorF   = field(isEdit ? book.getAuthor()   : "");
        JTextField isbnF     = field(isEdit ? book.getIsbn()     : "");
        JComboBox<String> catBox = new JComboBox<>(CATEGORIES);
        if (isEdit && book.getCategory() != null)
            catBox.setSelectedItem(book.getCategory());
        catBox.setFont(MainFrame.BODY_FONT);
        SpinnerNumberModel spinModel = new SpinnerNumberModel(
            isEdit ? book.getTotalCopies() : 1, 1, 999, 1);
        JSpinner copiesSpinner = new JSpinner(spinModel);
        copiesSpinner.setFont(MainFrame.BODY_FONT);

        addRow(form, gc, 0, "Title *",    titleF);
        addRow(form, gc, 1, "Author *",   authorF);
        addRow(form, gc, 2, "ISBN",       isbnF);
        addRow(form, gc, 3, "Category",   catBox);
        addRow(form, gc, 4, "Total Copies", copiesSpinner);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(Color.WHITE);
        JButton save   = MainFrame.styledButton("Save",   MainFrame.SUCCESS_COLOR);
        JButton cancel = MainFrame.styledButton("Cancel", MainFrame.TEXT_MUTED);
        btns.add(cancel);
        btns.add(save);

        save.addActionListener(e -> {
            String t = titleF.getText().trim();
            String a = authorF.getText().trim();
            if (t.isEmpty() || a.isEmpty()) { warn("Title and Author are required."); return; }
            Book b = isEdit ? new Book(book.getId(), t, a, isbnF.getText().trim(),
                                       (String) catBox.getSelectedItem(),
                                       (Integer) spinModel.getValue(),
                                       book.getAvailableCopies())
                            : new Book(0, t, a, isbnF.getText().trim(),
                                       (String) catBox.getSelectedItem(),
                                       (Integer) spinModel.getValue(), 0);
            boolean ok = isEdit ? bookDAO.updateBook(b) : bookDAO.addBook(b);
            if (ok) { dlg.dispose(); refresh(); }
            else warn("Save failed — duplicate ISBN or database error.");
        });
        cancel.addActionListener(e -> dlg.dispose());

        dlg.setLayout(new BorderLayout());
        dlg.add(form,  BorderLayout.CENTER);
        dlg.add(btns,  BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(save);
        dlg.setVisible(true);
    }

    // ----------------------------------------------------------------- REFRESH

    public void refresh() {
        String q = searchField == null ? "" : searchField.getText().trim();
        List<Book> books = q.isEmpty() ? bookDAO.getAllBooks() : bookDAO.searchBooks(q);
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(),
                b.getIsbn(), b.getCategory(),
                b.getTotalCopies(), b.getAvailableCopies()
            });
        }
    }

    // ----------------------------------------------------------------- HELPERS

    private void search() { refresh(); }

    private Book selectedBook() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        return bookDAO.getBookById(id);
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(frame, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private JTextField field(String text) {
        JTextField f = new JTextField(text);
        f.setFont(MainFrame.BODY_FONT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 235)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String lbl, JComponent comp) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        JLabel l = new JLabel(lbl);
        l.setFont(MainFrame.BODY_FONT);
        l.setForeground(MainFrame.TEXT_MUTED);
        p.add(l, gc);
        gc.gridx = 1; gc.weightx = 1;
        p.add(comp, gc);
    }
}
