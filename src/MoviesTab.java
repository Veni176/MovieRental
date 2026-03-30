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

public class MoviesTab extends JPanel {

    OrdersTab ordersTab;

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
    JLabel titleL = new JLabel("Title:");
    JLabel directorL = new JLabel("Director:");
    JLabel genreL = new JLabel("Genre:");
    JLabel durationL = new JLabel("Duration (in minutes):");
    JLabel oscarsL = new JLabel("Oscars:");

    //text fields
    JTextField titleTF = new JTextField();
    JTextField directorTF = new JTextField();
    JTextField durationTF = new JTextField();

    //oscars combo box
    String[] oscars = {"Yes", "No"};
    JComboBox<String> oscarsCombo = new JComboBox<>(oscars);

    //genre combo box
    String[] genre = {"Action", "Adventure", "Drama", "Comedy", "War", "Romance", "Sci-fi", "Horror"};
    JComboBox<String> genreCombo = new JComboBox<>(genre);

    //buttons
    JButton addButton = new JButton("Add");
    JButton updateButton = new JButton("Update");
    JButton deleteButton = new JButton("Delete");
    JButton searchButton = new JButton("Search");
    JButton refreshButton = new JButton("Refresh");

    JTable table = new JTable();
    JScrollPane scroll = new JScrollPane(table);

    public MoviesTab(OrdersTab ordersTab) {
        this.ordersTab = ordersTab;
        setLayout(new GridLayout(3,1));

        //top panel
        topPanel.setLayout(new GridLayout(5,2));
        topPanel.add(titleL);
        topPanel.add(titleTF);
        topPanel.add(directorL);
        topPanel.add(directorTF);
        topPanel.add(genreL);
        topPanel.add(genreCombo);
        topPanel.add(durationL);
        topPanel.add(durationTF);
        topPanel.add(oscarsL);
        topPanel.add(oscarsCombo);

        //middle panel
        middlePanel.add(addButton);
        middlePanel.add(updateButton);
        middlePanel.add(deleteButton);
        middlePanel.add(searchButton);
        middlePanel.add(refreshButton);

        addButton.addActionListener(new AddAction());
        updateButton.addActionListener(new UpdateAction());
        deleteButton.addActionListener(new DeleteAction());
        searchButton.addActionListener(new SearchByOscarsAction());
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

    public void refreshTable() {
        connection = DBConnection.getConnection();
        sql = "select * from movies";
        try {
            statement = connection.prepareStatement(sql);
            result = statement.executeQuery();
            table.setModel(new MyModel(result));
            table.revalidate();
            table.repaint();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void clearForm() {
        titleTF.setText("");
        directorTF.setText("");
        durationTF.setText("");
    }

    class AddAction implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "insert into movies (title, director, genre, duration, oscars) " +
                    "values(?, ?, ?, ?, ?)";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, titleTF.getText());
                statement.setString(2, directorTF.getText());
                statement.setString(3, genreCombo.getSelectedItem().toString());
                statement.setInt(4, Integer.parseInt(durationTF.getText()));
                statement.setString(5, oscarsCombo.getSelectedItem().toString());

                statement.execute();
                refreshTable();
                clearForm();
                ordersTab.refreshMovieNameCombo();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class UpdateAction implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "update movies set title = ?, director = ?, genre = ?, duration = ?, oscars = ? where movie_id = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, titleTF.getText());
                statement.setString(2, directorTF.getText());
                statement.setString(3, genreCombo.getSelectedItem().toString());
                statement.setInt(4, Integer.parseInt(durationTF.getText()));
                statement.setString(5, oscarsCombo.getSelectedItem().toString());
                statement.setInt(6, id);
                statement.execute();
                refreshTable();
                clearForm();
                ordersTab.refreshMovieNameCombo();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class DeleteAction implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "delete from movies where movie_id=?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setInt(1, id);
                statement.execute();
                refreshTable();
                clearForm();
                id = -1;
                ordersTab.refreshMovieNameCombo();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    class SearchByOscarsAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            connection = DBConnection.getConnection();
            sql = "select * from movies where oscars = ?";
            try {
                statement = connection.prepareStatement(sql);
                statement.setString(1, oscarsCombo.getSelectedItem().toString());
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

    class MouseAction implements MouseListener {
        @Override
        public void mouseClicked(MouseEvent e) {
            int row = table.getSelectedRow();
            id = Integer.parseInt(table.getValueAt(row,0).toString());
            titleTF.setText(table.getValueAt(row,1).toString());
            directorTF.setText(table.getValueAt(row,2).toString());
            durationTF.setText(table.getValueAt(row,4).toString());

            String genreValue = table.getValueAt(row, 3).toString();
            genreCombo.setSelectedItem(genreValue);

            if (table.getValueAt(row,5).toString().equalsIgnoreCase("Yes")) {
                oscarsCombo.setSelectedIndex(0);
            } else {
                oscarsCombo.setSelectedIndex(1);
            }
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