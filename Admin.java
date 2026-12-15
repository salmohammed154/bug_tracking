import java.util.ArrayList;


// extends بيرث من ال  user لانه نوع من انواعه 
public class Admin extends User{

// private عشان (Encapsulation)
private ArrayList<User> users;
private ArrayList<AuditLog> auditLogs; //auditLogs:  الفايدة إنها بتخزن كل العمليات اللي حصلت في مكان واحد، عشان نقدر نرجعلها ونعرضها ونحفظها بعدين. 
private ProjectManager projectManager; // من شغل Member 3 - بيدير المشاريع
private BugManager bugManager; // بيدير الـ bugs، بيتحط من Main بعد التحميل (زي setCabinet في Tester)
private ReportService reportService = new ReportService(); // بتطبع التقارير

//Constructor 
    public Admin(int userId, String name, String email, String username, String password,
    ArrayList<User> users, ArrayList<AuditLog> auditLogs, ProjectManager projectManager) {
    super(userId, name, email, username, password);
    this.users = users;
    this.projectManager = projectManager;
    this.auditLogs = auditLogs; // بنخزن القايمة المشتركة اللي جت من Main.
}

    // Main بيستدعيها لكل أدمن عشان يقدر يشتغل على الـ bugs
    public void setCabinet(BugManager bugManager) {
        this.bugManager = bugManager;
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
            System.out.println("9. List / Filter Bugs");
            System.out.println("10. Project Bug Summary");
            System.out.println("11. Developer Workload Report");
            System.out.println("12. View Bug History");
            System.out.println("0. Logout");
            System.out.print("Choice: ");


             // لو دخل حروف بدل رقم، نرفض ونعرض القايمة تاني
            try {
                // بنقرا من InputHelper بدل Scanner خاص بالأدمن، لأن أكتر من Scanner على System.in ممكن يضيّع الإدخال
                choice = Integer.parseInt(InputHelper.readLine().trim()); 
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
                case 9: filterBugs(); break;
                case 10: showProjectSummary(); break;
                case 11: showDeveloperWorkload(); break;
                case 12: viewBugHistory(); break;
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
            id = Integer.parseInt(InputHelper.readLine().trim());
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
        String name = InputHelper.readLine().trim();
        System.out.print("Email: ");
        String email = InputHelper.readLine().trim();
        System.out.print("Username: ");
        String username = InputHelper.readLine().trim();
        System.out.print("Password: ");
        String password = InputHelper.readLine().trim();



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
         // وبنديله الـ BugManager عشان قايمته تشتغل من أول ما يتعمل
        User newUser;
        if (role.equals("Developer")) {
            Developer developer = new Developer(id, name, email, username, password);
            developer.setCabinet(bugManager);
            newUser = developer;
        } else {
            Tester tester = new Tester(id, name, email, username, password);
            tester.setCabinet(bugManager);
            newUser = tester;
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
        String name = InputHelper.readLine().trim();

        if (name.isEmpty()) {
            System.out.println("Project name cannot be empty.");
            return;
        }

        System.out.print("Description (optional): ");
        String description = InputHelper.readLine().trim();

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
        String option = InputHelper.readLine().trim();

        if (option.equals("1")) {
            System.out.print("Project ID: ");
            try {
                int id = Integer.parseInt(InputHelper.readLine().trim());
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
            String text = InputHelper.readLine().trim();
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
    // الأدمن بيدّي bug لـ Developer. الأدمن مش بيغيّر الحالة بنفسه:
    // BugManager.assignBug هي اللي بتتأكد من الصلاحيات والقواعد وبتسجل الـ history
    private void assignBug() {
        // بنعرض بس الـ bugs اللي لسه ينفع تتعيّن (لسه محدش اتعيّنت له)
        ArrayList<BugReport> available = new ArrayList<>();
        for (BugReport b : bugManager.getAllBugs()) {
            if (b.getAssignedDeveloperId() == 0) {
                available.add(b);
            }
        }
        if (available.isEmpty()) {
            System.out.println("There are no bugs waiting for a developer.");
            return;
        }
        System.out.println("\n--- Bugs without a developer ---");
        for (BugReport b : available) {
            System.out.println(b);
        }

        int bugId = InputHelper.readInt("Bug ID: ");
        if (bugManager.findById(bugId) == null) {
            System.out.println("No bug with ID " + bugId + ".");
            return;
        }

        if (!printDevelopers()) {
            return;
        }
        int developerId = InputHelper.readInt("Developer ID: ");
        User developer = findDeveloper(developerId);
        if (developer == null) {
            System.out.println("No developer with ID " + developerId + ".");
            return;
        }

        if (bugManager.assignBug(bugId, developer, this)) {
            log("Assigned bug " + bugId + " to developer '" + developer.getUsername() + "'");
            System.out.println("Bug " + bugId + " assigned to " + developer.getName() + ".");
        } else {
            System.out.println("The bug could not be assigned.");
        }
    }

    // بتعرض الـ Developers بس (instanceof لأن القايمة فيها Admin و Developer و Tester مع بعض)
    // وبترجع false لو مفيش ولا Developer
    private boolean printDevelopers() {
        boolean found = false;
        System.out.println("\n--- Developers ---");
        for (User u : users) {
            if (u instanceof Developer) {
                System.out.println(u.getUserId() + " | " + u.getName());
                found = true;
            }
        }
        if (!found) {
            System.out.println("There are no developers yet. Create one first.");
        }
        return found;
    }

    // بتدوّر على Developer بالـ ID، وبترجع null لو مش موجود أو لو الـ ID بتاع Tester/Admin
    private User findDeveloper(int id) {
        for (User u : users) {
            if (u instanceof Developer && u.getUserId() == id) {
                return u;
            }
        }
        return null;
    }

    // ===== Bugs: filter + reports =====

    // عرض / فلترة الـ bugs. أي فلتر بنسيبه 0 معناه "أي حاجة"، فنقدر نفلتر بالمشروع
    // أو بالحالة أو بالـ severity أو بأي تركيبة منهم (BugFilter.filterCombined بتعمل ده)
    private void filterBugs() {
        System.out.println("Leave a filter as 0 to ignore it.");
        int projectId = InputHelper.readInt("Project ID (0 = any): ");
        if (projectId > 0 && !projectManager.exists(projectId)) {
            System.out.println("No project with ID " + projectId + ".");
            return;
        }
        BugStatus status = askStatus();
        Severity severity = askSeverity();

        ArrayList<BugReport> result =
                BugFilter.filterCombined(bugManager.getAllBugs(), projectId, status, severity);
        if (result.isEmpty()) {
            System.out.println("No bugs match.");
            return;
        }
        System.out.println("\n--- Bugs (" + result.size() + ") ---");
        for (BugReport b : result) {
            System.out.println(b);
        }
    }

    // بتطلب حالة من القايمة، وبترجع null لو اختار 0 (أي حالة)
    private BugStatus askStatus() {
        BugStatus[] all = BugStatus.values();
        System.out.println("Status: 0. Any");
        for (int i = 0; i < all.length; i++) {
            System.out.println((i + 1) + ". " + all[i]);
        }
        int choice = InputHelper.readInRange("Status choice: ", 0, all.length);
        return choice == 0 ? null : all[choice - 1];
    }

    // نفس الفكرة للـ severity
    private Severity askSeverity() {
        Severity[] all = Severity.values();
        System.out.println("Severity: 0. Any");
        for (int i = 0; i < all.length; i++) {
            System.out.println((i + 1) + ". " + all[i]);
        }
        int choice = InputHelper.readInRange("Severity choice: ", 0, all.length);
        return choice == 0 ? null : all[choice - 1];
    }

    // التقرير الأول المطلوب: ملخص الـ bugs لمشروع
    private void showProjectSummary() {
        int projectId = InputHelper.readInt("Project ID: ");
        if (!projectManager.exists(projectId)) {
            System.out.println("No project with ID " + projectId + ".");
            return;
        }
        reportService.printProjectBugSummary(bugManager, projectId);
    }

    // التقرير التاني: الـ bugs المعيّنة لـ Developer معيّن
    private void showDeveloperWorkload() {
        if (!printDevelopers()) {
            return;
        }
        int developerId = InputHelper.readInt("Developer ID: ");
        User developer = findDeveloper(developerId);
        if (developer == null) {
            System.out.println("No developer with ID " + developerId + ".");
            return;
        }
        reportService.printDeveloperWorkloadReport(bugManager, (Developer) developer);
    }

    // عرض تاريخ bug (تغييرات الحالة والتعليقات)
    private void viewBugHistory() {
        int bugId = InputHelper.readInt("Bug ID: ");
        if (bugManager.findById(bugId) == null) {
            System.out.println("No bug with ID " + bugId + ".");
            return;
        }
        ArrayList<BugHistory> entries = bugManager.getHistoryForBug(bugId);
        if (entries.isEmpty()) {
            System.out.println("No history for this bug yet.");
            return;
        }
        System.out.println("\n--- History of bug " + bugId + " ---");
        for (BugHistory h : entries) {
            System.out.println(h);
        }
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