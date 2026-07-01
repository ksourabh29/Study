import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * RoadmapGenerator — Generates a day-wise study plan from a list of subjects.
 *
 * OOP Concepts demonstrated:
 *   - Encapsulation: private fields, public generate() method
 *   - Association: uses Subject and RoadmapItem objects
 *
 * Algorithm:
 *   1. Calculate available days from today to exam date.
 *   2. Divide into weeks; reserve final week(s) for revision.
 *   3. Build a round-robin chapter queue across subjects.
 *   4. Distribute chapters evenly across all 7 days of each week
 *      using floor + remainder division (so no day is skipped).
 */
public class RoadmapGenerator {

    private List<Subject> subjects;
    private String        examDate;      // yyyy-MM-dd
    private double        dailyStudyHours;
    private String        prepLevel;    // Beginner / Intermediate / Advanced

    // Day names (1=Monday … 7=Sunday)
    public static final String[] DAY_NAMES  = {"","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"};
    public static final String[] DAY_SHORT  = {"","Mon","Tue","Wed","Thu","Fri","Sat","Sun"};

    /** Constructor */
    public RoadmapGenerator(List<Subject> subjects, String examDate,
                            double dailyStudyHours, String prepLevel) {
        this.subjects        = subjects;
        this.examDate        = examDate;
        this.dailyStudyHours = dailyStudyHours;
        this.prepLevel       = prepLevel;
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /** Parse yyyy-MM-dd into a Date at midnight */
    private Date parseDate(String ymd) {
        String[] parts = ymd.split("-");
        Calendar cal = Calendar.getInstance();
        cal.set(Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]) - 1,
                Integer.parseInt(parts[2]), 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /** Today at midnight */
    private Date today() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /** Available days from today to the exam */
    private int availableDays() {
        Date exam = parseDate(examDate);
        long diff = exam.getTime() - today().getTime();
        return Math.max(1, (int)(diff / (1000L * 60 * 60 * 24)));
    }

    /** Revision weeks reserved at the end based on prep level */
    private int revisionWeeks() {
        if ("Beginner".equals(prepLevel))     return 2;
        if ("Intermediate".equals(prepLevel)) return 1;
        return 0; // Advanced
    }

    /** Format a Date as ISO yyyy-MM-dd */
    private String formatIso(Date d) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        return String.format("%04d-%02d-%02d",
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH));
    }

    // ── Public method ────────────────────────────────────────────────────────

    /**
     * Generate the full Roadmap.
     *
     * @param studentName  Name of the student
     * @return             A fully populated Roadmap object
     */
    public Roadmap generate(String studentName) {
        Date   todayDate    = today();
        int    days         = availableDays();
        int    totalWeeks   = Math.max(1, (int) Math.ceil(days / 7.0));
        int    revWeeks     = Math.min(revisionWeeks(), totalWeeks - 1);
        int    studyWeeks   = Math.max(1, totalWeeks - revWeeks);

        Roadmap roadmap = new Roadmap(
            studentName, examDate, formatIso(todayDate),
            dailyStudyHours, prepLevel
        );

        // ── Build round-robin chapter queue ─────────────────────────────────
        // Find the maximum chapters across all subjects
        int maxChapters = 0;
        for (Subject s : subjects) {
            if (s.getTotalChapters() > maxChapters) maxChapters = s.getTotalChapters();
        }

        // Queue: each round iterates over all subjects in order
        List<Subject>  qSubjects  = new ArrayList<>();
        List<Integer>  qChapters  = new ArrayList<>();
        for (int ch = 1; ch <= maxChapters; ch++) {
            for (Subject s : subjects) {
                if (ch <= s.getTotalChapters()) {
                    qSubjects.add(s);
                    qChapters.add(ch);
                }
            }
        }

        // ── Distribute chapters across study weeks ───────────────────────────
        int totalChapters    = qSubjects.size();
        int chaptersPerWeek  = (int) Math.ceil((double) totalChapters / studyWeeks);
        int queueIndex       = 0;

        for (int week = 1; week <= studyWeeks; week++) {
            // Collect chapters for this week
            int count = Math.min(chaptersPerWeek, totalChapters - queueIndex);
            List<Subject> weekSubjects = new ArrayList<>();
            List<Integer> weekChapters = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                weekSubjects.add(qSubjects.get(queueIndex));
                weekChapters.add(qChapters.get(queueIndex));
                queueIndex++;
            }
            if (weekSubjects.isEmpty()) continue;

            // ── Spread across 7 days using floor + remainder ─────────────────
            // Example: 8 chapters → base=1, extra=1 → Day1 gets 2, Days2-7 get 1
            // Example: 3 chapters → base=0, extra=3 → Days1-3 get 1, Days4-7 skipped
            int n     = weekSubjects.size();
            int base  = n / 7;
            int extra = n % 7;
            int ci    = 0;

            for (int day = 1; day <= 7; day++) {
                int dayCount = base + (day <= extra ? 1 : 0);
                if (dayCount == 0) continue; // nothing assigned this day

                for (int d = 0; d < dayCount; d++) {
                    Subject s   = weekSubjects.get(ci);
                    int     ch  = weekChapters.get(ci);
                    ci++;
                    roadmap.addItem(new RoadmapItem(
                        week, day, s.getId(), s.getName(), ch, false
                    ));
                }
            }
        }

        // ── Add revision weeks ───────────────────────────────────────────────
        if (revWeeks > 0) {
            String[] revLabels = ("Beginner".equals(prepLevel))
                ? new String[]{"Revision & Mock Test", "Previous Year Questions & Final Review"}
                : new String[]{"Revision & Previous Year Questions"};

            for (int r = 0; r < revWeeks; r++) {
                int    weekNum = studyWeeks + r + 1;
                String label   = (r < revLabels.length) ? revLabels[r] : "Revision";
                roadmap.addItem(new RoadmapItem(weekNum, 0, "revision", label, 0, true));
            }
        }

        return roadmap;
    }
}
