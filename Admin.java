import java.util.ArrayList;
import java.util.Scanner;


// extends بيرث من ال  user لانه نوع من انواعه 
public class Admin extends User{

// private عشان (Encapsulation)
private ArrayList<User> users;
private ArrayList<AuditLog> auditLogs; //auditLogs:  الفايدة إنها بتخزن كل العمليات اللي حصلت في مكان واحد، عشان نقدر نرجعلها ونعرضها ونحفظها بعدين. 
private ProjectManager projectManager; // من شغل Member 3 - بيدير المشاريع
private Scanner scanner = new Scanner(System.in);

//Constructor 
    public Admin(int userId, String name, String email, String username, String password,
    ArrayList<User> users, ArrayList<AuditLog> auditLogs, ProjectManager projectManager) {
    super(userId, name, email, username, password);
    this.users = users;
    this.projectManager = projectManager;
    this.auditLogs = auditLogs; // بنخزن القايمة المشتركة اللي جت من Main.
}

  @Override //
    public void showMenu() {
        int choice = -1; // عشان loop بصفر 
        while (choice != 0) {
            System.out.println("\n===== Admin Menu =====");
            System.out.println("1. Create Developer");
            System.out.println("2. Create Tester");
            System.out.println("3. List Users");
            System.out.println("4. Create Project");
            System.out.println("5. List Projects");
            System.out.println("6. Search Project");
            System.out.println("7. Assign Bug to Developer");
            System.out.println("8. View Audit Log");
            System.out.println("0. Logout");
            System.out.print("Choice: ");


             // لو دخل حروف بدل رقم، نرفض ونعرض القايمة تاني
            try {
                choice = Integer.parseInt(scanner.nextLine().trim()); 
                //trim() بتشيل الماسافات الزايده  
                // Integer.parseInt بتحول النص لرقم صحيح 
            } catch (NumberFormatException e) { // لو في غلط 
                System.out.println("Please enter a number.");
                choice = -1;
                continue;
            }

            
            // إيه اللي يتنفذ حسب الرقم اللي الأدمن اختاره
            switch (choice) {
                case 1: createUser("Developer"); break;
                case 2: createUser("Tester"); break;
                case 3: listUsers(); break;
                case 4: createProject(); break;
                case 5: listProjects(); break;
                case 6: searchProject(); break;
                case 7: assignBug(); break;
                case 8: viewAuditLog(); break;
                case 0: System.out.println("Logged out."); break;
                default: System.out.println("Invalid choice.");
            }
        }
    }
              
          // ===== Account management =====

    // إنشاء Developer أو Tester، مع رفض الـ ID أو الـ username المكرر
    private void createUser(String role) {
        int id;
        try {
            System.out.print("User ID: ");
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("ID must be a number.");
            return;
        }

        // 0 معناها "مفيش developer" في BugReport، فمينفعش ID يكون صفر أو سالب
        if (id <= 0) {
            System.out.println("ID must be a positive number.");
            return;
        }

         

          
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();



               // الحاجات الأساسية مينفعش تبقى فاضية
            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            System.out.println("Name, username and password cannot be empty.");
            return;
            }

            if (!email.isEmpty() && !email.contains("@")) {
           System.out.println("Invalid email.");
            return;
           }

       // رفض التكرار: بنلف على كل اليوزرز الموجودين
        for (User u : users) {
            if (u.getUserId() == id) {
                System.out.println("This ID already exists.");
                return;
            }
            if (u.getUsername().equals(username)) {
                System.out.println("This username already exists.");
                return;
            }
        }

         // بنعمل الـ object حسب النوع (Developer و Tester من شغل Member 2)
        User newUser;
        if (role.equals("Developer")) {
            newUser = new Developer(id, name, email, username, password);
        } else {
            newUser = new Tester(id, name, email, username, password);
        }

        users.add(newUser);
        log("Created " + role + " '" + username + "'");
        System.out.println(role + " created successfully."); //: بيسجل العملية في الـ Audit Log، يعني يكتب إن الأدمن عمل Developer أو Tester
    }

      // عرض كل اليوزرز (من غير الباسورد)
    private void listUsers() { //(users.isEmpty()) لو مفيش يوزرز، يقول كده ويخرج
        if (users.isEmpty()) {
            System.out.println("No users yet.");
            return;
        }
        System.out.println("\nID | Name | Username | Role");
        for (User u : users) {
            System.out.println(u.getUserId() + " | " + u.getName() + " | "
             + u.getUsername() + " | " + u.getRole());
        }
    }

    // ===== Project management ===== //member 3 

    // إنشاء مشروع: الـ ID بيتولّد تلقائي من ProjectManager
        private void createProject() {
        System.out.print("Project name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Project name cannot be empty.");
            return;
        }

        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        try {
            Project p = projectManager.createProject(name, description);
            log("Created project '" + p.getName() + "' (ID " + p.getProjectId() + ")");
            System.out.println("Project created: " + p);
        } catch (IllegalArgumentException e) {
            System.out.println("Cannot create project: " + e.getMessage());
        }
    }

    private void listProjects() {
        ArrayList<Project> all = projectManager.getAllProjects();
        if (all.isEmpty()) {
            System.out.println("No projects yet.");
            return;
        }
        System.out.println("\n--- Projects ---");
        for (Project p : all) {
            System.out.println(p);
        }
    }

    // بحث بالـ ID أو بالاسم
    private void searchProject() {
        System.out.println("1. Search by ID");
        System.out.println("2. Search by name");
        System.out.print("Choice: ");
        String option = scanner.nextLine().trim();

        if (option.equals("1")) {
            System.out.print("Project ID: ");
            try {
                int id = Integer.parseInt(scanner.nextLine().trim());
                Project p = projectManager.findById(id);
                if (p == null) {
                    System.out.println("No project with ID " + id + ".");
                } else {
                    System.out.println(p);
                }
            } catch (NumberFormatException e) {
                System.out.println("ID must be a number.");
            }
        } else if (option.equals("2")) {
            System.out.print("Name (or part of it): ");
            String text = scanner.nextLine().trim();
            if (text.isEmpty()) {
                System.out.println("Please enter a name.");
                return;
            }
            ArrayList<Project> found = projectManager.searchByName(text);
            if (found.isEmpty()) {
                System.out.println("No projects match '" + text + "'.");
            } else {
                for (Project p : found) {
                    System.out.println(p);
                }
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    // ===== Assign bug =====
    // placeholder لحد ما BugManager (Member 4) يجهز
    private void assignBug() {
        System.out.println("Coming soon: BugManager (Member 4)");
    }

    // Audit log (Bonus)  
    // كل مرة الأدمن يعمل حاجة مهمة (يعمل يوزر، مشروع، يعيّن bug)، بنعمل object من AuditLog

    // عرض سجل العمليات
    private void viewAuditLog() {
        if (auditLogs.isEmpty()) {
            System.out.println("Audit log is empty.");
            return;
        }
        System.out.println("\n--- Audit Log ---");
        for (AuditLog a : auditLogs) {
            System.out.println(a);
        }
    }

    // بتسجل عملية جديدة باسم الأدمن الحالي
    private void log(String action) {
        auditLogs.add(new AuditLog(getUsername(), action));
    }
}
