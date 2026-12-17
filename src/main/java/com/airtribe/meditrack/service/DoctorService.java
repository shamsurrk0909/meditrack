package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DoctorService {
    private final DataStore<Doctor> store = new DataStore<>();

    public Doctor create(String name, int age, String phone, Specialization s, double fee) {
        // validate first so a failed attempt does not use up an id
        Validator.text(name, "Name");
        Validator.age(age);
        Validator.phone(phone);
        Validator.amount(fee);
        Doctor d = new Doctor(IdGenerator.getInstance().next(), name, age, phone, s, fee);
        store.add(d);
        return d;
    }

    public void restore(Doctor d) {
        store.add(d);
        IdGenerator.getInstance().ensureAtLeast(d.getId());
    }

    public Doctor get(int id) {
        return store.find(id).orElseThrow(() -> new InvalidDataException("No doctor with id " + id));
    }

    public List<Doctor> all() { return store.all(); }

    /** All fields are validated before any is changed. */
    public void update(int id, String name, int age, String phone, Specialization s, double fee) {
        Doctor d = get(id);
        Validator.text(name, "Name");
        Validator.age(age);
        Validator.phone(phone);
        Validator.amount(fee);
        d.setName(name);
        d.setAge(age);
        d.setPhone(phone);
        d.setSpecialization(s);
        d.setFee(fee);
    }

    public void delete(int id) {
        get(id);
        store.remove(id);
    }

    public List<Doctor> search(String keyword) {
        return all().stream().filter(d -> d.matches(keyword)).collect(Collectors.toList());
    }

    public List<Doctor> bySpecialization(Specialization s) {
        return all().stream().filter(d -> d.getSpecialization() == s)
                .sorted(Comparator.comparingDouble(Doctor::getFee))
                .collect(Collectors.toList());
    }

    public double averageFee() {
        return all().stream().mapToDouble(Doctor::getFee).average().orElse(0);
    }
}
