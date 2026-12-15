public class BugReport{
    private int bugId;
    private String bugTitle;
    private String bugdescription;
    private BugStatus status;       
    private Severity severity;      
    private int projectId;
    private int reporterId;         // the tester who reported the bug (0 = unknown)
    private int assignedDeveloperId;
    public  BugReport(int bugId, String bugTitle, String bugdescription, // constructor for creating new report
    Severity severity, int projectId){
    this.bugId = bugId;
    this.bugTitle = bugTitle;
    this.bugdescription = bugdescription;
    this.severity = severity;
    this.projectId = projectId;
    this.status = BugStatus.NEW;        // defult value until we assign the status
    this.reporterId = 0;                // unknown reporter
    this.assignedDeveloperId = 0;       // no assigned developer yet
}

// constructor for creating a new report that knows who reported it
// (it calls the constructor above, then saves the reporter)
public BugReport(int bugId, String bugTitle, String bugdescription,
                 Severity severity, int projectId, int reporterId) {
    this(bugId, bugTitle, bugdescription, severity, projectId);
    this.reporterId = reporterId;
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
    this.reporterId = 0;
    this.assignedDeveloperId = assignedDeveloperId; 
}

// the same as above but also reads the reporter from the file (this is the one FileManager uses)
public BugReport(int bugId, String bugTitle, String bugdescription,
                 BugStatus status, Severity severity,
                 int projectId, int reporterId, int assignedDeveloperId) {
    this(bugId, bugTitle, bugdescription, status, severity, projectId, assignedDeveloperId);
    this.reporterId = reporterId;
}

// getters
public int getBugId()  { return bugId; }
public String getTitle()  { return bugTitle; }
public String getDescription()  { return bugdescription; }
public BugStatus getStatus() { return status; }
public Severity getSeverity(){ return severity; }
public int getProjectId(){ return projectId; }
public int getReporterId() { return reporterId; }
public int getAssignedDeveloperId() { return assignedDeveloperId; }

// Used by FileManager if the developer saved in the file does not exist anymore.
// 0 means "no developer". The status is not touched here.
public void clearAssignment() { this.assignedDeveloperId = 0; }


public boolean assignTo(User developer, User actor) {
    if (developer == null || !(developer instanceof Developer)) {
        System.out.println("Cannot assign bug: user must be a Developer.");
        return false;
    }

    if (this.assignedDeveloperId != 0) { // to prevent assigning the same bug to diff developers
        System.out.println("Cannot assign bug: already assigned to developer ID " + this.assignedDeveloperId);
        return false;
    }

    if (this.status == BugStatus.NEW) {
        boolean changed = this.changeStatus(BugStatus.ASSIGNED, actor);
        if (!changed) {
            return false;
        }
    }

    this.assignedDeveloperId = developer.getUserId();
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
                (this.status == BugStatus.FIXED && newStatus == BugStatus.CLOSED)||
                (this.status == BugStatus.FIXED && newStatus == BugStatus.IN_PROGRESS);
     } 
    
    else if (actor instanceof Admin){
         isRoleAllowed =
            (this.status == BugStatus.NEW && newStatus == BugStatus.ASSIGNED);
    }
     
     else if (actor instanceof Developer) {
        isRoleAllowed =
                (this.status == BugStatus.ASSIGNED && newStatus == BugStatus.IN_PROGRESS) ||
                (this.status == BugStatus.IN_PROGRESS && newStatus == BugStatus.FIXED);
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