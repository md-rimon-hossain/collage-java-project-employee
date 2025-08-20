import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManagerDashboard extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public ManagerDashboard(int empId) {

        setTitle("🌴 Manager Dashboard");
        setUndecorated(false);
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(content);

        // Header
        JLabel header = new JLabel("Holiday Requests");
        header.setFont(new Font("Segoe UI", Font.BOLD, 32));
        content.add(header, BorderLayout.NORTH);

        // Table model & table
        String[] cols = {"Req ID","Emp ID","Name","Post","Start","End","Days","Reason","Email","Status"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        styleTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200,200,200)));

        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout(8,8));
        searchPanel.setBorder(new EmptyBorder(8,0,8,0));
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setToolTipText("Search by any column…");
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = searchField.getText();
                TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
                table.setRowSorter(sorter);
                if (text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text.trim()));
                }
            }
        });
        searchPanel.add(new JLabel("🔍 Search:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        // Buttons
        JButton approveBtn = createButton("✅ Reference", new Color(46, 204, 113));
        JButton rejectBtn  = createButton("❌ Reject",  new Color(231, 76, 60));
        JButton backBtn    = createButton("◀️ Back to Info", new Color(100,116,139));

        approveBtn.addActionListener(e -> updateStatus("referenced"));
        rejectBtn.addActionListener(e -> updateStatus("canceled"));
        backBtn.addActionListener(e -> {
            new EmployeeInfo(empId);
            dispose();
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);
        btnPanel.add(backBtn);
        content.add(btnPanel, BorderLayout.SOUTH);

        loadHolidayRequests();
        setVisible(true);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8,20,8,20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private void styleTable() {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));
        table.setSelectionBackground(new Color(52,152,219));
        table.setSelectionForeground(Color.WHITE);

        // alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            private final Color even = new Color(245,245,245);
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) c.setBackground(row%2==0 ? even : Color.WHITE);
                return c;
            }
        });
    }

    private void loadHolidayRequests() {
        model.setRowCount(0);
        String sql = """
            SELECT hr.id, hr.emp_id, e.name, e.post, hr.startdate, hr.enddate,
                   hr.days, hr.reason, hr.email, hr.status
            FROM holiday_requests hr
            JOIN employees e ON hr.emp_id = e.id
            WHERE hr.status = 'requested'
            """;
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("emp_id"),
                    rs.getString("name"),
                    rs.getString("post"),
                    rs.getDate("startdate"),
                    rs.getDate("enddate"),
                    rs.getInt("days"),
                    rs.getString("reason"),
                    rs.getString("email"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage(),
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a request first.",
                                          "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int reqId = (int) table.getValueAt(row, 0);
        String upd = "UPDATE holiday_requests SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement(upd)) {
            ps.setString(1, status);
            ps.setInt(2, reqId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,
                "Request #" + reqId + " marked " + status + ".",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            loadHolidayRequests();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Update Error: " + e.getMessage(),
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManagerDashboard(101));
    }
}