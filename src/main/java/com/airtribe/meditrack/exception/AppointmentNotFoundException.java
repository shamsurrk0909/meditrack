package com.airtribe.meditrack.exception;

/** Checked exception for an unknown appointment id. */
public class AppointmentNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;
    public AppointmentNotFoundException(int id) { super("Appointment not found: " + id); }
}
