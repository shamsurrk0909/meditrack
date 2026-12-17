package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.interfaces.Payable;

/** A consultation bill. Subclasses change how it is charged. */
public class Bill extends MedicalEntity implements Payable {
    private static final long serialVersionUID = 1L;
    private final Appointment appointment;
    private final transient BillingStrategy strategy;

    public Bill(int id, Appointment appointment, BillingStrategy strategy) {
        super(id);
        this.appointment = appointment;
        this.strategy = strategy;
    }

    @Override
    public double baseAmount() { return strategy.apply(appointment.getDoctor().getFee()); }

    public BillSummary generateBill() {
        double base = baseAmount();
        double tax = tax(Constants.TAX_RATE);
        return new BillSummary(getId(), appointment.getPatient().getName(), base, tax, base + tax);
    }

    @Override
    public String describe() { return generateBill().toString(); }
}
