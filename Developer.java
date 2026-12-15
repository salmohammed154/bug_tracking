import java.util.ArrayList;

public class Developer extends User {
    private ArrayList<BugReport> assignedbugs;
   /*we used it because the developer does not know how many assigned bugs he will have so it can
   grow or shrink as the developer wants and we wrote <bugreport> to make the arraylist take from bugreport only*/

    // the BugManager (same idea as in Tester). Main gives it to every user after loading the data
    private BugManager myCabinet;

    public Developer(int userid, String name, String email, String username, String password) {
        super(userid, name, email, username, password);
        this.assignedbugs = new ArrayList<>();
        //creates an empty ArrayList that stores things from bugreport
        //the(<>):java automatically knows that it holds bugreport
    }

    public void setCabinet(BugManager cabinet) {
        this.myCabinet = cabinet;
    }

    public ArrayList<BugReport> getassignedbugs() {
        return assignedbugs;
    }
    //return the bugs that they have

    public void addassignedbug(BugReport bug) {
        if (bug != null && !assignedbugs.contains(bug)) {
            assignedbugs.add(bug);
        }
    }
    //addassignedbug(BugReport bug):this takes bugreport and return nothing
    //bug!=null:checks if there is bug written or null (empty)
    //!assignedbugs.contains(bug):check if this bug is already assigned to the developer
    //assignedbugs.add(bug):if everything is good add the bug

    @Override
    public void showMenu() {

        int choice =0;

        while (choice != 4)
        //so when the user chose one of the choices the website doesnt log him out immediately
        {
            System.out.println(" Developer Menu");
            System.out.println("1.View bugs assigned to me");
            System.out.println("2.Update bug status (ASSIGNED -> IN_PROGRESS -> FIXED)");
            System.out.println("3.Add comment to a bug");
            System.out.println("4.Logout");

            choice=InputHelper.readInRange("Enter your choice: ", 1, 4);
            switch (choice) {
                case 1:
                    view_Bugs();
                    break;
                case 2:
                    update_bugs();
                    break;
                case 3:
                    add_Comment();
                    break;
                case 4:
                    System.out.println("log out");
                    break;
                default:
                    System.out.println("invalid choice");

            }
        }
    }

    private void view_Bugs() {
        if (assignedbugs.isEmpty()) {
            System.out.println("you have no assigned bugs.");
            return;
        }
        System.out.println(" the bugs for " + getName());
        for (int i = 0; i < assignedbugs.size(); i++) {
            BugReport bug = assignedbugs.get(i);
            System.out.println("bug_id: " + bug.getBugId());
            System.out.println("bug_title:" + bug.getTitle());
            System.out.println("bug_status:" + bug.getStatus());
            System.out.println("bug_severity:" + bug.getSeverity());
            //it go for the bugs one by one and says their details
        }
    }

    private void update_bugs() {
        view_Bugs();
        if (assignedbugs.isEmpty()) {
            return;
        }
        //check if s/he has no bugs

        int bugId = InputHelper.readInt("enter bug id to update: ");
        BugReport target = findassignedbugbyid(bugId);
        //take the id of the bug you want and try to find it

        if (target == null) {
            System.out.println("this bug if not assigned to you.");
            //if the bug you are looking for is not there
            return;
        }

        System.out.println("Current Status: " + target.getStatus());
        System.out.println("1. Move to IN_PROGRESS");
        System.out.println("2. Move to FIXED");
        int statusChoice = InputHelper.readInRange("Choose your answer: ", 1, 2);
        //the developer sees the bug details from bug report and say if it is in progress or fixed

        BugStatus newstatus = null;
        if (statusChoice == 1)
          {newstatus = BugStatus.IN_PROGRESS;}
        else
          {newstatus = BugStatus.FIXED;}
        //for the developer choices

        // BugManager changes the status (the rules are checked inside BugReport.changeStatus)
        // and it also writes the history entry for the change
        boolean updated = myCabinet.updateBugStatus(target.getBugId(), newstatus, this);
        if (updated) {
            System.out.println("Success: Bug status updated");
        } else {
            System.out.println("invalid changes");
        }
        //to accept or refuse the changes that the developer will make
    }


    private void add_Comment() {
        view_Bugs();
        if (assignedbugs.isEmpty())
          {return;}

        int bugId = InputHelper.readInt("Enter bug id to add the comment: ");
        BugReport target = findassignedbugbyid(bugId);
        //get the id of the bug we want to comment on

        if (target == null) {
            System.out.println("this bug is not assigned to you");
            return;
        }
        String comment = InputHelper.readString("enter your comment: ");
        // the comment is saved in the history of the bug (so it is also saved in history.txt)
        myCabinet.addHistory(BugHistory.comment(bugId, getUsername(), comment));
        System.out.println("Comment added to the bug");
    }

    //gives the comment to bugreport to store
    public void print_Report(ArrayList<User> users)
      {System.out.println("developer report");
         for (int i = 0; i < users.size(); i++)
            {User u = users.get(i);
                if (u instanceof Developer)
                   {Developer dev = (Developer) u;
                        System.out.println("developer:"+dev.getName()+ "with ID:"+ dev.getUserId());
                          ArrayList<BugReport> devBugs = dev.getassignedbugs();
                                         if (devBugs.isEmpty())
                                             {System.out.println("No bugs assigned");}
                                         else
                                             {for (int j = 0; j < devBugs.size(); j++)
                                                  {BugReport b = devBugs.get(j);
                                                      System.out.println("bug" + b.getBugId() + ": " + b.getTitle());
                                                      System.out.println( "status: " + b.getStatus());
                                                      System.out.println("severity: " + b.getSeverity());
                    }
                }
            }
        }
    }
    //to print the work of the developer but we first need to check wether the user is a developer of admin or tester arraylist is like a attendence book it has all the users so we check first
    private BugReport findassignedbugbyid(int bugId)
      {for (int i = 0; i < assignedbugs.size(); i++)
          {if (assignedbugs.get(i).getBugId() == bugId)
             {return assignedbugs.get(i);}
          }
          //we search the bug id to attach the comment we wrote to it
        return null;
          //to invoke the if(target==null) condition up there
    }
}