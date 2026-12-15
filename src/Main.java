import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;

public class Main {
    static final String DATA_FILE = "clinic.dat";

    public static void main(String[] args) {
        Clinic clinic = loadClinic();
        ClinicView view = new ClinicView(clinic.getName());
        new ClinicController(clinic, view, DATA_FILE);
        view.setVisible(true);
    }

    // the saved clinic if there is one, otherwise a new clinic with demo data
    private static Clinic loadClinic() {
        if (new File(DATA_FILE).exists()) {
            try {
                return Veterinary.load(DATA_FILE);
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Could not read " + DATA_FILE + " (" + e.getMessage()
                        + "). Starting with demo data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        Clinic clinic = new Veterinary("Vet Clinic");
        try {
            addDemoData(clinic);
        } catch (IdException | InvalidValueException e) {
            System.out.println("Could not load demo data: " + e.getMessage());
        }
        return clinic;
    }

    private static void addDemoData(Clinic clinic) throws IdException, InvalidValueException {
        Owner ana = clinic.registerOwner("Ana Pop", "ana@mail.com", 1, "Str. Mihai Viteazu 10, Cluj");
        Owner mihai = clinic.registerOwner("Mihai Ionescu", "mihai@mail.com", 2, "Str. Horea 5, Cluj");
        clinic.addVeterinarian(new Veterinarian("Elena Rusu", "elena@clinic.com", 100, "Surgery"));
        clinic.addVeterinarian(new Veterinarian("Dan Marin", "dan@clinic.com", 101, "Dermatology"));
        clinic.registerPet(new Cat(10, "Tom", 3, 4, ana, true));
        clinic.registerPet(new Dog(11, "Rex", 5, 25, mihai, "German Shepherd"));
        clinic.scheduleAppointment(1000, "2026-12-10 10:00", 30, 10, 101);
        clinic.diagnose(1000, new Problem(1000, "Skin allergy", 2),
                new Treatment(1000, "Anti-itch therapy", "Apoquel", 150));
        clinic.sortAppointments();
    }
}