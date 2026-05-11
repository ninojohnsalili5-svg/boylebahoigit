import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentEnrollmentSystem extends JFrame {

    // ================= LOGIN =================
    JPanel loginPanel, mainPanel;

    JTextField txtUser;
    JPasswordField txtPass;
    JCheckBox chkShow;
    JComboBox<String> cboRole;
    JButton btnLogin;

    // ================= CRUD =================
    JTextField txtId, txtName, txtCourse, txtYear, txtAddress, txtContact, txtSearch;

    // ================= TRANSACTION =================
    JTextField txtProduct, txtQty, txtPrice, txtCash, txtChange;
    JLabel lblTotal;

    JTable table, orderTable;
    DefaultTableModel model, orderModel;

    Connection conn;
    double grandTotal = 0;

    public StudentEnrollmentSystem() {

        setTitle("Enrollment + POS System");
        setSize(1200, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new CardLayout());

        // ================= DB =================
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/student_enrollment",
                    "root",
                    ""
            );

        } catch(Exception e){
            JOptionPane.showMessageDialog(this,"DB Connection Failed");
        }

        // ================= LOGIN =================
        loginPanel = new JPanel(new GridLayout(5,2));

        txtUser = new JTextField();
        txtPass = new JPasswordField();
        chkShow = new JCheckBox("Show Password");
        cboRole = new JComboBox<>(new String[]{"Admin","Cashier"});
        btnLogin = new JButton("Login");

        loginPanel.add(new JLabel("Username:")); loginPanel.add(txtUser);
        loginPanel.add(new JLabel("Password:")); loginPanel.add(txtPass);
        loginPanel.add(chkShow); loginPanel.add(new JLabel(""));
        loginPanel.add(new JLabel("Role:")); loginPanel.add(cboRole);
        loginPanel.add(new JLabel("")); loginPanel.add(btnLogin);

        add(loginPanel);

        chkShow.addActionListener(e -> {
            if(chkShow.isSelected()) txtPass.setEchoChar((char)0);
            else txtPass.setEchoChar('*');
        });

        // ================= MAIN =================
        mainPanel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("STUDENT ENROLLMENT & POS SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(title, BorderLayout.NORTH);

        // ================= FORM =================
        JPanel form = new JPanel(new GridLayout(7,2));

        txtId = new JTextField();
        txtName = new JTextField();
        txtCourse = new JTextField();
        txtYear = new JTextField();
        txtAddress = new JTextField();
        txtContact = new JTextField();
        txtSearch = new JTextField();

        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Name:")); form.add(txtName);
        form.add(new JLabel("Course:")); form.add(txtCourse);
        form.add(new JLabel("Year:")); form.add(txtYear);
        form.add(new JLabel("Address:")); form.add(txtAddress);
        form.add(new JLabel("Contact:")); form.add(txtContact);
        form.add(new JLabel("Search:")); form.add(txtSearch);

        mainPanel.add(form, BorderLayout.WEST);

        // ================= TABLE =================
        model = new DefaultTableModel(new String[]{
                "ID","Name","Course","Year","Address","Contact"
        },0);

        table = new JTable(model);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // ================= ORDER TABLE =================
        orderModel = new DefaultTableModel(new String[]{
                "Product","Qty","Price","Total"
        },0);

        orderTable = new JTable(orderModel);

        // ================= TRANSACTION =================
        JPanel trans = new JPanel(new GridLayout(8,2));

        txtProduct = new JTextField();
        txtQty = new JTextField();
        txtPrice = new JTextField();
        txtCash = new JTextField();
        txtChange = new JTextField();
        txtChange.setEditable(false);

        lblTotal = new JLabel("Total: 0");

        JButton btnAddOrder = new JButton("Add Order");
        JButton btnPay = new JButton("Pay & Receipt");

        trans.add(new JLabel("Product:")); trans.add(txtProduct);
        trans.add(new JLabel("Qty:")); trans.add(txtQty);
        trans.add(new JLabel("Price:")); trans.add(txtPrice);
        trans.add(btnAddOrder); trans.add(lblTotal);
        trans.add(new JLabel("Cash:")); trans.add(txtCash);
        trans.add(new JLabel("Change:")); trans.add(txtChange);
        trans.add(btnPay); trans.add(new JLabel(""));

        mainPanel.add(trans, BorderLayout.EAST);

        add(mainPanel);
        mainPanel.setVisible(false);

        // ================= LOGIN ACTION =================
        btnLogin.addActionListener(e -> {

            try {

                PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM users WHERE username=? AND password=? AND role=?"
                );

                ps.setString(1,txtUser.getText());
                ps.setString(2,new String(txtPass.getPassword()));
                ps.setString(3,cboRole.getSelectedItem().toString());

                ResultSet rs = ps.executeQuery();

                if(rs.next()){
                    JOptionPane.showMessageDialog(this,"Login Success");
                    loginPanel.setVisible(false);
                    mainPanel.setVisible(true);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this,"Invalid Login");
                }

            } catch(Exception ex){ ex.printStackTrace(); }
        });

        // ================= ADD ORDER =================
        btnAddOrder.addActionListener(e -> {

            int qty = Integer.parseInt(txtQty.getText());
            double price = Double.parseDouble(txtPrice.getText());

            double total = qty * price;

            orderModel.addRow(new Object[]{
                    txtProduct.getText(),
                    qty,
                    price,
                    total
            });

            updateTotal();
        });

        // ================= PAYMENT + RECEIPT =================
        btnPay.addActionListener(e -> {

            double cash = Double.parseDouble(txtCash.getText());
            double change = cash - grandTotal;

            txtChange.setText(""+change);

            String receipt = "===== RECEIPT =====\n";

            for(int i=0;i<orderModel.getRowCount();i++){
                receipt += orderModel.getValueAt(i,0)+" x"+
                        orderModel.getValueAt(i,1)+" = "+
                        orderModel.getValueAt(i,3)+"\n";
            }

            receipt += "------------------\n";
            receipt += "TOTAL: "+grandTotal+"\n";
            receipt += "CASH: "+cash+"\n";
            receipt += "CHANGE: "+change+"\n";

            JOptionPane.showMessageDialog(this,receipt);

            // ================= INVENTORY UPDATE =================
            try {
                for(int i=0;i<orderModel.getRowCount();i++){

                    String product = orderModel.getValueAt(i,0).toString();
                    int qty = Integer.parseInt(orderModel.getValueAt(i,1).toString());

                    PreparedStatement ps = conn.prepareStatement(
                            "UPDATE products SET stock=stock-? WHERE product_name=?"
                    );

                    ps.setInt(1,qty);
                    ps.setString(2,product);

                    ps.executeUpdate();
                }

                checkLowStock();

            } catch(Exception ex){ ex.printStackTrace(); }
        });

        // ================= CRUD =================
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnSearch = new JButton("Search");
        JButton btnClear = new JButton("Clear");

        JPanel btnPanel = new JPanel();

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnSearch);
        btnPanel.add(btnClear);

        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        // ADD
        btnAdd.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO students VALUES(NULL,?,?,?,?,?,?)"
                );

                ps.setString(1,txtId.getText());
                ps.setString(2,txtName.getText());
                ps.setString(3,txtCourse.getText());
                ps.setString(4,txtYear.getText());
                ps.setString(5,txtAddress.getText());
                ps.setString(6,txtContact.getText());

                ps.executeUpdate();
                loadData();

            } catch(Exception ex){ ex.printStackTrace(); }
        });

        // UPDATE
        btnUpdate.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE students SET full_name=?,course=?,year_level=?,address=?,contact=? WHERE student_id=?"
                );

                ps.setString(1,txtName.getText());
                ps.setString(2,txtCourse.getText());
                ps.setString(3,txtYear.getText());
                ps.setString(4,txtAddress.getText());
                ps.setString(5,txtContact.getText());
                ps.setString(6,txtId.getText());

                ps.executeUpdate();
                loadData();

            } catch(Exception ex){ ex.printStackTrace(); }
        });

        // DELETE
        btnDelete.addActionListener(e -> {

            int c = JOptionPane.showConfirmDialog(this,"Delete?");
            if(c==JOptionPane.YES_OPTION){

                try {
                    PreparedStatement ps = conn.prepareStatement(
                            "DELETE FROM students WHERE student_id=?"
                    );

                    ps.setString(1,txtId.getText());
                    ps.executeUpdate();
                    loadData();

                } catch(Exception ex){ ex.printStackTrace(); }
            }
        });

        // SEARCH
        btnSearch.addActionListener(e -> {

            try {
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM students WHERE full_name LIKE ?"
                );

                ps.setString(1,"%"+txtSearch.getText()+"%");

                ResultSet rs = ps.executeQuery();

                model.setRowCount(0);

                while(rs.next()){
                    model.addRow(new Object[]{
                            rs.getString(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getString(4),
                            rs.getString(5),
                            rs.getString(6)
                    });
                }

            } catch(Exception ex){ ex.printStackTrace(); }
        });

        // CLEAR
        btnClear.addActionListener(e -> clear());
    }

    void updateTotal(){
        double total = 0;

        for(int i=0;i<orderModel.getRowCount();i++){
            total += Double.parseDouble(orderModel.getValueAt(i,3).toString());
        }

        double vat = total * 0.12;
        grandTotal = total + vat;

        lblTotal.setText("Total: "+grandTotal);
    }

    void checkLowStock(){
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM products");

            while(rs.next()){
                if(rs.getInt("stock") <= 5){
                    JOptionPane.showMessageDialog(this,
                            "LOW STOCK: "+rs.getString("product_name"));
                }
            }

        } catch(Exception e){ e.printStackTrace(); }
    }

    void loadData(){

        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM students");

            model.setRowCount(0);

            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getString(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6)
                });
            }

        } catch(Exception e){ e.printStackTrace(); }
    }

    void clear(){
        txtId.setText("");
        txtName.setText("");
        txtCourse.setText("");
        txtYear.setText("");
        txtAddress.setText("");
        txtContact.setText("");
        txtSearch.setText("");
    }

    public static void main(String[] args) {
        new StudentEnrollmentSystem().setVisible(true);
    }
}