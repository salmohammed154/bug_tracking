import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class BugHistory {

    // the format of the date and time in history.txt, for example 2026-12-10 14:05:33
    // static final because it is the same for all entries
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // all fields are final: a history entry is a record of something that already
    // happened, so nobody should be able to change it after it is created
    private final int bugId;              // which bug this entry belongs to
    private final String userId;          // who made the change / comment (the username)
    private final BugStatus fromStatus;   // null for a comment
    private final BugStatus toStatus;     // null for a comment
    private final LocalDateTime timestamp;
    private final String note;

    // This constructor is private: it is the only one that can set the timestamp, and it is
    // used when we read an entry from the file (we must keep the ORIGINAL time).
    private BugHistory(int bugId, String userId, BugStatus from, BugStatus to,
                       LocalDateTime timestamp, String note) {
        this.bugId = bugId;
        this.userId = userId;
        this.fromStatus = from;
        this.toStatus = to;
        this.timestamp = timestamp;
        // the note is optional, so we store "" instead of null to avoid null checks later
        this.note = (note == null) ? "" : note.trim();
    }

    // Public constructor used by the menus: the time is taken automatically
    // (LocalDateTime.now()) so the user can't write a wrong time.
    // A comment can be saved with the same status in "from" and "to".
    public BugHistory(int bugId, String userId, BugStatus from, BugStatus to, String note) {
        this(bugId, userId, from, to, LocalDateTime.now(), note);
    }

    // Creates an entry for a status change.
    public static BugHistory statusChange(int bugId, String userId,
                                          BugStatus from, BugStatus to, String note) {
        return new BugHistory(bugId, userId, from, to, LocalDateTime.now(), note);
    }

    // Creates a comment entry: from and to are null because no status changed
    public static BugHistory comment(int bugId, String userId, String text) {
        return new BugHistory(bugId, userId, null, null, LocalDateTime.now(), text);
    }

    // only getters, no setters, because the fields are final
    public int getBugId() {
        return bugId;
    }

    public String getUserId() {
        return userId;
    }

    public BugStatus getFromStatus() {
        return fromStatus;
    }

    public BugStatus getToStatus() {
        return toStatus;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }

    // A comment is an entry where the status did not change: from and to are both null,
    // or they are the same status (the Tester menu saves comments like this).
    public boolean isComment() {
        return (fromStatus == null && toStatus == null) || fromStatus == toStatus;
    }

    // Turns this entry into one line for history.txt:
    //   bugId|userId|from|to|timestamp|note
    // For a comment with no status we write "-" in the from/to fields.
    // We can't leave them empty because then we couldn't tell a comment from
    // a corrupt line when reading the file.
    // escape() is used on the text fields because they can contain | or new lines
    public String toFileLine() {
        String sep = FileManager.SEP;
        return bugId + sep
                + FileManager.escape(userId) + sep
                + (fromStatus == null ? "-" : fromStatus.name()) + sep
                + (toStatus == null ? "-" : toStatus.name()) + sep
                + timestamp.format(FORMAT) + sep
                + FileManager.escape(note);
    }

    // The opposite of toFileLine(): builds an entry from a line of history.txt.
    // It checks everything and throws IllegalArgumentException for a bad line,
    // so the file handler can catch it, skip the line and show a warning
    // instead of the program crashing.
    public static BugHistory fromFileLine(String line) {
        String[] f = FileManager.splitLine(line);

        // a correct line has exactly 6 fields
        if (f.length != 6) {
            throw new IllegalArgumentException("expected 6 fields but found " + f.length);
        }
        if (f[0].isEmpty() || f[1].isEmpty()) {
            throw new IllegalArgumentException("bugId and userId cannot be empty");
        }

        // the bug id is a number. parseInt throws NumberFormatException if it is not,
        // and NumberFormatException is a kind of IllegalArgumentException, so it is caught the same way
        int bugId = Integer.parseInt(f[0].trim());

        // "-" means no status (comment), otherwise we convert the text to the enum.
        // fromString gives null for a wrong text.
        BugStatus from = f[2].equals("-") ? null : BugStatus.fromString(f[2]);
        BugStatus to = f[3].equals("-") ? null : BugStatus.fromString(f[3]);

        // The field was NOT "-" but we still got null, so the status name is wrong.
        // (We need this check because null alone can mean "-" or a wrong name.)
        if ((!f[2].equals("-") && from == null) || (!f[3].equals("-") && to == null)) {
            throw new IllegalArgumentException("invalid status value");
        }

        // only one of them is "-": this makes no sense, an entry is either a
        // full status change or a comment
        if ((from == null) != (to == null)) {
            throw new IllegalArgumentException("from/to must both be set or both be '-'");
        }

        // parse can fail if someone edited the date in the file by hand
        LocalDateTime time;
        try {
            time = LocalDateTime.parse(f[4], FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("invalid timestamp '" + f[4] + "'");
        }

        // here we use the private constructor to keep the ORIGINAL time from the file
        return new BugHistory(bugId, f[1], from, to, time, f[5]);
    }

    // Text shown when the user views the history of a bug in the menu
    @Override
    public String toString() {
        String when = timestamp.format(FORMAT);
        if (isComment()) {
            return when + " | " + userId + " commented: " + note;
        }
        // add the note in brackets only if there is one
        String extra = note.isEmpty() ? "" : " (" + note + ")";
        return when + " | " + userId + " changed " + fromStatus + " -> " + toStatus + extra;
    }
}