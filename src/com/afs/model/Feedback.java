package com.afs.model;

/**
 * Represents a feedback/comment exchange between Student and Lecturer.
 * Demonstrates two-way communication model.
 */
public class Feedback {
    private String lecturerId;
    private String studentId;
    private String comment;      // Student's message
    private String reply;        // Lecturer's reply

    // === Constructors ===
    public Feedback() {}

    public Feedback(String lecturerId, String studentId, String comment, String reply) {
        this.lecturerId = lecturerId;
        this.studentId = studentId;
        this.comment = comment;
        this.reply = reply;
    }

    public Feedback(String lecturerId, String studentId, String comment) {
        this(lecturerId, studentId, comment, null);
    }

    // === Getters ===
    public String getLecturerId() { return lecturerId; }
    public String getStudentId() { return studentId; }
    public String getComment() { return comment; }
    public String getReply() { return reply; }

    // === Setters ===
    public void setLecturerId(String lecturerId) { this.lecturerId = lecturerId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setComment(String comment) { this.comment = comment; }
    public void setReply(String reply) { this.reply = reply; }

    // === Business Logic ===
    
    /**
     * Checks if the lecturer has replied to this feedback.
     */
    public boolean hasReply() {
        return reply != null && !reply.equals("-") && !reply.trim().isEmpty();
    }

    /**
     * Checks if this feedback is pending (awaiting lecturer reply).
     */
    public boolean isPending() {
        return !hasReply();
    }

    // === CSV Conversion ===
    
    /**
     * Converts this Feedback to a CSV-formatted string.
     * Format: lecturerId,studentId,comment,reply
     */
    public String toCSV() {
        String replyStr = (reply != null && !reply.isEmpty()) ? reply : "-";
        return String.join(",", lecturerId, studentId, comment, replyStr);
    }

    /**
     * Creates a Feedback object from a CSV line.
     * @param csvLine Format: lecturerId,studentId,comment,reply
     * @return Feedback object or null if parsing fails
     */
    public static Feedback fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 3) return null;
        
        String lectId = parts[0];
        String studId = parts[1];
        String comment = parts[2];
        String reply = parts.length > 3 ? parts[3] : null;
        
        return new Feedback(lectId, studId, comment, reply);
    }

    @Override
    public String toString() {
        return "Feedback{Lecturer:" + lecturerId + ", Student:" + studentId + 
               ", Replied:" + hasReply() + "}";
    }
}