import java.util.ArrayList;
import java.util.List;

public class Owner extends Person{
    private static final long serialVersionUID = 1L;

    private String address;
    private final List<Pet> pets = new ArrayList<>();

    public Owner(String name, String email, int id, String address) throws InvalidValueException {
        super(name, email, id);
        this.address = address;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public List<Pet> getPets() { return pets; }

    public void addPet(Pet pet) {
        if (!pets.contains(pet)) pets.add(pet);
    }

    public void removePet(Pet pet) {
        pets.remove(pet);
    }

    @Override
    public String toString() {
        return "Owner " + super.toString() + ", " + address + ", pets: " + pets.size();
    }
}
