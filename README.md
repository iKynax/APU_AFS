# Assessment Feedback System (AFS)

## Project Overview
The **Assessment Feedback System (AFS)** is a Java-based desktop application designed to streamline the assessment and feedback process at Asia Pacific University (APU). It facilitates interaction between Administrative Staff, Academic Leaders, Lecturers, and Students, allowing for efficient management of modules, assessments, grading, and feedback delivery.

## Features
-   **Role-Based Access Control**: Secure login for four distinct user roles.
-   **User Management**: Administrators can manage user accounts.
-   **Academic Management**:
    -   Create and manage Classes and Modules.
    -   Assign Lecturers to Modules (Academic Leaders).
-   **Assessment & Grading**:
    -   Design various assessment types (Quiz, Assignment, Project, Exam).
    -   Enter and calculate grades based on predefined rubrics.
-   **Feedback System**: Lecturers can provide detailed feedback, and students can view results and comments.
-   **Data Persistence**: All data is securely stored in local text files (`.txt`), ensuring portability without the need for an external database server.

## How to Run & First-Time Setup
1.  **Prerequisites**: Ensure you have Java Development Kit (JDK 8 or higher) installed.
2.  **Compile**:
    Open a terminal/command prompt, navigate to the `src` directory, and run:
    ```bash
    javac Main.java
    ```
3.  **Run**:
    ```bash
    java Main
    ```
4.  **Role Authorization**:
    When attempting to access the **Administrator**, **Academic Leader**, or **Lecturer** dashboards, you will be prompted to enter a security code to verify your authorization level:
    -   **Administrator**: `ADMIN2024`
    -   **Academic Leader**: `LEADER2024`
    -   **Lecturer**: `LECT2024`


## Project Structure & File Guide

### `src/` (Source Code)
The application source code is organized into three main packages:

#### `src/Main.java`
-   **Entry Point**: The main class that launches the application. It initializes the `MainFrame` and sets the application visible.

#### `src/core/` (Business Logic & Data Management)
-   **`DataManager.java`**: The central engine of the application.
    -   Handles all file I/O operations (reading/writing to `.txt` files in `data/`).
    -   Manages user authentication (Login/Registration).
    -   Contains "smart" path resolution logic to ensure the app runs from different directories.
    -   Converts raw text data into Java objects (`User`, `Module`, `Result`, etc.) for the GUI.

#### `src/model/` (Data Models)
Classes representing the entities in the system.
-   **`User.java`**: Abstract base class for all user types, containing common fields (ID, username, password, etc.).
-   **`Administrator.java`**: Represents Admin users.
-   **`AcademicLeader.java`**: Represents Academic Leaders (can assign lecturers to modules).
-   **`Lecturer.java`**: Represents Lecturers (can grade and provide feedback).
-   **`Student.java`**: Represents Students (can view results and register for classes).
-   **`CourseModule.java`**: Represents an academic subject/module.
-   **`ClassGroup.java`**: Represents a specific class within a module (e.g., "Class-A").
-   **`Assessment.java`**: Represents a piece of work to be graded (Quiz, Exam, Project).
-   **`Submission.java`**: Represents a student's submission for an assessment.
-   **`Result.java`**: Stores the grade/marks a student received for a specific assessment.
-   **`Feedback.java`**: Stores comments and feedback between lecturers and students.
-   **`GradeRange.java`**: Defines the grading scale (e.g., 80-100 = A+).
-   **`Supervision.java`**: Links an Academic Leader to a Lecturer for supervision purposes.

#### `src/gui/` (Graphical User Interface)
Contains all the Swing forms and UI logic.
-   **`MainFrame.java`**: The main container window. Handles navigation between Login, Registration, and Dashboard screens.
-   **`AdminDashboard.java`**: Interface for Administrators to manage users and system settings.
-   **`AcademicLeaderDashboard.java`**: Interface for Academic Leaders to manage modules and assign lecturers.
-   **`LecturerDashboard.java`**: Interface for Lecturers to grade students and create assessments.
-   **`StudentDashboard.java`**: Interface for Students to view results and register.

### `data/` (Data Storage)
*Note: These files are created automatically/updated by the application.*
-   `users.txt`: Stores user credentials and profile info.
-   `modules.txt`: List of available modules.
-   `classes.txt`: List of class groups.
-   `assessments.txt`: Definitions of assessments for each module.
-   `results.txt`: Student marks and grades.
-   `submissions.txt`: Student submission records.
-   `comments.txt`: Feedback messages.
-   `supervision.txt`: Mappings of Academic Leaders to Lecturers.
-   `grading_scale.txt`: Configuration for grade boundaries (A+, A, B, etc.).
-   `activity_log.txt`: System audit logs (login times, actions taken).


## Functionalities by Role

### Administrator
*   **User Management**: View, register, search, filter, sort, update, and delete users (Students, Lecturers, etc.).
*   **Supervision Management**: Assign Lecturers to Academic Leaders, view supervision hierarchy, and remove assignments.
*   **Class Management**: Create new classes (e.g., `CL001`) linked to specific modules, delete classes.
*   **Grading System Control**: Configure global grading scales (e.g., A = 80-100), add/remove grade ranges.
*   **Profile**: Update own profile details.

### Academic Leader
*   **Module Management**: Create, update, and delete modules (e.g., `M101 - Java Programming`).
*   **Lecturer Allocation**: Assign modules to Lecturers (One-to-One mapping), remove allocations.
*   **Performance Reporting**:
    *   **KPI Dashboard**: View "At-Risk Students", "Pass Rates", "Module Averages".
    *   **Charts**: Visual bar charts for module performance and grade distribution.
*   **Profile**: Update own personal information.

### Lecturer
*   **Assessment Design**: Create, edit, and delete assessments (Quizzes, Assignments, Exams) for assigned modules.
*   **Grading**:
    *   Enter marks and feedback for students.
    *   Auto-calculation of Grades based on global scale.
    *   Toggle "Submitted" status for students.
*   **Student Feedback**:
    *   View list of students with pending messages.
    *   Chat-like interface to reply to student inquiries.
*   **Profile**: Edit personal details.

### Student
*   **Class Registration**: Browse, filter, and register for available classes. Unenroll from classes (if no submissions made).
*   **Submission**:
    *   View all assessments for enrolled modules.
    *   Submit assessments (updates status to 'Submitted' with timestamp).
*   **Results & Transcript**:
    *   View graded assessments with marks, grades, and feedback.
    *   View ungraded/pending assessments.
*   **Feedback**: Select a lecturer and send inquiries/messages.
*   **Profile**: Update password and contact info.


## Data Storage
All application data is stored in the `data/` directory. Do not manually edit these files to avoid data corruption.
-   `users.txt`: User accounts and roles.
-   `modules.txt`: Academic modules.
-   `results.txt`: Student grades.
-   `activity_log.txt`: Audit trail of system actions.
