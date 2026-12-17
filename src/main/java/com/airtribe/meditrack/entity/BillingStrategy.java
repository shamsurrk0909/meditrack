package com.airtribe.meditrack.entity;

/** Strategy for adjusting a consultation fee before tax. */
@FunctionalInterface
public interface BillingStrategy {
    double apply(double fee);

    BillingStrategy STANDARD = fee -> fee;
    BillingStrategy SENIOR = fee -> fee * 0.80;
}
