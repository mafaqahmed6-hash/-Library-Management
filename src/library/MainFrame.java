package library;

import java.awt.BorderLayout;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Main window of the Library Management System (Swing UI). */
public class MainFrame extends JFrame {

    // Warm, natural colors inspired by wood, foliage, and paper.
    private static final Color PRIMARY = new Color(91, 64, 51);
    private static final Color SIDEBAR = new Color(59, 76, 60);
    private static final Color ACCENT = new Color(166, 105, 73);
    private static final Color BACKGROUND = new Color(246, 242, 232);
    private static final Color STRIPE = new Color(235, 229, 215);

    private final LibraryService service = new LibraryService();

    private final DefaultTableModel itemModel = model("ID", "Type", "Title", "Detail", "Loan Days", "Fine / Day", "Status");
    private final DefaultTableModel memberModel = model("ID", "Name", "Type", "Phone", "Max Items", "Fine Discount", "Issued Now");
    private final DefaultTableModel loanModel = model("Loan", "Item", "Member", "Issued", "Due", "Returned", "Fine (Rs.)");

    private final JTable itemTable = new JTable(itemModel);
    private final JTable memberTable = new JTable(memberModel);
    private final JTable loanTable = new JTable(loanModel);

    private final JLabel lblItems = statLabel();
    private final JLabel lblAvailable = statLabel();
    private final JLabel lblMembers = statLabel();
    private final JLabel lblFines = statLabel();

    // item form
    private final JComboBox<String> iType = new JComboBox<>(new String[]{"Book", "Magazine", "DVD"});
    private final JTextField iTitle = new JTextField();
    private final JTextField iExtra = new JTextField();
    private final JLabel iExtraLabel = new JLabel("Author");
    private final JTextField iSearch = new JTextField();

    // member form
    private final JComboBox<String> mType = new JComboBox<>(new String[]{"Student", "Teacher"});
    private final JTextField mName = new JTextField();
    private final JTextField mPhone = new JTextField();

    // loan form
    private final JComboBox<Member> lMember = new JComboBox<>();
    private final JComboBox<LibraryItem> lItem = new JComboBox<>();
    private final JTextField lIssueDate = new JTextField(LocalDate.now().toString());
    private final JTextField lReturnDate = new JTextField(LocalDate.now().toString());

    public MainFrame() {
        super("Library Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        // header
        JLabel title = new JLabel("Library Management System", JLabel.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(PRIMARY);
        title.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 5, 0, ACCENT),
                BorderFactory.createEmptyBorder(16, 8, 16, 8)));

        // pages (only one is visible at a time)
        CardLayout cards = new CardLayout();
        JPanel pages = new JPanel(cards);
        String[] names = {"Dashboard", "Items", "Members", "Issue & Return"};
        JPanel[] panels = {buildDashboard(), buildItemsTab(), buildMembersTab(), buildLoansTab()};

