import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.io.*;

public class Veterinary implements Clinic, Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final List<Owner> owners = new ArrayList<>();
    private final List<Veterinarian> veterinarians = new ArrayList<>();
    private final List<Pet> pets = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();

    public Veterinary(String name) {
        this.name = name;
    }

    @Override
    public Owner registerOwner(String name, String email, int id, String address)
            throws IdException, InvalidValueException {
        if (findOwner(id) != null) throw new IdException("Owner id " + id + " already exists.");
        Owner owner = new Owner(name, email, id, address);
        owners.add(owner);
        return owner;
    }

    @Override
    public void removeOwner(int id) throws IdException {
        Owner o = findOwner(id);
        if (o == null) throw new IdException("No owner with id " + id + ".");
        int nrPets = o.getPets().size();
        if (nrPets > 0)
            throw new IdException("Owner " + o.getName() + " has " + nrPets + " pets. Cannot be removed.");
        owners.remove(o);
    }

    @Override
    public void addVeterinarian(Veterinarian vet) throws IdException {
        if (findVeterinarian(vet.getId()) != null)
            throw new IdException("Veterinarian id " + vet.getId() + " already exists.");
        veterinarians.add(vet);
    }

    @Override
    public void removeVeterinarian(int id) throws IdException {
        Veterinarian vet = findVeterinarian(id);
        if (vet == null) throw new IdException("No veterinarian with id " + id + ".");
        int open = 0;
        for (Appointment a : appointments) {
            if (a.getVeterinarian() == vet && !a.isDiagnosed())
                open++;
        }
        if (open > 0)
            throw new IdException("Veterinarian " + vet.getName() + " still has " + open + " undiagnosed appointment(s).");
        veterinarians.remove(vet);
    }

    @Override
    public void registerPet(Pet pet) throws IdException {
        if (findPet(pet.getId()) != null) throw new IdException("Pet id " + pet.getId() + " already exists.");
        if (!owners.contains(pet.getOwner()))
            throw new IdException("Owner " + pet.getOwner().getName() + " is not registered.");
        pets.add(pet);
        pet.getOwner().addPet(pet);
    }

    @Override
    public void removePet(int id) throws IdException {
        Pet pet = findPet(id);
        if (pet == null) throw new IdException("No pet with id " + id + ".");
        boolean hasAppointment = false;
        for (Appointment a : appointments) {
            if (a.getPet() == pet)
                hasAppointment = true;
        }
        if (hasAppointment)
            throw new IdException("Pet " + pet.getName() + " has an appointment, cannot be removed.");
        pets.remove(pet);
        pet.getOwner().removePet(pet);
    }

    @Override
    public void scheduleAppointment(int id, String date, int duration, int petId, int vetId)
            throws IdException, InvalidValueException {
        if (findAppointment(id) != null) throw new IdException("Appointment id " + id + " already exists.");
        Pet pet = findPet(petId);
        if (pet == null) throw new IdException("No pet with id " + petId + ".");
        Veterinarian vet = findVeterinarian(vetId);
        if (vet == null) throw new IdException("No veterinarian with id " + vetId + ".");
        Appointment appointment = new Appointment(id, date, duration, pet, vet);
        appointments.add(appointment);
        sortAppointments();
    }

    @Override
    public void cancelAppointment(int id) throws IdException {
        Appointment app = findAppointment(id);
        if (app == null) throw new IdException("No appointment id " + id + ".");
        if(app.isDiagnosed())
            throw new IdException("Appoint has been already diagnosed, can't be removed!");
        appointments.remove(app);
    }

    @Override
    public void diagnose(int appointmentId, Problem problem, Treatment treatment) throws IdException {
        Appointment appointment = findAppointment(appointmentId);
        if (appointment == null) throw new IdException("No appointment with id " + appointmentId + ".");
        appointment.diagnose(problem, treatment);
        sortAppointments();
    }

    @Override
    public Owner findOwner(int id) {
        for (Owner o : owners) if (o.getId() == id) return o;
        return null;
    }

    @Override
    public Veterinarian findVeterinarian(int id) {
        for (Veterinarian v : veterinarians) if (v.getId() == id) return v;
        return null;
    }

    @Override
    public Pet findPet(int id) {
        for (Pet p : pets) if (p.getId() == id) return p;
        return null;
    }

    @Override
    public Appointment findAppointment(int id) {
        for (Appointment a : appointments) if (a.getId() == id) return a;
        return null;
    }

    @Override
    public List<Appointment> getAppointmentsOf(Pet pet) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) if (a.getPet() == pet) result.add(a);
        return result;
    }

    @Override
    public int totalCostFor(Owner owner) {
        int total = 0;
        for (Appointment a : appointments)
            if (a.getOwner() == owner && a.isDiagnosed()) total += a.getTreatment().getCost();
        return total;
    }

    @Override
    public void sortAppointments() {
        appointments.sort(new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a, Appointment b) {
                // upcoming (not diagnosed) appointments first, completed ones after; by date inside each part
                if (a.isDiagnosed() != b.isDiagnosed())
                    return a.isDiagnosed() ? 1 : -1;
                return a.getDate().compareTo(b.getDate());
            }
        });
    }

    @Override
    public String getName() { return name; }
    @Override
    public List<Owner> getOwners() { return owners; }
    @Override
    public List<Veterinarian> getVeterinarians() { return veterinarians; }
    @Override
    public List<Pet> getPets() { return pets; }
    @Override
    public List<Appointment> getAppointments() { return appointments; }

    //Serializable save
    @Override
    public void save(String fileName) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(this);
        }
    }

    //Serializable read
    public static Veterinary load(String fileName) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            return (Veterinary) in.readObject();
        }
    }
}