//DID NOT FINISH IT YET
import java.util.ArrayList;
import java.util.Scanner;

public class Developer extends User {
   private ArrayList<BugReport> assignedbugs;
   /*we used it because the developer does not know how many assigned bugs he will have so it can
   grow or shrink as the developer wants and we wrote <bugreport> to make the arraylist take from bugreport only*/

    public Developer(int userid, String name, String email, String username, String password) {
        super(userid, name, email, username, password);
        this.assignedbugs=new ArrayList<>();
        //creates an empty ArrayList that stores things from bugreport
        //the(<>):java automatically knows that it holds bugreport
    }

    public ArrayList<BugReport> getassignedbugs()
     {return assignedbugs;}
    //return the bugs that they have

    public void addassignedbug(BugReport bug)
      {if(bug!=null && !assignedbugs.contains(bug))
          {assignedbugs.add(bug);}
      }
      //addassignedbug(BugReport bug):this takes bugreport and return nothing
    //bug!=null:checks if there is bug written or null (empty)
    //!assignedbugs.contains(bug):check if this bug is already assigned to the developer
    //assignedbugs.add(bug):if everything is good add the bug

    @Override
    public void showMenu() {
        Scanner input = new Scanner(System.in);
        int choice = 0;
        while (choice != 4)
         //so when the user chose one of the choices the website doesnt log him out immediately
            {
            System.out.println(" Developer Menu");
            System.out.println("1.View bugs assigned to me");
            System.out.println("2.Update bug status (ASSIGNED -> IN_PROGRESS -> FIXED)");
            System.out.println("3.Add comment to a bug");
            System.out.println("4.Logout");
            System.out.print("Enter your choice: ");
            choice = input.nextInt();
            //the choices that will appear for the user

            switch (choice) {
                case 1:
                    view_Bugs();
                    break;
                case 2:
                    update_Bugs(input);
                    break;
                case 3:
                    add_Comment(input);
                    break;
                case 4:
                    System.out.println("log out");
                    break;
                default:
                    System.out.println("invalid choice");

            }
            //to get the user's answer
        }
    }
    private void view_Bugs() {
        if (assignedbugs.isEmpty()) {
            System.out.println("you have no assigned bugs.");
            return;
        }
        System.out.println(" the bugs for "+ getName());
          for (int i = 0; i < assignedbugs.size(); i++) {
            BugReport bug = assignedbugs.get(i);
            System.out.println("bug_id: " + bug.getBugId());
            System.out.println("bug_title:" + bug.getTitle());
            System.out.println("bug_status:" + bug.getStatus());
            System.out.println( "bug_severity:" + bug.getSeverity());
            //it go for the bugs one by one and says their details
        }
    }
    private void update_bugs(Scanner input)
       {viewassignedBugs();
       if(assignedbugs.isEmpty())
         {return;}
       //check if s/he has no bugs

           System.out.print("enter bug id to update: ");
           int bugId = input.nextInt();
           BugReport target = findassignedbugbyid(bugId);
           //take the id of the bug you want and try to find it

           if (target == null)
             {System.out.println("this bug if not assigned to you.");
               //if the bug you are looking for is not there
               return;}

           System.out.println("Current Status: " + target.getStatus());
           System.out.println("1. Move to IN_PROGRESS");
           System.out.println("2. Move to FIXED");
           System.out.println("choose your answer");
           int statusChoice = input.nextInt();
           //the developer sees the bug details from bug report and say if it is in progress or fixed

           BugStatus newstatus = null;
           if (statusChoice == 1)
             {newstatus = BugStatus.IN_PROGRESS;}
           else if (statusChoice == 2)
             {newstatus = BugStatus.FIXED;}
           else
             {System.out.println("Invalid status selection.");
               return;}
           //for the developer choices

           boolean updated = target.changestatus(newstatus, this);
           if (updated) {
               System.out.println("Success: Bug status updated");
           } else {
               System.out.println("invalid changes");
           }
           //to accept or refuse the changes that the developer will make
       }


private void add_Comment(Scanner input) {
    view_Bugs();
    if (assignedbugs.isEmpty())
      {return;}
    System.out.println("enter bug id to add the comment");
    int bugId= input.nextInt();
    BugReport target=findassignedbugbyid(bugId);
    //get the id of the bug we want to comment on

if(target==null)
  {System.out.println("this bug is not assigned to you");
  return;}
    System.out.print("enter your comment: ");
    String comment = input.nextLine();
