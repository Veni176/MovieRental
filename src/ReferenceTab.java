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

public class ReferenceTab extends JPanel {

    OrdersTab ordersTab;

    Connection connection = null;
    PreparedStatement statement = null;
    ResultSet result = null;
    String sql = "";

    //panels
    JPanel topPanel = new JPanel();
    JPanel middlePanel = new JPanel();
    JPanel bottomPanel = new JPanel();

    //label
    JLabel minimumMinutesL = new JLabel("Minutes (more than):");

    //text field
    JTextField minimumMinutesTF = new JTextField();

    //buttons
    JButton searchButton = new JButton("Search");
    JButton refreshButton = new JButton("Refresh");

    JComboBox personCombo = new JComboBox<>();

    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);

    public ReferenceTab(OrdersTab ordersTab) {
        this.ordersTab = ordersTab;
        setLayout(new GridLayout(4, 1));

        //top panel
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        minimumMinutesL.setAlignmentX(Component.CENTER_ALIGNMENT);
        minimumMinutesTF.setAlignmentX(Component.CENTER_ALIGNMENT);
        minimumMinutesTF.setMaximumSize(new Dimension(200, 30));

        topPanel.add(minimumMinutesL);
        topPanel.add(minimumMinutesTF);

        personCombo.setPreferredSize(new Dimension(100, 25));
        topPanel.add(personCombo);

        //middle panel
        middlePanel.add(searchButton);
        middlePanel.add(refreshButton);

        searchButton.addActionListener(new SearchByMinutesAndNames());
        refreshButton.addActionListener(new RefreshAction());

        //bottom panel
        bottomPanel.setLayout(new BorderLayout());
        bottomPanel.add(scroll, BorderLayout.CENTER);

        add(topPanel);
        add(middlePanel);
        add(bottomPanel);

        table.addMouseListener(new MouseAction());
        refreshPersonCombo();
        refreshTable();
    }

    void refreshPersonCombo() {
        personCombo.removeAllItems();
        connection =DBConnection.getConnection();
        sql = "select distinct c.customer_id, c.fname, c.lname " +
                "from customers c " +
                "join orders o on o.customer_id=c.customer_id";
        String item = "";
        try {
            statement = connection.prepareStatement(sql);
            result = statement.executeQuery();
            while (result.next()) {
                item = result.getObject(1).toString() + ". " + result.getObject(2).toString() + " " + result.getObject(3).toString();
                personCombo.addItem(item);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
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

    class SearchByMinutesAndNames implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "select o.id, c.fname, c.lname, m.title, m.duration " +
                    "from orders o " +
                    "join customers c on o.customer_id=c.customer_id " +
                    "join movies m on o.movie_id=m.movie_id " +
                    "where c.customer_id = ? and m.duration > ?";
            try {
                statement = connection.prepareStatement(sql);
                String selected = personCombo.getSelectedItem().toString();
                int customerId = Integer.parseInt(selected.split("\\. ") [0]);
                statement.setInt(1, customerId);
                statement.setInt(2, Integer.parseInt(minimumMinutesTF.getText()));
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
            minimumMinutesTF.setText(table.getValueAt(row, 2).toString());
            String customers = table.getValueAt(row, 1).toString();

            personCombo.addItem(customers);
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
