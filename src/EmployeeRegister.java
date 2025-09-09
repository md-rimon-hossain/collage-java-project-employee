import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.*;

public class EmployeeRegister extends JFrame implements ActionListener {

    JTextField empIdField, nameField, paField, caField;
    JComboBox<String> postCombo;
    JButton choosePhotoBtn, registerBtn, backBtn;
    File selectedPhoto;
    Connection conn;

    EmployeeRegister() {
        setTitle("Employee Registration 📝");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(240, 248, 255));
        add(background);

        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(400, 500));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 255), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        background.add(card);

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);

        JLabel idLabel = new JLabel("Employee ID:");
        idLabel.setFont(labelFont);
        idLabel.setBounds(30, 20, 100, 25);
        card.add(idLabel);

        empIdField = new JTextField(generateEmpId());
        empIdField.setEditable(false);
        empIdField.setBounds(140, 20, 200, 28);
        card.add(empIdField);

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(labelFont);
        nameLabel.setBounds(30, 65, 100, 25);
        card.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(140, 65, 200, 28);
        card.add(nameField);

        JLabel postLabel = new JLabel("Post:");
        postLabel.setFont(labelFont);
        postLabel.setBounds(30, 110, 100, 25);
        card.add(postLabel);

        String[] posts = {"Principal", "Chief Instructor", "Instructor", "Junior Instructor", "Craft  Instructor"};
        
        postCombo = new JComboBox<>(posts);
        postCombo.setBounds(140, 110, 200, 28);
        card.add(postCombo);

        JLabel paLabel = new JLabel("Present Address:");
        paLabel.setFont(labelFont);
        paLabel.setBounds(30, 155, 120, 25);
        card.add(paLabel);

        paField = new JTextField();
        paField.setBounds(140, 155, 200, 28);
        card.add(paField);

        JLabel caLabel = new JLabel("Current Address:");
        caLabel.setFont(labelFont);
        caLabel.setBounds(30, 200, 120, 25);
        card.add(caLabel);

        caField = new JTextField();
        caField.setBounds(140, 200, 200, 28);
        card.add(caField);

        choosePhotoBtn = new JButton("Choose Photo 📷");
        choosePhotoBtn.setBounds(140, 250, 200, 30);
        choosePhotoBtn.setBackground(new Color(240, 240, 255));
        choosePhotoBtn.setFocusPainted(false);
        choosePhotoBtn.addActionListener(this);
        card.add(choosePhotoBtn);

        registerBtn = new JButton("Register ✅");
        registerBtn.setBounds(140, 310, 200, 40);
        registerBtn.setBackground(new Color(144, 238, 144));
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(this);
        card.add(registerBtn);

        registerBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                registerBtn.setBackground(new Color(102, 205, 170));
            }
            public void mouseExited(MouseEvent e) {
                registerBtn.setBackground(new Color(144, 238, 144));
            }
        });

        backBtn = new JButton("Back to Signup");
        backBtn.setBounds(140, 370, 200, 35);
        backBtn.setBackground(new Color(255, 153, 255));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            new SignupForm();
            dispose();
        });
        card.add(backBtn);

        connectDatabase();

        setVisible(true);
    }

    private String generateEmpId() {
        return String.valueOf(100000 + new Random().nextInt(900000));
    }

    public void connectDatabase() {
        try {
            conn = DBConnection.connect();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ DB Connection Error: " + e.getMessage());
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == choosePhotoBtn) {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                selectedPhoto = chooser.getSelectedFile();
            }
        } else if (e.getSource() == registerBtn) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO employees (id, name, post, photo, present_address, current_address) VALUES (?, ?, ?, ?, ?, ?)"
                );
                ps.setInt(1, Integer.parseInt(empIdField.getText()));
                ps.setString(2, nameField.getText());
                ps.setString(3, (String) postCombo.getSelectedItem());

                if (selectedPhoto != null) {
                    FileInputStream fis = new FileInputStream(selectedPhoto);
                    ps.setBinaryStream(4, fis, (int) selectedPhoto.length());
                } else {
                    ps.setNull(4, Types.BLOB);
                }

                ps.setString(5, paField.getText());
                ps.setString(6, caField.getText());

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "🎉 Successfully Registered!");
                empIdField.setText(generateEmpId());

                nameField.setText("");
                paField.setText("");
                caField.setText("");
                postCombo.setSelectedIndex(0);
                selectedPhoto = null;
                choosePhotoBtn.setText("Choose Photo 📷");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }
}
