package com.omochashop.gui;

import com.omochashop.event.ShopEvent;
import com.omochashop.event.ShopListener;
import com.omochashop.exception.ShopException;
import com.omochashop.model.Customer;
import com.omochashop.model.OmochaShop;
import com.omochashop.model.Sale;
import com.omochashop.model.Toy;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Window for processing sales and viewing receipts or sales reports.
 */
public class SaleFrame extends JFrame implements ShopListener {
    private OmochaShop shop;
    private JComboBox<Customer> customerBox = new JComboBox<>();
    private JComboBox<Toy> toyBox = new JComboBox<>();
    private JTextArea textArea = new JTextArea();

    public SaleFrame(OmochaShop shop) {
        this.shop = shop;
        setTitle("Sales");
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JButton sellBtn = new JButton("Sell");
        JButton reportBtn = new JButton("Display Report");
        sellBtn.addActionListener(e -> sellToy());
        reportBtn.addActionListener(e -> textArea.setText(shop.displayReport()));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        topPanel.add(customerBox);
        topPanel.add(toyBox);

        JPanel buttons = new JPanel();
        buttons.add(sellBtn);
        buttons.add(reportBtn);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(topPanel, BorderLayout.NORTH);
        content.add(new JScrollPane(textArea), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        add(content);
        setSize(620, 440);
        setLocationRelativeTo(null);

        shop.addListener(this);
        refreshBoxes();
    }

    @Override
    public void shopChanged(ShopEvent<?> event) {
        refreshBoxes();
    }

    private void refreshBoxes() {
        Object selectedCustomer = customerBox.getSelectedItem();
        Object selectedToy = toyBox.getSelectedItem();

        customerBox.setModel(new DefaultComboBoxModel<>(shop.getCustomers()));
        toyBox.setModel(new DefaultComboBoxModel<>(shop.searchToys("", "ID")));

        if (selectedCustomer != null) {
            customerBox.setSelectedItem(selectedCustomer);
        }
        if (selectedToy != null) {
            toyBox.setSelectedItem(selectedToy);
        }
    }

    private void sellToy() {
        try {
            Customer c = (Customer) customerBox.getSelectedItem();
            Toy t = (Toy) toyBox.getSelectedItem();
            Sale sale = shop.sellToy(c, t);
            textArea.setText(sale.getReceipt());
        } catch (ShopException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
