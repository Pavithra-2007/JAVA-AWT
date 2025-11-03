import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class VisitorForm extends JFrame {
    private JTextField nameField, contactField, searchField;
    private JComboBox<String> purposeCombo;
    private JTable visitorTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    public VisitorForm() {
        setTitle("Visitor Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 10));

        // ===== HEADER =====
        JLabel header = new JLabel("Visitor Management System", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(new Color(0, 90, 180));
        header.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(header, BorderLayout.NORTH);

        // ===== GRADIENT BACKGROUND =====
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(230, 240, 255),
                                                     0, getHeight(), new Color(180, 210, 255));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());
        add(backgroundPanel, BorderLayout.CENTER);

        // ===== MAIN CARD PANEL =====
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setPreferredSize(new Dimension(800, 550));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // ===== FORM SECTION =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Visitor Name:");
        nameField = new JTextField(18);
        JLabel contactLabel = new JLabel("Contact Number:");
        contactField = new JTextField(18);
        JLabel purposeLabel = new JLabel("Purpose of Visit:");
        purposeCombo = new JComboBox<>(new String[]{"Meeting Staff", "Delivery", "Project", "Other"});

        JButton addButton = new JButton("Add Visitor");
        styleButton(addButton, new Color(0, 102, 204));
        JButton refreshButton = new JButton("Refresh List");
        styleButton(refreshButton, new Color(0, 153, 76));

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(nameLabel, gbc);
        gbc.gridx = 1; formPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(contactLabel, gbc);
        gbc.gridx = 1; formPanel.add(contactField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(purposeLabel, gbc);
        gbc.gridx = 1; formPanel.add(purposeCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(addButton, gbc);
        gbc.gridx = 1; formPanel.add(refreshButton, gbc);
        card.add(formPanel, BorderLayout.NORTH);

        // ===== SEARCH BAR =====
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        searchPanel.setBackground(Color.WHITE);
        JLabel searchLabel = new JLabel("🔍 Search:");
        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        card.add(searchPanel, BorderLayout.SOUTH);

        // ===== TABLE SECTION =====
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Contact", "Purpose", "Check-in Time"}, 0);
        visitorTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(235, 242, 255));
                } else {
                    c.setBackground(new Color(184, 207, 229));
                }
                return c;
            }
        };

        visitorTable.setFillsViewportHeight(true);
        visitorTable.setRowHeight(25);
        visitorTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        visitorTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        visitorTable.getTableHeader().setBackground(new Color(0, 102, 204));
        visitorTable.getTableHeader().setForeground(Color.WHITE);
        visitorTable.setGridColor(new Color(200, 200, 200));

        JScrollPane scrollPane = new JScrollPane(visitorTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Visitor Records"));
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);
        backgroundPanel.add(card);

        // ===== TABLE SORTER (for live search) =====
        rowSorter = new TableRowSorter<>(tableModel);
        visitorTable.setRowSorter(rowSorter);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        // ===== BUTTON EVENTS =====
        addButton.addActionListener(_ -> addVisitor());
        refreshButton.addActionListener(_ -> loadVisitors());

        // ===== DOUBLE-CLICK TO DELETE =====
        visitorTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && visitorTable.getSelectedRow() != -1) {
                    int row = visitorTable.convertRowIndexToModel(visitorTable.getSelectedRow());
                    int id = (int) tableModel.getValueAt(row, 0);
                    String name = (String) tableModel.getValueAt(row, 1);
                    int confirm = JOptionPane.showConfirmDialog(
                            VisitorForm.this,
                            "Delete visitor \"" + name + "\" (ID: " + id + ")?",
                            "Confirm Delete",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        deleteVisitor(id);
                    }
                }
            }
        });

        loadVisitors();
    }

    // ===== STYLE BUTTON =====
    private void styleButton(JButton button, Color bg) {
        button.setFocusPainted(false);
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ===== ADD VISITOR =====
    private void addVisitor() {
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String purpose = (String) purposeCombo.getSelectedItem();

        if (name.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Contact fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // First, check if the database and table exist
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Failed to connect to the database.\nPlease check your MySQL server and database settings.", "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create the visitors table if it doesn't exist
            try (Statement stmt = conn.createStatement()) {
                String createTableSQL = "CREATE TABLE IF NOT EXISTS visitors (" +
                                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                     "name VARCHAR(100) NOT NULL, " +
                                     "contact VARCHAR(20) NOT NULL, " +
                                     "purpose VARCHAR(100) NOT NULL, " +
                                     "checkin_time DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                                     "checkout_time DATETIME DEFAULT NULL" +
                                     ")";
                stmt.executeUpdate(createTableSQL);
            }

            // Now insert the visitor
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO visitors (name, contact, purpose) VALUES (?, ?, ?)")) {
                ps.setString(1, name);
                ps.setString(2, contact);
                ps.setString(3, purpose);
                ps.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Visitor added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadVisitors();
                nameField.setText("");
                contactField.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + ex.getMessage() + "\n" +
                "Please ensure your MySQL server is running and the database is accessible.", 
                "Database Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "An unexpected error occurred: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // ===== LOAD VISITORS =====
    private void loadVisitors() {
        // Clear existing table data
        tableModel.setRowCount(0);
        
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                return; // Connection error will be handled by addVisitor
            }
            
            // Make sure the table exists
            try (Statement stmt = conn.createStatement()) {
                // This will create the table if it doesn't exist
                String createTableSQL = "CREATE TABLE IF NOT EXISTS visitors (" +
                                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                     "name VARCHAR(100) NOT NULL, " +
                                     "contact VARCHAR(20) NOT NULL, " +
                                     "purpose VARCHAR(100) NOT NULL, " +
                                     "checkin_time DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                                     "checkout_time DATETIME DEFAULT NULL" +
                                     ")";
                stmt.executeUpdate(createTableSQL);
            }
            
            // Now query the data
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM visitors ORDER BY id ASC")) {
                
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("contact"),
                        rs.getString("purpose"),
                        rs.getTimestamp("checkin_time")
                    });
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ===== DELETE VISITOR =====
    private void deleteVisitor(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM visitors WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Visitor deleted successfully!");
            loadVisitors();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting visitor!");
        }
    }

    // ===== FILTER TABLE (live search) =====
    private void filterTable() {
        String text = searchField.getText().trim().toLowerCase();
        if (text.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    // ===== MAIN =====
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VisitorForm().setVisible(true));
    }
}
