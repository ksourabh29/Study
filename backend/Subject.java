import java.util.UUID;

/**
 * Subject — Represents an academic subject with a name and total chapters.
 *
 * OOP Concepts demonstrated:
 *   - Encapsulation: private fields with getters/setters
 *   - Constructor auto-generates a unique ID
 */
public class Subject {

    private String id;           // unique identifier
    private String name;         // e.g. "DBMS"
    private int    totalChapters; // total number of chapters

    /** Constructor — auto-generates ID */
    public Subject(String name, int totalChapters) {
        this.id            = UUID.randomUUID().toString().substring(0, 8);
        this.name          = name;
        this.totalChapters = totalChapters;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getId()            { return id; }
    public String getName()          { return name; }
    public int    getTotalChapters() { return totalChapters; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setName(String name)               { this.name = name; }
    public void setTotalChapters(int totalChapters) { this.totalChapters = totalChapters; }

    /** Serialize to JSON */
    public String toJson() {
        return "{\"id\":\"" + id + "\","
             + "\"name\":\"" + name + "\","
             + "\"totalChapters\":" + totalChapters + "}";
    }

    @Override
    public String toString() {
        return "Subject[id=" + id + ", name=" + name + ", chapters=" + totalChapters + "]";
    }
}
