import java.util.HashMap;
import java.util.Map;

public class SessionManager {

    // counter "1"/"2" -> username currently using it
    private static final Map<String, String> counterInUseBy = new HashMap<>();

    // Check if user is allowed to use their assigned counter
    public static synchronized boolean canStartSession(String username, String assignedCounter) {
        if (assignedCounter == null) return false;

        assignedCounter = assignedCounter.trim();
        if (assignedCounter.isEmpty() || assignedCounter.equals("-") || assignedCounter.equalsIgnoreCase("NONE")) {
            return false; // not assigned
        }

        // Only allow counters 1 or 2 (based on your system)
        if (!assignedCounter.equals("1") && !assignedCounter.equals("2")) {
            return false;
        }

        // Counter already in use by someone else
        String currentUser = counterInUseBy.get(assignedCounter);
        return (currentUser == null || currentUser.equalsIgnoreCase(username));
    }

    // Reserve counter for this user (call on successful staff login)
    public static synchronized boolean startSession(String username, String assignedCounter) {
        if (!canStartSession(username, assignedCounter)) return false;

        counterInUseBy.put(assignedCounter.trim(), username);
        return true;
    }

    // Release counter (call on staff signout / window close)
    public static synchronized void endSession(String username, String assignedCounter) {
        if (assignedCounter == null) return;
        assignedCounter = assignedCounter.trim();

        String currentUser = counterInUseBy.get(assignedCounter);
        if (currentUser != null && currentUser.equalsIgnoreCase(username)) {
            counterInUseBy.remove(assignedCounter);
        }
    }

    public static synchronized boolean isCounterInUse(String counter) {
        if (counter == null) return false;
        return counterInUseBy.containsKey(counter.trim());
    }

    public static synchronized String whoUsesCounter(String counter) {
        if (counter == null) return null;
        return counterInUseBy.get(counter.trim());
    }
}
