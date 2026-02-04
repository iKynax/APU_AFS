package com.afs.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Represents a student's submission for an assessment.
 * Demonstrates composition and date handling.
 */
public class Submission {
    private String assessmentId;
    private String studentId;
    private LocalDate submissionDate;
    private String status; // e.g., "Submitted", "Late", "Pending"

    // === Constructors ===
    public Submission() {}

    public Submission(String assessmentId, String studentId, LocalDate submissionDate, String status) {
        this.assessmentId = assessmentId;
        this.studentId = studentId;
        this.submissionDate = submissionDate;
        this.status = status;
    }

    // === Getters ===
    public String getAssessmentId() { return assessmentId; }
    public String getStudentId() { return studentId; }
    public LocalDate getSubmissionDate() { return submissionDate; }
    public String getStatus() { return status; }

    // === Setters ===
    public void setAssessmentId(String assessmentId) { this.assessmentId = assessmentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setSubmissionDate(LocalDate submissionDate) { this.submissionDate = submissionDate; }
    public void setStatus(String status) { this.status = status; }

    // === Business Logic ===
    
    /**
     * Checks if the submission has been completed.
     */
    public boolean isSubmitted() {
        return "Submitted".equalsIgnoreCase(status);
    }

    // === CSV Conversion ===
    
    /**
     * Converts this Submission to a CSV-formatted string.
     * Format: assessmentId,studentId,submissionDate,status
     */
    public String toCSV() {
        String dateStr = (submissionDate != null) ? submissionDate.toString() : "";
        return String.join(",", assessmentId, studentId, dateStr, status);
    }

    /**
     * Creates a Submission object from a CSV line.
     * @param csvLine Format: assessmentId,studentId,submissionDate,status
     * @return Submission object or null if parsing fails
     */
    public static Submission fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 3) return null;
        
        try {
            String assessId = parts[0];
            String studId = parts[1];
            LocalDate date = null;
            
            if (parts.length > 2 && !parts[2].isEmpty()) {
                try {
                    date = LocalDate.parse(parts[2]);
                } catch (DateTimeParseException e) {
                    date = LocalDate.now(); // Fallback
                }
            }
            
            String status = parts.length > 3 ? parts[3] : "Submitted";
            
            return new Submission(assessId, studId, date, status);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return "Submission{Assessment:" + assessmentId + ", Student:" + studentId + ", Status:" + status + "}";
    }
}