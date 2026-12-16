public class Veterinarian extends Person{

    private String specialization;

    public Veterinarian(String name, String email, int id, String specialization) throws InvalidValueException {
        super(name, email, id);
        this.specialization = specialization;
    }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String toString() {
        return "Dr. " + super.toString() + ", " + specialization;
    }
}
