package com.afs.core;

import com.afs.model.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DataManager {
    
    // Standard Relative Paths
    public static final String USERS_FILE = "data/users.txt";
    public static final String MODULES_FILE = "data/modules.txt";
    public static final String CLASSES_FILE = "data/classes.txt";
    public static final String ASSESSMENTS_FILE = "data/assessments.txt";
    public static final String RESULTS_FILE = "data/results.txt";
    public static final String GRADING_SCALE_FILE = "data/grading_scale.txt";
    public static final String LOG_FILE = "data/activity_log.txt";
    public static final String SUPERVISION_FILE = "data/supervision.txt";
    public static final String COMMENTS_FILE = "data/comments.txt";
    public static final String SUBMISSIONS_FILE = "data/submissions.txt";

    // --- Smart Path Resolver ---
    // Handles difference between running inside "APU_AFS" vs parent folder
    private static File resolveFile(String path) {
        File f = new File(path);
        if (f.exists()) return f; // Found at root (e.g. data/users.txt)
        
        File fAlt = new File("APU_AFS/" + path); 
        if (fAlt.exists()) return fAlt; // Found in subfolder (e.g. APU_AFS/data/users.txt)
        
        // If neither exists (writing new file), prefer the standard root path
        // unless APU_AFS folder exists locally, then put it there.
        if (new File("APU_AFS").exists() && new File("APU_AFS").isDirectory()) {
            return fAlt;
        }
        return f;
    }

    // --- Generic File Operations ---

    public static List<String[]> readData(String filePath) {
        List<String[]> data = new ArrayList<>();
        File file = resolveFile(filePath);

        if (!file.exists()) {
            // Debugging Help
            System.out.println("DEBUG: Could not find file: " + filePath);
            System.out.println("       Tried absolute: " + file.getAbsolutePath());
            return data;
        }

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
        File file = resolveFile(filePath);
        // Ensure parent directory exists for new installations
        if(file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        try {
            // Check if file has content and doesn't end with a newline
            boolean needsNewline = false;
            if (file.exists() && file.length() > 0) {
                try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                    raf.seek(file.length() - 1);
                    int lastByte = raf.read();
                    if (lastByte != '\n' && lastByte != '\r') {
                        needsNewline = true;
                    }
                }
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                if (needsNewline) {
                    bw.newLine();
                }
                bw.write(dataLine);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void overwriteFile(String filePath, List<String> lines) {
        File file = resolveFile(filePath);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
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
            if (parts.length < 9) continue;

            String uName = parts[1];
            String uPass = parts[2];
            String role = parts[8]; 

            if (uName.equals(username) && uPass.equals(password)) {
                logActivity(parts[0], "User logged in");
                String csvLine = String.join(",", parts);

                switch (role) {
                    case "Administrator": return Administrator.fromCSV(csvLine);
                    case "AcademicLeader": return AcademicLeader.fromCSV(csvLine);
                    case "Lecturer": return Lecturer.fromCSV(csvLine);
                    case "Student": return Student.fromCSV(csvLine);
                    default: return null;
                }
            }
        }
        return null;
    }

    public static boolean isValidAuthCode(String authCode, String role) {
        Map<String, List<String>> validAuthCodes = new HashMap<>();
        validAuthCodes.put("Administrator", Arrays.asList("ADMIN2024"));
        validAuthCodes.put("AcademicLeader", Arrays.asList("LEADER2024"));
        validAuthCodes.put("Lecturer", Arrays.asList("LECT2024"));
        return validAuthCodes.getOrDefault(role, Collections.emptyList()).contains(authCode);
    }

    public static void logActivity(String userID, String action) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntry = timestamp + " | UserID: " + userID + " | Action: " + action;
        appendData(LOG_FILE, logEntry);
    }
}