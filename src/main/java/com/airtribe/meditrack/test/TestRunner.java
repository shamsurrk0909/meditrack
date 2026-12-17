package com.airtribe.meditrack.test;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/** Manual tests; exits with code 1 if any check fails. */
public class TestRunner {
    private static int failed;

    public static void main(String[] args) throws Exception {
        DoctorService ds = new DoctorService();
        PatientService ps = new PatientService();
        AppointmentService as = new AppointmentService();
        Doctor d = ds.create("Asha Rao", 45, "9876543210", Specialization.CARDIOLOGY, 1000);
        Patient p = ps.create("Ravi Kumar", 65, "9123456780");
        p.addHistory("Hypertension");
        LocalDateTime slot = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);
        Appointment a = as.create(p, d, slot);

        check("search by id", ps.searchPatient(p.getId()).size() == 1);
        check("search by name", ps.searchPatient("ravi").size() == 1);
        check("search by age", ps.searchPatient(60, 70).size() == 1);
        check("invalid phone rejected", rejects(() -> ps.create("X", 20, "12")));
        int before = ps.create("Next Patient", 30, "9000000000").getId();
        check("failed create keeps ids consecutive", rejects(() -> ps.create("", 20, "1"))
                && ps.create("After Failure", 31, "9000000001").getId() == before + 1);
        check("double booking rejected", rejects(() -> as.create(p, d, slot)));

        Appointment copy = a.clone();
        copy.getPatient().addHistory("Only in copy");
        check("deep copy", p.getHistory().size() == 1 && copy.getDoctor() == d);

        BillSummary normal = new Bill(100, a, BillingStrategy.SENIOR).generateBill();
        Bill emergency = new EmergencyBill(101, a, BillingStrategy.SENIOR); // dynamic dispatch
        check("senior bill with tax", Math.abs(normal.getTotal() - 944) < 0.001);
        check("emergency override", Math.abs(emergency.generateBill().getTotal() - 1534) < 0.001);

        check("average fee", ds.averageFee() == 1000);
        check("per-doctor count", as.countPerDoctor().values().iterator().next() == 1);

        Path dir = Files.createTempDirectory("meditrack");
        new PersistenceService(ds, ps, as).save(dir);
        DoctorService ds2 = new DoctorService();
        PatientService ps2 = new PatientService();
        AppointmentService as2 = new AppointmentService();
        new PersistenceService(ds2, ps2, as2).load(dir);
        check("CSV round trip", ps2.get(p.getId()).getHistory().equals(p.getHistory())
                && as2.get(a.getId()).getDoctor().equals(d));
        check("serialization",
                PersistenceService.readBackup(dir.resolve(Constants.BACKUP_FILE)).contains(a));

        as.cancel(a.getId());
        check("cancel", a.getStatus() == AppointmentStatus.CANCELLED);
        try {
            as.get(-1);
            check("unknown appointment", false);
        } catch (AppointmentNotFoundException e) {
            check("unknown appointment", true);
        }

        System.out.println(failed == 0 ? "All tests passed." : failed + " test(s) failed.");
        if (failed > 0) System.exit(1);
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (!ok) failed++;
    }

    private static boolean rejects(Runnable action) {
        try {
            action.run();
            return false;
        } catch (InvalidDataException e) {
            return true;
        }
    }
}
