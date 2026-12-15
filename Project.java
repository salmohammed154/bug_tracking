/*
 * Project represents one project that bugs are reported under.
 * It only stores data (id, name, description) and checks that the data is valid.
 * The list of projects and the search are done in ProjectManager, not here.
 */
public class Project {

    // all fields are private (encapsulation), other classes use the getters and setters
    private int projectId;
    private String name;
    private String description; // optional, but never null (it is "" when empty)

    // Constructor for a project without a description, the description is optional
    // in the handout. It calls the other constructor with an empty description.
    public Project(int projectId, String name) {
        this(projectId, name, "");
    }

    // Main constructor. We call the setters (not this.x = x) so the same checks
    // run when the object is created and when the value is changed later,
    // and we don't have to write the validation twice.
    public Project(int projectId, String name, String description) {
        setProjectId(projectId);
        setName(name);
        setDescription(description);
    }

    public int getProjectId() {
        return projectId;
    }

    // Ids start from 1, so 0 or a negative number is wrong.
    // FileManager catches this exception when a line in projects.txt is wrong.
    public void setProjectId(int projectId) {
        if (projectId <= 0) {
            throw new IllegalArgumentException("Project ID must be a positive number.");
        }
        this.projectId = projectId;
    }

    public String getName() {
        return name;
    }

    // The name is required (only the description is optional)
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be empty.");
        }
        this.name = name.trim(); // trim removes spaces typed by mistake
    }

    public String getDescription() {
        return description;
    }

    // If there is no description we store "" instead of null.
    // This way other code (toString, the file saving) never has to check for null
    // and we avoid a NullPointerException.
    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    // Used when we print a project in the menu, for example:
    // [1] Online Shop - Web store for the client
    @Override
    public String toString() {
        // show a text instead of leaving an empty space when there is no description
        String desc = description.isEmpty() ? "(no description)" : description;
        return "[" + projectId + "] " + name + " - " + desc;
    }
}