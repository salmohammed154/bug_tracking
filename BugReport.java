public class BugReport{
    private int bugId;
    private String bugTitle;
    private String bugdescription;
    private BugStatus status;       
    private Severity severity;      
    private int projectId;
    private int assignedDeveloperId;
    public  BugReport(int bugId, String bugTitle, String bugdescription, // constructor for creating new report
    Severity severity, int projectId){
    this.bugId = bugId;
    this.bugTitle = bugTitle;
    this.bugdescription = bugdescription;
    this.severity = severity;
    this.projectId = projectId;
    this.status = BugStatus.NEW;        // defult value until we assign the status
    this.assignedDeveloperId = 0;       // no assigned developer yet
}


//overloading ,, to read from the file 
public BugReport(int bugId, String bugTitle, String bugdescription,
                 BugStatus status, Severity severity,
                 int projectId, int assignedDeveloperId) {
    this.bugId = bugId;
    this.bugTitle = bugTitle;
    this.bugdescription = bugdescription;
    this.status = status;                          
    this.severity = severity;
    this.projectId = projectId;
    this.assignedDeveloperId = assignedDeveloperId; 
}

// getters
public int getBugId()  { return bugId; }
public String getTitle()  { return bugTitle; }
public String getDescription()  { return bugdescription; }
public BugStatus getStatus() { return status; }
public Severity getSeverity(){ return severity; }
public int getProjectId(){ return projectId; }
public int getAssignedDeveloperId() { return assignedDeveloperId; }



public boolean assignTo(User developer) {  // to assign a bug to a developer and check if the user i am trying to assign to is from type developer //and change status from new to assigned

    if (developer == null || !(developer instanceof Developer)) { // instance of is a operator  in java to check if a specific object is an instance of specific class
        System.out.println("Cannot assign bug:  user must be a Developer.");
        return false;
    }

    this.assignedDeveloperId = developer.getUserId();
    if (this.status == BugStatus.NEW) {
        this.status = BugStatus.ASSIGNED;
    }

    return true;
}





     public boolean changeStatus(BugStatus newStatus, User actor) {
    if (newStatus == null || actor == null) {
        System.out.println("Cannot change status: invalid status or user.");
        return false;
    }

    boolean isValidTransition =
            (this.status == BugStatus.NEW && newStatus == BugStatus.ASSIGNED) ||
            (this.status == BugStatus.ASSIGNED && newStatus == BugStatus.IN_PROGRESS) ||
            (this.status == BugStatus.IN_PROGRESS && newStatus == BugStatus.FIXED) ||
            (this.status == BugStatus.FIXED && newStatus == BugStatus.CLOSED) ||
            (this.status == BugStatus.FIXED && newStatus == BugStatus.IN_PROGRESS);

    if (!isValidTransition) {
        System.out.println("Invalid status transition: " + this.status + " to " + newStatus);
        return false;
    }

    boolean isRoleAllowed = false;

    if (actor instanceof Tester) {
        isRoleAllowed =
                (this.status == BugStatus.NEW && newStatus == BugStatus.ASSIGNED) ||
                (this.status == BugStatus.FIXED && newStatus == BugStatus.CLOSED);
    } else if (actor instanceof Developer) {
        isRoleAllowed =
                (this.status == BugStatus.ASSIGNED && newStatus == BugStatus.IN_PROGRESS) ||
                (this.status == BugStatus.IN_PROGRESS && newStatus == BugStatus.FIXED) ||
                (this.status == BugStatus.FIXED && newStatus == BugStatus.IN_PROGRESS);
    } 

    if (!isRoleAllowed) {
        System.out.println("Permission denied: role cannot perform " + this.status + " to  " + newStatus);
        return false;
    }

    this.status = newStatus;
    return true;
}    
   
   public String toFileLine() {// this method is just to organize the file 
        return bugId + "|" + bugTitle + "|" + bugdescription + "|" +
               status + "|" + severity + "|" + projectId + "|" + assignedDeveloperId;
    }

    @Override
    public String toString() {//  override it to print an organized ,understandable string to the user 
        return "[Bug " + bugId + "] " + bugTitle +
               " | Status: " + status +
               " | Severity: " + severity +
               " | ProjectID: " + projectId +
               " | AssignedDevID: " + assignedDeveloperId;
    }

}



