package com.airtribe.meditrack.entity;

/** Adds a flat surcharge; overrides Bill behaviour (dynamic dispatch). */
public class EmergencyBill extends Bill {
    private static final long serialVersionUID = 1L;
    private static final double SURCHARGE = 500;

    public EmergencyBill(int id, Appointment appointment, BillingStrategy strategy) {
        super(id, appointment, strategy);
    }

    @Override
    public double baseAmount() { return super.baseAmount() + SURCHARGE; }
}
