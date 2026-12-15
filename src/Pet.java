import java.io.Serializable;

public abstract class Pet implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private int age;
    private int weight;
    private Owner owner;

    public Pet(int id, String name, int age, int weight, Owner owner) throws InvalidValueException {
        InvalidValueException.checkPositive("Pet id", id);
        this.id = id;
        this.name = name;
        this.owner = owner;
        setAge(age);
        setWeight(weight);
    }

    public abstract String getSpecies();

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) throws InvalidValueException {
        InvalidValueException.checkRange("Age", age, 0, 50);
        this.age = age;
    }
    public int getWeight() { return weight; }
    public void setWeight(int weight) throws InvalidValueException {
        InvalidValueException.checkPositive("Weight", weight);
        this.weight = weight;
    }
    public Owner getOwner() { return owner; }

    @Override
    public String toString() {
        return getSpecies() + " #" + id + " " + name + ", " + age + " y, " + weight + " kg, owner: " + owner.getName();
    }
}
