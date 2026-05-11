import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        JFrame frame = new JFrame("Student Enrollment System");

        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel("STUDENT ENROLLMENT SYSTEM");
        title.setBounds(180, 50, 300, 30);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(220, 120, 120, 40);

        frame.add(title);
        frame.add(btnLogin);

        frame.setVisible(true);
    }
}