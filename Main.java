import java.util.ArrayList;

/*
 * Main is only the starting point of the program. It does NOT contain the
 * bug or project logic (the handout does not allow that). It only does 4 things:
 *   1) creates the managers and the lists
 *   2) loads the data from the files
 *   3) lets the user log in and opens the menu of his role
 *   4) saves the data before the program ends
 */
public class Main {

    public static void main(String[] args) {

        // the main objects of the system, created once and shared with everybody
        ProjectManager projectManager = new ProjectManager();
        BugManager bugManager = new BugManager(projectManager); // it also keeps the bug history
        // one list for ALL users: Admin, Developer and Tester objects together (polymorphism)
        ArrayList<User> users = new ArrayList<>();
        ArrayList<AuditLog> audit = new ArrayList<>();

        FileManager fileManager = new FileManager();

        // 1) load everything from the files (the lists and managers are filled inside loadAll)
        fileManager.loadAll(projectManager, bugManager, users, audit);
        fileManager.printWarnings(); // shows corrupt lines, if there are any

        // On the very first run users.txt is empty, so nobody could ever log in
        // and create the other users. That is why we create a default Admin.
        if (users.isEmpty()) {
            users.add(new Admin(1, "Administrator", "admin@bugtracker.com", "admin", "admin123",
                    users, audit, projectManager));
            System.out.println("First run: default admin created (username: admin, password: admin123)");
        }

        // The users were created by UserFileHandler (or just now), so they don't know the
        // BugManager yet. We give it to every user that needs it.
        connectUsers(users, bugManager);

        AuthService authService = new AuthService(users);

        // 2) main loop: login -> role menu -> back to this menu
        boolean running = true;
        while (running) {
            System.out.println("\n=== Bug Tracking System ===");
            System.out.println("1. Login");
            System.out.println("2. Exit");
            int choice = InputHelper.readInRange("Enter your choice: ", 1, 2);

            if (choice == 1) {
                User currentUser = login(authService);
                if (currentUser != null) {
                    // Polymorphism: currentUser can be an Admin, a Developer or a Tester.
                    // Java runs the showMenu() of the REAL object, so we don't need any if/else on the role.
                    currentUser.showMenu();

                    // the user logged out: save now, so the data is safe even if the program is closed badly later
                    save(fileManager, projectManager, bugManager, users, audit);
                }
            } else {
                running = false;
            }
        }

        // 3) save before leaving
        save(fileManager, projectManager, bugManager, users, audit);
        System.out.println("Goodbye!");
    }

    // Gives the BugManager to every Admin, Developer and Tester (their menus work on the bugs).
    // New users created later by the Admin get it inside Admin.createUser().
    private static void connectUsers(ArrayList<User> users, BugManager bugManager) {
        for (User u : users) {
            if (u instanceof Admin) {
                ((Admin) u).setCabinet(bugManager);
            } else if (u instanceof Developer) {
                ((Developer) u).setCabinet(bugManager);
            } else if (u instanceof Tester) {
                ((Tester) u).setCabinet(bugManager);
            }
        }
    }

    // Asks for username and password, the user has 3 tries.
    // Returns the logged in user, or null if all the tries failed.
    // (the checking itself is done by AuthService, not here)
    private static User login(AuthService authService) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = InputHelper.readString("Username: ");
            String password = InputHelper.readString("Password: ");

            User user = authService.login(username, password);
            if (user != null) {
                System.out.println("Welcome, " + user.getName() + "!");
                return user;
            }
            System.out.println("Wrong username or password (" + attempt + "/3).");
        }
        System.out.println("Too many failed attempts.");
        return null;
    }

    // saveAll returns false if a file failed, so we can warn the user
    private static void save(FileManager fileManager, ProjectManager projectManager,
                             BugManager bugManager, ArrayList<User> users,
                             ArrayList<AuditLog> audit) {
        if (fileManager.saveAll(projectManager, bugManager, users, audit)) {
            System.out.println("Data saved.");
        } else {
            System.out.println("Warning: some data could not be saved!");
        }
    }
}