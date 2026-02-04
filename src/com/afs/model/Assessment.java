package com.afs.model;

/**
 * Represents an assessment (Quiz, Assignment, Project, Final Exam).
 * Demonstrates encapsulation and data validation.
 */
public class Assessment {
    private String assessmentId;
    private String moduleCode;
    private String name;
    private String type; // Quiz, Assignment, Project, Final Exam
    private double maxMarks;
    private String creatorId; // Lecturer ID

    // === Constructors ===
    public Assessment() {}

    public Assessment(String assessmentId, String moduleCode, String name, 
                      String type, double maxMarks, String creatorId) {
        this.assessmentId = assessmentId;
        this.moduleCode = moduleCode;
        this.name = name;
        this.type = type;
        this.maxMarks = maxMarks;
        this.creatorId = creatorId;
    }

    // === Getters ===
    public String getAssessmentId() { return assessmentId; }
    public String getModuleCode() { return moduleCode; }
    public String getName() { return name; }
    public String getType() { return type; }
    public double getMaxMarks() { return maxMarks; }
    public String getCreatorId() { return creatorId; }

    // === Setters ===
    public void setAssessmentId(String assessmentId) { this.assessmentId = assessmentId; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    public void setName(String name) { this.name = name; }
    public void setType(String type) { this.type = type; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }
    public void setCreatorId(String creatorId) { this.creatorId = creatorId; }

    // === Business Logic ===
    
    /**
     * Checks if this is a major assessment (Project or Final Exam).
     */
    public boolean isMajorAssessment() {
        return "Project".equals(type) || "Final Exam".equals(type);
    }

    // === CSV Conversion ===
    
    /**
     * Converts this Assessment to a CSV-formatted string.
     * Format: assessmentId,moduleCode,name,type,maxMarks,creatorId
     */
    public String toCSV() {
        return String.join(",", assessmentId, moduleCode, name, type, 
                           String.valueOf(maxMarks), creatorId);
    }

    /**
     * Creates an Assessment object from a CSV line.
     * @param csvLine Format: assessmentId,moduleCode,name,type,maxMarks,creatorId
     * @return Assessment object or null if parsing fails
     */
    public static Assessment fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 6) return null;
        
        try {
            String id = parts[0];
            String modCode = parts[1];
            String name = parts[2];
            String type = parts[3];
            double marks = Double.parseDouble(parts[4]);
            String creator = parts[5];
            
            return new Assessment(id, modCode, name, type, marks, creator);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return "Assessment{" + assessmentId + ": " + name + " (" + type + ")}";
    }
}