package com.inventory.model;

import java.util.Objects;

/**
 * ProductCategory is the domain entity equivalent to the coursework's Category class.
 * Duplicate category names are prevented by the controller / InventoryManager.
 */
public class ProductCategory implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private String name;

    public ProductCategory(String name) {
        this.name = name == null ? "" : name.trim();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? "" : name.trim(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductCategory that = (ProductCategory) o;
        return name.equalsIgnoreCase(that.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
