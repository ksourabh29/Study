import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ProgressTracker — Computes progress statistics from a Roadmap.
 *
 * OOP Concepts demonstrated:
 *   - Encapsulation: roadmap stored privately; stats exposed via methods
 *   - Association: uses Roadmap and RoadmapItem objects
 */
public class ProgressTracker {

    private Roadmap roadmap;

    /** Constructor — accepts a Roadmap to analyse */
    public ProgressTracker(Roadmap roadmap) {
        this.roadmap = roadmap;
    }

    // ── Private helper ────────────────────────────────────────────────────────

    /** Filter out revision items; return only chapter items */
    private List<RoadmapItem> chapterItems() {
        List<RoadmapItem> result = new java.util.ArrayList<>();
        for (RoadmapItem item : roadmap.getItems()) {
            if (!item.isRevision()) result.add(item);
        }
        return result;
    }

    // ── Public stats methods ──────────────────────────────────────────────────

    /** Overall completion percentage (0–100) */
    public int getOverallProgress() {
        List<RoadmapItem> chapters = chapterItems();
        if (chapters.isEmpty()) return 0;
        int completed = 0;
        for (RoadmapItem item : chapters) {
            if ("Completed".equals(item.getStatus())) completed++;
        }
        return (int) Math.round(100.0 * completed / chapters.size());
    }

    /** Total chapters still pending */
    public int getRemainingChapters() {
        int count = 0;
        for (RoadmapItem item : chapterItems()) {
            if ("Pending".equals(item.getStatus())) count++;
        }
        return count;
    }

    /** Days until exam (0 if already past) */
    public int getDaysUntilExam() {
        try {
            String[] parts = roadmap.getExamDate().split("-");
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]), 0, 0, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            long diff = cal.getTime().getTime() - new java.util.Date().getTime();
            return Math.max(0, (int)(diff / (1000L * 60 * 60 * 24)));
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Subject-wise progress as a JSON array.
     * Each entry: {name, total, completed, percent}
     */
    public String getSubjectProgressJson() {
        // LinkedHashMap to preserve insertion order
        Map<String, int[]> map = new LinkedHashMap<>();   // subjectId → [total, completed]
        Map<String, String> names = new LinkedHashMap<>();

        for (RoadmapItem item : chapterItems()) {
            map.putIfAbsent(item.getSubjectId(), new int[]{0, 0});
            names.putIfAbsent(item.getSubjectId(), item.getSubjectName());
            map.get(item.getSubjectId())[0]++;
            if ("Completed".equals(item.getStatus())) map.get(item.getSubjectId())[1]++;
        }

        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Map.Entry<String, int[]> entry : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            int total     = entry.getValue()[0];
            int completed = entry.getValue()[1];
            int percent   = (total > 0) ? (int) Math.round(100.0 * completed / total) : 0;
            sb.append("{\"name\":\"").append(names.get(entry.getKey())).append("\"")
              .append(",\"total\":").append(total)
              .append(",\"completed\":").append(completed)
              .append(",\"percent\":").append(percent)
              .append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    /** Serialize all stats to a single JSON object */
    public String toJson() {
        return "{"
            + "\"overallProgress\":"     + getOverallProgress()    + ","
            + "\"remainingChapters\":"   + getRemainingChapters()  + ","
            + "\"daysUntilExam\":"       + getDaysUntilExam()      + ","
            + "\"subjectProgress\":"     + getSubjectProgressJson()
            + "}";
    }
}
