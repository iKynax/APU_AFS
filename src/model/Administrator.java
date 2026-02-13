package model;

public class Administrator extends User {

    public Administrator(String id, String username, String password, String name, String gender, String email, String phone, int age) {
        super(id, username, password, name, gender, email, phone, age, "Administrator");
    }

    @Override
    public String toString() {
        return getId() + "," + getUsername() + "," + getPassword() + "," + getName() + "," + getGender() + "," + getEmail() + "," + getPhone() + "," + getAge() + "," + getRole();
    }

    public static Administrator fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 9) {
            return new Administrator(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], Integer.parseInt(parts[7]));
        }
        return null;
    }
}