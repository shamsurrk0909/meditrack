package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.DateUtil;
import java.time.LocalDateTime;

/** A booking. clone() deep-copies the patient; the doctor is deliberately shared. */
public class Appointment extends MedicalEntity implements Cloneable {
    private static final long serialVersionUID = 1L;
    private Patient patient;
    private final Doctor doctor;
    private final LocalDateTime time;
    private AppointmentStatus status = AppointmentStatus.PENDING;

    public Appointment(int id, Patient patient, Doctor doctor, LocalDateTime time) {
        super(id);
        this.patient = patient;
        this.doctor = doctor;
        this.time = time;
    }

    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getTime() { return time; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            copy.patient = patient.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public String describe() {
        return "Appointment #" + getId() + ": " + patient.getName() + " with Dr. " + doctor.getName()
                + " at " + DateUtil.format(time) + " [" + status + "]";
    }
}
