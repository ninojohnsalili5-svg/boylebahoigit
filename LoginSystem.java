import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginSystem extends JFrame {

    JTextField txtUser;
    JPasswordField txtPass;
    JButton btnLogin;

    public LoginSystem() {

        setTitle("Login System");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3,2,5,5));

        add(new JLabel("Username:"));
        txtUser = new JTextField();
        add(txtUser);

        add(new JLabel("Password:"));
        txtPass = new JPasswordField();
        add(txtPass);

        btnLogin = new JButton("Login");
        add(new JLabel(""));
        add(btnLogin);

        // ================= LOGIN ACTION =================
        btnLogin.addActionListener(e -> {

            String user = txtUser.getText();
            String pass = new String(txtPass.getPassword());

            // SIMPLE VALIDATION (can be DB later)
            if(user.equals("admin") && pass.equals("1234")) {

                JOptionPane.showMessageDialog(this, "Login Successful!");

                new StudentEnrollmentSystem().setVisible(true);
                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!");
            }
        });
    }

    public static void main(String[] args) {
        new LoginSystem().setVisible(true);
    }
}