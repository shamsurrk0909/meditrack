package com.airtribe.meditrack.interfaces;

/** Something with an amount to be paid, taxed at a common rate. */
public interface Payable {
    double baseAmount();

    default double tax(double rate) {
        return Math.round(baseAmount() * rate * 100) / 100.0;
    }
}
