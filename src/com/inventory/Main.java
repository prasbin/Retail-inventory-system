package com.inventory;

import com.inventory.controller.InventoryController;
import com.inventory.model.InventoryManager;
import com.inventory.view.MainFrame;

import javax.swing.*;

/**
 * Main application entry point.
 * Initializes the MVC: InventoryManager (model), InventoryController (controller),
 * MainFrame (view), then makes the frame visible.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set cross-platform look and feel for consistent professional design
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // Keep default look and feel if setting fails
            }

            InventoryManager manager = new InventoryManager();
            InventoryController controller = new InventoryController(
                    manager, "data/inventory.dat");

            MainFrame frame = new MainFrame(controller);
            controller.initialize();
            frame.setVisible(true);
        });
    }
}
