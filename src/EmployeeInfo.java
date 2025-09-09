import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.sql.*;
import javax.imageio.ImageIO;

public class EmployeeInfo {
    private int empId;

    public EmployeeInfo(int empId) {
        this.empId = empId;

        // UI Theme Tweak (optional)

        JFrame frame = new JFrame("🌟 Employee Information");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.LIGHT_GRAY));
        topPanel.setBackground(new Color(240, 248, 255));

        JPanel empinfo = new JPanel(new GridLayout(5, 1, 5, 5));
        empinfo.setBackground(new Color(240, 248, 255));
        empinfo.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 10));

        JLabel nameLabel = new JLabel();
        JLabel idLabel = new JLabel();
        JLabel postLabel = new JLabel();
        JLabel postingLabel = new JLabel();
        JLabel branchLabel = new JLabel();

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 16);
        for (JLabel label : new JLabel[] { nameLabel, idLabel, postLabel, postingLabel, branchLabel }) {
            label.setFont(labelFont);
        }

        empinfo.add(nameLabel);
        empinfo.add(idLabel);
        empinfo.add(postLabel);
        empinfo.add(postingLabel);
        empinfo.add(branchLabel);

        JLabel emphoto = new JLabel();
        emphoto.setPreferredSize(new Dimension(160, 160));
        emphoto.setHorizontalAlignment(SwingConstants.CENTER);
        emphoto.setVerticalAlignment(SwingConstants.CENTER);
        emphoto.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        emphoto.setFont(new Font("Arial", Font.ITALIC, 14));
        emphoto.setForeground(Color.GRAY);

        topPanel.add(empinfo, BorderLayout.WEST);
        topPanel.add(emphoto, BorderLayout.EAST);
        frame.add(topPanel, BorderLayout.NORTH);

        // Center Panel
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        centerPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel formTitle = new JLabel("📝 Holiday Request Form");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        formTitle.setHorizontalAlignment(SwingConstants.CENTER);
        formTitle.setForeground(new Color(25, 118, 210));

        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setBorder(BorderFactory.createTitledBorder(""));
        centerContainer.setBackground(Color.WHITE);
        centerContainer.add(formTitle, BorderLayout.NORTH);
        centerContainer.add(centerPanel, BorderLayout.CENTER);

        // ---- Components Start ----

        // --- Start Date ---
        JLabel startDateLabel = new JLabel("Start Date:");
        startDateLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(startDateLabel, gbc);

        // Combo boxes
        JComboBox<Integer> startDayBox = new JComboBox<>();
        JComboBox<Integer> startMonthBox = new JComboBox<>();
        JComboBox<Integer> startYearBox = new JComboBox<>();

        // Get today’s date
        LocalDate today = LocalDate.now();

        // Fill year range
        for (int y = today.getYear(); y <= today.getYear() + 5; y++) {
            startYearBox.addItem(y);
        }

        // Initially fill days & months based on today
        for (int i = 1; i <= 12; i++)
            startMonthBox.addItem(i);
        for (int i = 1; i <= today.lengthOfMonth(); i++)
            startDayBox.addItem(i);

        // Set current date as default
        startYearBox.setSelectedItem(today.getYear());
        startMonthBox.setSelectedItem(today.getMonthValue());
        startDayBox.setSelectedItem(today.getDayOfMonth());

        JPanel startDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        startDatePanel.setBackground(Color.WHITE);
        startDatePanel.add(startDayBox);
        startDatePanel.add(startMonthBox);
        startDatePanel.add(startYearBox);
        gbc.gridx = 1;
        centerPanel.add(startDatePanel, gbc);

        // --- End Date ---
        JLabel endDateLabel = new JLabel("End Date:");
        endDateLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(endDateLabel, gbc);

        JComboBox<Integer> endDayBox = new JComboBox<>();
        JComboBox<Integer> endMonthBox = new JComboBox<>();
        JComboBox<Integer> endYearBox = new JComboBox<>();

        JPanel endDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        endDatePanel.setBackground(Color.WHITE);
        endDatePanel.add(endDayBox);
        endDatePanel.add(endMonthBox);
        endDatePanel.add(endYearBox);
        gbc.gridx = 1;
        centerPanel.add(endDatePanel, gbc);

        // --- Function to refresh End Date options ---
        Runnable updateEndDate = () -> {
            int year = (Integer) startYearBox.getSelectedItem();
            int month = (Integer) startMonthBox.getSelectedItem();
            int day = (Integer) startDayBox.getSelectedItem();

            LocalDate startDate = LocalDate.of(year, month, day);
            LocalDate maxEndDate = startDate.plusDays(21);

            // Clear old items
            endDayBox.removeAllItems();
            endMonthBox.removeAllItems();
            endYearBox.removeAllItems();

            // Fill year & month for range between startDate and maxEndDate
            LocalDate current = startDate;
            while (!current.isAfter(maxEndDate)) {
                // year
                if (((DefaultComboBoxModel<Integer>) endYearBox.getModel()).getIndexOf(current.getYear()) == -1) {
                    endYearBox.addItem(current.getYear());
                }
                // month
                if (((DefaultComboBoxModel<Integer>) endMonthBox.getModel())
                        .getIndexOf(current.getMonthValue()) == -1) {
                    endMonthBox.addItem(current.getMonthValue());
                }
                // day
                endDayBox.addItem(current.getDayOfMonth());

                current = current.plusDays(1);
            }

            if (endDayBox.getItemCount() > 0) {
                endDayBox.setSelectedIndex(0);
            }

        };

        // Attach listeners so whenever Start Date changes, End Date updates
        ActionListener listener = e -> updateEndDate.run();
        startDayBox.addActionListener(listener);
        startMonthBox.addActionListener(listener);
        startYearBox.addActionListener(listener);

        // Initialize End Date options
        updateEndDate.run();

        // Reason
        JLabel reasonLabel = new JLabel("Reason:");
        reasonLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 2;
        centerPanel.add(reasonLabel, gbc);

        JTextField reasonField = new JTextField(25);
        gbc.gridx = 1;
        centerPanel.add(reasonField, gbc);

        // Email
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 3;
        centerPanel.add(emailLabel, gbc);

        JTextField emailField = new JTextField(25);
        gbc.gridx = 1;
        centerPanel.add(emailField, gbc);

        // Terms Approval
        JLabel approvalLabel = new JLabel("Terms Approval:");
        approvalLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 4;
        centerPanel.add(approvalLabel, gbc);

        JCheckBox approvalCheck = new JCheckBox("✅ I have read the terms.");
        approvalCheck.setBackground(Color.WHITE);
        gbc.gridx = 1;
        centerPanel.add(approvalCheck, gbc);

        // Submit Button
        JButton submitButton = new JButton("📨 Submit Request");
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitButton.setBackground(new Color(25, 118, 210));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(submitButton, gbc);

        frame.add(centerContainer, BorderLayout.CENTER);

        // South Panel (Back + Logout)
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        southPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Color.LIGHT_GRAY));
        JButton logoutButton = new JButton("🔓 Logout");
        logoutButton.setBackground(Color.RED);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        southPanel.add(logoutButton);
        frame.add(southPanel, BorderLayout.SOUTH);

        // ===== Database Load Employee Info =====
        try {
            Connection conn = DBConnection.connect();
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM employees WHERE id = ?");
            pst.setInt(1, empId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                nameLabel.setText("Name: " + rs.getString("name"));
                idLabel.setText("ID: " + rs.getInt("id"));
                postLabel.setText("Post: " + rs.getString("post"));
                postingLabel.setText("P.Address: " + rs.getString("present_address"));
                branchLabel.setText("C.Address: " + rs.getString("current_address"));

                InputStream is = rs.getBinaryStream("photo");
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    Image scaledImg = img.getScaledInstance(emphoto.getPreferredSize().width,
                            emphoto.getPreferredSize().height, Image.SCALE_SMOOTH);
                    emphoto.setIcon(new ImageIcon(scaledImg));
                    emphoto.setText(null);
                } else {
                    emphoto.setText("No Photo");
                }

                String post = rs.getString("post").toLowerCase();
                if (post.equals("principal")) {
                    JButton backBtn = new JButton("\uD83D\uDD19 Go Admin Dashboard");
                    southPanel.add(backBtn);
                    backBtn.addActionListener(e -> {
                        new AdminDashboard(empId);
                        frame.dispose();
                    });
                } else if (post.equals("chief instructor")) {
                    JButton backBtn = new JButton("\uD83D\uDD19 Go Manager Dashboard");
                    southPanel.add(backBtn);
                    backBtn.addActionListener(e -> {
                        new ManagerDashboard(empId);
                        frame.dispose();
                    });
                }
            }

            conn.close();
        } catch (Exception e) {
            nameLabel.setText("Error: " + e.getMessage());
            emphoto.setText("Error loading photo");
            e.printStackTrace();
        }

        // ===== Logout Button =====

        logoutButton.addActionListener(e -> {
            frame.dispose(); // Close dashboard
            new LoginForm(); // Go back to login
        });

        // ===== Submit Action =====
        submitButton.addActionListener(e -> {
            int sDay = (int) startDayBox.getSelectedItem();
            int sMonth = (int) startMonthBox.getSelectedItem();
            int sYear = (int) startYearBox.getSelectedItem();

            int eDay = (int) endDayBox.getSelectedItem();
            int eMonth = (int) endMonthBox.getSelectedItem();
            int eYear = (int) endYearBox.getSelectedItem();

            LocalDate startDate = LocalDate.of(sYear, sMonth, sDay);
            LocalDate endDate = LocalDate.of(eYear, eMonth, eDay);

            if (endDate.isBefore(startDate)) {
                JOptionPane.showMessageDialog(frame, "End date cannot be before start date.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            if (days > 21) {
                JOptionPane.showMessageDialog(frame, "You can only request a maximum of 21 days.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String reason = reasonField.getText().trim();
            String email = emailField.getText().trim();

            if (reason.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!approvalCheck.isSelected()) {
                JOptionPane.showMessageDialog(frame, "You must approve the terms.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = DBConnection.connect();
                    PreparedStatement pst = conn.prepareStatement(
                            "INSERT INTO holiday_requests (emp_id, startdate, enddate, reason, days, email, approved, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                pst.setInt(1, empId);
                pst.setString(2, startDate.toString());
                pst.setString(3, endDate.toString());
                pst.setString(4, reason);
                pst.setInt(5, (int) days);
                pst.setString(6, email);
                pst.setBoolean(7, false);
                pst.setString(8, "requested");
                pst.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Holiday request submitted successfully!");
                reasonField.setText("");
                emailField.setText("");
                approvalCheck.setSelected(false);

          

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Submission failed: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        southPanel.add(logoutButton);
        frame.setVisible(true);
    }
}