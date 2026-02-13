package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Lecturer extends User {
    private List<String> assignedModuleIDs;

    public Lecturer(String id, String username, String password, String name, String gender, String email, String phone, int age) {
        super(id, username, password, name, gender, email, phone, age, "Lecturer");
        this.assignedModuleIDs = new ArrayList<>();
    }

    public List<String> getAssignedModuleIDs() { return assignedModuleIDs; }
    public void setAssignedModuleIDs(List<String> assignedModuleIDs) { this.assignedModuleIDs = assignedModuleIDs; }

    @Override
    public String toString() {
        String modulesString = String.join(";", assignedModuleIDs);
        if (modulesString.isEmpty()) modulesString = "NONE";
        return getId() + "," + getUsername() + "," + getPassword() + "," + getName() + "," + getGender() + "," + getEmail() + "," + getPhone() + "," + getAge() + "," + getRole() + "," + modulesString;
    }

    public static Lecturer fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 9) {
            Lecturer lecturer = new Lecturer(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], Integer.parseInt(parts[7]));
            if (parts.length > 9 && !parts[9].equals("NONE")) {
                lecturer.setAssignedModuleIDs(new ArrayList<>(Arrays.asList(parts[9].split(";"))));
            }
            return lecturer;
        }
        return null;
    }
}