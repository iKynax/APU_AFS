package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Student extends User {
    private List<String> enrolledClassIDs;

    public Student(String id, String username, String password, String name, String gender, String email, String phone, int age) {
        super(id, username, password, name, gender, email, phone, age, "Student");
        this.enrolledClassIDs = new ArrayList<>();
    }

    public List<String> getEnrolledClassIDs() { return enrolledClassIDs; }
    public void setEnrolledClassIDs(List<String> enrolledClassIDs) { this.enrolledClassIDs = enrolledClassIDs; }

    @Override
    public String toString() {
        String classesString = String.join(";", enrolledClassIDs);
        if (classesString.isEmpty()) classesString = "NONE";
        return getId() + "," + getUsername() + "," + getPassword() + "," + getName() + "," + getGender() + "," + getEmail() + "," + getPhone() + "," + getAge() + "," + getRole() + "," + classesString;
    }

    public static Student fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 9) {
            Student student = new Student(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], Integer.parseInt(parts[7]));
            if (parts.length > 9 && !parts[9].equals("NONE")) {
                student.setEnrolledClassIDs(new ArrayList<>(Arrays.asList(parts[9].split(";"))));
            }
            return student;
        }
        return null;
    }
}