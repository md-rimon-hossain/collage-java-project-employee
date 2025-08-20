import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.sql.*;

public class AdminDashboard extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    // Theme colors
    private final Color primaryColor   = new Color(41, 128, 185);
    private final Color secondaryColor = new Color(52, 152, 219);
    private final Color accentColor    = new Color(46, 204, 113);
    private final Color deleteColor    = new Color(231, 76, 60);
    private final Color bgColor        = new Color(245, 245, 245);

    public AdminDashboard(int empId) {
       
        setTitle("🏢 Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(bgColor);
        content.setBorder(new EmptyBorder(0, 0, 0, 0));
        setContentPane(content);

        // Header with gradient
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, primaryColor, getWidth(), 0, secondaryColor);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        header.setPreferredSize(new Dimension(0, 70));
        header.setLayout(new BorderLayout());
        JLabel title = new JLabel("REFERENCED HOLIDAY REQUESTS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);
        content.add(header, BorderLayout.NORTH);

        // Center: search + table
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBackground(bgColor);
        center.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Search bar
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(bgColor);
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setToolTipText("Search by any column…");
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = searchField.getText().trim();
                TableRowSorter<DefaultTableModel> sorter =
                    new TableRowSorter<>(model);
                table.setRowSorter(sorter);
                if (text.isEmpty()) sorter.setRowFilter(null);
                else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });
        searchPanel.add(new JLabel("🔍 Search:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        center.add(searchPanel, BorderLayout.NORTH);

        // Table and model
        model = new DefaultTableModel(new String[]{
            "Photo", "Req ID","Emp ID","Name","Post","Start Date","End Date",
            "Days","Reason","Email"
        }, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Icon.class;
                if (col == 1 || col == 2 || col == 7) return Integer.class;
                return String.class;
            }
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        styleTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        center.add(scroll, BorderLayout.CENTER);

        content.add(center, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(bgColor);
        JButton approveBtn = createButton("✅ Approve Request", accentColor);
        JButton cancelBtn  = createButton("❌ Cancel Request", deleteColor);
        JButton backBtn    = createButton("🔙 Go Employee Info", new Color(120,130,150));

        approveBtn.addActionListener(e -> updateStatus("approved"));
        cancelBtn.addActionListener(e -> updateStatus("canceled"));
        backBtn.addActionListener(e -> { new EmployeeInfo(empId); dispose(); });

        btnPanel.add(approveBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(backBtn);

        // Status bar
        JLabel statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(Color.LIGHT_GRAY);
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(60, 60, 60));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));
        statusBar.add(statusLabel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(btnPanel, BorderLayout.CENTER);
        bottom.add(statusBar, BorderLayout.SOUTH);
        content.add(bottom, BorderLayout.SOUTH);

        // Load data
        loadReferencedRequests();
        setVisible(true);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg);          }
        });
        return btn;
    }

    private void styleTable() {
        table.setRowHeight(60);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(220, 240, 255));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader hdr = table.getTableHeader();
        hdr.setReorderingAllowed(false);
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 14));
        hdr.setBackground(new Color(60, 60, 60));
        hdr.setForeground(Color.WHITE);

        // alternating rows & padding
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            private final Color even = new Color(250, 250, 250);
            private final Color odd  = new Color(240, 245, 250);

            @Override
            public Component getTableCellRendererComponent(
                JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(
                    tbl, val, sel, foc, row, col);
                c.setOpaque(true);
                c.setBackground(sel
                    ? tbl.getSelectionBackground()
                    : (row % 2 == 0 ? even : odd));
                c.setHorizontalAlignment(col == 7
                    ? SwingConstants.LEFT : SwingConstants.CENTER);
                c.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
    }

    private void loadReferencedRequests() {
        model.setRowCount(0);
        String sql = """
            SELECT hr.id, hr.emp_id, e.name, e.post,
                   hr.startdate, hr.enddate, hr.days,
                   hr.reason, hr.email, e.photo 
            FROM holiday_requests hr
            JOIN employees e ON hr.emp_id = e.id
            JOIN users u ON u.emp_id = hr.emp_id
            WHERE hr.status = 'referenced'
            """;
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Load image blob and scale
                Icon photoIcon = null;
                try (InputStream in = rs.getBinaryStream("photo")) {
                    if (in != null) {
                        BufferedImage img = ImageIO.read(in);
                        Image scaled = img.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                        photoIcon = new ImageIcon(scaled);
                    }
                } catch (Exception ex) {
                    // fallback to placeholder
                    photoIcon = new ImageIcon(new BufferedImage(50,50,BufferedImage.TYPE_INT_ARGB));
                }

                model.addRow(new Object[]{
                    photoIcon,
                    rs.getInt("id"),
                    rs.getInt("emp_id"),
                    rs.getString("name"),
                    rs.getString("post"),
                    rs.getDate("startdate"),
                    rs.getDate("enddate"),
                    rs.getInt("days"),
                    rs.getString("reason"),
                    rs.getString("email")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "DB Error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a request first.",
                "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int reqId = (int) table.getValueAt(row, 1);
        String sql = "UPDATE holiday_requests SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, reqId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,
                "Request #" + reqId + " marked " + newStatus + ".",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            loadReferencedRequests();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Update Error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // public static void main(String[] args) {
    //     SwingUtilities.invokeLater(() -> new AdminDashboard(101));
    // }
}