public class Cat extends Pet{
    private static final long serialVersionUID = 1L;

    private boolean indoor;

    public Cat(int id, String name, int age, int weight, Owner owner, boolean indoor) throws InvalidValueException {
        super(id, name, age, weight, owner);
        this.indoor = indoor;
    }

    public boolean isIndoor() { return indoor; }
    public void setIndoor(boolean indoor) { this.indoor = indoor; }

    @Override
    public String getSpecies() { return "Cat"; }

    @Override
    public String toString() {
        return super.toString() + (indoor ? ", indoor" : ", outdoor");
    }
}
