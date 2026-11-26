package com.greenkart.model;

/** One line in the cart preview or cart page. */
public record CartLine(String name, int quantity, double unitPrice, double lineTotal) {
    public String baseName() {
        int idx = name.indexOf(" - ");
        return (idx > 0 ? name.substring(0, idx) : name).trim();
    }
}
