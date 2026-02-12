import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class queueManager {

    // ================== COLUMNS ==================
    public static final int COL_QUEUE_NO   = 0;
    public static final int COL_TRANS      = 1;
    public static final int COL_TYPE       = 2;
    public static final int COL_STATUS     = 3;
    public static final int COL_SERVED_BY  = 4;  // e.g. staff username (optional)
    public static final int COL_COUNTER    = 5;  // e.g. "C1" / "C2"
    public static final int COL_START_DT   = 6;
    public static final int COL_FINISH_DT  = 7;

    // ================== DATA ==================
    public static final List<String[]> queueList = new ArrayList<>();
    private static boolean queueOpen = false;

    private static final DateTimeFormatter DT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Queue number format: P/N0126-001 (P=Priority, N=Normal, 0126=MMYY)
    private static final DateTimeFormatter MMYY =
            DateTimeFormatter.ofPattern("MMyy");

    // ================== QUEUE STATE ==================
    public static synchronized boolean isQueueOpen() {
        return queueOpen;
    }

    public static synchronized void setQueueOpen(boolean open) {
        queueOpen = open;
    }

    // ================== QUEUE NUMBER ==================
    public static synchronized String generateQueueNo(String type) {

        String prefix = "N";
        if (type != null && type.equalsIgnoreCase("Priority")) {
            prefix = "P";
        }

        String mmyy = LocalDate.now().format(MMYY);

        int max = 0;
        for (String[] r : queueList) {
            if (r == null || r.length <= COL_QUEUE_NO) continue;

            String q = r[COL_QUEUE_NO];
            if (q == null) continue;

            // If your format is "P/0126-001", strip the slash for matching
            String qNormalized = q.replace("/", "");

            // Expected: P0126-001 or N0126-001
            if (!qNormalized.startsWith(prefix + mmyy + "-")) continue;

            int dash = qNormalized.lastIndexOf('-');
            if (dash < 0 || dash + 1 >= qNormalized.length()) continue;

            try {
                int n = Integer.parseInt(qNormalized.substring(dash + 1));
                if (n > max) max = n;
            } catch (NumberFormatException ignored) {}
        }

        int next = max + 1;
        return prefix + "/" + mmyy + "-" + String.format("%03d", next);
    }

    // ================== ADD QUEUE (Customer Page) ==================
    public static synchronized void addQueue(String queueNo, String transaction, String type) {

        queueList.add(new String[]{
                queueNo,                         // 0
                transaction,                     // 1
                type,                            // 2
                "Waiting",                       // 3
                "-",                             // 4 servedBy (unknown yet)
                "-",                             // 5 counter (unknown yet)
                LocalDateTime.now().format(DT),  // 6 start
                ""                               // 7 finish
        });
    }

    // ================== STATUS HELPERS ==================
    private static boolean isFinishedStatus(String status) {
        if (status == null) return false;
        return status.equalsIgnoreCase("Done") ||
               status.equalsIgnoreCase("Cancelled");
    }

    // ================== ADMIN TABLE (Queue Management) ==================
    public static synchronized List<String[]> getRowsForAdminTable4(String filter) {
        List<String[]> out = new ArrayList<>();

        for (String[] r : queueList) {

            if (r == null || r.length < 8) continue;
            if (isFinishedStatus(r[COL_STATUS])) continue;

            String type = r[COL_TYPE];
            if (filter != null && !filter.equals("All") && !type.equalsIgnoreCase(filter)) continue;

            out.add(new String[]{
                    r[COL_QUEUE_NO],
                    r[COL_TRANS],
                    r[COL_TYPE],
                    r[COL_STATUS]
            });
        }
        return out;
    }

    // ================== STAFF TABLES ==================
    public static synchronized List<String[]> getRowsForCounterQueueTable(String counter) {
    List<String[]> out = new ArrayList<>();
    String servingKey = "Serving-" + counter;

    String preferred = preferredTypeForCounter(counter);
    String backup    = backupTypeForCounter(counter);

    boolean preferredWaiting = hasWaitingType(preferred);

    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;

        // Always show the currently serving row for this counter
        if (r[COL_STATUS].equalsIgnoreCase(servingKey)) {
            out.add(new String[]{ r[COL_QUEUE_NO], r[COL_TRANS], r[COL_TYPE], r[COL_STATUS] });
            continue;
        }

        // Waiting rows: follow preferred-lane logic
        if ("Waiting".equalsIgnoreCase(r[COL_STATUS])) {
            String type = r[COL_TYPE];

            // If preferred waiting exists -> show only preferred waiting
            if (preferredWaiting) {
                if (!preferred.equalsIgnoreCase(type)) continue;
            } else {
                // preferred = 0 waiting -> show backup waiting
                if (!backup.equalsIgnoreCase(type)) continue;
            }

            out.add(new String[]{ r[COL_QUEUE_NO], r[COL_TRANS], r[COL_TYPE], r[COL_STATUS] });
        }
    }

    return out;
}

   public static synchronized List<String[]> getRowsForCounterSkippedTable(String counter) {
    List<String[]> out = new ArrayList<>();

    String preferred = preferredTypeForCounter(counter);
    String backup    = backupTypeForCounter(counter);

    boolean preferredSkipped = hasSkippedType(preferred);

    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;

        if ("Skipped".equalsIgnoreCase(r[COL_STATUS])) {
            String type = r[COL_TYPE];

            // If preferred skipped exists -> show only preferred skipped
            if (preferredSkipped) {
                if (!preferred.equalsIgnoreCase(type)) continue;
            } else {
                // preferred skipped = 0 -> show backup skipped
                if (!backup.equalsIgnoreCase(type)) continue;
            }

            out.add(new String[]{ r[COL_QUEUE_NO], r[COL_TRANS], r[COL_TYPE], r[COL_STATUS] });
        }
    }

    return out;
}
   public static synchronized int countWaitingEligible(String counter) {

    String preferred = preferredTypeForCounter(counter);
    String backup    = backupTypeForCounter(counter);

    boolean preferredWaiting = hasWaitingType(preferred);
    String typeToCount = preferredWaiting ? preferred : backup; // backup only if preferred = 0

    int c = 0;
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if (!"Waiting".equals(r[COL_STATUS])) continue;

        if (typeToCount.equalsIgnoreCase(r[COL_TYPE])) c++;
    }
    return c;
}

    public static synchronized int countSkippedEligible(String counter) {

    String preferred = preferredTypeForCounter(counter);
    String backup    = backupTypeForCounter(counter);

    boolean preferredSkipped = hasSkippedType(preferred);
    String typeToCount = preferredSkipped ? preferred : backup;

    int c = 0;
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if (!"Skipped".equals(r[COL_STATUS])) continue;

        if (typeToCount.equalsIgnoreCase(r[COL_TYPE])) c++;
    }
    return c;
}

    public static synchronized int countServedToday(String counter) {
        int c = 0;
        String today = LocalDate.now().toString(); // yyyy-MM-dd

        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;

            if (!"Done".equalsIgnoreCase(r[COL_STATUS])) continue;
            if (counter != null && !counter.equals(r[COL_COUNTER])) continue;

            String finish = r[COL_FINISH_DT];
            if (finish != null && finish.startsWith(today)) c++;
        }
        return c;
    }

    public static synchronized String[] getServingRowForCounter(String counter) {
        String servingKey = "Serving-" + counter;
        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;
            if (r[COL_STATUS].equalsIgnoreCase(servingKey)) return r;
        }
        return null;
    }

    // ================== SERVING ==================
    public static synchronized boolean hasServing(String servingKey) {
        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;
            if (r[COL_STATUS].equalsIgnoreCase(servingKey)) return true;
        }
        return false;
    }

    public static synchronized String[] getServingRow(String servingKey) {
        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;
            if (r[COL_STATUS].equalsIgnoreCase(servingKey)) return r;
        }
        return null;
    }

    // ===== Preferred-lane rules =====
