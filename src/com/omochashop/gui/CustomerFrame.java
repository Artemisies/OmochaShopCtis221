package com.omochashop.gui;

import com.omochashop.event.ShopEvent;
import com.omochashop.event.ShopListener;
import com.omochashop.exception.ShopException;
import com.omochashop.model.Customer;
import com.omochashop.model.OmochaShop;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * Window for viewing, adding, searching, and deleting customers.
 */
public class CustomerFrame extends JFrame implements ShopListener {
    private OmochaShop shop;
    private JList<Customer> customerList = new JList<>();
    private JTextField idField = new JTextField(16);
    private JTextField nameField = new JTextField(16);
    private JTextField contactField = new JTextField(16);

    public CustomerFrame(OmochaShop shop) {
        this.shop = shop;
        setTitle("Customers");
        customerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton addBtn = new JButton("Add");
        JButton findBtn = new JButton("Find by ID");
        JButton deleteBtn = new JButton("Delete Selected");
        addBtn.addActionListener(e -> addCustomer());
        findBtn.addActionListener(e -> findCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("ID (e.g. CUST-005):"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("E-mail or phone:"));
        form.add(contactField);

        JPanel buttons = new JPanel();
        buttons.add(addBtn);
        buttons.add(findBtn);
        buttons.add(deleteBtn);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(form, BorderLayout.NORTH);
        content.add(new JScrollPane(customerList), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        add(content);
        setSize(520, 380);
        setLocationRelativeTo(null);

        shop.addListener(this);
        customerList.setListData(shop.getCustomers());
    }

    @Override
    public void shopChanged(ShopEvent<?> event) {
        customerList.setListData(shop.getCustomers());
    }

    private void addCustomer() {
        try {
            Customer c = new Customer(idField.getText(), nameField.getText(), contactField.getText(), 0);
            shop.addCustomer(c);
            idField.setText("");
            nameField.setText("");
            contactField.setText("");
        } catch (ShopException e) {
            showError(e.getMessage());
        }
    }

    private void findCustomer() {
        Customer customer = shop.findCustomer(idField.getText());
        if (customer == null) {
            showError("No customer found with this ID.");
        } else {
            customerList.setSelectedValue(customer, true);
        }
    }

    private void deleteCustomer() {
        Customer customer = customerList.getSelectedValue();
        if (customer == null) {
            showError("Please select a customer from the list first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + customer.getName() + "?",
                "Delete Customer", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                shop.removeCustomer(customer);
            } catch (ShopException e) {
                showError(e.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
