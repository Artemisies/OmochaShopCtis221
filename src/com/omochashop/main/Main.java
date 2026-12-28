package com.omochashop.main;

import com.omochashop.gui.MainFrame;
import com.omochashop.model.OmochaShop;
import java.io.IOException;
import javax.swing.JOptionPane;

/**
 * Starts the OmochaShop application.
 */
public class Main {

    public static void main(String[] args) {
        OmochaShop shop = new OmochaShop("Omocha Toy Shop", "data");
        try {
            String problems = shop.load();
            if (!problems.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Some lines in the data files had errors and were skipped:\n\n" + problems);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not read data files: " + e.getMessage());
            return;
        }
        MainFrame frame = new MainFrame(shop);
        frame.setVisible(true);
    }
}