// C1 prefers Normal, backup Priority only if NO Normal waiting
// C2 prefers Priority, backup Normal only if NO Priority waiting

private static boolean hasWaitingType(String type) {
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if (!"Waiting".equals(r[COL_STATUS])) continue;
        if (type.equalsIgnoreCase(r[COL_TYPE])) return true;
    }
    return false;
}

private static boolean hasSkippedType(String type) {
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if (!"Skipped".equals(r[COL_STATUS])) continue;
        if (type.equalsIgnoreCase(r[COL_TYPE])) return true;
    }
    return false;
}

private static String preferredTypeForCounter(String counter) {
    return "C2".equalsIgnoreCase(counter) ? "Priority" : "Normal"; // default C1 -> Normal
}

private static String backupTypeForCounter(String counter) {
    return "C2".equalsIgnoreCase(counter) ? "Normal" : "Priority";
}

private static String[] pickNextWaitingOfType(String type) {
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if (!"Waiting".equals(r[COL_STATUS])) continue;
        if (type.equalsIgnoreCase(r[COL_TYPE])) return r;
    }
    return null;
}

    // Optional overload if you want to store who served it (username)
    public static synchronized String[] serveNextForCounter(String counter, String servedByUser) {
    String servingKey = "Serving-" + counter;
    if (hasServing(servingKey)) return null;
    String preferred = preferredTypeForCounter(counter);
    String backup    = backupTypeForCounter(counter);

    // Step 1: Try preferred type first
    String[] next = pickNextWaitingOfType(preferred);

    // Step 2: If none, allow backup ONLY IF preferred waiting is 0
    if (next == null) {
        boolean preferredWaiting = hasWaitingType(preferred);
        if (!preferredWaiting) {
            next = pickNextWaitingOfType(backup);
        }
    }

    if (next != null) {
        next[COL_STATUS] = "Serving-" + counter;
        next[COL_COUNTER] = counter;
        next[COL_SERVED_BY] = (servedByUser == null ? "-" : servedByUser);
        return next;
    }

    return null;
}

    // Keep your old signature working (servedBy remains "-")
    public static synchronized String[] serveNextForCounter(String counter) {
        return serveNextForCounter(counter, "-");
    }

    // ================== ACTIONS ==================
    public static synchronized boolean markDone(String queueNo) {
        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;

            if (r[COL_QUEUE_NO].equals(queueNo) &&
                r[COL_STATUS].startsWith("Serving")) {

                r[COL_STATUS] = "Done";
                r[COL_FINISH_DT] = LocalDateTime.now().format(DT);
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean skipQueue(String queueNo) {
        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;

            if (r[COL_QUEUE_NO].equals(queueNo) &&
                r[COL_STATUS].equals("Waiting")) {

                r[COL_STATUS] = "Skipped";
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean recallSkipped(String queueNo) {
        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;

            if (r[COL_QUEUE_NO].equals(queueNo) &&
                r[COL_STATUS].equals("Skipped")) {

                r[COL_STATUS] = "Waiting";
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean cancelQueue(String queueNo) {
        for (String[] r : queueList) {
            if (r == null || r.length < 8) continue;

            if (r[COL_QUEUE_NO].equals(queueNo)) {
                r[COL_STATUS] = "Cancelled";
                r[COL_FINISH_DT] = LocalDateTime.now().format(DT);
                return true;
            }
        }
        return false;
    }

    // ===== ADMIN TOTALS (ignore preferred-lane rules) =====
public static synchronized int CountTotalWaitingAll() {
    int c = 0;
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if ("Waiting".equalsIgnoreCase(r[COL_STATUS])) c++;
    }
    return c;
}

public static synchronized int CountTotalSkippedAll() {
    int c = 0;
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if ("Skipped".equalsIgnoreCase(r[COL_STATUS])) c++;
    }
    return c;
}

public static synchronized int countWaitingByType(String type) {
    int c = 0;
    for (String[] r : queueList) {
        if (r == null || r.length < 8) continue;
        if (isFinishedStatus(r[COL_STATUS])) continue;
        if (!"Waiting".equalsIgnoreCase(r[COL_STATUS])) continue;

        if (type != null && type.equalsIgnoreCase(r[COL_TYPE])) c++;
    }
    return c;
}
}