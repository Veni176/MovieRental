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

public class OrdersTab extends JPanel {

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
    JLabel customerEmailL = new JLabel("Customer email:");
    JLabel movieNameL = new JLabel("Movie:");

    //combo boxes
    JComboBox customerEmailCombo = new JComboBox<String>();
    JComboBox movieNameCombo =new JComboBox<String>();

    //buttons
    JButton addButton = new JButton("Add");
    JButton updateButton = new JButton("Update");
    JButton deleteButton = new JButton("Delete");
    JButton searchButton = new JButton("Search");
    JButton refreshButton = new JButton("Refresh");

    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);

    public OrdersTab() {
        setLayout(new GridLayout(3, 1));

        //top panel
        topPanel.setLayout(new GridLayout(2, 2));
        topPanel.add(customerEmailL);
        topPanel.add(customerEmailCombo);
        topPanel.add(movieNameL);
        topPanel.add(movieNameCombo);

        //middle panel
        middlePanel.add(addButton);
        middlePanel.add(updateButton);
        middlePanel.add(deleteButton);
        middlePanel.add(searchButton);
        middlePanel.add(refreshButton);

        addButton.addActionListener(new AddAction());
        updateButton.addActionListener(new UpdateAction());
        deleteButton.addActionListener(new DeleteAction());
        searchButton.addActionListener(new SearchByTitle());
        refreshButton.addActionListener(new RefreshAction());

        //bottom panel
        bottomPanel.setLayout(new BorderLayout());
        bottomPanel.add(scroll, BorderLayout.CENTER);

        add(topPanel);
        add(middlePanel);
        add(bottomPanel);

        table.addMouseListener(new MouseAction());
        refreshCustomerEmailsCombo();
        refreshMovieNameCombo();
        refreshTable();
    }

    void refreshTable() {
        connection = DBConnection.getConnection();
        sql = "select o.id, c.fname, c.lname, m.title " +
                "from orders o " +
                "join customers c on o.customer_id = c.customer_id " +
                "join movies m on o.movie_id = m.movie_id";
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

    void refreshCustomerEmailsCombo() {
        customerEmailCombo.removeAllItems();
        Connection connection = DBConnection.getConnection();
        String sql = "select email from customers";
        String item = "";
        try {
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery();
            while (result.next()) {
                item = result.getString("email");
                customerEmailCombo.addItem(item);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    void refreshMovieNameCombo() {
        movieNameCombo.removeAllItems();
        Connection connection = DBConnection.getConnection();
        String sql = "select title from movies";
        String item = "";
        try {
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery();
            while (result.next()) {
                item = result.getString("title");
                movieNameCombo.addItem(item);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    class AddAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "insert into orders (customer_id, movie_id) " +
                    "select c.customer_id, m.movie_id " +
                    "from customers c, movies m " +
                    "where c.email = ? and m.title = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, customerEmailCombo.getSelectedItem().toString());
                statement.setString(2, movieNameCombo.getSelectedItem().toString());
                statement.execute();
                refreshTable();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class UpdateAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "update orders set " +
                    "customer_id = (select customer_id from customers where email = ?), " +
                    "movie_id = (select movie_id from movies where title = ?) " +
                    "where id = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, customerEmailCombo.getSelectedItem().toString());
                statement.setString(2, movieNameCombo.getSelectedItem().toString());
                statement.setInt(3, id);
                statement.execute();
                refreshTable();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class DeleteAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "delete from orders where id = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setInt(1, id);
                statement.execute();
                refreshTable();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class SearchByTitle implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "select id, c.fname, c.lname, m.title " +
                    "from orders o " +
                    "join customers c on o.customer_id=c.customer_id " +
                    "join movies m on o.movie_id=m.movie_id " +
                    "where m.title = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, movieNameCombo.getSelectedItem().toString());
                result = statement.executeQuery();
                table.setModel(new MyModel(result));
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

    class MouseAction implements MouseListener {
        @Override
        public void mouseClicked(MouseEvent e) {
            int row = table.getSelectedRow();
            id = Integer.parseInt(table.getValueAt(row, 0).toString());
            String email = table.getValueAt(row, 1).toString();
            String title = table.getValueAt(row, 2).toString();

            customerEmailCombo.setSelectedItem(email);
            movieNameCombo.setSelectedItem(title);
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
