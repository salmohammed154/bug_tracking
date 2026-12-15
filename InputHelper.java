import java.util.Scanner;
public class InputHelper{  // we use this class to validate the inputs to perevent any unexpected behavior
   private static final  Scanner input = new Scanner(System.in);// static here to make all methods use the same object without the need to createe new one everywhere,,on class lvl
   private  InputHelper () {
    }
  

   public static int readInt(String message) { 
    while (true) {
        System.out.print(message); // what will appear to the user 
        String text = input.nextLine().trim(); 

        if (!text.isEmpty()) {// isEmpty is method that return true if the string empty
            try {
                return Integer.parseInt(text); // a method to convert the string to a number 
            } catch (NumberFormatException e) { // if the input could not be converted to a number or if it was empty 
                    System.out.println("invalid number, try again.");

            }
        }
    }
}

   public static String readString(String massage){
    while (true){
        System.out.print(massage);
        String text =input.nextLine().trim();
        if (!text.isEmpty()) {
            return text;
        }
        System.out.println("input cannot be empty, try again.");
    }
    }

    // Reads one line and accepts an EMPTY line (for optional fields like the description).
    // The Admin menu uses it instead of its own Scanner: two Scanners on System.in can
    // swallow each other's input, so the whole program must read through this one Scanner.
    public static String readLine() {
        return input.nextLine();
    }

    public static int readInRange(String message, int min, int max) {
        while (true) {
            int value = readInt(message);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }
    public static boolean readYesNo(String message) {
        while (true) {
            System.out.print(message + " (y/n): ");
            String answer = input.nextLine().trim().toLowerCase();

            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("please enter 'y' or 'n'.");
        }
    }

}