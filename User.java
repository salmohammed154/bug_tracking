
//abstract class : عشان User فكرة عامة مش شخص حقيقي.

public abstract class User {

    // Encapsulation  كلها private عشان محدش من بره الكلاس يغيرها مباشرة
    private int userId;
    private String name;
    private String email;
    private String username;
    private String password;

    //constructor 

    public User(int userId, String name, String email, String username, String password) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.username = username;
        this.password = password;
    }
 
    // Getters read
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    // بترجّع نوع اليوزر (Admin / Developer / Tester) - FileManager هيستخدمها عند الحفظ
   public String getRole() {return getClass().getSimpleName();}

    // Setters writen
    public void setUserId(int userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
 
    //abstract method ده زي اعلان بس والتنفيذ على child  و عشان نتأكد ان كل واحد كتب  الmenue 
    public abstract void showMenu();
}




