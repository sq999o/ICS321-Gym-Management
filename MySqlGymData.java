import java.util.List;

/**
 * Team version of the zyBooks MySqlGymData.
 * Written once and shared: it only passes each call to ClassesData (Hammad)
 * or MembershipData (Saeed). Each part keeps its own SQL in its own file,
 * so the two parts can be built independently and merged without conflicts.
 * Do not modify the provided UI or the GymData interface.
 */
public class MySqlGymData implements GymData {

    /** Returns the rows of a page in the display-column order of that page; never null. */
    @Override public List<String[]> rows(String page) {
        switch (page) {
            case "Classes":     return ClassesData.classesRows();
            case "Trainers":    return ClassesData.trainersRows();
            case "Enrollments": return ClassesData.enrollmentsRows();
            case "Members":     return MembershipData.membersRows();
            case "Memberships": return MembershipData.membershipsRows();
            case "Payments":    return MembershipData.paymentsRows();
            default: throw new IllegalArgumentException("Unknown page: " + page);
        }
    }

    @Override public List<String> registeredMembers(String className) {
        return ClassesData.registeredMembers(className);
    }

    @Override public List<String> subscriptionHistory(String memberName) {
        return MembershipData.subscriptionHistory(memberName);
    }

    @Override public List<String> trainerClasses(String trainerName) {
        return ClassesData.trainerClasses(trainerName);
    }

    @Override public String enroll(String memberName, String className) {
        return ClassesData.enroll(memberName, className);
    }

    @Override public String cancel(String memberName, String className) {
        return ClassesData.cancel(memberName, className);
    }
}
