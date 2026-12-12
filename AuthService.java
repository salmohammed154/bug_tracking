import java.util.ArrayList; // use array 


    // مسؤول عن تسجيل الدخول بس
    public class AuthService 
    {
     //Encapsulation
    private ArrayList<User> users; // الـ FileManager هو اللي بيحملها من الملف
     //Constructor
    public AuthService(ArrayList<User> users) {
        this.users = users;
    }

    // بترجع اليوزر لو البيانات صح، أو null لو غلط
    public User login(String username, String password) {
        for (User u : users) { //loop بياخد كل user ويسميه u
        if (u.getUsername().equals(username) && u.getPassword().equals(password)) { // لقيناه: نرجّعه ونخرج من الـ method
        return u;
        }
        }
        // هنرجع null
        return null;
    }
}
