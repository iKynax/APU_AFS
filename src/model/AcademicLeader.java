package model;

public class AcademicLeader extends User {

    public AcademicLeader(String id, String username, String password, String name, String gender, String email, String phone, int age) {
        super(id, username, password, name, gender, email, phone, age, "AcademicLeader");
    }

    @Override
    public String toString() {
        return getId() + "," + getUsername() + "," + getPassword() + "," + getName() + "," + getGender() + "," + getEmail() + "," + getPhone() + "," + getAge() + "," + getRole();
    }

    public static AcademicLeader fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 9) {
            return new AcademicLeader(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], Integer.parseInt(parts[7]));
        }
        return null;
    }
}