        // left side menu
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10));
        menu.setOpaque(false);
        JButton[] menuButtons = new JButton[names.length];
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            pages.add(panels[i], name);
            JButton b = button(name);
            b.setBackground(i == 0 ? ACCENT : SIDEBAR);
            b.setFont(new Font("SansSerif", Font.BOLD, 15));
            b.addActionListener(e -> {
                cards.show(pages, name);
                for (JButton other : menuButtons) other.setBackground(SIDEBAR);
                b.setBackground(ACCENT);
            });
            menuButtons[i] = b;
            menu.add(b);
        }

        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(SIDEBAR);
        side.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        side.setPreferredSize(new Dimension(200, 0));
        side.add(menu, BorderLayout.NORTH);

        add(title, BorderLayout.NORTH);
        add(side, BorderLayout.WEST);
        add(pages, BorderLayout.CENTER);
        refreshAll();
    }

    // ============================================================ dashboard
    private JPanel buildDashboard() {
        JLabel welcome = new JLabel("Welcome to the Library");
        welcome.setFont(new Font("Serif", Font.BOLD, 26));
        welcome.setForeground(PRIMARY);
        JLabel hint = new JLabel("Use the menu on the left to manage items, members and loans.");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 6));
        heading.setOpaque(false);
        heading.add(welcome);
        heading.add(hint);

        JPanel grid = new JPanel(new GridLayout(2, 2, 24, 24));
        grid.setOpaque(false);
        grid.add(card("Total Items", lblItems, new Color(121, 89, 68)));
        grid.add(card("Available Items", lblAvailable, new Color(91, 113, 79)));
        grid.add(card("Members", lblMembers, new Color(103, 119, 112)));
        grid.add(card("Fines Collected", lblFines, ACCENT));

        JPanel p = new JPanel(new BorderLayout(0, 24));
        p.setBackground(BACKGROUND);
        p.setBorder(BorderFactory.createEmptyBorder(30, 40, 40, 40));
        p.add(heading, BorderLayout.NORTH);
        p.add(grid, BorderLayout.CENTER);
        return p;
    }

    private JPanel card(String caption, JLabel value, Color color) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(color);
        c.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel cap = new JLabel(caption, JLabel.CENTER);
        cap.setFont(new Font("SansSerif", Font.BOLD, 18));
        cap.setForeground(Color.WHITE);
        c.add(cap, BorderLayout.SOUTH);
        c.add(value, BorderLayout.CENTER);
        return c;
    }

    private static JLabel statLabel() {
        JLabel l = new JLabel("0", JLabel.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 48));
        l.setForeground(Color.WHITE);
        return l;
    }

    // ================================================================ items
    private JPanel buildItemsTab() {
        iType.addActionListener(e -> {
            String t = (String) iType.getSelectedItem();
            iExtraLabel.setText(t.equals("Book") ? "Author" : t.equals("Magazine") ? "Issue" : "Minutes");
        });
        JPanel form = formPanel();
        addRow(form, new JLabel("Item type"), iType);
        addRow(form, new JLabel("Title"), iTitle);
        addRow(form, iExtraLabel, iExtra);
        JButton add = button("Add Item");
        add.addActionListener(e -> {
            try {
                service.addItem((String) iType.getSelectedItem(), iTitle.getText(), iExtra.getText());
                iTitle.setText("");
                iExtra.setText("");
                refreshAll();
            } catch (LibraryException ex) {
                error(ex);
            }
        });
        JButton remove = button("Remove Selected");
        remove.addActionListener(e -> {
            Integer id = selectedInt(itemTable);
            if (id == null) return;
            try {
                service.removeItem(id);
                refreshAll();
            } catch (LibraryException ex) {
                error(ex);
            }
        });
        addRow(form, new JLabel(""), add);
        addRow(form, new JLabel(""), remove);

        JPanel search = new JPanel(new BorderLayout(6, 6));
        search.add(new JLabel("Search (title / author / type): "), BorderLayout.WEST);
        search.add(iSearch, BorderLayout.CENTER);
        JButton go = button("Search");
        go.addActionListener(e -> refreshItems());
        search.add(go, BorderLayout.EAST);
        return tabLayout(form, search, itemTable);
    }

    // ============================================================== members
    private JPanel buildMembersTab() {
        JPanel form = formPanel();
        addRow(form, new JLabel("Member type"), mType);
        addRow(form, new JLabel("Name"), mName);
        addRow(form, new JLabel("Phone"), mPhone);
        JButton add = button("Register Member");
        add.addActionListener(e -> {
            try {
                service.addMember((String) mType.getSelectedItem(), mName.getText(), mPhone.getText());
                mName.setText("");
                mPhone.setText("");
                refreshAll();
            } catch (LibraryException ex) {
                error(ex);
            }
        });
        JButton remove = button("Remove Selected");
        remove.addActionListener(e -> {
            Integer id = selectedInt(memberTable);
            if (id == null) return;
            try {
                service.removeMember(id);
                refreshAll();
            } catch (LibraryException ex) {
                error(ex);
            }
        });
        addRow(form, new JLabel(""), add);
        addRow(form, new JLabel(""), remove);
        return tabLayout(form, new JLabel("Registered members"), memberTable);
    }

    // ================================================================ loans
    private JPanel buildLoansTab() {
        JPanel form = formPanel();
        addRow(form, new JLabel("Member"), lMember);
        addRow(form, new JLabel("Available item"), lItem);
        addRow(form, new JLabel("Issue date"), lIssueDate);
        JButton issue = button("Issue Item");
        issue.addActionListener(e -> {
            try {
                Loan l = service.issue((Member) lMember.getSelectedItem(),
                        (LibraryItem) lItem.getSelectedItem(), lIssueDate.getText());
                refreshAll();
                JOptionPane.showMessageDialog(this, "Issued. Due date: " + l.getDueDate());
            } catch (LibraryException ex) {
                error(ex);
            }
        });
        addRow(form, new JLabel(""), issue);
        addRow(form, new JLabel("Return date"), lReturnDate);
        JButton ret = button("Return Selected Loan");
        ret.addActionListener(e -> {
            Integer id = selectedInt(loanTable);
            if (id == null) return;
            try {
                double fine = service.returnItem(id, lReturnDate.getText());
                refreshAll();
                JOptionPane.showMessageDialog(this, fine == 0
                        ? "Returned on time. No fine."
                        : String.format("Returned late. Fine: Rs. %,.2f", fine));
            } catch (LibraryException ex) {
                error(ex);
            }
        });
        addRow(form, new JLabel(""), ret);
        return tabLayout(form, new JLabel("Loan records (select one to return)"), loanTable);
    }

    // =============================================================== helpers
    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JPanel formPanel() {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 5));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 0, 0, 0, ACCENT),
                BorderFactory.createEmptyBorder(14, 16, 16, 16)));
        JLabel heading = new JLabel("Enter Details");
        heading.setFont(new Font("Serif", Font.BOLD, 20));
        heading.setForeground(PRIMARY);
        p.add(heading);
        return p;
    }

    private void addRow(JPanel form, JLabel label, Component c) {
        form.add(label);
        form.add(c);
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI()); // so that colors also show on Windows
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setFocusPainted(false);
        return b;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer headerStyle = new DefaultTableCellRenderer();
        headerStyle.setBackground(PRIMARY);
        headerStyle.setForeground(Color.WHITE);
        headerStyle.setHorizontalAlignment(JLabel.CENTER);
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(headerStyle);
        header.setPreferredSize(new Dimension(0, 32));

        // one light and one white row
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
                setToolTipText(value == null ? null : value.toString());
                return this;
            }
        });
    }

    private JPanel tabLayout(JPanel form, Component topBar, JTable table) {
        styleTable(table);
        if (table == itemTable) { // wider columns for long text
            int[] widths = {35, 75, 160, 160, 75, 70, 75};
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
        }
        JPanel side = new JPanel(new BorderLayout());
        side.setOpaque(false);
        side.add(form, BorderLayout.NORTH);
        side.setPreferredSize(new Dimension(270, 0));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        if (topBar instanceof JPanel) ((JPanel) topBar).setOpaque(false);
        center.add(topBar, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        center.add(scroll, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.add(center, BorderLayout.CENTER);
        root.add(side, BorderLayout.EAST);
        return root;
    }

    private Integer selectedInt(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row in the table first.");
            return null;
        }
        return (Integer) table.getModel().getValueAt(row, 0);
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ============================================================== refresh
    private void refreshAll() {
        refreshItems();

        memberModel.setRowCount(0);
        for (Member m : service.getMembers()) {
            memberModel.addRow(new Object[]{m.getId(), m.getName(), m.getMemberType(), m.getPhone(),
                m.getMaxItems(), (int) (m.getFineDiscount() * 100) + "%", service.activeLoansOf(m)});
        }

        loanModel.setRowCount(0);
        for (Loan l : service.getLoans()) {
            loanModel.addRow(new Object[]{l.getId(), l.getItem().toString(), l.getMember().getName(),
                l.getIssueDate(), l.getDueDate(), l.isReturned() ? l.getReturnDate() : "Not returned",
                String.format("%,.2f", l.getFine())});
        }

        lMember.removeAllItems();
        for (Member m : service.getMembers()) lMember.addItem(m);
        lItem.removeAllItems();
        for (LibraryItem i : service.getAvailableItems()) lItem.addItem(i);

        lblItems.setText(String.valueOf(service.getItems().size()));
        lblAvailable.setText(String.valueOf(service.getAvailableItems().size()));
        lblMembers.setText(String.valueOf(service.getMembers().size()));
        lblFines.setText(String.format("Rs. %,.0f", service.totalFinesCollected()));
    }

    private void refreshItems() {
        itemModel.setRowCount(0);
        for (LibraryItem i : service.searchItems(iSearch.getText())) {
            itemModel.addRow(new Object[]{i.getId(), i.getType(), i.getTitle(), i.getDetail(),
                i.getLoanDays(), i.getFinePerDay(), i.isAvailable() ? "Available" : "Issued"});
        }
    }
}
