# MediTrack: Clinic & Appointment Management System

Core Java (built and tested on OpenJDK 27; compatible with JDK 17+). No external libraries.

## Run (macOS, Linux, Git Bash)
    javac -d out $(find src -name "*.java")
    java -cp out com.airtribe.meditrack.Main              # empty start
    java -cp out com.airtribe.meditrack.Main --loadData   # load ./data
    java -cp out com.airtribe.meditrack.test.TestRunner

PowerShell compile:

    javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

JavaDoc: `javadoc -d javadoc -sourcepath src/main/java -subpackages com.airtribe.meditrack`

## Usage
Add doctors and patients, book an appointment, confirm it, then bill it. Choose **6 Save** before exiting; data is not saved automatically. Starting without `--loadData` and saving replaces earlier files.

## Features
- CRUD and search for doctors and patients
- Appointments: book, view, confirm, cancel, with 15-minute reminder checks
- Billing with standard/senior strategies and emergency bills
- Bonus A: CSV persistence and serialized backup
- Bonus D: streams analytics (specialization filter, average fee, appointments per doctor)

## Sample output
    Dr. #1 Asha Rao, 45 yrs, 9876543210, CARDIOLOGY, fee 1000.0
    #2 Ravi Kumar, 65 yrs, 9123456780, history []
    Appointment #3: Ravi Kumar with Dr. Asha Rao at 2030-01-10 10:30 [PENDING]
    Confirmed.
    Bill #4 for Ravi Kumar: base 800.00 + tax 144.00 = 944.00 (payable 944)
    Saved.

## Sample run

![Booking an appointment](docs/screenshots/step5-book.png)

*Step 5: appointment #3 booked as PENDING.*

![Billing a senior patient](docs/screenshots/step8-bill.png)

*Step 8: bill #4 — 20% senior discount, 18% tax, payable 944.00.*

![Reload after save](docs/screenshots/step12-reload.png)

*Step 12: `--loadData` reloads the saved appointment as CONFIRMED.*

![Double booking rejected](docs/screenshots/step13-error.png)

*Step 13: double-booking the same doctor at the same time is rejected.*