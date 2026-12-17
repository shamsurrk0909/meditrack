package com.airtribe.meditrack.constants;

/** Application-wide configuration, initialised once in a static block. */
public final class Constants {
    public static final double TAX_RATE;
    public static final String DATA_DIR;
    public static final String DOCTORS_CSV = "doctors.csv";
    public static final String PATIENTS_CSV = "patients.csv";
    public static final String APPOINTMENTS_CSV = "appointments.csv";
    public static final String BACKUP_FILE = "backup.ser";

    static {
        TAX_RATE = 0.18;
        DATA_DIR = System.getProperty("meditrack.data", "data");
    }

    private Constants() { }
}
