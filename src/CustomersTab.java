import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomersTab extends JPanel {

    OrdersTab ordersTab = new OrdersTab();

    Connection connection = null;
    PreparedStatement statement = null;
    ResultSet result = null;
    String sql;
    int id = -1;

    //panels
    JPanel topPanel = new JPanel();
    JPanel middlePanel = new JPanel();
    JPanel bottomPanel = new JPanel();

    //labels
    JLabel firstNameL = new JLabel("First name:");
    JLabel lastNameL = new JLabel("Last name:");
    JLabel emailL = new JLabel("Email:");

    //text fields
    JTextField firstNameTF = new JTextField();
    JTextField lastNameTF = new JTextField();
    JTextField emailTF = new JTextField();

    //buttons
    JButton addButton = new JButton("Add");
    JButton updateButton = new JButton("Update");
    JButton deleteButton = new JButton("Delete");
    JButton searchButton = new JButton("Search");
    JButton refreshButton = new JButton("Refresh");

    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);

    public CustomersTab(OrdersTab ordersTab) {
        this.ordersTab = ordersTab;
        setLayout(new GridLayout(3,1));

        //top panel
        topPanel.setLayout(new GridLayout(3,2));
        topPanel.add(firstNameL);
        topPanel.add(firstNameTF);
        topPanel.add(lastNameL);
        topPanel.add(lastNameTF);
        topPanel.add(emailL);
        topPanel.add(emailTF);

        //middle panel
        middlePanel.add(addButton);
        middlePanel.add(updateButton);
        middlePanel.add(deleteButton);
        middlePanel.add(searchButton);
        middlePanel.add(refreshButton);

        addButton.addActionListener(new AddAction());
        updateButton.addActionListener(new UpdateAction());
        deleteButton.addActionListener(new DeleteAction());
        searchButton.addActionListener(new SearchByFirstName());
        refreshButton.addActionListener(new RefreshAction());

        //bottom panel
        bottomPanel.setLayout(new BorderLayout());
        bottomPanel.add(scroll, BorderLayout.CENTER);

        add(topPanel);
        add(middlePanel);
        add(bottomPanel);

        table.addMouseListener(new MouseAction());
        refreshTable();
    }

    void refreshTable() {
        connection = DBConnection.getConnection();
        sql = "select * from customers";
        try {
            statement = connection.prepareStatement(sql);
            result = statement.executeQuery();
            table.setModel(new MyModel(result));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    void clearForm() {
        firstNameTF.setText("");
        lastNameTF.setText("");
        emailTF.setText("");
    }

    class AddAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "insert into customers (fname, lname, email) values (?, ?, ?)";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, firstNameTF.getText());
                statement.setString(2, lastNameTF.getText());
                statement.setString(3, emailTF.getText());
                statement.execute();

                refreshTable();
                clearForm();
                ordersTab.refreshCustomerEmailsCombo();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class UpdateAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "update customers set fname = ?, lname = ?, email = ? where customer_id = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, firstNameTF.getText());
                statement.setString(2, lastNameTF.getText());
                statement.setString(3, emailTF.getText());
                statement.setInt(4, id);
                statement.execute();

                refreshTable();
                clearForm();
                ordersTab.refreshCustomerEmailsCombo();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class DeleteAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "delete from customers where customer_id = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setInt(1, id);
                statement.execute();
                refreshTable();
                clearForm();
                id = -1;
                ordersTab.refreshCustomerEmailsCombo();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class SearchByFirstName implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "select * from customers where fname = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, firstNameTF.getText());
                result = statement.executeQuery();
                table.setModel(new MyModel(result));
                clearForm();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class RefreshAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            refreshTable();
        }
    }

    class MouseAction implements MouseListener{
        @Override
        public void mouseClicked(MouseEvent e) {
            int row = table.getSelectedRow();
            id = Integer.parseInt(table.getValueAt(row, 0).toString());
            firstNameTF.setText(table.getValueAt(row, 1).toString());
            lastNameTF.setText(table.getValueAt(row, 2).toString());
            emailTF.setText(table.getValueAt(row, 3).toString());
        }

        @Override
        public void mousePressed(MouseEvent e) {

        }

        @Override
        public void mouseReleased(MouseEvent e) {

        }

        @Override
        public void mouseEntered(MouseEvent e) {

        }

        @Override
        public void mouseExited(MouseEvent e) {

        }
    }
}
