
import java.util.ArrayList;

public class BugManager {
 private ArrayList<BugReport> bugs;
 private ProjectManager project ;

    public BugManager(ProjectManager project) {
        this.project=project;
        this.bugs = new ArrayList<>();
    }

    public BugManager(ProjectManager project , ArrayList<BugReport> bugs){// use this constructor if i have already bugs and i want to start from it 
            this.project=project;
           if (bugs == null) {// to prevent nullpointerexception if anyone try to pass a null bug
            this.bugs = new ArrayList<>();
        } else {
            this.bugs = bugs;
        }
    }

    public boolean projectExsist(int projectId){
        if(project==null){
            return false;
        }
        return project.exists(projectId);// to make sure that a project with a spedific id exists
    }


    public BugReport findById(int bugId ){// to search bug report using bug id 
        if (bugs == null) {
            return null;
        }
         for (BugReport bug :bugs){
            if(bug.getBugId() == bugId){
                return bug;
            }
         }
            return null;

    }

    public void createBug(User actor,String bugTitle, String bugdescription,Severity severity,int projectId){
         if(actor == null || !(actor instanceof Tester)){
                System.out.println("you do not have the authority to create bug report");
                  return;
             }
            if(!(projectExsist(projectId))){
                System.out.println(" can not creat bug ,the project does not exist");
            }

        if (bugTitle == null || bugTitle.trim().isEmpty() ||
        bugdescription == null || bugdescription.trim().isEmpty() ||
        severity == null) {
        System.out.println("Cannot create bug: title, description, and severity are required.");
        return;
         }
       int maxId = 0;// to avoid repeating the bug id for diff bug
       for (BugReport bug : bugs) {
        if (bug.getBugId() > maxId) {
            maxId = bug.getBugId();
         }
        }
        int newBugId = maxId + 1;
        BugReport newBug = new BugReport(newBugId, bugTitle.trim(), bugdescription.trim(), severity, projectId);
        bugs.add(newBug);
        System.out.println("Bug created successfully with ID: " + newBugId);

    }
     

    public  ArrayList<BugReport> getBugsByProject(int projectId){ // this function when i give it  the project id it will return all assigned bugs to this project 
              ArrayList<BugReport> projectBugs = new ArrayList<>(); //new arraylist to return the bugreport i want in it
             if (bugs == null) { // if the original arraylist is null w will return an empty arraylist to prevent nullpointerexceotion 
             return projectBugs;
           }
           for (BugReport bug : bugs) {
        if (bug.getProjectId() == projectId) {
            projectBugs.add(bug);
        }
        }

        return projectBugs;
    }
    
    public boolean assignBug(int bugId, User developer, User actor){
         if (!(actor instanceof Tester )){
          System.out.println("Permission denied: only a Tester can assign bugs.");
          return false;
         }
         BugReport bug = findById(bugId);
        if (bug == null) {
        System.out.println("Bug not found with ID: " + bugId);
        return false;
        }
         return bug.assignTo(developer);

    }
    
    public boolean changeBugStatus(int bugId, BugStatus newStatus, User actor) {
    BugReport bug = findById(bugId);
    if (bug == null) {
        System.out.println("Bug not found with ID: " + bugId);
        return false;
    }

    return bug.changeStatus(newStatus, actor);
}

  public ArrayList<BugReport> getAllBugs() {
    return bugs;
}
 


}