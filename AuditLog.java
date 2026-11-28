import java.time.LocalDateTime; // class time /date /
import java.time.format.DateTimeFormatter; //Setting the date.

//  who, action, timestamp.
public class AuditLog {

    private String who;
    private String action;
    private String timestamp;

    // الـ constructor ده بيحط الوقت الحالي تلقائي
    public AuditLog(String who, String action) {
        this.who = who;
        this.action = action;
        this.timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    } //Overloading

    // الـ constructor ده يستخدمه الـ FileManager وهو بيقرأ من audit.txt
    public AuditLog(String who, String action, String timestamp) { //لو استخدمنا الـ constructor الأول، كل السجلات القديمة كانت هتاخد وقت النهارده وده غلط
        this.who = who;
        this.action = action;
        this.timestamp = timestamp;
    }

    public String getWho() { return who; }
    public String getAction() { return action; }
    public String getTimestamp() { return timestamp; }

    //toFileLine تحوّل السجل لـ سطر واحد يتكتب في audit.txt:
    public String toFileLine() {
        return who + "|" + action + "|" + timestamp;
    }

    @Override
    //toString It identifies the record when we print it to the screen. 
    public String toString() {
        return "[" + timestamp + "] " + who + " -> " + action;
    }
}
