import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JTextField;
import java.io.IOException;

// controller: reads the view's fields, calls the clinic, shows the result or the error
public class ClinicController {
    private final Clinic clinic;
    private final ClinicView view;
    private final String dataFile;

    ClinicController(Clinic clinic, ClinicView view, String dataFile) {
        this.clinic = clinic;
        this.view = view;
        this.dataFile = dataFile;

        view.addActionChangeListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showForm(view.getSelectedAction());
            }
        });
        view.addSubmitListener(new SubmitListener());
        view.addOwnersListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { view.setOutput(listText(clinic.getOwners())); }
        });
        view.addVetsListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { view.setOutput(listText(clinic.getVeterinarians())); }
        });
        view.addPetsListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { view.setOutput(listText(clinic.getPets())); }
        });
        view.addAppointmentsListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { view.setOutput(listText(clinic.getAppointments())); }
        });
    }

    class SubmitListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                view.setOutput(submit(view.getSelectedAction()));
            } catch (IdException | InvalidValueException ex) {
                view.showError(ex.getMessage());
                return;
            }
            //save after every successful change
            try {
                clinic.save(dataFile);
            } catch (IOException ex) {
                view.showError("The change was made, but could not be saved: " + ex.getMessage());
            }
        }
    }

    // runs the selected action and returns the text to show.
    private String submit(String action) throws IdException, InvalidValueException {
        switch (action) {
            case ClinicView.REGISTER_OWNER:
                clinic.registerOwner(text(view.ownerName), text(view.ownerEmail),
                        number(view.ownerId, "Id"), text(view.ownerAddress));
                return "Owner registered.\n\n" + listText(clinic.getOwners());
            case ClinicView.ADD_VET:
                clinic.addVeterinarian(new Veterinarian(text(view.vetName), text(view.vetEmail),
                        number(view.vetId, "Id"), text(view.vetSpecialization)));
                return "Veterinarian added.\n\n" + listText(clinic.getVeterinarians());
            case ClinicView.REGISTER_PET:
                return registerPet();
            case ClinicView.SCHEDULE:
                clinic.scheduleAppointment(number(view.apId, "Appointment id"), text(view.apDate),
                        number(view.apDuration, "Duration"), number(view.apPetId, "Pet id"),
                        number(view.apVetId, "Vet id"));
                return "Appointment scheduled and ordered.\n\n" + listText(clinic.getAppointments());
            case ClinicView.DIAGNOSE:
                return diagnose();
            case ClinicView.CANCEL:
                clinic.cancelAppointment(number(view.cancelApId, "Appointment id"));
                return "Appointment canceled.\n\n" + listText(clinic.getAppointments());
            case ClinicView.REMOVE_VET:
                clinic.removeVeterinarian(number(view.removeVetId, "Vet id"));
                return "Veterinarian removed.\n\n" + listText(clinic.getVeterinarians());
            case ClinicView.REMOVE_OWNER:
                clinic.removeOwner(number(view.removeOwnerId, "Owner id"));
                return "Owner removed.\n\n" + listText(clinic.getOwners());
            case ClinicView.REMOVE_PET:
                clinic.removePet(number(view.removePetId, "Pet id"));
                return "Pet removed.\n\n" + listText(clinic.getPets());
            case ClinicView.BILL:
                return bill();
            default:
                return "";
        }
    }

    private String registerPet() throws IdException, InvalidValueException {
        int ownerId = number(view.petOwnerId, "Owner id");
        Owner owner = clinic.findOwner(ownerId);
        if (owner == null) throw new IdException("No owner with id " + ownerId + ".");
        int id = number(view.petId, "Pet id");
        int age = number(view.petAge, "Age");
        int weight = number(view.petWeight, "Weight");
        Pet pet = view.petType.getSelectedItem().equals("Cat")
                ? new Cat(id, text(view.petName), age, weight, owner, view.petIndoor.isSelected())
                : new Dog(id, text(view.petName), age, weight, owner, text(view.petBreed));
        clinic.registerPet(pet);
        return pet.getSpecies() + " registered.\n\n" + listText(clinic.getPets());
    }

    private String diagnose() throws IdException, InvalidValueException {
        int id = number(view.diagApId, "Appointment id");
        if (clinic.findAppointment(id) == null) throw new IdException("No appointment with id " + id + ".");
        // Problem and treatment reuse the appointment id: one diagnosis per appointment.
        Problem problem = new Problem(id, text(view.diagProblem), number(view.diagSeverity, "Severity"));
        Treatment treatment = new Treatment(id, text(view.diagTreatment), text(view.diagMedication),
                number(view.diagCost, "Cost"));
        clinic.diagnose(id, problem, treatment);
        return "Diagnosis saved.\n\n" + listText(clinic.getAppointments());
    }

    private String bill() throws IdException, InvalidValueException {
        int ownerId = number(view.billOwnerId, "Owner id");
        Owner owner = clinic.findOwner(ownerId);
        if (owner == null) throw new IdException("No owner with id " + ownerId + ".");
        StringBuilder sb = new StringBuilder();
        for (Pet p : owner.getPets())
            for (Appointment a : clinic.getAppointmentsOf(p))
                sb.append(a).append('\n');
        return sb + "\n" + owner.getName() + " owes " + clinic.totalCostFor(owner) + " RON.";
    }

    private static String text(JTextField field) {
        return field.getText().trim();
    }

    // turns letters typed in a number field into the custom exception, so the user sees which field is wrong.
    private static int number(JTextField field, String name) throws InvalidValueException {
        try {
            return Integer.parseInt(text(field));
        } catch (NumberFormatException e) {
            throw new InvalidValueException(name + " must be a whole number.");
        }
    }

    private static String listText(List<?> items) {
        if (items.isEmpty()) return "(none)";
        StringBuilder sb = new StringBuilder();
        for (Object item : items) sb.append(item).append('\n');
        return sb.toString();
    }
}