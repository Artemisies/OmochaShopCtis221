package com.omochashop.gui;

import com.omochashop.exception.ShopException;
import com.omochashop.model.LPS;
import com.omochashop.model.OmochaShop;
import com.omochashop.model.SylvanianFamilies;
import com.omochashop.model.Toy;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * window with form to add a new SYLVANIAAN or lps - nur
 */
public class AddToyFrame extends JFrame {
    private OmochaShop shop;
    private JComboBox<String> typeBox = new JComboBox<>(new String[] {"LPS", "Sylvanian Families"});
    private JTextField idField = new JTextField(16);
    private JTextField nameField = new JTextField(16);
    private JTextField priceField = new JTextField(16);
    private JTextField stockField = new JTextField(16);
    private JLabel extraLabel = new JLabel("Animal type:");
    private JTextField extraField = new JTextField(16);
    private JCheckBox extraBox = new JCheckBox("Bobble head");

    public AddToyFrame(OmochaShop shop) {
        this.shop = shop;
        setTitle("Add Toy");

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> addToy());
        typeBox.addActionListener(e -> updateExtraFields());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("ID (e.g. LPS-005):"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Price:"));
        form.add(priceField);
        form.add(new JLabel("Stock:"));
        form.add(stockField);
        form.add(extraLabel);
        form.add(extraField);
        form.add(extraBox);
        form.add(addBtn);

        add(form);
        pack();
        setLocationRelativeTo(null);
    }

    private boolean isLpsSelected() {
        return typeBox.getSelectedIndex() == 0;
    }

    private void updateExtraFields() {
        if (isLpsSelected()) {
            extraLabel.setText("Animal type:");
            extraBox.setText("Bobble head");
        } else {
            extraLabel.setText("Family name:");
            extraBox.setText("Collectible");
        }
    }

    private void addToy() {
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());

            Toy toy;
            if (isLpsSelected()) {
                toy = new LPS(idField.getText(), nameField.getText(), price, stock,
                        extraField.getText(), extraBox.isSelected());
            } else {
                toy = new SylvanianFamilies(idField.getText(), nameField.getText(), price, stock,
                        extraField.getText(), extraBox.isSelected());
            }

            shop.addToy(toy);
            clearForm();
            setVisible(false);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Price must be a valid number (e.g. 19.99) and stock must be a whole number.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (ShopException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Resets all input fields in the form */
    public void clearForm() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        stockField.setText("");
        extraField.setText("");
        extraBox.setSelected(false);
    }
}
