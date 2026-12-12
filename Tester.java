import java.util.ArrayList;

public class Tester extends User
   {public Tester(int userId, String name, String email, String username, String password)
       {super(userId, name, email, username, password);}

    @Override
    public void showMenu()
    {int choice = 0;
        while (choice != 5)
          {System.out.println(" Tester Menu " + getName());
            System.out.println("1. Report a new bug");
            System.out.println("2. View bugs reported by me");
            System.out.println("3. Verify a fixed bug (FIXED -> CLOSED / IN_PROGRESS)");
            System.out.println("4. Add comment to a bug");
            System.out.println("5. Logout");
            choice = InputHelper.readInRange("Enter your choice: ", 1, 5);
                     //takes input and if the user entered a wrong value it warn them and the whole system does not crash

            switch (choice)
              {case 1:
                    reportNewBug();
                    break;
                case 2:
                    viewMyReportedBugs();
                    break;
                case 3:
                    verifyBug();
                    break;
                case 4:
                    add_Comment();
                    break;
                case 5:
                    System.out.println("Logging out...");
                    break;}
          }
    }

    //we made it private for the tester only to access it
       //this function is for the tester to create a new bug
    private void reportNewBug() {
        int projectId = InputHelper.readInt("Enter Project ID: ");
        String title = InputHelper.readString("Enter Bug Title: ");
        String description = InputHelper.readString("Enter Bug Description: ");

        Severity severity = null;
        while (severity == null) {
            String severityInput = InputHelper.readString("Enter Severity (LOW,MEDIUM,HIGH,CRITICAL): ").toUpperCase();
            try
             {severity = Severity.valueOf(severityInput);}
            /*valueof is for when the user enter the right input becuse severity is enum
             it must be severity.something so the valuse of put (severity.) before the state*/

            //if the input of the tester is from the four values of the severity it goes to try
            catch (IllegalArgumentException e)
             {System.out.println("Invalid severity(LOW, MEDIUM, HIGH, CRITICAL)");}
        }

        BugReport newBug = new BugReport(BugManager.getNextBugId(), title, description, severity, projectId, this.getUserId());
        BugManager.addBug(newBug);

        System.out.println("Bug reported successfully! Status set to NEW.");}

    private void viewMyReportedBugs() {
        System.out.println(" Bugs Reported by " + getName() );
        ArrayList<BugReport> allBugs = BugManager.getAllBugs();
        //this see all the bugs in the system
        boolean found = false;

        for (BugReport bug : allBugs)
        {if (bug.getReporterId() == this.getUserId())
        //check if this user is who created the bug
            {System.out.println("bug_ID: " + bug.getBugId());
             System.out.println("project_ID: " + bug.getProjectId());
             System.out.println("title: " + bug.getTitle());
             System.out.println("status: " + bug.getStatus());
             System.out.println("severity: " + bug.getSeverity());
                found = true;}
            //if yes it show the tester the details about this bug
            }

        if (!found)
          {System.out.println("You have not reported any bugs yet.");}
    }

    private void verifyBug()
        {int bugId = InputHelper.readInt("Enter Bug ID to verify: ");
         BugReport bug = BugManager.findBugById(bugId);
            //try to fetch the bug by the id the tester entered
        if (bug == null)
          {System.out.println("Bug ID not found.");
            return;}
        if (bug.getStatus() != BugStatus.FIXED)
         //the developer will staute the bug fixed the tester check the fix that is why we wrote if it is not statued fix do not touch
        //if the bug is a open,assigned,in progress(not stated as fixed)
          {System.out.println("You can only verify bugs that have status FIXED. Current status of this bug: " + bug.getStatus());
            return;}

        System.out.println("1. Mark as CLOSED (bug is fixed)");
        System.out.println("2. Mark as IN PROGRESS (bug still exists)");
        int decision = InputHelper.readInRange("Enter your choice: ", 1, 2);

        BugStatus oldStatus = bug.getStatus();
        //it saves the old status before changes for the history log(history on the bug from the first day till the last)

            if (decision == 1) {
                if (bug.changeStatus(BugStatus.CLOSED, this)) {
                    //updates the status of the bug to verified
                    String note = InputHelper.readString("Enter verification note: ");
                    BugManager.addHistory(new BugHistory(bugId, this.getUsername(), oldStatus, BugStatus.CLOSED, note));
                    //the bug id ,tester who verified the bug name,old status,new status,note on how or why it is closed
                    System.out.println("Bug marked as CLOSED.");
                }
            } else {
                if (bug.changeStatus(BugStatus.IN_PROGRESS, this)) {
                    //reopened means that the bug is not fixed yet
                    String note = InputHelper.readString("Enter reason for reopening: ");
                    BugManager.addHistory(new BugHistory(bugId, this.getUsername(), oldStatus, BugStatus.IN_PROGRESS, note));
                    //the bug id ,tester who verified the bug name,old status,new status,note on how or why it is in progress
                    System.out.println("Bug moved back to IN_PROGRESS.");
                }
            }
        }


    private void add_Comment() {
        int bugId = InputHelper.readInt("Enter Bug ID: ");
         // ask for the bug id that you want to comment on
        BugReport bug = BugManager.findBugById(bugId);
        if (bug == null)
            //if the bug is not found
            { System.out.println("Bug ID not found.");
            return;}
        String note = InputHelper.readString("Enter your comment: ");
          //gets the note that the tester want to write
        BugHistory comment_record = new BugHistory(bugId, this.getUsername(), bug.getStatus(), bug.getStatus(), note);
        //this saves the bug id the tester who commented on it,old and new status,and the comment you added
        //we wrote two getstatu this is the old and new status and the compiler know that from the constructor in bug history
         BugManager.addHistory(comment_record);
        System.out.println("Comment added successfully!");
    }
}