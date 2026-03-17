package com.lms.ui;

import com.lms.dao.MemberDAO;
import com.lms.model.Member;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MemberPanel extends JPanel {

    private final MainFrame frame;
    private final MemberDAO memberDAO = new MemberDAO();

    private DefaultTableModel tableModel;
    private JTable            table;
    private JTextField        searchField;

    public MemberPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.CONTENT_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        build();
    }

    // ------------------------------------------------------------------- BUILD

    private void build() {
        JLabel title = new JLabel("Members");
        title.setFont(MainFrame.TITLE_FONT);
        title.setForeground(MainFrame.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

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
        searchField.putClientProperty("JTextField.placeholderText",
            "Search by name, email or phone…");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { search(); }
            public void removeUpdate(DocumentEvent e)  { search(); }
            public void changedUpdate(DocumentEvent e) { search(); }
        });

        JButton addBtn = MainFrame.styledButton("+ Add Member", MainFrame.SUCCESS_COLOR);
        addBtn.addActionListener(e -> openDialog(null));

        bar.add(new JLabel("  \uD83D\uDD0D  "), BorderLayout.WEST);
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(addBtn,      BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buildTable() {
        String[] cols = {"ID", "Name", "Email", "Phone", "Joined", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainFrame.styleTable(table);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] widths = {40, 180, 200, 120, 110, 80};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // colour Status column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = v == null ? "" : v.toString();
                setForeground("ACTIVE".equals(s) ? MainFrame.SUCCESS_COLOR : MainFrame.DANGER_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(CENTER);
                return this;
            }
        });
        // centre ID
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);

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
            Member m = selectedMember();
            if (m != null) openDialog(m);
            else warn("Please select a member to edit.");
        });
        deleteBtn.addActionListener(e -> {
            Member m = selectedMember();
            if (m == null) { warn("Please select a member to delete."); return; }
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Delete member \"" + m.getName() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                if (memberDAO.deleteMember(m.getId())) refresh();
                else warn("Cannot delete — the member may have active loan records.");
            }
        });

        row.add(editBtn);
        row.add(deleteBtn);
        return row;
    }

    // --------------------------------------------------------------- DIALOG

    private void openDialog(Member member) {
        boolean isEdit = (member != null);
        JDialog dlg = new JDialog(frame, isEdit ? "Edit Member" : "Add Member", true);
        dlg.setSize(400, 320);
        dlg.setLocationRelativeTo(frame);
        dlg.setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        JTextField nameF  = field(isEdit ? member.getName()  : "");
        JTextField emailF = field(isEdit ? member.getEmail() : "");
        JTextField phoneF = field(isEdit ? member.getPhone() : "");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        if (isEdit) statusBox.setSelectedItem(member.getStatus());
        statusBox.setFont(MainFrame.BODY_FONT);

        addRow(form, gc, 0, "Name *",  nameF);
        addRow(form, gc, 1, "Email",   emailF);
        addRow(form, gc, 2, "Phone",   phoneF);
        addRow(form, gc, 3, "Status",  statusBox);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(Color.WHITE);
        JButton save   = MainFrame.styledButton("Save",   MainFrame.SUCCESS_COLOR);
        JButton cancel = MainFrame.styledButton("Cancel", MainFrame.TEXT_MUTED);
        btns.add(cancel);
        btns.add(save);

        save.addActionListener(e -> {
            String n = nameF.getText().trim();
            if (n.isEmpty()) { warn("Name is required."); return; }
            String today = LocalDate.now().toString();
            Member m = isEdit
                ? new Member(member.getId(), n, emailF.getText().trim(),
                             phoneF.getText().trim(), member.getMembershipDate(),
                             (String) statusBox.getSelectedItem())
                : new Member(0, n, emailF.getText().trim(),
                             phoneF.getText().trim(), today, "ACTIVE");
            boolean ok = isEdit ? memberDAO.updateMember(m) : memberDAO.addMember(m);
            if (ok) { dlg.dispose(); refresh(); }
            else warn("Save failed — duplicate email or database error.");
        });
        cancel.addActionListener(e -> dlg.dispose());

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(save);
        dlg.setVisible(true);
    }

    // ----------------------------------------------------------------- REFRESH

    public void refresh() {
        String q = searchField == null ? "" : searchField.getText().trim();
        List<Member> members = q.isEmpty() ? memberDAO.getAllMembers() : memberDAO.searchMembers(q);
        tableModel.setRowCount(0);
        for (Member m : members) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getEmail(),
                m.getPhone(), m.getMembershipDate(), m.getStatus()
            });
        }
    }

    // ----------------------------------------------------------------- HELPERS

    private void search() { refresh(); }

    private Member selectedMember() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        return memberDAO.getMemberById(id);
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

    private void addRow(JPanel p, GridBagConstraints gc, int row,
                        String lbl, JComponent comp) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        JLabel l = new JLabel(lbl);
        l.setFont(MainFrame.BODY_FONT);
        l.setForeground(MainFrame.TEXT_MUTED);
        p.add(l, gc);
        gc.gridx = 1; gc.weightx = 1;
        p.add(comp, gc);
    }
}
