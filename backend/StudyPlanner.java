import java.util.ArrayList;
import java.util.List;

/**
 * StudyPlanner — Singleton class that stores the entire application state.
 *
 * OOP Concepts demonstrated:
 *   - Singleton Design Pattern: only one instance allowed
 *   - Aggregation: holds a Student, list of Subjects, and a Roadmap
 *   - Encapsulation: private constructor prevents direct instantiation
 */
public class StudyPlanner {

    // ── Singleton instance ────────────────────────────────────────────────────
    private static StudyPlanner instance = null;

    /** Get the single instance (create if not yet created) */
    public static StudyPlanner getInstance() {
        if (instance == null) {
            instance = new StudyPlanner();
        }
        return instance;
    }

    // ── State ─────────────────────────────────────────────────────────────────
    private Student       student;
    private List<Subject> subjects;
    private Roadmap       roadmap;

    /** Private constructor — prevents external instantiation */
    private StudyPlanner() {
        this.subjects = new ArrayList<>();
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public Student       getStudent()  { return student; }
    public List<Subject> getSubjects() { return subjects; }
    public Roadmap       getRoadmap()  { return roadmap; }

    // ── State mutators ────────────────────────────────────────────────────────

    public void setStudent(Student student)   { this.student = student; }
    public void setRoadmap(Roadmap roadmap)   { this.roadmap = roadmap; }

    /** Add a subject (checks for duplicate names) */
    public boolean addSubject(Subject subject) {
        for (Subject s : subjects) {
            if (s.getName().equalsIgnoreCase(subject.getName())) return false;
        }
        subjects.add(subject);
        return true;
    }

    /** Remove a subject by id */
    public boolean removeSubject(String id) {
        return subjects.removeIf(s -> s.getId().equals(id));
    }

    /** Update a roadmap item's status */
    public boolean updateItemStatus(int week, int dayOfWeek,
                                    String subjectId, int chapterNumber,
                                    String status) {
        if (roadmap == null) return false;
        for (RoadmapItem item : roadmap.getItems()) {
            if (item.getWeek()          == week      &&
                item.getDayOfWeek()     == dayOfWeek &&
                item.getSubjectId().equals(subjectId) &&
                item.getChapterNumber() == chapterNumber) {
                item.setStatus(status);
                return true;
            }
        }
        return false;
    }

    /** Reset everything */
    public void reset() {
        student  = null;
        subjects = new ArrayList<>();
        roadmap  = null;
    }

    /** Serialize full state to JSON */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");

        // student
        sb.append("\"student\":");
        sb.append(student != null ? student.toJson() : "null");
        sb.append(",");

        // subjects array
        sb.append("\"subjects\":[");
        for (int i = 0; i < subjects.size(); i++) {
            sb.append(subjects.get(i).toJson());
            if (i < subjects.size() - 1) sb.append(",");
        }
        sb.append("],");

        // roadmap
        sb.append("\"roadmap\":");
        sb.append(roadmap != null ? roadmap.toJson() : "null");

        sb.append("}");
        return sb.toString();
    }
}
