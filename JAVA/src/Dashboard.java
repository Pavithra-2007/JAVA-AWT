import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("🏫 College Visitor Management Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color headerColor = new Color(25, 118, 210);
        Color bgColor = new Color(240, 247, 255);

        JPanel panel = new JPanel(new GridLayout(3, 1, 20, 20));
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));

        JLabel welcome = new JLabel("Welcome, Admin!", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcome.setForeground(headerColor);

        JButton visitorBtn = new JButton("🧾 Manage Visitors");
        visitorBtn.setBackground(headerColor);
        visitorBtn.setForeground(Color.WHITE);
        visitorBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        visitorBtn.addActionListener(this::openVisitorForm);

        JButton logoutBtn = new JButton("🚪 Logout");
        logoutBtn.setBackground(new Color(211, 47, 47));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logoutBtn.addActionListener(this::logout);

        panel.add(welcome);
        panel.add(visitorBtn);
        panel.add(logoutBtn);

        add(panel);
    }

    private void openVisitorForm() {
        new VisitorForm().setVisible(true);
        dispose();
    }

    private void openVisitorForm(ActionEvent e) {
        openVisitorForm();
    }

    private void logout() {
        new LoginPage().setVisible(true);
        dispose();
    }

    private void logout(ActionEvent e) {
        logout();
    }
}
