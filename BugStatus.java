//enum 
public enum BugStatus {
    NEW,
    ASSIGNED,
    IN_PROGRESS,
    FIXED,
    CLOSED;

    // Says if a bug that has THIS status is allowed to move to the status "next".
    // Example: BugStatus.NEW.canMoveTo(BugStatus.FIXED) is false (can't skip steps).
    public boolean canMoveTo(BugStatus next) {
        if (next == null) {
            return false;
        }
        // "this" is the current status, so we check each one and say
        // which status can come after it
        switch (this) {
            case NEW:
                return next == ASSIGNED;
            case ASSIGNED:
                return next == IN_PROGRESS;
            case IN_PROGRESS:
                return next == FIXED;
            case FIXED:
                // two options here: CLOSED when the tester checks the fix,
                // or back to IN_PROGRESS when the bug is reopened
                return next == CLOSED || next == IN_PROGRESS;
            case CLOSED:
            default:
                // a closed bug is finished, nothing can come after it
                return false;
        }
    }

    // Converts text to a BugStatus (used when loading bugs.txt or reading user input).
    // Returns null for a wrong text instead of throwing an exception like valueOf(),
    // so the caller can skip the corrupt line or show a message.
    public static BugStatus fromString(String text) {
        if (text == null) {
            return null;
        }
        // we replace spaces with _ so the user can type "in progress" for IN_PROGRESS
        String t = text.trim().toUpperCase().replace(' ', '_');
        for (BugStatus s : values()) {
            if (s.name().equals(t)) {
                return s;
            }
        }
        return null; // no status has this name
    }


}