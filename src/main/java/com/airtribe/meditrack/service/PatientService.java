package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;
import java.util.List;
import java.util.stream.Collectors;

public class PatientService {
    private final DataStore<Patient> store = new DataStore<>();

    public Patient create(String name, int age, String phone) {
        // validate first so a failed attempt does not use up an id
        Validator.text(name, "Name");
        Validator.age(age);
        Validator.phone(phone);
        Patient p = new Patient(IdGenerator.getInstance().next(), name, age, phone);
        store.add(p);
        return p;
    }

    public void restore(Patient p) {
        store.add(p);
        IdGenerator.getInstance().ensureAtLeast(p.getId());
    }

    public Patient get(int id) {
        return store.find(id).orElseThrow(() -> new InvalidDataException("No patient with id " + id));
    }

    public List<Patient> all() { return store.all(); }

    /** All fields are validated before any is changed. */
    public void update(int id, String name, int age, String phone) {
        Patient p = get(id);
        Validator.text(name, "Name");
        Validator.age(age);
        Validator.phone(phone);
        p.setName(name);
        p.setAge(age);
        p.setPhone(phone);
    }

    public void delete(int id) {
        get(id);
        store.remove(id);
    }

    /** Overload: by id. */
    public List<Patient> searchPatient(int id) {
        return store.find(id).stream().collect(Collectors.toList());
    }

    /** Overload: by name. */
    public List<Patient> searchPatient(String name) {
        String key = name.trim().toLowerCase();
        return all().stream().filter(p -> p.getName().toLowerCase().contains(key)).collect(Collectors.toList());
    }

    /** Overload: by age range (use the same value twice for an exact age). */
    public List<Patient> searchPatient(int minAge, int maxAge) {
        return all().stream().filter(p -> p.getAge() >= minAge && p.getAge() <= maxAge)
                .collect(Collectors.toList());
    }
}
