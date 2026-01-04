package com.afs.core;

import com.afs.model.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DataManager {
    
    // --- File Constants (Must match what AdminDashboard expects) ---
    public static final String USERS_FILE = "APU_AFS/data/users.txt";
    public static final String MODULES_FILE = "APU_AFS/data/modules.txt";
    public static final String CLASSES_FILE = "APU_AFS/data/classes.txt";
    public static final String ASSESSMENTS_FILE = "APU_AFS/data/assessments.txt";
    public static final String RESULTS_FILE = "APU_AFS/data/results.txt";
    public static final String GRADING_SCALE_FILE = "APU_AFS/data/grading_scale.txt";
    public static final String LOG_FILE = "APU_AFS/data/activity_log.txt";
    public static final String SUPERVISION_FILE = "APU_AFS/data/supervision.txt"; // NEW

    // --- Generic File Operations ---

    public static List<String[]> readData(String filePath) {
        List<String[]> data = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return data;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    data.add(line.split(","));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return data;
    }

    public static void appendData(String filePath, String dataLine) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, true))) {
            bw.write(dataLine);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Missing Method: overwriteFile ---
    public static void overwriteFile(String filePath, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Authentication Logic ---

    public static User login(String username, String password) {
        List<String[]> users = readData(USERS_FILE);
        for (String[] parts : users) {
            // Ensure we have enough parts to avoid IndexOutOfBounds
            // Format: ID,Username,Password,Name,Gender,Email,Phone,Age,Role,ExtraData
            if (parts.length < 9) continue;

            String uName = parts[1];
            String uPass = parts[2];
            String role = parts[8]; 

            if (uName.equals(username) && uPass.equals(password)) {
                logActivity(parts[0], "User logged in");
                
                // Reconstruct the CSV line to pass to fromCSV methods
                String csvLine = String.join(",", parts);

                switch (role) {
                    case "Administrator":
                        return Administrator.fromCSV(csvLine);
                    case "AcademicLeader":
                        return AcademicLeader.fromCSV(csvLine);
                    case "Lecturer":
                        return Lecturer.fromCSV(csvLine);
                    case "Student":
                        return Student.fromCSV(csvLine);
                    default:
                        return null;
                }
            }
        }
        return null;
    }

    // --- Authorization Codes (Security) ---
    public static boolean isValidAuthCode(String authCode, String role) {
        Map<String, List<String>> validAuthCodes = new HashMap<>();
        validAuthCodes.put("Administrator", Arrays.asList("ADMIN2024", "AFS_ADMIN"));
        validAuthCodes.put("AcademicLeader", Arrays.asList("LEADER2024", "AFS_LEADER"));
        validAuthCodes.put("Lecturer", Arrays.asList("LECT2024", "AFS_LECT"));

        return validAuthCodes.getOrDefault(role, Collections.emptyList()).contains(authCode);
    }

    public static void logActivity(String userID, String action) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntry = timestamp + " | UserID: " + userID + " | Action: " + action;
        appendData(LOG_FILE, logEntry);
    }
}