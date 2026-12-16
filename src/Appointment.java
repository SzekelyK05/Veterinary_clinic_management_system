import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Appointment {

    private final int id;
    private String date;
    private int duration; //in minutes
    private Pet pet;
    private Veterinarian veterinarian;
    private Problem problem;
    private Treatment treatment;

    // STRICT refuses dates that do not exist, like February 30
    static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);

    public Appointment(int id, String date, int duration, Pet pet, Veterinarian veterinarian) throws InvalidValueException {
        InvalidValueException.checkPositive("Appointment id", id);
        InvalidValueException.checkRange("Duration", duration, 1, 480);
        InvalidValueException.checkDate("Date", date);
        this.id = id;
        this.date = date;
        this.duration = duration;
        this.pet = pet;
        this.veterinarian = veterinarian;
    }

    public void diagnose(Problem problem, Treatment treatment) {
        this.problem = problem;
        this.treatment = treatment;
    }

    public int getId() { return id; }
    public String getDate() { return date; }
    public int getDuration() { return duration; }
    public Pet getPet() { return pet; }
    public Owner getOwner() { return pet.getOwner(); }
    public Veterinarian getVeterinarian() { return veterinarian; }
    public Problem getProblem() { return problem; }
    public Treatment getTreatment() { return treatment; }
    public boolean isDiagnosed() { return problem != null; }

    @Override
    public String toString() {
        String s = (isDiagnosed() ? "COMPLETED " : "UPCOMING  ") + "Appointment #" + id + " on " + date
                + " (" + duration + " min): " + pet.getName() + " with Dr. " + veterinarian.getName();
        return isDiagnosed() ? s + " -> " + problem + ", treatment: " + treatment : s;
    }
}
