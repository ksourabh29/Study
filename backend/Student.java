/**
 * Student — Represents a student with name and semester.
 *
 * OOP Concepts demonstrated:
 *   - Encapsulation: private fields accessed via public getters/setters
 *   - Constructor-based initialisation
 */
public class Student {

    // Private fields (encapsulation)
    private String name;
    private String semester;

    /** Constructor */
    public Student(String name, String semester) {
        this.name     = name;
        this.semester = semester;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getName()     { return name; }
    public String getSemester() { return semester; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setName(String name)         { this.name = name; }
    public void setSemester(String semester) { this.semester = semester; }

    /** Serialize to a JSON string for HTTP responses */
    public String toJson() {
        return "{\"name\":\"" + name + "\",\"semester\":\"" + semester + "\"}";
    }

    @Override
    public String toString() {
        return "Student[name=" + name + ", semester=" + semester + "]";
    }
}
