package com.afs.model;

/**
 * Represents a grade range in the grading scale (e.g., A+ = 80-100).
 * Demonstrates encapsulation and business logic within the model.
 */
public class GradeRange {
    private String gradeLetter;
    private double minMarks;
    private double maxMarks;

    // === Constructors ===
    public GradeRange() {}

    public GradeRange(String gradeLetter, double minMarks, double maxMarks) {
        this.gradeLetter = gradeLetter;
        this.minMarks = minMarks;
        this.maxMarks = maxMarks;
    }

    // === Getters ===
    public String getGradeLetter() { return gradeLetter; }
    public double getMinMarks() { return minMarks; }
    public double getMaxMarks() { return maxMarks; }

    // === Setters ===
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }
    public void setMinMarks(double minMarks) { this.minMarks = minMarks; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }

    // === Business Logic ===
    
    /**
     * Checks if a given mark falls within this grade range.
     * @param marks The marks to check
     * @return true if marks are within [minMarks, maxMarks]
     */
    public boolean isInRange(double marks) {
        return marks >= minMarks && marks <= maxMarks;
    }

    /**
     * Returns a formatted string representation of the range.
     */
    public String getRangeDisplay() {
        return (int) minMarks + " - " + (int) maxMarks;
    }

    // === CSV Conversion ===
    
    /**
     * Converts this GradeRange to a CSV-formatted string.
     * Format: gradeLetter,minMarks,maxMarks
     */
    public String toCSV() {
        return gradeLetter + "," + (int) minMarks + "," + (int) maxMarks;
    }

    /**
     * Creates a GradeRange object from a CSV line.
     * @param csvLine Format: gradeLetter,minMarks,maxMarks
     * @return GradeRange object or null if parsing fails
     */
    public static GradeRange fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 3) return null;
        
        try {
            String letter = parts[0];
            double min = Double.parseDouble(parts[1]);
            double max = Double.parseDouble(parts[2]);
            
            return new GradeRange(letter, min, max);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return "GradeRange{" + gradeLetter + ": " + getRangeDisplay() + "}";
    }
}