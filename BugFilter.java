import java.util.ArrayList;

public class BugFilter
  { public static ArrayList<BugReport> filterByProject(ArrayList<BugReport> bugs, int projectId)
          //this gets all the bugs that is in the system and filterbyproject is the name of the method
      {ArrayList<BugReport> result = new ArrayList<>();
          //create an empty space for the matching bug
          // so bugs=0
       for (int i = 0; i < bugs.size(); i++)
        //loops for every bug in the bugreport
          {BugReport bug = bugs.get(i);
            if (bug.getProjectId() == projectId)
            //we are comparing the project id of this bug to the project id the user entered
              {result.add(bug);}}
        return result;}
      //this function shows the bug that is in this project

    public static ArrayList<BugReport> filterByStatus(ArrayList<BugReport> bugs, BugStatus status) {
        ArrayList<BugReport> result = new ArrayList<>();

        for (int i = 0; i < bugs.size(); i++)
          {BugReport bug = bugs.get(i);
            if (bug.getStatus() == status) {
            // compare the status of this bug to the status the user want
                result.add(bug);}
        }
        return result;}
    // this function show the bugs that has the status the user want(ex:FIXED)


    public static ArrayList<BugReport> filterBySeverity(ArrayList<BugReport> bugs, Severity severity) {
        ArrayList<BugReport> result = new ArrayList<>();
        for (int i = 0; i < bugs.size(); i++)
          {BugReport bug = bugs.get(i);
            if (bug.getSeverity() == severity) {
                // compare the severity of this bug to the severity the user want
                result.add(bug);}
        }
        return result;}
    // this function shows the bugs that have the severity the user want(ex:HIGH)

    public static ArrayList<BugReport> filterByProjectAndStatus(ArrayList<BugReport> bugs, int projectId, BugStatus status) {
        ArrayList<BugReport> byProject = filterByProject(bugs, projectId);
        //this calls the filterbyproject function
        return filterByStatus(byProject, status);
        //call the filterbystatus function but it only will work on the bug we got from the filterbyproject
    }

      public static ArrayList<BugReport> filterByProjectAndSeverity(ArrayList<BugReport> bugs, int projectId, Severity severity)
       {ArrayList<BugReport> byProject = filterByProject(bugs, projectId);
          return filterBySeverity(byProject, severity);}

    public static ArrayList<BugReport> filterCombined(ArrayList<BugReport> bugs, Integer projectId, BugStatus status, Severity severity)
      {ArrayList<BugReport> result = new ArrayList<>();
        for (int i = 0; i < bugs.size(); i++)
          {BugReport bug = bugs.get(i);
              boolean matchesProject = (projectId == null || projectId <= 0 || bug.getProjectId() == projectId);
              //if one of them is true the whole thing is
              boolean matchesStatus = (status == null || bug.getStatus() == status);
              boolean matchesSeverity = (severity == null || bug.getSeverity() == severity);
              // compare between what the user want and what the bug we are standing on is
            //to make the user pass if he did not choose one or two things
              if (matchesProject && matchesStatus && matchesSeverity)
              //&& all must be true to be added
               {result.add(bug);}}
        return result;}
}