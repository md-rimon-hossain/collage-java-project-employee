import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class LoginForm extends JFrame {
    JTextField empIdField, emailField;
    JPasswordField passwordField;
    JButton loginBtn, signupBtn;

    public LoginForm() {
        setTitle("Employee Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(220, 220, 220));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("🌈 Employee Login 🌈");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.DARK_GRAY);

        empIdField = createTextField();
        emailField = createTextField();
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        loginBtn = new JButton("🔑 Login");
        signupBtn = new JButton("📝 Signup");

        styleButton(loginBtn, new Color(102, 255, 178));
        styleButton(signupBtn, new Color(255, 153, 255));

        JPanel formPanel = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(255, 102, 178, 120);
                Color color2 = new Color(102, 178, 255, 120);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                super.paintComponent(g);
            }
        };

        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        formPanel.setPreferredSize(new Dimension(500, 450));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        addLabel(formPanel, gbc, "Employee ID:*");
        formPanel.add(empIdField, gbc);

        gbc.gridy++;
        addLabel(formPanel, gbc, "Email:*");
        formPanel.add(emailField, gbc);

        gbc.gridy++;
        addLabel(formPanel, gbc, "Password:*");
        formPanel.add(passwordField, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(loginBtn, gbc);

        gbc.gridy++;
        formPanel.add(signupBtn, gbc);

        mainPanel.add(formPanel);
        add(mainPanel);

        // Enter Key Navigation
        empIdField.addActionListener(e -> emailField.requestFocus());
        emailField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> login());

        // handle login button click
        loginBtn.addActionListener(e -> login());


        signupBtn.addActionListener(e -> {
            new SignupForm();
            dispose();
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    JTextField createTextField() {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        return tf;
    }

    void addLabel(JPanel panel, GridBagConstraints gbc, String text) {
        gbc.gridx = 0;
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Color.BLACK);
        panel.add(lbl, gbc);
        gbc.gridx = 1;
    }

    void styleButton(JButton btn, Color bg) {
        btn.setPreferredSize(new Dimension(220, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    void login() {
        String empId = empIdField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (empId.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ All fields are required!");
            return;
        }

        try (Connection conn = DBConnection.connect()) {
            String query = "SELECT * FROM users WHERE emp_id = ? AND email = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, empId);
            stmt.setString(2, email);
            stmt.setString(3, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                int empid = rs.getInt("emp_id");
                JOptionPane.showMessageDialog(this, "✅ Login successful as " + role + "!");

                switch (role.toLowerCase()) {
                    case "Principal":
                        new AdminDashboard(empid);
                        break;
                    case "Chief Instructor":
                        new ManagerDashboard(empid);
                        break;
                    default:
                        new EmployeeInfo(empid); // Regular employee
                        break;
                }

                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid credentials!");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
