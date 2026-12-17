package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AppointmentService {
    private final DataStore<Appointment> store = new DataStore<>();

    /** Synchronized so two threads cannot book the same slot. */
    public synchronized Appointment create(Patient p, Doctor d, LocalDateTime time) {
        if (!time.isAfter(LocalDateTime.now())) throw new InvalidDataException("Time must be in the future");
        boolean taken = store.all().stream().anyMatch(a -> a.getStatus() != AppointmentStatus.CANCELLED
                && a.getDoctor().equals(d) && a.getTime().equals(time));
        if (taken) throw new InvalidDataException("Doctor is already booked at that time");
        Appointment a = new Appointment(IdGenerator.getInstance().next(), p, d, time);
        store.add(a);
        return a;
    }

    public void restore(Appointment a) {
        store.add(a);
        IdGenerator.getInstance().ensureAtLeast(a.getId());
    }

    public Appointment get(int id) throws AppointmentNotFoundException {
        return store.find(id).orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    public void confirm(int id) throws AppointmentNotFoundException {
        Appointment a = get(id);
        if (a.getStatus() != AppointmentStatus.PENDING) {
            throw new InvalidDataException("Only pending appointments can be confirmed");
        }
        a.setStatus(AppointmentStatus.CONFIRMED);
    }

    public void cancel(int id) throws AppointmentNotFoundException {
        get(id).setStatus(AppointmentStatus.CANCELLED);
    }

    public List<Appointment> all() { return store.all(); }

    public Map<String, Long> countPerDoctor() {
        return all().stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(a -> "#" + a.getDoctor().getId() + " " + a.getDoctor().getName(),
                        Collectors.counting()));
    }

    /** True if the person still has appointment records (blocks deletion). */
    public boolean references(int personId) {
        return all().stream().anyMatch(a -> a.getPatient().getId() == personId
                || a.getDoctor().getId() == personId);
    }

    public List<Appointment> upcomingWithin(long minutes) {
        LocalDateTime now = LocalDateTime.now();
        return all().stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                .filter(a -> a.getTime().isAfter(now) && a.getTime().isBefore(now.plusMinutes(minutes)))
                .collect(Collectors.toList());
    }
}
