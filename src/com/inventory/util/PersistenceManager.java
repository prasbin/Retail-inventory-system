package com.inventory.util;

import com.inventory.model.InventoryManager;

import java.io.*;

/**
 * PersistenceManager handles file read/write for products, categories and movements.
 * Wraps IOExceptions with clear messages so the application never crashes on file errors.
 */
public class PersistenceManager {

    private final String filePath;

    public PersistenceManager(String filePath) {
        this.filePath = filePath;
    }

    public void save(InventoryManager manager) throws PersistenceException {
        try {
            manager.saveToFile(filePath);
        } catch (IOException e) {
            throw new PersistenceException("Failed to save inventory data: " + e.getMessage(), e);
        }
    }

    public void load(InventoryManager manager) throws PersistenceException {
        File f = new File(filePath);
        if (!f.exists()) {
            // No data file yet -- first run. Not an error.
            return;
        }
        try {
            manager.loadFromFile(filePath);
        } catch (IOException e) {
            throw new PersistenceException("Failed to read inventory data: " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new PersistenceException("Inventory data format is unrecognized or corrupted: " +
                    e.getMessage(), e);
        }
    }

    public static class PersistenceException extends Exception {
        public PersistenceException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
