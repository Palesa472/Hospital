/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hospital;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Core service class that manages patient records and coordinates
 * bed allocation with the Ward. This is the class exercised by the
 * JUnit tests and driven by the console menu in Main.
 */
public class HospitalSystem {

    private final List<Patient> patients;
    private final Ward ward;

    public HospitalSystem() {
        this.patients = new ArrayList<>();
        this.ward = new Ward();
    }

    public Ward getWard() {
        return ward;
    }

    public List<Patient> getAllPatients() {
        return patients;
    }

    // ---------------- Patient Management ----------------

    public boolean isDuplicateId(String patientId) {
        return findPatient(patientId) != null;
    }

    public Patient findPatient(String patientId) {
        if (patientId == null) return null;
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(patientId.trim())) {
                return p;
            }
        }
        return null;
    }

    /** Registers a new patient. Returns false if the Patient ID already exists. */
    public boolean registerPatient(Patient patient) {
        if (isDuplicateId(patient.getPatientId())) {
            return false;
        }
        patients.add(patient);
        return true;
    }

    /** Deletes a patient by ID, releasing their bed first if they are an inpatient. Returns false if not found. */
    public boolean deletePatient(String patientId) {
        Patient p = findPatient(patientId);
        if (p == null) {
            return false;
        }
        if (p instanceof Inpatient) {
            ward.releaseBedByPatientId(p.getPatientId());
        }
        patients.remove(p);
        return true;
    }

    public int getTotalPatients() {
        return patients.size();
    }

    public List<Patient> sortBySurname() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    public List<Patient> sortByPatientId() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getPatientId, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    // ---------------- Bed Management ----------------

    /**
     * Allocates the next available bed to an existing inpatient.
     * Returns false if the patient is not a registered inpatient, or if no beds are available.
     */
    public boolean allocateBedToPatient(String patientId) {
        Patient p = findPatient(patientId);
        if (!(p instanceof Inpatient)) {
            return false;
        }
        Inpatient inpatient = (Inpatient) p;
        if (inpatient.hasBed()) {
            return false; // already has a bed
        }
        Bed bed = ward.getFirstAvailableBed();
        if (bed == null) {
            return false; // ward is full
        }
        ward.allocateBed(bed.getBedId(), patientId);
        inpatient.setBedId(bed.getBedId());
        return true;
    }

    /**
     * Allocates a specific bed (by ID) to an existing inpatient.
     * Returns false if the patient is not an inpatient, the bed doesn't exist, or the bed is occupied.
     */
    public boolean allocateSpecificBedToPatient(String patientId, String bedId) {
        Patient p = findPatient(patientId);
        if (!(p instanceof Inpatient)) {
            return false;
        }
        Inpatient inpatient = (Inpatient) p;
        if (inpatient.hasBed()) {
            return false;
        }
        boolean success = ward.allocateBed(bedId, patientId);
        if (success) {
            inpatient.setBedId(bedId);
        }
        return success;
    }

    /** Releases the bed held by the given patient (e.g. on discharge). Returns false if none held. */
    public boolean releaseBedFromPatient(String patientId) {
        Patient p = findPatient(patientId);
        if (!(p instanceof Inpatient)) {
            return false;
        }
        Inpatient inpatient = (Inpatient) p;
        if (!inpatient.hasBed()) {
            return false;
        }
        boolean success = ward.releaseBed(inpatient.getBedId());
        if (success) {
            inpatient.setBedId(null);
        }
        return success;
    }

    // ---------------- Reports ----------------

    public void displayAllPatients() {
        System.out.println("\n=== All Registered Patients (" + patients.size() + ") ===");
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        for (Patient p : patients) {
            p.displayDetails();
        }
        System.out.println("-----------------------------------");
    }

    public void displayReportsSummary() {
        System.out.println("\n=== Ward Report ===");
        System.out.println("Total registered patients : " + getTotalPatients());
        System.out.println("Total occupied beds        : " + ward.getOccupiedCount());
        System.out.println("Total available beds       : " + ward.getAvailableBeds().size());
        System.out.printf("Ward occupancy percentage   : %.2f%%%n", ward.getOccupancyPercentage());
    }
}

