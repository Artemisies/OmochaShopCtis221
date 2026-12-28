package com.omochashop.gui;

import com.omochashop.event.ShopEvent;
import com.omochashop.event.ShopListener;
import com.omochashop.exception.ShopException;
import com.omochashop.model.OmochaShop;
import com.omochashop.model.Toy;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * Main window for browsing, searching, sorting, and managing toys.
 */
public class MainFrame extends JFrame implements ShopListener {
    private OmochaShop shop;
    private JTextField searchField = new JTextField(16);
    private JComboBox<String> sortBox = new JComboBox<>(new String[] {"ID", "Name", "Price", "Stock"});
    private JList<Toy> toyList = new JList<>();
    private JTextArea messageArea = new JTextArea(8, 60);

    private AddToyFrame addToyFrame;
    private CustomerFrame customerFrame;
    private SaleFrame saleFrame;

    public MainFrame(OmochaShop shop) {
        this.shop = shop;
        this.addToyFrame = new AddToyFrame(shop);
        this.customerFrame = new CustomerFrame(shop);
        this.saleFrame = new SaleFrame(shop);

        setTitle(shop.getName());
        setLayout(new BorderLayout(8, 8));
        add(buildSearchPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);
        setSize(820, 560);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeProgram();
            }
        });

        shop.addListener(this);
        refreshToys();
    }

    private JPanel buildSearchPanel() {
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> refreshToys());
        searchField.addActionListener(e -> refreshToys());
        sortBox.addActionListener(e -> refreshToys());

        JPanel panel = new JPanel();
        panel.add(new JLabel("Search:"));
        panel.add(searchField);
        panel.add(searchBtn);
        panel.add(new JLabel("Sort by:"));
        panel.add(sortBox);
        return panel;
    }

    private JPanel buildCenterPanel() {
        toyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        toyList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        messageArea.setEditable(false);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        panel.add(new JScrollPane(toyList), BorderLayout.CENTER);
        panel.add(new JScrollPane(messageArea), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel();

        JButton addBtn = new JButton("Add Toy");
        addBtn.addActionListener(e -> {
            addToyFrame.clearForm();
            addToyFrame.setVisible(true);
            addToyFrame.toFront();
        });

        JButton deleteBtn = new JButton("Delete Toy");
        deleteBtn.addActionListener(e -> deleteToy());

        JButton stockBtn = new JButton("Change Stock");
        stockBtn.addActionListener(e -> changeStock());

        JButton detailsBtn = new JButton("Display Details");
        detailsBtn.addActionListener(e -> displayDetails());

        JButton customersBtn = new JButton("Customers");
        customersBtn.addActionListener(e -> {
            customerFrame.setVisible(true);
            customerFrame.toFront();
        });

        JButton salesBtn = new JButton("Sales");
        salesBtn.addActionListener(e -> {
            saleFrame.setVisible(true);
            saleFrame.toFront();
        });

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> saveData());

        panel.add(addBtn);
        panel.add(deleteBtn);
        panel.add(stockBtn);
        panel.add(detailsBtn);
        panel.add(customersBtn);
        panel.add(salesBtn);
        panel.add(saveBtn);
        return panel;
    }

    @Override
    public void shopChanged(ShopEvent<?> event) {
        messageArea.append(event + "\n");
        refreshToys();
    }

    private void refreshToys() {
        Toy selected = toyList.getSelectedValue();
        String sortBy = (String) sortBox.getSelectedItem();
        toyList.setListData(shop.searchToys(searchField.getText(), sortBy));
        toyList.setSelectedValue(selected, true);
    }

    private Toy getSelectedToy() {
        Toy toy = toyList.getSelectedValue();
        if (toy == null) {
            JOptionPane.showMessageDialog(this, "Please select a toy from the list first.");
        }
        return toy;
    }

    private void deleteToy() {
        Toy toy = getSelectedToy();
        if (toy == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + toy.getName() + "?",
                "Delete Toy", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                shop.removeToy(toy);
            } catch (ShopException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void changeStock() {
        Toy toy = getSelectedToy();
        if (toy == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(this, "How many pieces to add? (use -2 to remove 2)");
        if (input == null) {
            return;
        }
        try {
            int amount = Integer.parseInt(input.trim());
            shop.updateStock(toy, amount);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a whole number.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (ShopException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayDetails() {
        Toy toy = getSelectedToy();
        if (toy != null) {
            messageArea.append("\n" + toy.getDetails() + "\n");
        }
    }

    private boolean saveData() {
        try {
            shop.save();
            messageArea.append("Data saved.\n");
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void closeProgram() {
        int answer = JOptionPane.showConfirmDialog(this, "Save before closing?",
                "Close", JOptionPane.YES_NO_CANCEL_OPTION);
        if (answer == JOptionPane.NO_OPTION || (answer == JOptionPane.YES_OPTION && saveData())) {
            System.exit(0);
        }
    }
}
