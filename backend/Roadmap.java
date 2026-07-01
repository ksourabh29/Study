import java.util.ArrayList;
import java.util.List;

/**
 * Roadmap — Holds the complete day-wise study plan for a student.
 *
 * OOP Concepts demonstrated:
 *   - Aggregation: Roadmap has-a list of RoadmapItems
 *   - Encapsulation: private fields with getters
 */
public class Roadmap {

    private String           studentName;
    private String           examDate;       // ISO format: yyyy-MM-dd
    private String           startDate;      // when the plan starts
    private double           dailyStudyHours;
    private String           prepLevel;      // Beginner / Intermediate / Advanced
    private String           generatedAt;
    private List<RoadmapItem> items;

    /** Constructor */
    public Roadmap(String studentName, String examDate, String startDate,
                   double dailyStudyHours, String prepLevel) {
        this.studentName      = studentName;
        this.examDate         = examDate;
        this.startDate        = startDate;
        this.dailyStudyHours  = dailyStudyHours;
        this.prepLevel        = prepLevel;
        this.generatedAt      = new java.util.Date().toString();
        this.items            = new ArrayList<>();
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String            getStudentName()     { return studentName; }
    public String            getExamDate()        { return examDate; }
    public String            getStartDate()       { return startDate; }
    public double            getDailyStudyHours() { return dailyStudyHours; }
    public String            getPrepLevel()       { return prepLevel; }
    public String            getGeneratedAt()     { return generatedAt; }
    public List<RoadmapItem> getItems()           { return items; }

    /** Add a single item to this roadmap */
    public void addItem(RoadmapItem item) {
        items.add(item);
    }

    /** Serialize to JSON */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"studentName\":\""    ).append(studentName).append("\",");
        sb.append("\"examDate\":\""       ).append(examDate).append("\",");
        sb.append("\"startDate\":\""      ).append(startDate).append("\",");
        sb.append("\"dailyStudyHours\":") .append(dailyStudyHours).append(",");
        sb.append("\"prepLevel\":\""      ).append(prepLevel).append("\",");
        sb.append("\"generatedAt\":\""    ).append(generatedAt).append("\",");
        sb.append("\"items\":[");
        for (int i = 0; i < items.size(); i++) {
            sb.append(items.get(i).toJson());
            if (i < items.size() - 1) sb.append(",");
        }
        sb.append("]}");
        return sb.toString();
    }
}
