import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class UserFileHandler
 {// the files are inside the data folder, the same folder FileManager uses for projects.txt and bugs.txt
 private static final String USERS_FILE="data/users.txt";
 private static final String HISTORY_FILE="data/history.txt";
 private static final String AUDIT_FILE="data/audit.txt";
 //this to make the names of the files static and easier to write

 private static void ensureFileExists(String fileName)
   {try
       {File file = new File(fileName);
             // the data folder must exist BEFORE the file, otherwise createNewFile fails on the first run
             if (file.getParentFile() != null)
               {file.getParentFile().mkdirs();}
             if (!file.exists())
               {file.createNewFile();}
         }
         //this checks if the file is created and if not create one
    catch (IOException e)
      {System.out.println("Error creating file: " + e.getMessage());}
     }
     //handles any IO errors
     public static void saveUsers(ArrayList<User> users)
       {ensureFileExists(USERS_FILE);
         try
           {FileWriter fw = new FileWriter(USERS_FILE);
             PrintWriter writer = new PrintWriter(fw);

             for (int i = 0; i < users.size(); i++)
               {User u = users.get(i);
                 String role = "USER";
                 if (u instanceof Developer)
                    {role = "DEVELOPER";}
                 //check if user i is a developer to label him
                 else if (u instanceof Tester)
                   {role = "TESTER";}
                 //check if user i is a tester to label him
                 else if (u instanceof Admin)
                   {role = "ADMIN";}
                 //check if user i is a admin to label him
                   /*and why we need them?-->there will be no memroy when you close the program and to know which object will be created(new..) and we did not use the old one because it died when we closed the program*/
                 // escape() protects the fields if a name or a password contains the | character
                 writer.println(role + "|" + u.getUserId() + "|" + FileManager.escape(u.getName()) + "|" +
                         FileManager.escape(u.getEmail()) + "|" + FileManager.escape(u.getUsername()) + "|" +
                         FileManager.escape(u.getPassword()));
                 //how it will be printed
                   //we wrote it like this and made it in one line so it does not get shifted or mixed and to know when one ends and the other begins
             }
             writer.close(); }
         catch (IOException e)
           {System.out.println("Error saving users: " + e.getMessage());}
 }

// The Admin object needs the shared users list, the audit list and the ProjectManager in its
// constructor, so FileManager gives them to us here (this class can't know them by itself).
public static ArrayList<User> loadUsers(ArrayList<User> allUsers, ArrayList<AuditLog> auditLogs, ProjectManager projectManager)
  {ArrayList<User> users = new ArrayList<>();
      //creates a new list to put the new obj we will create
    ensureFileExists(USERS_FILE);
    //makes sure the USERS_FILE exist
    try
      {File file = new File(USERS_FILE);
        Scanner reader = new Scanner(file);
        //opens the file for reading
        while (reader.hasNextLine())
        //checks if there is lines that need to be read
        {
            String line = reader.nextLine().trim();
            //trim():remove all the spaces(from the beginning and end only it keeps the middle spaces)
            if (line.isEmpty())
            //if there is no lines exists
            {
                continue;
            }
            //why we used continue and not return? if tells there is a blank line here,and while sees if there is anything after that blank line
            // while handles more than one false entery
            String[] parts = FileManager.splitLine(line);
            //splitLine cuts the line at every | that is NOT escaped (line.split("\\|") would also cut at the escaped ones)
            //this takes every thing we put in one line in saveUsers() and put them alone in part[i]
            //we need to split them so we can pass it the new object we are going to make
            if (parts.length != 6) {
                //this check if all the parameters are filled
                // and we made it !=6 because they all have 6 fields only
                System.out.println("Skipping corrupt line in " + USERS_FILE);
                continue;}

            try
              {String role = parts[0].trim().toUpperCase();
                int userId = Integer.parseInt(parts[1].trim());
                //numbers when glued it turn to string we need to turn it to int again and (Integer.parseInt) does that
                String name = parts[2].trim();
                String email = parts[3].trim();
                String username = parts[4].trim();
                String password = parts[5].trim();
                //store the splits we did

                if (role.equals("DEVELOPER"))
                   {users.add(new Developer(userId, name, email, username, password));}
                else if (role.equals("TESTER"))
                   {users.add(new Tester(userId, name, email, username, password));}
                else if (role.equals("ADMIN"))
                   {users.add(new Admin(userId, name, email, username, password, allUsers, auditLogs, projectManager));}
                else
                   {System.out.println("Unknown role in " + USERS_FILE);}}
                catch (NumberFormatException e)
                   {System.out.println("Skipping corrupt user ID in " + USERS_FILE);}
        }
        //see what is the role to know what new class will be created
          reader.close(); }
    catch (FileNotFoundException e)
        {System.out.println("File not found: " + e.getMessage());}
    return users;}

     public static void saveAuditLogs(ArrayList<AuditLog> logs)
       {ensureFileExists(AUDIT_FILE);
           //ensures that the file exist
         try
            {FileWriter fw = new FileWriter(AUDIT_FILE);
             PrintWriter writer = new PrintWriter(fw);
             //open file for writing
                for (int i = 0; i < logs.size(); i++)
                  {AuditLog log = logs.get(i);
                    writer.println(log.toFileLine());}
                //loop over all logs and write each one of them
                //auditlog:saves what,when,who
                  writer.close();}
         catch (IOException e)
           {System.out.println("Error saving audit logs: " + e.getMessage());}}


     public static ArrayList<AuditLog> loadAuditLogs()
       {ArrayList<AuditLog> logs = new ArrayList<>();
           //creates a empty list
         ensureFileExists(AUDIT_FILE);
         //make sure that the file exist
         try
           {File file = new File(AUDIT_FILE);
             Scanner scanner = new Scanner(file);
             //open the file for reading
               while (scanner.hasNextLine())
               {String line = scanner.nextLine().trim();
                 if (line.isEmpty())
                   {continue;}

                 String[] parts = line.split("\\|");
                 if (parts.length != 3) {
                     //aduitlog has 3 only
                     System.out.println("Skipping corrupt line in " + AUDIT_FILE);
                     continue;}
                 logs.add(new AuditLog(parts[0].trim(), parts[1].trim(), parts[2].trim()));
                 //put the input in the parameters
             }
             scanner.close();}
         catch (FileNotFoundException e)
            {System.out.println("File not found: " + e.getMessage());}
         return logs;}

     public static void saveHistoryLines(ArrayList<String> historyLines) {
         ensureFileExists(HISTORY_FILE);
         try {
             FileWriter fw = new FileWriter(HISTORY_FILE);
             PrintWriter writer = new PrintWriter(fw);
             for (int i = 0; i < historyLines.size(); i++) {
                 //it loops on the history of the bug in the list
                 writer.println(historyLines.get(i));}
             writer.close();}
         catch (IOException e)
           {System.out.println("Error saving history: " + e.getMessage());}
     }

     public static ArrayList<String> loadHistoryLines() {
         ArrayList<String> lines = new ArrayList<>();
         ensureFileExists(HISTORY_FILE);
         try {
             File file = new File(HISTORY_FILE);
             Scanner scanner = new Scanner(file);
             //open the file to read
             while (scanner.hasNextLine()) {
                 //is there other lines to be read
                 String line = scanner.nextLine().trim();
                 //reads the next line and remove the spaces
                 if (!line.isEmpty())
                   {lines.add(line);}}
             scanner.close();}
         catch (FileNotFoundException e)
           {System.out.println("File not found: " + e.getMessage());}
         return lines;}
     //why do we need load and save?--> save writes the things that needs to be stored in ,but loads after we close the program and reopen it again reads the things we wrote
 }