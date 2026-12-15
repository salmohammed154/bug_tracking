import java.util.ArrayList;
public class ProjectManager {

    // private so other classes can't change the list directly, they must use our methods
    // final means the variable always points to the same list, but we can still add to it
    private final ArrayList<Project> projects = new ArrayList<>();

    // Creates a new project with an automatic id, adds it to the list and returns it.
    // The user never types the id, so two projects can't get the same one by mistake.
    // (The menu should check that the name is not empty first, because the Project
    // constructor throws an exception for an empty name.)
    public Project createProject(String name, String description) {
        Project project = new Project(nextId(), name, description);
        projects.add(project);
        return project;
    }

    // Adds a project that already has its id. FileManager uses it when reading projects.txt.
    // We refuse a duplicate id because findById would only ever find the first one.
    public void addProject(Project project) {
        if (exists(project.getProjectId())) {
            throw new IllegalArgumentException("Duplicate project ID: " + project.getProjectId());
        }
        projects.add(project);
    }

    // Returns a COPY of the list, not the real one. If we returned the real list,
    // any class could add or remove projects without using our methods.
    public ArrayList<Project> getAllProjects() {
        return new ArrayList<>(projects);
    }

    // Search by id. Returns the project, or null if there is no project with this id
    // (the caller must check for null when the user types an id that doesn't exist).
    public Project findById(int projectId) {
        for (Project p : projects) {
            if (p.getProjectId() == projectId) {
                return p;
            }
        }
        return null;
    }

    // Search by name. It matches ANY project whose name contains the text,
    // ignoring upper/lower case, so "shop" finds "Online Shop".
    // That is why it returns a list and not one project.
    public ArrayList<Project> searchByName(String text) {
        ArrayList<Project> matches = new ArrayList<>();

        // empty search text would match every project, so we return an empty list
        if (text == null || text.trim().isEmpty()) {
            return matches;
        }

        // both sides are converted to lower case so the search is not case sensitive
        String wanted = text.trim().toLowerCase();
        for (Project p : projects) {
            if (p.getName().toLowerCase().contains(wanted)) {
                matches.add(p);
            }
        }
        return matches;
    }

    // True if a project with this id exists.
    // BugManager uses it to make sure the project exists before creating a bug under it.
    public boolean exists(int projectId) {
        return findById(projectId) != null;
    }

    // Gives the next free id = the biggest id in the list + 1.
    // We look at the list instead of using a counter variable because after
    // loading from the file the list already has old projects (ids 1, 2, 3),
    // so the new project correctly gets 4 and never repeats an old id.
    // For an empty list max stays 0, so the first project gets id 1.
    private int nextId() {
        int max = 0;
        for (Project p : projects) {
            max = Math.max(max, p.getProjectId());
        }
        return max + 1;
    }
}