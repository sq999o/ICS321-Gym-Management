import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Hammad Albalawi 202340110. Classes, Trainers and Enrollments pages, plus enroll and cancel.
 * Every method builds an SQL text and runs it with query (SELECT) or update (INSERT and UPDATE).
 */
public class ClassesData {

    // Classes page
    // LEFT JOIN keeps the classes that have no enrollments, and COUNT(EnrollmentID) gives them 0
    public static List<String[]> classesRows() {
        String sql = "SELECT ClassName, TrainerName, ClassSchedule, ClassCapacity, COUNT(EnrollmentID) "
                   + "FROM Class "
                   + "JOIN Trainer ON Class.TrainerID = Trainer.TrainerID "
                   + "LEFT JOIN Enrollment ON Class.ClassID = Enrollment.ClassID "
                   + "AND EnrollmentStatus = 'Confirmed' "
                   + "GROUP BY Class.ClassID, ClassName, TrainerName, ClassSchedule, ClassCapacity "
                   + "ORDER BY Class.ClassID";
        return query(sql, 5);
    }

    // Trainers page
    public static List<String[]> trainersRows() {
        String sql = "SELECT TrainerName, TrainerSpecialty, TrainerContact "
                   + "FROM Trainer "
                   + "ORDER BY TrainerID";
        return query(sql, 3);
    }

    // Enrollments page
    public static List<String[]> enrollmentsRows() {
        String sql = "SELECT MemberName, ClassName, EnrollmentDate, EnrollmentStatus "
                   + "FROM Enrollment "
                   + "JOIN Member ON Enrollment.MemberID = Member.MemberID "
                   + "JOIN Class ON Enrollment.ClassID = Class.ClassID "
                   + "ORDER BY EnrollmentID";
        return query(sql, 4);
    }

    // Button View registered members
    public static List<String> registeredMembers(String className) {
        String sql = "SELECT MemberName "
                   + "FROM Enrollment "
                   + "JOIN Member ON Enrollment.MemberID = Member.MemberID "
                   + "JOIN Class ON Enrollment.ClassID = Class.ClassID "
                   + "WHERE ClassName = '" + className + "' AND EnrollmentStatus = 'Confirmed' "
                   + "ORDER BY EnrollmentID";
        List<String> names = new ArrayList<>();
        for (String[] row : query(sql, 1)) {
            names.add(row[0]);
        }
        return names;
    }

    // Button View assigned classes
    public static List<String> trainerClasses(String trainerName) {
        String sql = "SELECT ClassName, ClassSchedule "
                   + "FROM Class JOIN Trainer ON Class.TrainerID = Trainer.TrainerID "
                   + "WHERE TrainerName = '" + trainerName + "' "
                   + "ORDER BY ClassID";
        List<String> lines = new ArrayList<>();
        for (String[] row : query(sql, 2)) {
            lines.add(row[0] + " (" + row[1] + ")");
        }
        return lines;
    }

    // Button Enroll member
    public static String enroll(String memberName, String className) {
        // Step 1: find the member and the class
        List<String[]> member = query("SELECT MemberID FROM Member WHERE MemberName = '" + memberName + "'", 1);
        List<String[]> cls = query("SELECT ClassID, ClassCapacity FROM Class WHERE ClassName = '" + className + "'", 2);
        if (member.isEmpty() || cls.isEmpty()) {
            return "Invalid member or class.";
        }
        String memberId = member.get(0)[0];
        String classId = cls.get(0)[0];
        int capacity = Integer.parseInt(cls.get(0)[1]);

        // Step 2: the member must not be enrolled in this class already
        int sameEnrollment = count("SELECT COUNT(*) FROM Enrollment "
                + "WHERE MemberID = " + memberId + " AND ClassID = " + classId
                + " AND EnrollmentStatus = 'Confirmed'");
        if (sameEnrollment > 0) {
            return "This member is already enrolled in this class.";
        }

        // Step 3: the class must not be full
        int enrolled = count("SELECT COUNT(*) FROM Enrollment "
                + "WHERE ClassID = " + classId + " AND EnrollmentStatus = 'Confirmed'");
        if (enrolled >= capacity) {
            return "This class is full.";
        }

        // Step 4: add the enrollment
        update("INSERT INTO Enrollment (MemberID, ClassID, EnrollmentDate, EnrollmentStatus) "
             + "VALUES (" + memberId + ", " + classId + ", CURDATE(), 'Confirmed')");
        return "Enrollment added successfully.";
    }

    // Button Cancel selected enrollment
    public static String cancel(String memberName, String className) {
        // Step 1: find the member and the class
        List<String[]> member = query("SELECT MemberID FROM Member WHERE MemberName = '" + memberName + "'", 1);
        List<String[]> cls = query("SELECT ClassID FROM Class WHERE ClassName = '" + className + "'", 1);
        if (member.isEmpty() || cls.isEmpty()) {
            return "This enrollment is already cancelled or was not found.";
        }

        // Step 2: change the status to Cancelled, the row stays as history
        int changed = update("UPDATE Enrollment SET EnrollmentStatus = 'Cancelled' "
                + "WHERE MemberID = " + member.get(0)[0] + " AND ClassID = " + cls.get(0)[0]
                + " AND EnrollmentStatus = 'Confirmed'");
        if (changed == 0) {
            return "This enrollment is already cancelled or was not found.";
        }
        return "Enrollment cancelled.";
    }

    // Runs a SELECT and returns the rows. Each row is an array of text values.
    // The number columns is how many columns the SELECT returns.
    private static List<String[]> query(String sql, int columns) {
        List<String[]> rows = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.open();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String[] row = new String[columns];
                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getString(i + 1);
                }
                rows.add(row);
            }
            conn.close();
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage());
        }
        return rows;
    }

    // Runs an INSERT or UPDATE and returns how many rows changed.
    private static int update(String sql) {
        try {
            Connection conn = DatabaseConnection.open();
            Statement stmt = conn.createStatement();
            int changed = stmt.executeUpdate(sql);
            conn.close();
            return changed;
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage());
        }
    }

    // Runs a SELECT COUNT(*) and returns the number.
    private static int count(String sql) {
        List<String[]> rows = query(sql, 1);
        return Integer.parseInt(rows.get(0)[0]);
    }
}
