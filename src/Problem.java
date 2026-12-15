import java.io.Serializable;

public class Problem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private int severity; //1: mild ... 5: critical

    public Problem(int id, String name, int severity) throws InvalidValueException {
        InvalidValueException.checkPositive("Problem id", id);
        InvalidValueException.checkRange("Severity", severity, 1, 5);
        this.id = id;
        this.name = name;
        this.severity = severity;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getSeverity() { return severity; }

    @Override
    public String toString() {
        return name + " (severity " + severity + ")";
    }
}
