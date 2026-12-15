import java.io.Serializable;

public class Treatment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String description;
    private String medication;
    private int cost;

    public Treatment(int id, String description, String medication, int cost) throws InvalidValueException {
        InvalidValueException.checkPositive("Treatment id", id);
        InvalidValueException.checkRange("Cost", cost, 0, Integer.MAX_VALUE);
        this.id = id;
        this.description = description;
        this.medication = medication;
        this.cost = cost;
    }

    public int getId() { return id; }
    public String getDescription() { return description; }
    public String getMedication() { return medication; }
    public int getCost() { return cost; }

    @Override
    public String toString() {
        return description + ", " + medication + ", " + cost + " RON";
    }
}
