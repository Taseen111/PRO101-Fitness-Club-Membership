import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** PRO101 Assessment 3 - Fitness Club Membership Management System. */
public class FitnessClubApp extends JFrame {
    private final JTextField nameField = new JTextField(18);
    private final JTextField ageField = new JTextField(6);
    private final JTextField phoneField = new JTextField(14);
    private final JTextField monthsField = new JTextField(6);
    private final JComboBox<String> planBox = new JComboBox<>(new String[]{"Basic", "Standard", "Premium"});
    private final JCheckBox trainingBox = new JCheckBox("Personal training (+$25/month)");
    private final JCheckBox joiningBox = new JCheckBox("Joining fee (+$30 once)");
    private final JTextField searchField = new JTextField(14);
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[]{"Member ID", "Name", "Age", "Phone", "Plan", "Months", "Total Fee"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable memberTable = new JTable(tableModel);
    private final JTextArea summaryArea = new JTextArea(7, 38);
    private final List<Member> members = new ArrayList<>();
    private int nextMemberId = 1001;

    private static final double BASIC_FEE = 35.00, STANDARD_FEE = 55.00,
        PREMIUM_FEE = 75.00, TRAINING_FEE = 25.00, JOINING_FEE = 30.00;

    public FitnessClubApp() {
        super("Fitness Club Membership Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(18, 20, 18, 20));
        root.setBackground(new Color(247, 245, 252));
        setContentPane(root);
        JLabel heading = new JLabel("FITNESS CLUB MEMBERSHIP");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(new Color(75, 22, 168));
        JLabel subtitle = new JLabel("Register members, manage records and calculate membership fees");
        JPanel header = new JPanel(new GridLayout(2, 1, 2, 2));
        header.setOpaque(false); header.add(heading); header.add(subtitle);
        root.add(header, BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildMemberForm(), buildMemberRecords());
        split.setResizeWeight(0.40); split.setBorder(null); split.setOpaque(false);
        root.add(split, BorderLayout.CENTER);
        root.add(new JLabel("PRO101 | Member information is held in memory for this demonstration."), BorderLayout.SOUTH);
    }

    private JPanel buildMemberForm() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 216, 239)), new EmptyBorder(14, 14, 14, 14)));
        JLabel title = new JLabel("Member details");
        title.setFont(new Font("SansSerif", Font.BOLD, 17)); title.setForeground(new Color(75, 22, 168));
        panel.add(title, BorderLayout.NORTH);
        JPanel fields = new JPanel(new GridBagLayout()); fields.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 5, 7, 5); c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL;
        addField(fields, c, 0, "Full name:", nameField);
        addField(fields, c, 1, "Age:", ageField);
        addField(fields, c, 2, "Phone (optional):", phoneField);
        addField(fields, c, 3, "Membership plan:", planBox);
        addField(fields, c, 4, "Duration (months):", monthsField);
        c.gridx = 1; c.gridy = 5; c.gridwidth = 2; fields.add(trainingBox, c);
        c.gridy = 6; fields.add(joiningBox, c);
        JButton addButton = new JButton("Add Member & Calculate");
        JButton clearButton = new JButton("Clear Form");
        JButton removeButton = new JButton("Remove Selected");
        JButton calculateButton = new JButton("Recalculate Selected");
        addButton.setBackground(new Color(75, 22, 168)); addButton.setForeground(Color.WHITE);
        JPanel actions = new JPanel(new GridLayout(0, 1, 5, 5)); actions.setOpaque(false);
        actions.add(addButton); actions.add(calculateButton); actions.add(removeButton); actions.add(clearButton);
        summaryArea.setEditable(false); summaryArea.setLineWrap(true); summaryArea.setWrapStyleWord(true);
        summaryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Fee summary"));
        JPanel lower = new JPanel(new BorderLayout(8, 8)); lower.setOpaque(false);
        lower.add(actions, BorderLayout.NORTH); lower.add(summaryScroll, BorderLayout.CENTER);
        panel.add(fields, BorderLayout.CENTER); panel.add(lower, BorderLayout.SOUTH);
        addButton.addActionListener(e -> addMember());
        calculateButton.addActionListener(e -> recalculateSelected());
        removeButton.addActionListener(e -> removeSelected());
        clearButton.addActionListener(e -> clearForm());
        return panel;
    }

    private JPanel buildMemberRecords() {
        JPanel panel = new JPanel(new BorderLayout(8, 8)); panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 216, 239)), new EmptyBorder(14, 14, 14, 14)));
        JLabel title = new JLabel("Member records");
        title.setFont(new Font("SansSerif", Font.BOLD, 17)); title.setForeground(new Color(75, 22, 168));
        panel.add(title, BorderLayout.NORTH);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.setRowHeight(25); memberTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(memberTable), BorderLayout.CENTER);
        JButton searchButton = new JButton("Search"), showAllButton = new JButton("Show All");
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search name or ID:")); searchPanel.add(searchField);
        searchPanel.add(searchButton); searchPanel.add(showAllButton);
        panel.add(searchPanel, BorderLayout.SOUTH);
        searchButton.addActionListener(e -> searchMembers());
        showAllButton.addActionListener(e -> refreshTable(members));
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridwidth = 1; c.gridx = 0; c.gridy = row; panel.add(new JLabel(label), c);
        c.gridx = 1; panel.add(field, c);
    }

    private void addMember() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { showError("Full name is required."); nameField.requestFocus(); return; }
        if (!name.matches("[\\p{L}][\\p{L} .'-]{1,59}")) {
            showError("Enter a name of 2–60 characters using letters, spaces, apostrophes, dots or hyphens.");
            nameField.requestFocus(); return;
        }
        Integer age = parseInteger(ageField.getText(), "Age");
        if (age == null) return;
        if (age < 16 || age > 100) { showError("Age must be between 16 and 100 inclusive."); ageField.requestFocus(); return; }
        String phone = phoneField.getText().trim();
        if (!phone.isEmpty() && !phone.matches("[0-9 +()\\-]{7,20}")) {
            showError("Phone number may contain 7–20 digits, spaces or + ( ) - symbols."); phoneField.requestFocus(); return;
        }
        Integer months = parseInteger(monthsField.getText(), "Membership duration");
        if (months == null) return;
        if (months < 1 || months > 36) {
            showError("Membership duration must be between 1 and 36 months inclusive."); monthsField.requestFocus(); return;
        }
        String plan = (String) planBox.getSelectedItem();
        boolean training = trainingBox.isSelected(), joining = joiningBox.isSelected();
        double total = calculateTotal(plan, months, training, joining);
        Member member = new Member(nextMemberId++, name, age, phone, plan, months, training, joining, total);
        members.add(member); refreshTable(members); summaryArea.setText(formatSummary(member)); clearInputsOnly();
    }

    private Integer parseInteger(String value, String fieldName) {
        try {
            if (value.trim().isEmpty()) throw new NumberFormatException();
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            showError(fieldName + " must be entered as a whole number."); return null;
        }
    }

    static double calculateTotal(String plan, int months, boolean training, boolean joining) {
        double monthly;
        if ("Basic".equals(plan)) monthly = BASIC_FEE;
        else if ("Standard".equals(plan)) monthly = STANDARD_FEE;
        else if ("Premium".equals(plan)) monthly = PREMIUM_FEE;
        else throw new IllegalArgumentException("Unknown membership plan.");
        return (monthly + (training ? TRAINING_FEE : 0.0)) * months + (joining ? JOINING_FEE : 0.0);
    }

    private String formatSummary(Member m) {
        NumberFormat money = NumberFormat.getCurrencyInstance(Locale.US);
        return "MEMBERSHIP SUMMARY\n--------------------------------------\n"
            + "Member ID: " + m.id + "\nName: " + m.name + "\nAge: " + m.age
            + "\nPhone: " + (m.phone.isEmpty() ? "Not supplied" : m.phone)
            + "\nPlan: " + m.plan + "\nDuration: " + m.months + " month(s)"
            + "\nPersonal training: " + (m.training ? "Yes" : "No")
            + "\nJoining fee: " + (m.joining ? "Included" : "Not included")
            + "\nTotal fee: " + money.format(m.total) + "\n--------------------------------------";
    }

    private void recalculateSelected() {
        int row = memberTable.getSelectedRow();
        if (row < 0) { showError("Select a member record first."); return; }
        int modelRow = memberTable.convertRowIndexToModel(row);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Member m : members) if (m.id == id) {
            m.total = calculateTotal(m.plan, m.months, m.training, m.joining);
            refreshTable(members); summaryArea.setText(formatSummary(m)); return;
        }
    }

    private void removeSelected() {
        int row = memberTable.getSelectedRow();
        if (row < 0) { showError("Select a member record to remove."); return; }
        int modelRow = memberTable.convertRowIndexToModel(row);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        members.removeIf(member -> member.id == id);
        refreshTable(members); summaryArea.setText("Selected member record removed.");
    }

    private void searchMembers() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) { refreshTable(members); return; }
        List<Member> matches = new ArrayList<>();
        for (Member m : members)
            if (m.name.toLowerCase(Locale.ROOT).contains(query) || String.valueOf(m.id).contains(query)) matches.add(m);
        refreshTable(matches);
        if (matches.isEmpty()) summaryArea.setText("No matching members were found.");
    }

    private void refreshTable(List<Member> rows) {
        tableModel.setRowCount(0);
        NumberFormat money = NumberFormat.getCurrencyInstance(Locale.US);
        for (Member m : rows) tableModel.addRow(new Object[]{m.id, m.name, m.age, m.phone, m.plan, m.months, money.format(m.total)});
    }

    private void clearInputsOnly() {
        nameField.setText(""); ageField.setText(""); phoneField.setText(""); monthsField.setText("");
        planBox.setSelectedIndex(0); trainingBox.setSelected(false); joiningBox.setSelected(false); nameField.requestFocus();
    }
    private void clearForm() { clearInputsOnly(); searchField.setText(""); summaryArea.setText(""); refreshTable(members); }
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input validation", JOptionPane.ERROR_MESSAGE);
    }

    private static class Member {
        final int id; final String name; final int age; final String phone; final String plan;
        final int months; final boolean training; final boolean joining; double total;
        Member(int id, String name, int age, String phone, String plan, int months,
               boolean training, boolean joining, double total) {
            this.id=id; this.name=name; this.age=age; this.phone=phone; this.plan=plan;
            this.months=months; this.training=training; this.joining=joining; this.total=total;
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FitnessClubApp().setVisible(true));
    }
}