import java.util.List;
import java.io.IOException;

public interface Clinic {
    void save(String fileName) throws IOException;

    String getName();

    Owner registerOwner(String name, String email, int id, String address) throws IdException, InvalidValueException;

    void removeOwner(int id) throws IdException;

    void addVeterinarian(Veterinarian vet) throws IdException;
    void removeVeterinarian(int id) throws IdException;
    void registerPet(Pet pet) throws IdException;

    void removePet(int id) throws IdException;

    void scheduleAppointment(int id, String date, int duration, int petId, int vetId)
            throws IdException, InvalidValueException;
    void cancelAppointment(int id) throws IdException;
    void diagnose(int appointmentId, Problem problem, Treatment treatment) throws IdException;

    void sortAppointments();

    Owner findOwner(int id);
    Veterinarian findVeterinarian(int id);
    Pet findPet(int id);
    Appointment findAppointment(int id);

    List<Owner> getOwners();
    List<Veterinarian> getVeterinarians();
    List<Pet> getPets();
    List<Appointment> getAppointments();
    List<Appointment> getAppointmentsOf(Pet pet);
    int totalCostFor(Owner owner);
}