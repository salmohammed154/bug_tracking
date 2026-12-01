//to use arraylist 
import java.util.ArrayList;
// this class manages the list of projects and provides methods to work with them.
// It does no input or output
public class ProjectManager {
    //Arraylist is a dynamic array (size can change)
    //final will let it only point to the project arraylist
    //private encapsulation
    private final ArrayList<Project> projects = new ArrayList<> ();
    //created a method createProject returning Project object
    public Project createProject(String name,String description){
        //A new Project object is created and stored in the variable project
        //nextId() method called implementation down
        //call Project constructor 
        Project project = new Project(nextId(), name, description);
        //add the new project object created to the arraylist projects
        projects.add(project);
        //return the new 
        return project;
    }
    //add a project to the list, but only if its id is not already taken
    public void addProject(Project project){
        //calls for a method exists implementation down
        if (exists(project.getProjectId())) {
            //Exception Handling
            throw new IllegalArgumentException("Duplicate project ID: " + project.getProjectId());
        }
        projects.add(project);
    }

    //return a copy of arraylist project so that no hacker can add or remove from the list
    public ArrayList<Project> getAllProjects() {
        return new ArrayList<>(projects);
    }


    //Returns the matching project or null if there is none using id 
    public Project findById(int projectId){
        //enhanced for loop
        //loop on the projects arraylist
        for(Project p : projects){
            if(p.getProjectId() == projectId){
                return p;
            }
        }
        return null;
    }

    public ArrayList<Project> searchByName(String text) {
        ArrayList<Project> matches = new ArrayList<>();
        //trim method remove spaces from beginning and end of the string
        //if the text is empty stop search and return empty list
        if (text == null || text.trim().isEmpty()) {
            return matches;
        }
        //trim method remove spaces from beginning and end of the string
        //we search for a project if found return all projects that matched the search
        String wanted = text.trim().toLowerCase();
        for (Project p : projects) {
            if (p.getName().toLowerCase().contains(wanted)) {
                matches.add(p);
            }
        }
        return matches;
    }

    //checks if the project with a certain id already exists
    public boolean exists(int projectId){
        //calls for a method findById implementation down
        return findById(projectId) != null;
    }
    //max number + 1
    //nextId() is to get the next available project id
    private int nextId(){
        int max = 0;
        //loop on the projects arraylist
        for(Project p : projects){
            //function max in math
            max=Math.max(max, p.getProjectId());
        }
        return max + 1;
    }
}
