import java.util.ArrayList;

public class ReportService {
    // bug summury for specific project 
    public void printProjectBugSummary(BugManager bugManager, int projectId) {
        if (bugManager == null || bugManager.getAllBugs() == null) {
            System.out.println("No bugs data found.");
            return;
        }

        // use bug filter to get all bugs in specific project
        ArrayList<BugReport> projectBugs = BugFilter.filterByProject(bugManager.getAllBugs(), projectId);

        System.out.println(" ----- project " + projectId + " Summary -----");
        System.out.println("Total bugs: " + projectBugs.size());// numbers of bugs using array list methods
       // count how many bugs in each status
        for (BugStatus status : BugStatus.values()) {
            int count = 0;
            for (BugReport bug : projectBugs) {
                if (bug.getStatus() == status) {
                    count++;
                }
            }
            System.out.println(status + ": " + count);
        }
       
        System.out.println("--- By Severity ---");
        for (Severity severity : Severity.values()) {
            int count = 0;
            for (BugReport bug : projectBugs) {
                if (bug.getSeverity() == severity) {
                    count++;
                }
            }
            System.out.println(severity + ": " + count);
        }
    }


    // summury for bugs that assigned to specific developer 
    public void printDeveloperWorkloadReport(BugManager bugManager, Developer developer) {
        if (bugManager == null || bugManager.getAllBugs() == null || developer == null) {
            System.out.println("Invalid data.");
            return;
        }

        int devId = developer.getUserId();
        boolean foundAny = false; // assume that there is no assigned bugs to this dev

        System.out.println("----- Workload for Developer : " + devId + " -------");
        // to check if the dev id i entered has an assigned bug and display its severity and status 
        for (BugReport bug : bugManager.getAllBugs()) {
            if (bug.getAssignedDeveloperId() == devId) {
                foundAny = true;
                System.out.println("Bug " + bug.getBugId()
                        + " | " + bug.getTitle()
                        + " | Status: " + bug.getStatus()
                        + " | Severity: " + bug.getSeverity());
            }
        }

        if (!foundAny) {
            System.out.println("No assigned bugs for this developer.");
        }
    }
}