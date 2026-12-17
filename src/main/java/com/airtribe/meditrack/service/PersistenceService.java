package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DateUtil;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads CSV files, and writes a serialized backup. */
public class PersistenceService {
    private final DoctorService doctors;
    private final PatientService patients;
    private final AppointmentService appointments;

    public PersistenceService(DoctorService d, PatientService p, AppointmentService a) {
        this.doctors = d;
        this.patients = p;
        this.appointments = a;
    }

    public void save(Path dir) throws IOException {
        Files.createDirectories(dir);
        List<String[]> rows = new ArrayList<>();
        for (Doctor d : doctors.all()) {
            rows.add(new String[] {"" + d.getId(), d.getName(), "" + d.getAge(), d.getPhone(),
                    d.getSpecialization().name(), "" + d.getFee()});
        }
        CSVUtil.write(dir.resolve(Constants.DOCTORS_CSV), rows);

        rows = new ArrayList<>();
        for (Patient p : patients.all()) {
            rows.add(new String[] {"" + p.getId(), p.getName(), "" + p.getAge(), p.getPhone(),
                    String.join(";", p.getHistory())});
        }
        CSVUtil.write(dir.resolve(Constants.PATIENTS_CSV), rows);

        rows = new ArrayList<>();
        for (Appointment a : appointments.all()) {
            rows.add(new String[] {"" + a.getId(), "" + a.getPatient().getId(), "" + a.getDoctor().getId(),
                    DateUtil.format(a.getTime()), a.getStatus().name()});
        }
        CSVUtil.write(dir.resolve(Constants.APPOINTMENTS_CSV), rows);
        backup(dir.resolve(Constants.BACKUP_FILE));
    }

    /** Intended for empty services, at startup. */
    public void load(Path dir) throws IOException {
        try {
            for (String[] r : CSVUtil.read(dir.resolve(Constants.DOCTORS_CSV))) {
                doctors.restore(new Doctor(Integer.parseInt(r[0]), r[1], Integer.parseInt(r[2]), r[3],
                        Specialization.valueOf(r[4]), Double.parseDouble(r[5])));
            }
            for (String[] r : CSVUtil.read(dir.resolve(Constants.PATIENTS_CSV))) {
                Patient p = new Patient(Integer.parseInt(r[0]), r[1], Integer.parseInt(r[2]), r[3]);
                if (!r[4].isEmpty()) {
                    for (String entry : r[4].split(";")) p.addHistory(entry);
                }
                patients.restore(p);
            }
            for (String[] r : CSVUtil.read(dir.resolve(Constants.APPOINTMENTS_CSV))) {
                Appointment a = new Appointment(Integer.parseInt(r[0]), patients.get(Integer.parseInt(r[1])),
                        doctors.get(Integer.parseInt(r[2])), DateUtil.parse(r[3]));
                a.setStatus(AppointmentStatus.valueOf(r[4]));
                appointments.restore(a);
            }
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            throw new InvalidDataException("Corrupt CSV data in " + dir, e);
        }
    }

    private void backup(Path file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(new ArrayList<>(doctors.all()));
            out.writeObject(new ArrayList<>(patients.all()));
            out.writeObject(new ArrayList<>(appointments.all()));
        }
    }

    /** Reads back the appointments from a serialized backup. Only open files you created. */
    @SuppressWarnings("unchecked")
    public static List<Appointment> readBackup(Path file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            in.readObject();
            in.readObject();
            return (List<Appointment>) in.readObject();
        }
    }
}
