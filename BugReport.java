public class BugReport{
    private int bugId;
    private String bugTitle;
    private String bugdiscription;
    private BugStatus status;       
    private Severity severity;      
    private int projectId;
    private int assignedDeveloperId;
    public  BugReport(int bugId, String bugTitle, String bugdescription,
                     Severity severity, int projectId){

                      this.bugId = bugId;
    this.bugTitle = bugTitle;
    this.bugdiscription = bugdescription;
    this.severity = severity;
    this.projectId = projectId;
    this.status = BugStatus.NEW;        // defult value until we assign the status
    this.assignedDeveloperId = 0;       // no assigned developer yet
}


//overloading ,, to read from the file 
public BugReport(int bugId, String bugTitle, String bugdiscription,
                 BugStatus status, Severity severity,
                 int projectId, int assignedDeveloperId) {
    this.bugId = bugId;
    this.bugTitle = bugTitle;
    this.bugdiscription = bugdiscription;
    this.status = status;                          
    this.severity = severity;
    this.projectId = projectId;
    this.assignedDeveloperId = assignedDeveloperId; 
}

public int getBugId()  { return bugId; }

public String getTitle()  { return bugTitle; }
public String getDescription()  { return bugdiscription; }
public BugStatus getStatus() { return status; }
public Severity getSeverity(){ return severity; }
public int getProjectId(){ return projectId; }
public int getAssignedDeveloperId() { return assignedDeveloperId; }
}