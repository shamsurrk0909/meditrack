package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/** Menu-driven console entry point. */
public class Main {
    private final Scanner in = new Scanner(System.in);
    private final DoctorService doctors = new DoctorService();
    private final PatientService patients = new PatientService();
    private final AppointmentService appointments = new AppointmentService();
    private final PersistenceService persistence = new PersistenceService(doctors, patients, appointments);

    public static void main(String[] args) {
        Main app = new Main();
        if (Arrays.asList(args).contains("--loadData")) {
            try {
                app.persistence.load(Path.of(Constants.DATA_DIR));
                System.out.println("Data loaded.");
            } catch (IOException | InvalidDataException e) {
                System.out.println("Could not load data: " + e.getMessage());
                return; // never continue with a partial load: saving would overwrite good files
            }
        }
        app.startReminders();
        app.run();
    }

    private void startReminders() {
        new Timer("reminders", true).schedule(new TimerTask() {
            @Override
            public void run() {
                appointments.upcomingWithin(60).forEach(a -> System.out.println("\n[Reminder] " + a));
            }
        }, 1_000, 15 * 60_000);
    }

    private void run() {
        while (true) {
            System.out.println("\n=== MediTrack ===\n1 Doctors  2 Patients  3 Appointments  "
                    + "4 Billing  5 Analytics  6 Save  0 Exit");
            try {
                switch (ask("Choice")) {
                    case "1": doctorMenu(); break;
                    case "2": patientMenu(); break;
                    case "3": appointmentMenu(); break;
                    case "4": billing(); break;
                    case "5": analytics(); break;
                    case "6":
                        persistence.save(Path.of(Constants.DATA_DIR));
                        System.out.println("Saved.");
                        break;
                    case "0": return;
                    default: System.out.println("Unknown choice");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: enter a valid number");
            } catch (InvalidDataException | AppointmentNotFoundException | IOException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                return; // input closed
            }
        }
    }

    private void doctorMenu() {
        System.out.println("1 Add  2 List  3 Update  4 Delete  5 Search");
        switch (ask("Choice")) {
            case "1":
                System.out.println(doctors.create(ask("Name"), askInt("Age"), ask("Phone"),
                        askSpecialization(), askDouble("Fee")));
                break;
            case "2": print(doctors.all()); break;
            case "3": {
                int id = askInt("Doctor id");
                doctors.get(id);
                doctors.update(id, ask("Name"), askInt("Age"), ask("Phone"),
                        askSpecialization(), askDouble("Fee"));
                System.out.println("Updated.");
                break;
            }
            case "4": {
                int id = askInt("Doctor id");
                requireUnused(id);
                doctors.delete(id);
                System.out.println("Deleted.");
                break;
            }
            case "5": print(doctors.search(ask("Keyword"))); break;
            default: System.out.println("Unknown choice");
        }
    }

    private void patientMenu() {
        System.out.println("1 Add  2 List  3 Update  4 Delete  5 Search by id  6 by name  7 by age  8 Add history");
        switch (ask("Choice")) {
            case "1":
                System.out.println(patients.create(ask("Name"), askInt("Age"), ask("Phone")));
                break;
            case "2": print(patients.all()); break;
            case "3": {
                int id = askInt("Patient id");
                patients.get(id);
                patients.update(id, ask("Name"), askInt("Age"), ask("Phone"));
                System.out.println("Updated.");
                break;
            }
            case "4": {
                int id = askInt("Patient id");
                requireUnused(id);
                patients.delete(id);
                System.out.println("Deleted.");
                break;
            }
            case "5": print(patients.searchPatient(askInt("Id"))); break;
            case "6": print(patients.searchPatient(ask("Name"))); break;
            case "7": print(patients.searchPatient(askInt("Min age"), askInt("Max age"))); break;
            case "8":
                patients.get(askInt("Patient id")).addHistory(ask("Entry"));
                System.out.println("Added.");
                break;
            default: System.out.println("Unknown choice");
        }
    }

    private void appointmentMenu() throws AppointmentNotFoundException {
        System.out.println("1 Book  2 View all  3 Confirm  4 Cancel");
        switch (ask("Choice")) {
            case "1":
                System.out.println(appointments.create(patients.get(askInt("Patient id")),
                        doctors.get(askInt("Doctor id")), DateUtil.parse(ask("Time (yyyy-MM-dd HH:mm)"))));
                break;
            case "2": print(appointments.all()); break;
            case "3": appointments.confirm(askInt("Appointment id")); System.out.println("Confirmed."); break;
            case "4": appointments.cancel(askInt("Appointment id")); System.out.println("Cancelled."); break;
            default: System.out.println("Unknown choice");
        }
    }

    private void billing() throws AppointmentNotFoundException {
        Appointment a = appointments.get(askInt("Appointment id"));
        if (a.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new InvalidDataException("Only confirmed appointments can be billed");
        }
        BillingStrategy strategy = a.getPatient().getAge() >= 60 ? BillingStrategy.SENIOR : BillingStrategy.STANDARD;
        int id = IdGenerator.getInstance().next();
        Bill bill = ask("Emergency? (y/n)").equalsIgnoreCase("y")
                ? new EmergencyBill(id, a, strategy) : new Bill(id, a, strategy);
        System.out.println(bill.generateBill());
    }

    private void analytics() {
        System.out.printf("Average doctor fee: %.2f%n", doctors.averageFee());
        System.out.println("Appointments per doctor: " + appointments.countPerDoctor());
        print(doctors.bySpecialization(askSpecialization()));
    }

    private void requireUnused(int id) {
        if (appointments.references(id)) {
            throw new InvalidDataException("Cannot delete: appointment records exist for this id");
        }
    }

    private Specialization askSpecialization() {
        String value = ask("Specialization " + Arrays.toString(Specialization.values())).toUpperCase();
        try {
            return Specialization.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException("Unknown specialization: " + value, e);
        }
    }

    private String ask(String label) {
        System.out.print(label + ": ");
        return in.nextLine().trim();
    }

    private int askInt(String label) { return Integer.parseInt(ask(label)); }
    private double askDouble(String label) { return Double.parseDouble(ask(label)); }

    private static void print(List<?> list) {
        if (list.isEmpty()) System.out.println("Nothing found.");
        else list.forEach(System.out::println);
    }
}
