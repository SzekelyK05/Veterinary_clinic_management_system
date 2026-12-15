public class Dog extends Pet{
    private static final long serialVersionUID = 1L;

    private String breed;

    public Dog(int id, String name, int age, int weight, Owner owner, String breed) throws InvalidValueException {
        super(id, name, age, weight, owner);
        this.breed = breed;
    }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    @Override
    public String getSpecies() { return "Dog"; }

    @Override
    public String toString() {
        return super.toString() + ", " + breed;
    }
}
