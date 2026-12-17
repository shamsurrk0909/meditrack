package com.airtribe.meditrack.entity;

/** Immutable and therefore thread-safe snapshot of a bill. */
public final class BillSummary {
    private final int billId;
    private final String patientName;
    private final double base;
    private final double tax;
    private final double total;

    public BillSummary(int billId, String patientName, double base, double tax, double total) {
        this.billId = billId;
        this.patientName = patientName;
        this.base = base;
        this.tax = tax;
        this.total = total;
    }

    public int getBillId() { return billId; }
    public String getPatientName() { return patientName; }
    public double getBase() { return base; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }

    @Override
    public String toString() {
        long rounded = Math.round(total); // explicit double -> long rounding
        return String.format("Bill #%d for %s: base %.2f + tax %.2f = %.2f (payable %d)",
                billId, patientName, base, tax, total, rounded);
    }
}
