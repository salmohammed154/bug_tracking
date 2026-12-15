import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class FileManager {
    // the separator between fields.
    public static final String SEP = "|";

    // all the data files are inside this folder (UserFileHandler uses the same folder)
    private final File dataDir = new File("data");
    private final File projectsFile = new File(dataDir, "projects.txt");
    private final File bugsFile = new File(dataDir, "bugs.txt");

    // bad lines go here instead of crashing the program, we print them after loading
    private final ArrayList<String> warnings = new ArrayList<>();

    // Called once when the program starts. It fills the objects that Main gives us.
    public void loadAll(ProjectManager projectManager, BugManager bugManager,
                        ArrayList<User> users, ArrayList<AuditLog> audit) {
        warnings.clear();
        createFilesIfMissing();
        // The ORDER is important here:
        // 1) users and audit first (the Admin object needs both, and bugs need the users
        //    to check the assigned developer)
        // 2) projects before bugs, because every bug needs an existing project
        // 3) history after bugs, because each history entry belongs to a bug
        audit.addAll(UserFileHandler.loadAuditLogs());
        users.addAll(UserFileHandler.loadUsers(users, audit, projectManager));
        loadProjects(projectManager);
        loadBugs(bugManager, projectManager, users);
        loadHistory(bugManager);
    }

    // Called when the user logs out or exits. Returns true only if my files were
    // written so Main can tell the user if something failed
    // (UserFileHandler prints its own error message if its files fail)
    public boolean saveAll(ProjectManager projectManager, BugManager bugManager,
                           ArrayList<User> users, ArrayList<AuditLog> audit) {
        createFilesIfMissing();
        // using &= so one failed file makes the final result false
        // but we still try to save the other files
        boolean ok = saveProjects(projectManager);
        ok &= saveBugs(bugManager);
        ok &= saveHistory(bugManager);
        UserFileHandler.saveUsers(users);
        UserFileHandler.saveAuditLogs(audit);
        return ok;
    }

    // returns a copy so nobody outside can change our list
    public ArrayList<String> getWarnings() {
        return new ArrayList<>(warnings);
    }

    public void printWarnings() {
        if (warnings.isEmpty()) {
            // nothing to show, so the user doesn't see anything
            return;
        }
        System.out.println("\n--- " + warnings.size() + " problem(s) found while loading data ---");
        for (String w : warnings) {
            System.out.println("  * " + w);
        }
        System.out.println();
    }

    // ------------------------------------------------------------
    // Projects   ->   projectId|name|description
    // ------------------------------------------------------------

    public void loadProjects(ProjectManager pm) {
        ArrayList<String> lines = readLines(projectsFile);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                // ignore empty lines
                continue;
            }
            try {
                String[] f = splitLine(line);
                // a good line must have exactly 3 fields, otherwise it is corrupt
                if (f.length != 3) {
                    throw new IllegalArgumentException("expected 3 fields but found " + f.length);
                }
                // the Project constructor throws IllegalArgumentException if the id or the
                // name is wrong, and addProject throws it for a duplicate id,
                // so both are caught below
                Project p = new Project(toInt(f[0], "project ID"), f[1], f[2]);
                pm.addProject(p);
            } catch (IllegalArgumentException e) {
                // skip this line but keep reading the rest of the file
                warn(projectsFile, i + 1, e.getMessage());
            }
        }
    }

    public boolean saveProjects(ProjectManager pm) {
        ArrayList<String> lines = new ArrayList<>();
        for (Project p : pm.getAllProjects()) {
            lines.add(p.getProjectId() + SEP + escape(p.getName()) + SEP
                    + escape(p.getDescription()));
        }
        return writeLines(projectsFile, lines);
    }

    // ------------------------------------------------------------
    // Bugs   ->   bugId|title|description|status|severity|projectId|reporterId|assignedDeveloperId
    // ------------------------------------------------------------

    // Loading the bugs is not only reading the lines, we also rebuild the links
    // between objects (bug -> project and bug -> developer) because the file
    // only has ids (numbers) and not real references.
    public void loadBugs(BugManager bm, ProjectManager pm, ArrayList<User> users) {
        ArrayList<String> lines = readLines(bugsFile);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                continue;
            }
            try {
                String[] f = splitLine(line);
                if (f.length != 8) {
                    throw new IllegalArgumentException("expected 8 fields but found " + f.length);
                }
                int bugId = toInt(f[0], "bug ID");
                // two bugs with the same id would break search and update
                if (bm.findById(bugId) != null) {
                    throw new IllegalArgumentException("duplicate bug ID '" + bugId + "'");
                }

                // status and severity are saved as text (the enum name) and
                // converted back with fromString() which gives null if the text
                // is wrong (for example someone edited the file by hand)
                BugStatus status = BugStatus.fromString(f[3]);
                if (status == null) {
                    throw new IllegalArgumentException("invalid status '" + f[3] + "'");
                }
                Severity severity = Severity.fromString(f[4]);
                if (severity == null) {
                    throw new IllegalArgumentException("invalid severity '" + f[4] + "'");
                }

                // a bug without a real project makes no sense, so we skip the whole bug
                int projectId = toInt(f[5], "project ID");
                if (!pm.exists(projectId)) {
                    throw new IllegalArgumentException("bug " + bugId
                            + " points to missing project '" + projectId + "'");
                }

                int reporterId = toInt(f[6], "reporter ID");

                // empty field in the file means the bug is not assigned yet (we use 0 for that)
                int devId = f[7].isEmpty() ? 0 : toInt(f[7], "developer ID");

                BugReport bug = new BugReport(bugId, f[1], f[2], status, severity,
                        projectId, reporterId, devId);

                if (devId != 0) {
                    Developer dev = findDeveloper(users, devId);
                    if (dev == null) {
                        // If the developer id is not a real Developer, we don't throw the
                        // bug away (the data is still useful), we only remove the assignment.
                        bug.clearAssignment();
                        warn(bugsFile, i + 1, "bug " + bugId + " was assigned to unknown developer '"
                                + devId + "'; assignment removed");
                    } else {
                        // The developer keeps his own list of bugs, and that list is empty
                        // after the program starts, so we fill it again here. Without this line
                        // the developer would see no bugs after a restart.
                        dev.addassignedbug(bug);
                    }
                }
                bm.addLoadedBug(bug);
            } catch (IllegalArgumentException e) {
                warn(bugsFile, i + 1, e.getMessage());
            }
        }
    }

    public boolean saveBugs(BugManager bm) {
        ArrayList<String> lines = new ArrayList<>();
        for (BugReport b : bm.getAllBugs()) {
            // 0 means "not assigned", and it is saved as an empty field
            int devId = b.getAssignedDeveloperId();
            String dev = (devId == 0) ? "" : String.valueOf(devId);
            lines.add(b.getBugId() + SEP
                    + escape(b.getTitle()) + SEP
                    + escape(b.getDescription()) + SEP
                    + b.getStatus().name() + SEP // enum name only, no spaces so no need to escape
                    + b.getSeverity().name() + SEP
                    + b.getProjectId() + SEP
                    + b.getReporterId() + SEP
                    + dev);
        }
        return writeLines(bugsFile, lines);
    }

    // ------------------------------------------------------------
    // History (history.txt) - the lines are built by BugHistory and the
    // file itself is written/read by UserFileHandler
    // ------------------------------------------------------------

    public void loadHistory(BugManager bm) {
        ArrayList<String> lines = UserFileHandler.loadHistoryLines();
        for (int i = 0; i < lines.size(); i++) {
            try {
                BugHistory h = BugHistory.fromFileLine(lines.get(i));
                // history entries are useless if their bug was skipped or deleted
                if (bm.findById(h.getBugId()) == null) {
                    throw new IllegalArgumentException("entry for missing bug '" + h.getBugId() + "'");
                }
                bm.addHistory(h);
            } catch (IllegalArgumentException e) {
                // UserFileHandler removes empty lines, so this is the number of the entry, not the exact line
                warnings.add("history.txt entry " + (i + 1) + ": " + e.getMessage() + " (skipped)");
            }
        }
    }

    public boolean saveHistory(BugManager bm) {
        ArrayList<String> lines = new ArrayList<>();
        for (BugHistory h : bm.getHistory()) {
            lines.add(h.toFileLine());
        }
        UserFileHandler.saveHistoryLines(lines);
        return true;
    }

    // ------------------------------------------------------------
    // escape / splitLine (also used by BugHistory and UserFileHandler)
    // ------------------------------------------------------------

    // Problem: if a description has the | character, or a new line, the file
    // line would break into wrong fields. So before saving we replace:
    //   \  ->  \\      |  ->  \|      new line  ->  \n
    // We must escape the backslash itself too, otherwise we can't tell
    // the difference between a real "\n" typed by the user and our new line mark.
    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '|') {
                sb.append("\\|");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c != '\r') {
                // \r (Windows new line) is dropped, every other char is copied as it is
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // The opposite of escape(). We can't use line.split("\\|") because it would
    // also cut at the escaped \| . So we go char by char:
    //   - if we see a backslash, the NEXT char is part of the text (\n = new line)
    //   - if we see a plain |, the field ends here
    // Empty fields are kept (important for the empty developer field at the end).
    public static String[] splitLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                char next = line.charAt(++i); // jump over the escaped char
                cur.append(next == 'n' ? '\n' : next);
            } else if (c == '|') {
                fields.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        fields.add(cur.toString()); // the last field has no | after it
        return fields.toArray(new String[0]);
    }

    // ------------------------------------------------------------
    // private helper methods
    // ------------------------------------------------------------

    // Converts a text field to int. If it is not a number, we throw
    // IllegalArgumentException with a clear message, so the line is skipped
    // and reported like every other corrupt line.
    private int toInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number but found '" + text + "'");
        }
    }

    // First run of the program: the data folder and files don't exist yet,
    // so we create them empty. This way loading never fails on a new computer.
    private void createFilesIfMissing() {
        if (!dataDir.exists() && !dataDir.mkdirs()) {
            System.out.println("Warning: could not create folder '" + dataDir.getPath() + "'.");
            return;
        }
        String[] names = {"users.txt", "projects.txt", "bugs.txt", "history.txt", "audit.txt"};
        for (String name : names) {
            File f = new File(dataDir, name);
            if (!f.exists()) {
                try {
                    f.createNewFile();
                } catch (IOException e) {
                    System.out.println("Warning: could not create " + f.getPath());
                }
            }
        }
    }

    // reads the whole file into a list of lines
    private ArrayList<String> readLines(File file) {
        ArrayList<String> lines = new ArrayList<>();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                lines.add(sc.nextLine());
            }
        } catch (FileNotFoundException e) {
            // file is missing: we just treat it like an empty file
        }
        return lines;
    }

    // writes all lines to the file (the old content is replaced)
    private boolean writeLines(File file, ArrayList<String> lines) {
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            for (String line : lines) {
                out.println(line);
            }
            // PrintWriter does NOT throw exceptions when writing fails,
            // so we have to ask it with checkError()
            if (out.checkError()) {
                System.out.println("Error: failed while writing " + file.getPath());
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error: cannot write " + file.getPath() + " (" + e.getMessage() + ")");
            return false;
        }
    }

    // looks for a Developer with this id (instanceof, because the list has
    // Admin, Developer and Tester objects together). Returns null if there is none.
    private Developer findDeveloper(ArrayList<User> users, int id) {
        for (User u : users) {
            if (u instanceof Developer && u.getUserId() == id) {
                return (Developer) u;
            }
        }
        return null;
    }

    // saves a warning message with the file name and the line number
    // (+1 was added by the caller because the list index starts from 0)
    private void warn(File file, int lineNumber, String message) {
        warnings.add(file.getName() + " line " + lineNumber + ": " + message + " (line skipped)");
    }
}