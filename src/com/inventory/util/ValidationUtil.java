package com.inventory.util;

import com.inventory.model.InventoryManager;
import com.inventory.model.Product;
import com.inventory.model.ProductCategory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Central validation logic. All validation messages are user-facing and specific.
 */
public class ValidationUtil {

    /** Validates product name is not empty/blank. */
    public static void validateProductName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Product name cannot be empty. Please enter a product name.");
        }
        if (name.trim().length() > 100) {
            throw new ValidationException("Product name must not exceed 100 characters.");
        }
    }

    /** Validates SKU is not empty. */
    public static void validateSku(String sku) throws ValidationException {
        if (sku == null || sku.trim().isEmpty()) {
            throw new ValidationException("SKU cannot be empty. Please enter a stock keeping unit.");
        }
    }

    /** Validates unit price is non-negative and numeric. */
    public static void validateUnitPrice(String priceStr) throws ValidationException {
        if (priceStr == null || priceStr.trim().isEmpty()) {
            throw new ValidationException("Unit price cannot be empty.");
        }
        try {
            double price = Double.parseDouble(priceStr.trim());
            if (price < 0) {
                throw new ValidationException("Unit price cannot be negative. Enter a value >= 0.");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid unit price. Enter a numeric value (e.g. 15.99).");
        }
    }

    /** Validates quantity is non-negative and numeric. */
    public static void validateQuantity(String qtyStr) throws ValidationException {
        if (qtyStr == null || qtyStr.trim().isEmpty()) {
            throw new ValidationException("Quantity cannot be empty.");
        }
        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty < 0) {
                throw new ValidationException("Quantity cannot be negative. Enter a value >= 0.");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid quantity. Enter a whole number (e.g. 40).");
        }
    }

    /** Validates reorder level is non-negative and numeric. */
    public static void validateReorderLevel(String lvlStr) throws ValidationException {
        if (lvlStr == null || lvlStr.trim().isEmpty()) {
            throw new ValidationException("Reorder level cannot be empty.");
        }
        try {
            int lvl = Integer.parseInt(lvlStr.trim());
            if (lvl < 0) {
                throw new ValidationException("Reorder level cannot be negative. Enter a value >= 0.");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid reorder level. Enter a whole number (e.g. 10).");
        }
    }

    /** Validates date string is a valid date within a reasonable range. */
    public static LocalDate validateDate(String dateStr) throws ValidationException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new ValidationException("Restock date cannot be empty. Enter a date (YYYY-MM-DD).");
        }
        try {
            LocalDate date = LocalDate.parse(dateStr.trim(), DateTimeFormatter.ISO_DATE);
            LocalDate min = LocalDate.of(2000, 1, 1);
            LocalDate max = LocalDate.now().plusYears(1);
            if (date.isBefore(min) || date.isAfter(max)) {
                throw new ValidationException("Date out of range. Enter a date between 2000-01-01 and " +
                        max + ".");
            }
            return date;
        } catch (DateTimeParseException e) {
            throw new ValidationException("Invalid date format. Use YYYY-MM-DD (e.g. 2026-11-10).");
        }
    }

    /** Validates category name is not empty and not a duplicate. */
    public static void validateCategory(String name, InventoryManager manager) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Category name cannot be empty.");
        }
        for (ProductCategory c : manager.getCategories()) {
            if (c.getName().equalsIgnoreCase(name.trim())) {
                throw new ValidationException("Duplicate category '" + name.trim() +
                        "'. This category already exists.");
            }
        }
    }

    /** Prevent duplicate product ID. */
    public static void validateUniqueId(String id, InventoryManager manager) throws ValidationException {
        if (manager.findProduct(id) != null) {
            throw new ValidationException("Product ID '" + id + "' already exists. Use a different ID.");
        }
    }

    public static class ValidationException extends Exception {
        public ValidationException(String message) { super(message); }
    }
}
