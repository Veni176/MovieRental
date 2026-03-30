import javax.swing.*;
import java.awt.*;

public class Frame extends JFrame {

    public Frame() {
        this.setSize(500,700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Movie Rentals");

        JTabbedPane tabs = new JTabbedPane();

        OrdersTab ordersTab = new OrdersTab();

        tabs.addTab("Movies", new MoviesTab(ordersTab));
        tabs.addTab("Customers", new CustomersTab(ordersTab));
        tabs.addTab("Orders", ordersTab);
        tabs.addTab("Reference", new ReferenceTab(ordersTab));

        this.add(tabs);
        this.setVisible(true);
    }
}
