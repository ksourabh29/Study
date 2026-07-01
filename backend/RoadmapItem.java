/**
 * RoadmapItem — A single chapter assignment in the study plan.
 *
 * OOP Concepts demonstrated:
 *   - Encapsulation: private fields, public getters/setters
 *   - Association: linked to a Subject via subjectId
 */
public class RoadmapItem {

    private int     week;          // week number (1-based)
    private int     dayOfWeek;     // 1=Monday … 7=Sunday; 0=entire revision week
    private String  subjectId;
    private String  subjectName;
    private int     chapterNumber; // 0 for revision items
    private boolean isRevision;    // true for revision weeks
    private String  status;        // "Pending" or "Completed"

    /** Constructor — status starts as Pending */
    public RoadmapItem(int week, int dayOfWeek,
                       String subjectId, String subjectName,
                       int chapterNumber, boolean isRevision) {
        this.week          = week;
        this.dayOfWeek     = dayOfWeek;
        this.subjectId     = subjectId;
        this.subjectName   = subjectName;
        this.chapterNumber = chapterNumber;
        this.isRevision    = isRevision;
        this.status        = "Pending";
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int     getWeek()          { return week; }
    public int     getDayOfWeek()     { return dayOfWeek; }
    public String  getSubjectId()     { return subjectId; }
    public String  getSubjectName()   { return subjectName; }
    public int     getChapterNumber() { return chapterNumber; }
    public boolean isRevision()       { return isRevision; }
    public String  getStatus()        { return status; }

    // ── Setter ───────────────────────────────────────────────────────────────
    public void setStatus(String status) { this.status = status; }

    /** Serialize to JSON */
    public String toJson() {
        return "{\"week\":"          + week
             + ",\"dayOfWeek\":"    + dayOfWeek
             + ",\"subjectId\":\""  + subjectId + "\""
             + ",\"subjectName\":\"" + subjectName.replace("\"", "\\\"") + "\""
             + ",\"chapterNumber\":" + chapterNumber
             + ",\"isRevision\":"   + isRevision
             + ",\"status\":\""     + status + "\"}";
    }
}
