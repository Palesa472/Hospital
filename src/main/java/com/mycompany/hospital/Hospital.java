/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.hospital;


import java.util.List;
import java.util.Scanner;

//Patient Admission System.
public class Hospital {


    private static final Scanner scanner = new Scanner(System.in);
    private static final HospitalSystem system = new HospitalSystem();

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("=====================================");
        System.out.println(" MediCare Hospital - Patient Admission System");
        System.out.println("=====================================");

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> searchPatient();
                case 3 -> updatePatient();
                case 4 -> deletePatient();
                case 5 -> system.displayAllPatients();
                case 6 -> allocateBed();
                case 7 -> releaseBed();
                case 8 -> system.getWard().displayLayout();
                case 9 -> system.getWard().displayAvailableBeds();
                case 10 -> system.getWard().displayOccupiedBeds();
                case 11 -> generateReports();
                case 12 -> sortPatients();
                case 0 -> {
                    running = false;
                    System.out.println("Exiting system. Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n----------- MAIN MENU -----------");
        System.out.println(" 1. Register a new patient");
        System.out.println(" 2. Search for a patient");
        System.out.println(" 3. Update patient details");
        System.out.println(" 4. Delete a patient");
        System.out.println(" 5. Display all registered patients");
        System.out.println(" 6. Allocate a bed to an inpatient");
        System.out.println(" 7. Release a bed (discharge)");
        System.out.println(" 8. Display ward layout");
        System.out.println(" 9. Display available beds");
        System.out.println("10. Display occupied beds");
        System.out.println("11. Generate ward report");
        System.out.println("12. Sort patients (surname / ID)");
        System.out.println(" 0. Exit");
        System.out.println("----------------------------------");
    }

    //Feature 1: Patient Management 

    private static void registerPatient() {
        System.out.println("\n--- Register New Patient ---");
        String id = readNonEmpty("Patient ID: ");
        if (system.isDuplicateId(id)) {
            System.out.println("A patient with this ID already exists. Registration cancelled.");
            return;
        }
        String firstName = readNonEmpty("First Name: ");
        String lastName = readNonEmpty("Last Name: ");
        int age = readInt("Age: ");
        String gender = readNonEmpty("Gender: ");
        String condition = readNonEmpty("Medical Condition: ");
        PatientCategory category = readCategory();

        Patient patient;
        if (category == PatientCategory.INPATIENT) {
            patient = new Inpatient(id, firstName, lastName, age, gender, condition);
        } else {
            patient = new Patient(id, firstName, lastName, age, gender, condition, category);
        }

        boolean success = system.registerPatient(patient);
        if (success) {
            System.out.println("Patient registered successfully.");
            if (category == PatientCategory.INPATIENT) {
                System.out.println("Note: Use option 6 to allocate a bed to this inpatient.");
            }
        } else {
            System.out.println("Registration failed: duplicate Patient ID.");
        }
    }

    private static void searchPatient() {
        System.out.println("\n--- Search Patient ---");
        String id = readNonEmpty("Enter Patient ID: ");
        Patient p = system.findPatient(id);
        if (p == null) {
            System.out.println("No patient found with ID: " + id);
        } else {
            p.displayDetails();
        }
    }

    private static void updatePatient() {
        System.out.println("\n--- Update Patient Details ---");
        String id = readNonEmpty("Enter Patient ID to update: ");
        Patient p = system.findPatient(id);
        if (p == null) {
            System.out.println("No patient found with ID: " + id);
            return;
        }
        p.displayDetails();
        System.out.println("\nLeave a field blank to keep its current value.");

        System.out.print("New First Name [" + p.getFirstName() + "]: ");
        String firstName = scanner.nextLine().trim();
        if (!firstName.isEmpty()) p.setFirstName(firstName);

        System.out.print("New Last Name [" + p.getLastName() + "]: ");
        String lastName = scanner.nextLine().trim();
        if (!lastName.isEmpty()) p.setLastName(lastName);

        System.out.print("New Age [" + p.getAge() + "]: ");
        String ageStr = scanner.nextLine().trim();
        if (!ageStr.isEmpty()) {
            try {
                p.setAge(Integer.parseInt(ageStr));
            } catch (NumberFormatException e) {
                System.out.println("Invalid age entered - keeping previous value.");
            }
        }

        System.out.print("New Gender [" + p.getGender() + "]: ");
        String gender = scanner.nextLine().trim();
        if (!gender.isEmpty()) p.setGender(gender);

        System.out.print("New Medical Condition [" + p.getMedicalCondition() + "]: ");
        String condition = scanner.nextLine().trim();
        if (!condition.isEmpty()) p.setMedicalCondition(condition);

        System.out.println("Patient details updated successfully.");
    }

