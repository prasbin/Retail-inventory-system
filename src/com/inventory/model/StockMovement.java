package com.inventory.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * StockMovement records a genuine change in product stock.
 *
 * Used for weekly/monthly KPIs (units added, units removed, movement counts).
 * No sales or revenue data is fabricated -- only actual recorded movements.
 */
public class StockMovement implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { ADD, REMOVE, ADJUST }

    private final String movementId;
    private final String productId;
    private final Type type;
    private final int quantityChanged;   // absolute quantity moved
    private final LocalDate date;
    private final String reason;         // e.g. "New shipment", "Damaged stock"

    public StockMovement(String movementId, String productId, Type type,
                         int quantityChanged, LocalDate date, String reason) {
        this.movementId = movementId;
        this.productId = productId;
        this.type = type;
        this.quantityChanged = Math.abs(quantityChanged);
        this.date = date;
        this.reason = reason == null ? "" : reason;
    }

    public String getMovementId() { return movementId; }
    public String getProductId() { return productId; }
    public Type getType() { return type; }
    public int getQuantityChanged() { return quantityChanged; }
    public LocalDate getDate() { return date; }
    public String getReason() { return reason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockMovement that = (StockMovement) o;
        return Objects.equals(movementId, that.movementId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(movementId);
    }

    @Override
    public String toString() {
        return date + " " + type + " " + quantityChanged + " units of " + productId +
               " (" + reason + ")";
    }

    public String toCsvLine() {
        return String.join("|", movementId, productId, type.name(),
                String.valueOf(quantityChanged), date.toString(), reason);
    }

    public static StockMovement fromCsvLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) return null;
        Type t = Type.valueOf(p[2]);
        return new StockMovement(p[0], p[1], t,
                Integer.parseInt(p[3]), LocalDate.parse(p[4]), p[5]);
    }
}
