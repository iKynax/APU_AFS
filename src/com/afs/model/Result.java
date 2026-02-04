package com.afs.model;

/**
 * Represents a student's result for an assessment.
 * Demonstrates composition (Result references Student and Assessment).
 */
public class Result {
    private String studentId;
    private String moduleCode;
    private String assessmentId;
    private double marks;
    private String grade;
    private String feedback;

    // === Constructors ===
    public Result() {}

    public Result(String studentId, String moduleCode, String assessmentId, 
                  double marks, String grade, String feedback) {
        this.studentId = studentId;
        this.moduleCode = moduleCode;
        this.assessmentId = assessmentId;
        this.marks = marks;
        this.grade = grade;
        this.feedback = feedback;
    }

    // === Getters ===
    public String getStudentId() { return studentId; }
    public String getModuleCode() { return moduleCode; }
    public String getAssessmentId() { return assessmentId; }
    public double getMarks() { return marks; }
    public String getGrade() { return grade; }
    public String getFeedback() { return feedback; }

    // === Setters ===
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    public void setAssessmentId(String assessmentId) { this.assessmentId = assessmentId; }
    public void setMarks(double marks) { this.marks = marks; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    // === Business Logic ===
    
    /**
     * Checks if this result is a passing grade.
     */
    public boolean isPassing() {
        return !"F".equals(grade);
    }

    /**
     * Checks if feedback has been provided.
     */
    public boolean hasFeedback() {
        return feedback != null && !feedback.equals("-") && !feedback.trim().isEmpty();
    }

    // === CSV Conversion ===
    
    /**
     * Converts this Result to a CSV-formatted string.
     * Format: studentId,moduleCode,assessmentId,marks,grade,feedback
     */
    public String toCSV() {
        return String.join(",", studentId, moduleCode, assessmentId, 
                           String.valueOf(marks), grade, feedback);
    }

    /**
     * Creates a Result object from a CSV line.
     * @param csvLine Format: studentId,moduleCode,assessmentId,marks,grade,feedback
     * @return Result object or null if parsing fails
     */
    public static Result fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 5) return null;
        
        try {
            String sid = parts[0];
            String modCode = parts[1];
            String assessId = parts[2];
            double marks = Double.parseDouble(parts[3]);
            String grade = parts[4];
            String feedback = parts.length > 5 ? parts[5] : "-";
            
            return new Result(sid, modCode, assessId, marks, grade, feedback);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return "Result{Student:" + studentId + ", Assessment:" + assessmentId + ", Grade:" + grade + "}";
    }
}