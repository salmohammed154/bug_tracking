import java.util.ArrayList;

public class BugManager {
 private ArrayList<BugReport> bugs;
 // every status change and comment of every bug. It is saved in history.txt
 private ArrayList<BugHistory> history = new ArrayList<>();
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

    public boolean projectExist(int projectId){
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
            if(!(projectExist(projectId))){
                System.out.println(" can not creat bug ,the project does not exist");
                return ;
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
        
        // the reporter is the tester who calls this method, so every bug knows who reported it 
        BugReport newBug = new BugReport(newBugId, bugTitle.trim(), bugdescription.trim(), severity, projectId, actor.getUserId());
        bugs.add(newBug);
        System.out.println("Bug created successfully with ID: " + newBugId);

    }

    // used by FileManager when reading bugs.txt: the bug already has its id and status.
    // returns false for a duplicate id so the same bug is not loaded twice
    public boolean addLoadedBug(BugReport bug) {
        if (bug == null || findById(bug.getBugId()) != null) {
            return false;
        }
        bugs.add(bug);
        return true;
    }




    /// 

    public ArrayList<BugReport> getBugsByProject(int  projectId) {
    if (bugs == null) {
        return new ArrayList<>();
    }
    return BugFilter.filterByProject(bugs, projectId);
    }
    ////
    
    public boolean assignBug(int bugId, User developer, User actor){
         if (actor == null || !(actor instanceof Tester )){
          System.out.println("Permission denied: only a Tester can assign bugs.");
          return false;
         }
         BugReport bug = findById(bugId);
        if (bug == null) {
        System.out.println("Bug not found with ID: " + bugId);
        return false;
        }
         BugStatus oldStatus = bug.getStatus();// save the old status before the change, for the history
         boolean assigned = bug.assignTo(developer,actor);
         if (assigned) {
            // the developer keeps a list of his bugs (his menu shows it), so we add the bug to it.
            // assignTo already checked that "developer" is really a Developer, so the cast is safe
            // we cast it becuase developer was from the general type user so we cast it to be able to use addassigendbug 
            ((Developer) developer).addassignedbug(bug);
            if (bug.getStatus() != oldStatus) {
                history.add(new BugHistory(bugId, actor.getUsername(), oldStatus, bug.getStatus(),
                        "Assigned to " + developer.getName()));
            }
         }
         return assigned;

    }




public boolean updateBugStatus(int bugId, BugStatus newStatus, User actor) {// overloading if the user want it to change status without add a note
    return updateBugStatus(bugId, newStatus, actor, "");
}

    
    public boolean updateBugStatus(int bugId, BugStatus newStatus, User actor, String note) {// updateBugStatus  مبتغيرش الحالة بنفسها؛ هي بس بتلاقي البلاغ وتسلّم الباقي  لدالة البلاغ
    BugReport bug = findById(bugId);
    if (bug == null) {
        System.out.println("Bug not found with ID: " + bugId);
        return false;
    }

    BugStatus oldStatus = bug.getStatus();// saved before the change for the bug history 
    boolean changed = bug.changeStatus(newStatus, actor);
    if (changed) {
        history.add(new BugHistory(bugId, actor.getUsername(), oldStatus, newStatus, note));
    }
    return changed;
    }


    // if there is an entry and it is not null add it to the history 'entry' is every transaction happend to the bug report 
    // and to protect el history from nullpointerexception and prevent any one from sending null to the function
   public void addHistory(BugHistory entry) { 
    if (entry != null) {
        history.add(entry);
    }
}


 // search all the history entries of one  bug, to show them in a menu
public ArrayList<BugHistory> getHistoryForBug(int bugId) {
    ArrayList<BugHistory> result = new ArrayList<>();
    for (BugHistory h : history) {
        if (h.getBugId() == bugId) {
            result.add(h);
        }
    }
    return result;
}

 // a COPY, so other classes can't change our list without using our methods
public ArrayList<BugHistory> getHistory() {
    return new ArrayList<>(history);
}

/*
لو كلاس تاني عمل .clear() أو .remove(...) أو .add(...) على اللي رجع
هيأثر على النسخة المؤقتة الجديدة بس، والقائمة الأصلية bugs اللي جوه 
BugManager هتفضل سليمة ومفيش حاجة اتمسحت منها.
*/

// a COPY, so other classes can't change our list without using our methods
public ArrayList<BugReport> getAllBugs() {
    return new ArrayList<>(bugs);
}
 

}
