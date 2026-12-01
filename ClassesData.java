import java.util.ArrayList;
import java.util.List;

/**
 * Classes side (Hammad): Classes, Trainers and Enrollments pages.
 * TEMPORARY version so the project compiles. Hammad replaces every method
 * with JDBC queries on Trainer, Class and Enrollment, keeping the same
 * method names, parameters and return types.
 */
public final class ClassesData {

    private ClassesData() {}

    /** Classes page: Class, Trainer, Schedule, Capacity, Enrolled. */
    public static List<String[]> classesRows() { return new ArrayList<>(); }

    /** Trainers page: Trainer, Specialty, Contact. */
    public static List<String[]> trainersRows() { return new ArrayList<>(); }

    /** Enrollments page: Member, Class, Enrollment Date, Status. */
    public static List<String[]> enrollmentsRows() { return new ArrayList<>(); }

    /** Confirmed members of a class (cancelled enrollments excluded). */
    public static List<String> registeredMembers(String className) { return new ArrayList<>(); }

    /** Lines like "Yoga (Mon 17:00)" for the classes of a trainer. */
    public static List<String> trainerClasses(String trainerName) { return new ArrayList<>(); }

    /** Enrolls a member; rejects an active duplicate and a full class. */
    public static String enroll(String memberName, String className) {
        return "Classes side is not implemented yet.";
    }

    /** Cancels an enrollment without deleting its history. */
    public static String cancel(String memberName, String className) {
        return "Classes side is not implemented yet.";
    }
}
