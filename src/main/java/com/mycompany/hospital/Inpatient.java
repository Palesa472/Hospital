/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hospital;

public class Inpatient extends Patient {

    private static final String WARD_NAME = "Medical Ward 1";

    private String bedId; // null when no bed is currently allocated

    public Inpatient(String patientId, String firstName, String lastName, int age,
                      String gender, String medicalCondition) {
        // Inpatients are always PatientCategory.INPATIENT
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.bedId = null;
    }

    public String getWardName() {
        return WARD_NAME;
    }

    public String getBedId() {
        return bedId;
    }

    public void setBedId(String bedId) {
        this.bedId = bedId;
    }

    public boolean hasBed() {
        return bedId != null;
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward             : " + WARD_NAME);
        System.out.println("Bed              : " + (bedId != null ? bedId : "Not allocated"));
    }
    
}
