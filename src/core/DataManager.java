package core;

import model.*;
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
    // Handles difference between running from project root vs src folder
    private static File resolveFile(String path) {
        // 1. Try standard path (Project Root)
        File f = new File(path);
        if (f.exists()) return f; 
        
        // 2. Try Parent Directory (If running from src/)
        File fParent = new File("../" + path);
        if (fParent.exists()) return fParent;
        
        // 3. Try APU_AFS subfolder (If running from parent of project)
        File fAlt = new File("APU_AFS/" + path); 
        if (fAlt.exists()) return fAlt; 
        
        // 4. Creation Logic (Writing new files)
        // If we are currently inside the 'src' folder, write to the parent (Project Root)
        // instead of creating a 'data' folder inside 'src'.
        String currentDir = System.getProperty("user.dir");
        if (currentDir.endsWith("src") || currentDir.endsWith("src" + File.separator)) {
             return fParent;
        }
        
        // Default to root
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

    // ==========================================
    // TYPE-SAFE OBJECT READERS (OOP Enhancement)
    // ==========================================

    /**
     * Reads all modules as CourseModule objects.
     * @return List of CourseModule objects
     */
    public static List<CourseModule> readCourseModules() {
        List<CourseModule> modules = new ArrayList<>();
        List<String[]> rawData = readData(MODULES_FILE);
        for (String[] parts : rawData) {
            CourseModule m = CourseModule.fromCSV(String.join(",", parts));
            if (m != null) modules.add(m);
        }
        return modules;
    }

    /**
     * Reads all class groups as ClassGroup objects.
     * @return List of ClassGroup objects
     */
    public static List<ClassGroup> readClassGroups() {
        List<ClassGroup> classes = new ArrayList<>();
        List<String[]> rawData = readData(CLASSES_FILE);
        for (String[] parts : rawData) {
            ClassGroup c = ClassGroup.fromCSV(String.join(",", parts));
            if (c != null) classes.add(c);
        }
        return classes;
    }

    /**
     * Reads all assessments as Assessment objects.
     * @return List of Assessment objects
     */
    public static List<Assessment> readAssessments() {
        List<Assessment> assessments = new ArrayList<>();
        List<String[]> rawData = readData(ASSESSMENTS_FILE);
        for (String[] parts : rawData) {
            Assessment a = Assessment.fromCSV(String.join(",", parts));
            if (a != null) assessments.add(a);
        }
        return assessments;
    }

    /**
     * Reads all results as Result objects.
     * @return List of Result objects
     */
    public static List<Result> readResults() {
        List<Result> results = new ArrayList<>();
        List<String[]> rawData = readData(RESULTS_FILE);
        for (String[] parts : rawData) {
            Result r = Result.fromCSV(String.join(",", parts));
            if (r != null) results.add(r);
        }
        return results;
    }

    /**
     * Reads all grade ranges as GradeRange objects.
     * @return List of GradeRange objects
     */
    public static List<GradeRange> readGradeRanges() {
        List<GradeRange> grades = new ArrayList<>();
        List<String[]> rawData = readData(GRADING_SCALE_FILE);
        for (String[] parts : rawData) {
            GradeRange g = GradeRange.fromCSV(String.join(",", parts));
            if (g != null) grades.add(g);
        }
        return grades;
    }

    /**
     * Reads all submissions as Submission objects.
     * @return List of Submission objects
     */
    public static List<Submission> readSubmissions() {
        List<Submission> submissions = new ArrayList<>();
        List<String[]> rawData = readData(SUBMISSIONS_FILE);
        for (String[] parts : rawData) {
            Submission s = Submission.fromCSV(String.join(",", parts));
            if (s != null) submissions.add(s);
        }
        return submissions;
    }

    /**
     * Reads all feedback/comments as Feedback objects.
     * @return List of Feedback objects
     */
    public static List<Feedback> readFeedback() {
        List<Feedback> feedbackList = new ArrayList<>();
        List<String[]> rawData = readData(COMMENTS_FILE);
        for (String[] parts : rawData) {
            Feedback f = Feedback.fromCSV(String.join(",", parts));
            if (f != null) feedbackList.add(f);
        }
        return feedbackList;
    }

    /**
     * Reads all supervision assignments as Supervision objects.
     * @return List of Supervision objects
     */
    public static List<Supervision> readSupervisions() {
        List<Supervision> supervisions = new ArrayList<>();
        List<String[]> rawData = readData(SUPERVISION_FILE);
        for (String[] parts : rawData) {
            Supervision s = Supervision.fromCSV(String.join(",", parts));
            if (s != null) supervisions.add(s);
        }
        return supervisions;
    }

    /**
     * Calculates a grade letter based on percentage using the grading scale.
     * @param percentage The percentage to evaluate
     * @return Grade letter or "F" if no match found
     */
    public static String calculateGradeFromScale(double percentage) {
        List<GradeRange> grades = readGradeRanges();
        for (GradeRange g : grades) {
            if (g.isInRange(percentage)) {
                return g.getGradeLetter();
            }
        }
        return "F"; // Default fallback
    }
}