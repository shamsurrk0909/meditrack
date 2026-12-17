package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A patient. clone() copies the mutable history list (deep copy). */
public class Patient extends Person implements Cloneable {
    private static final long serialVersionUID = 1L;
    private ArrayList<String> history = new ArrayList<>();

    public Patient(int id, String name, int age, String phone) {
        super(id, name, age, phone);
    }

    public List<String> getHistory() { return Collections.unmodifiableList(history); }

    public void addHistory(String entry) { history.add(Validator.text(entry, "History entry")); }

    @Override
    public Patient clone() {
        try {
            Patient copy = (Patient) super.clone();
            copy.history = new ArrayList<>(history);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public String describe() { return super.describe() + ", history " + history; }
}
