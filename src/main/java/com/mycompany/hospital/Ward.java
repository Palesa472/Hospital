/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hospital;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the hospital ward, which contains exactly 20 beds
 * arranged in a 4 x 5 layout (B01 - B20).
 */
public class Ward {

    public static final int ROWS = 4;
    public static final int COLS = 5;
    public static final int TOTAL_BEDS = ROWS * COLS;

    private final Bed[] beds;

    public Ward() {
        beds = new Bed[TOTAL_BEDS];
        for (int i = 0; i < TOTAL_BEDS; i++) {
            String bedId = String.format("B%02d", i + 1); // B01 ... B20
            beds[i] = new Bed(bedId);
        }
    }

    public Bed findBed(String bedId) {
        if (bedId == null) return null;
        for (Bed bed : beds) {
            if (bed.getBedId().equalsIgnoreCase(bedId.trim())) {
                return bed;
            }
        }
        return null;
    }

    /** Returns the first available (unoccupied) bed, or null if the ward is full. */
    public Bed getFirstAvailableBed() {
        for (Bed bed : beds) {
            if (!bed.isOccupied()) {
                return bed;
            }
        }
        return null;
    }

    public boolean isFull() {
        return getFirstAvailableBed() == null;
    }

    /** Allocates the given bed to a patient. Returns false if the bed doesn't exist or is already occupied. */
    public boolean allocateBed(String bedId, String patientId) {
        Bed bed = findBed(bedId);
        if (bed == null || bed.isOccupied()) {
            return false;
        }
        bed.allocate(patientId);
        return true;
    }

    public boolean releaseBed(String bedId) {
        Bed bed = findBed(bedId);
        if (bed == null || !bed.isOccupied()) {
            return false;
        }
        bed.release();
        return true;
    }

    public boolean releaseBedByPatientId(String patientId) {
        for (Bed bed : beds) {
            if (bed.isOccupied() && bed.getPatientId().equals(patientId)) {
                bed.release();
                return true;
            }
        }
        return false;
    }

    public List<Bed> getAvailableBeds() {
        List<Bed> available = new ArrayList<>();
        for (Bed bed : beds) {
            if (!bed.isOccupied()) {
                available.add(bed);
            }
        }
        return available;
    }

    public List<Bed> getOccupiedBeds() {
        List<Bed> occupied = new ArrayList<>();
        for (Bed bed : beds) {
            if (bed.isOccupied()) {
                occupied.add(bed);
            }
        }
        return occupied;
    }

    public int getOccupiedCount() {
        return getOccupiedBeds().size();
    }

    public double getOccupancyPercentage() {
        return (getOccupiedCount() * 100.0) / TOTAL_BEDS;
    }

    /** Prints the full 4 x 5 ward layout, marking each bed as available or occupied. */
    public void displayLayout() {
        System.out.println("\n=== Ward Layout (4 x 5) ===");
        for (int r = 0; r < ROWS; r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < COLS; c++) {
                Bed bed = beds[r * COLS + c];
                String status = bed.isOccupied() ? "OCC" : "AVL";
                row.append(String.format("%s[%s]  ", bed.getBedId(), status));
            }
            System.out.println(row.toString().trim());
        }
        System.out.println("(AVL = Available, OCC = Occupied)\n");
    }

    public void displayAvailableBeds() {
        List<Bed> available = getAvailableBeds();
        System.out.println("\n=== Available Beds (" + available.size() + ") ===");
        if (available.isEmpty()) {
            System.out.println("No beds are currently available.");
        } else {
            for (Bed bed : available) {
                System.out.println(bed.getBedId());
            }
        }
    }

    public void displayOccupiedBeds() {
        List<Bed> occupied = getOccupiedBeds();
        System.out.println("\n=== Occupied Beds (" + occupied.size() + ") ===");
        if (occupied.isEmpty()) {
            System.out.println("No beds are currently occupied.");
        } else {
            for (Bed bed : occupied) {
                System.out.println(bed.getBedId() + " -> Patient ID: " + bed.getPatientId());
            }
        }
    }
}

