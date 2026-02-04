package com.afs.model;

/**
 * Represents an academic module/course in the system.
 * Named CourseModule to avoid conflict with java.lang.Module (Java 9+).
 * Demonstrates encapsulation with private fields and public accessors.
 */
public class CourseModule {
    private String moduleCode;
    private String name;
    private String description;
    private String creatorId;

    // === Constructors ===
    public CourseModule() {}

    public CourseModule(String moduleCode, String name, String description, String creatorId) {
        this.moduleCode = moduleCode;
        this.name = name;
        this.description = description;
        this.creatorId = creatorId;
    }

    // === Getters ===
    public String getModuleCode() { return moduleCode; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCreatorId() { return creatorId; }

    // === Setters ===
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatorId(String creatorId) { this.creatorId = creatorId; }

    // === CSV Conversion ===
    public String toCSV() {
        return String.join(",", moduleCode, name, description, creatorId);
    }

    public static CourseModule fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) return null;
        String[] parts = csvLine.split(",");
        if (parts.length < 2) return null;
        
        String code = parts[0];
        String name = parts[1];
        String desc = parts.length > 2 ? parts[2] : "-";
        String creator = parts.length > 3 ? parts[3] : "UNKNOWN";
        
        return new CourseModule(code, name, desc, creator);
    }

    @Override
    public String toString() {
        return "CourseModule{" + moduleCode + ": " + name + "}";
    }
}