    private static void deletePatient() {
        System.out.println("\n--- Delete Patient ---");
        String id = readNonEmpty("Enter Patient ID to delete: ");
        boolean success = system.deletePatient(id);
        if (success) {
            System.out.println("Patient deleted successfully. Any allocated bed has been released.");
        } else {
            System.out.println("No patient found with ID: " + id);
        }
    }

    private static void sortPatients() {
        System.out.println("\n--- Sort Patients ---");
        System.out.println("1. Sort by Surname");
        System.out.println("2. Sort by Patient ID");
        int choice = readInt("Enter your choice: ");
        List<Patient> sorted;
        if (choice == 2) {
            sorted = system.sortByPatientId();
        } else {
            sorted = system.sortBySurname();
        }
        if (sorted.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        for (Patient p : sorted) {
            p.displayDetails();
        }
    }

    //Feature 2: Bed Management 

    private static void allocateBed() {
        System.out.println("\n--- Allocate Bed ---");
        String id = readNonEmpty("Enter Inpatient's Patient ID: ");
        Patient p = system.findPatient(id);
        if (p == null) {
            System.out.println("No patient found with ID: " + id);
            return;
        }
        if (!(p instanceof Inpatient)) {
            System.out.println("Only Inpatients may be allocated a hospital bed.");
            return;
        }
        Inpatient inpatient = (Inpatient) p;
        if (inpatient.hasBed()) {
            System.out.println("This patient already has bed " + inpatient.getBedId() + " allocated.");
            return;
        }
        if (system.getWard().isFull()) {
            System.out.println("Bed allocation failed: no beds are currently available.");
            return;
        }
        boolean success = system.allocateBedToPatient(id);
        if (success) {
            System.out.println("Bed " + inpatient.getBedId() + " allocated to patient " + id + ".");
        } else {
            System.out.println("Bed allocation failed.");
        }
    }

    private static void releaseBed() {
        System.out.println("\n--- Release Bed (Discharge) ---");
        String id = readNonEmpty("Enter Inpatient's Patient ID: ");
        Patient p = system.findPatient(id);
        if (p == null) {
            System.out.println("No patient found with ID: " + id);
            return;
        }
        if (!(p instanceof Inpatient) || !((Inpatient) p).hasBed()) {
            System.out.println("This patient does not currently hold a bed.");
            return;
        }
        boolean success = system.releaseBedFromPatient(id);
        System.out.println(success ? "Bed released successfully." : "Bed release failed.");
    }

    //  Feature 3: Reports 

    private static void generateReports() {
        System.out.println("\n--- Ward Reports ---");
        system.displayAllPatients();
        system.getWard().displayAvailableBeds();
        system.getWard().displayOccupiedBeds();
        system.displayReportsSummary();
    }

    // Input helpers

    private static PatientCategory readCategory() {
        while (true) {
            System.out.println("Patient Category: 1) Inpatient  2) Outpatient  3) Emergency");
            int choice = readInt("Enter choice (1-3): ");
            switch (choice) {
                case 1:
                    return PatientCategory.INPATIENT;
                case 2:
                    return PatientCategory.OUTPATIENT;
                case 3:
                    return PatientCategory.EMERGENCY;
                default:
                    System.out.println("Invalid choice, please enter 1, 2, or 3.");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
}

   