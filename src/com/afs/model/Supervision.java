package com.afs.model;

/**
 * Represents a supervision relationship between AcademicLeader and Lecturer.
 * Demonstrates association between two entities.
 */
public class Supervision {
    private String academicLeaderId;
    private String lecturerId;

    // === Constructors ===
    public Supervision() {}

    public Supervision(String academicLeaderId, String lecturerId) {
        this.academicLeaderId = academicLeaderId;
        this.lecturerId = lecturerId;
    }

    // === Getters ===
    public String getAcademicLeaderId() { return academicLeaderId; }
    public String getLecturerId() { return lecturerId; }

    // === Setters ===
    public void setAcademicLeaderId(String academicLeaderId) { this.academicLeaderId = academicLeaderId; }
    public void setLecturerId(String lecturerId) { this.lecturerId = lecturerId; }

    // === CSV Conversion ===
    
    /**
     * Converts this Supervision to a CSV-formatted string.
     * Format: academicLeaderId,lecturerId
     */
    public String toCSV() {
        return academicLeaderId + "," + lecturerId;
    }

    /**
     * Creates a Supervision object from a CSV line.
     * @param csvLine Format: academicLeaderId,lecturerId
     * @return Supervision object or null if parsing fails
     */
    public static Supervision fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 2) return null;
        
        return new Supervision(parts[0], parts[1]);
    }

    @Override
    public String toString() {
        return "Supervision{Leader:" + academicLeaderId + " -> Lecturer:" + lecturerId + "}";
    }
}