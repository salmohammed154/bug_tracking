//enum
public enum Severity {
    LOW,
    MEDIUM,
    HIGH, 
    CRITICAL;
    // Converts text to a Severity. It is used when loading bugs.txt (the file
    // stores the enum name as text) and when the user types a severity.
    // We use this instead of Severity.valueOf() because valueOf throws an
    // exception for a wrong text, and here we just return null so the caller
    // can show a message or skip the corrupt line.
    public static Severity fromString(String text) {
        if (text == null) {
            return null;
        }
        // trim removes extra spaces, toUpperCase makes "high" and "High" work like "HIGH"
        String t = text.trim().toUpperCase();
        // values() gives all the enum constants, so we compare with each name
        for (Severity s : values()) {
            if (s.name().equals(t)) {
                return s;
            }
        }
        return null; // no severity has this name
    }
}