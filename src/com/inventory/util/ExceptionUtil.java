package com.inventory.util;

import java.io.IOException;

/**
 * ExceptionUtil centralizes exception handling so invalid input never crashes
 * the application. Wraps NumberFormatException and IOException with clear messages.
 */
public class ExceptionUtil {

    /**
     * Parses a double, throwing ValidationException with a clear message on failure.
     */
    public static double parseDouble(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid " + fieldName +
                    ". Enter a numeric value (e.g. 15.99).");
        }
    }

    /**
     * Parses an int, throwing ValidationException with a clear message on failure.
     */
    public static int parseInt(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid " + fieldName +
                    ". Enter a whole number (e.g. 40).");
        }
    }

    /**
     * Wraps an IOException into a user-friendly message.
     */
    public static String ioMessage(IOException e) {
        return "File operation failed: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
    }

    public static class ValidationException extends Exception {
        public ValidationException(String message) { super(message); }
    }
}
