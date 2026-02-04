package com.afs.model;

/**
 * Represents a class group linked to a module.
 * Named ClassGroup to avoid conflict with Java's built-in Class.
 * Demonstrates composition (a ClassGroup belongs to a Module).
 */
public class ClassGroup {
    private String classCode;
    private String moduleCode;

    // === Constructors ===
    public ClassGroup() {}

    public ClassGroup(String classCode, String moduleCode) {
        this.classCode = classCode;
        this.moduleCode = moduleCode;
    }

    // === Getters ===
    public String getClassCode() { return classCode; }
    public String getModuleCode() { return moduleCode; }

    // === Setters ===
    public void setClassCode(String classCode) { this.classCode = classCode; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }

    // === CSV Conversion ===
    
    /**
     * Converts this ClassGroup to a CSV-formatted string.
     * Format: classCode,moduleCode
     */
    public String toCSV() {
        return classCode + "," + moduleCode;
    }

    /**
     * Creates a ClassGroup object from a CSV line.
     * @param csvLine Format: classCode,moduleCode
     * @return ClassGroup object or null if parsing fails
     */
    public static ClassGroup fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 2) return null;
        
        return new ClassGroup(parts[0], parts[1]);
    }

    @Override
    public String toString() {
        return "ClassGroup{" + classCode + " -> Module:" + moduleCode + "}";
    }
}