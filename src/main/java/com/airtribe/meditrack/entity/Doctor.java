package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

public class Doctor extends Person {
    private static final long serialVersionUID = 1L;
    private Specialization specialization;
    private double fee;

    public Doctor(int id, String name, int age, String phone, Specialization specialization, double fee) {
        super(id, name, age, phone);
        this.specialization = specialization;
        setFee(fee);
    }

    public Specialization getSpecialization() { return specialization; }
    public double getFee() { return fee; }
    public void setSpecialization(Specialization s) { this.specialization = s; }
    public void setFee(double fee) { this.fee = Validator.amount(fee); }

    @Override
    public String searchText() { return super.searchText() + " " + specialization; }

    @Override
    public String describe() {
        return "Dr. " + super.describe() + ", " + specialization + ", fee " + fee;
    }
}
