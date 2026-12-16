import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

// view: builds the window only
public class ClinicView extends JFrame {
    static final String REGISTER_OWNER = "Register owner";
    static final String ADD_VET = "Add veterinarian";
    static final String REGISTER_PET = "Register pet";
    static final String SCHEDULE = "Schedule appointment";
    static final String DIAGNOSE = "Diagnose appointment";
    static final String CANCEL = "Cancel appointment";
    static final String REMOVE_VET = "Remove veterinarian";
    static final String REMOVE_OWNER = "Remove owner";
    static final String REMOVE_PET = "Remove pet";
    static final String BILL = "Owner's bill";

    private final JComboBox<String> actionBox = new JComboBox<>(new String[] {
            REGISTER_OWNER, ADD_VET, REGISTER_PET, SCHEDULE, DIAGNOSE, CANCEL, REMOVE_VET, REMOVE_OWNER, REMOVE_PET, BILL});
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    // register owner
    final JTextField ownerId = new JTextField(10), ownerName = new JTextField(10),
            ownerEmail = new JTextField(10), ownerAddress = new JTextField(10);
    // add veterinarian
    final JTextField vetId = new JTextField(10), vetName = new JTextField(10),
            vetEmail = new JTextField(10), vetSpecialization = new JTextField(10);
    // register pet
    final JTextField petOwnerId = new JTextField(10), petId = new JTextField(10), petName = new JTextField(10),
            petAge = new JTextField(10), petWeight = new JTextField(10), petBreed = new JTextField(10);
    final JComboBox<String> petType = new JComboBox<>(new String[] {"Cat", "Dog"});
    final JCheckBox petIndoor = new JCheckBox("Indoor (cats)");
    // schedule appointment
    final JTextField apId = new JTextField(10), apDate = new JTextField(10), apDuration = new JTextField(10),
            apPetId = new JTextField(10), apVetId = new JTextField(10);
    // diagnose appointment
    final JTextField diagApId = new JTextField(10), diagProblem = new JTextField(10), diagSeverity = new JTextField(10),
            diagTreatment = new JTextField(10), diagMedication = new JTextField(10), diagCost = new JTextField(10);
    // cancel appointment / remove vet / remove owner / remove pet / bill
    final JTextField cancelApId = new JTextField(10), removeVetId = new JTextField(10),
            removeOwnerId = new JTextField(10), removePetId = new JTextField(10), billOwnerId = new JTextField(10);

    private final JButton submitBtn = new JButton("Submit");
    private final JButton ownersBtn = new JButton("Owners");
    private final JButton vetsBtn = new JButton("Vets");
    private final JButton petsBtn = new JButton("Pets");
    private final JButton appointmentsBtn = new JButton("Appointments");
    private final JTextArea output = new JTextArea(14, 90);

    ClinicView(String clinicName) {
        cards.add(form("Id", ownerId, "Name", ownerName, "Email", ownerEmail, "Address", ownerAddress), REGISTER_OWNER);
        cards.add(form("Id", vetId, "Name", vetName, "Email", vetEmail, "Specialization", vetSpecialization), ADD_VET);
        JPanel petForm = form("Owner id", petOwnerId, "Pet id", petId, "Name", petName,
                "Age (years)", petAge, "Weight (kg)", petWeight, "Breed (dogs)", petBreed);
        petForm.add(new JLabel("Type"));
        petForm.add(petType);
        petForm.add(new JLabel(""));
        petForm.add(petIndoor);
        cards.add(petForm, REGISTER_PET);
        cards.add(form("Appointment id", apId, "Date (yyyy-MM-dd HH:mm)", apDate, "Duration (minutes)", apDuration,
                "Pet id", apPetId, "Vet id", apVetId), SCHEDULE);
        cards.add(form("Appointment id", diagApId, "Problem", diagProblem, "Severity (1-5)", diagSeverity,
                "Treatment", diagTreatment, "Medication", diagMedication, "Cost (RON)", diagCost), DIAGNOSE);
        cards.add(form("Appointment id", cancelApId), CANCEL);
        cards.add(form("Vet id", removeVetId), REMOVE_VET);
        cards.add(form("Owner id", removeOwnerId), REMOVE_OWNER);
        cards.add(form("Pet id", removePetId), REMOVE_PET);
        cards.add(form("Owner id", billOwnerId), BILL);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Action:"));
        top.add(actionBox);

        JPanel submitRow = new JPanel(new FlowLayout());
        submitRow.add(submitBtn);

        JPanel formArea = new JPanel(new BorderLayout());
        formArea.add(top, BorderLayout.PAGE_START);
        formArea.add(cards, BorderLayout.CENTER);
        formArea.add(submitRow, BorderLayout.PAGE_END);

        JPanel listButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        listButtons.add(new JLabel("Show:"));
        listButtons.add(ownersBtn);
        listButtons.add(vetsBtn);
        listButtons.add(petsBtn);
        listButtons.add(appointmentsBtn);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel listArea = new JPanel(new BorderLayout());
        listArea.add(listButtons, BorderLayout.PAGE_START);
        listArea.add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.add(formArea, BorderLayout.PAGE_START);
        content.add(listArea, BorderLayout.CENTER);

        this.setContentPane(content);
        this.pack();
        this.setTitle(clinicName);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Builds a two-column grid: label, field, label, field, ...
    private static JPanel form(Object... labelsAndFields) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            panel.add(new JLabel((String) labelsAndFields[i]));
            panel.add((JComponent) labelsAndFields[i + 1]);
        }
        return panel;
    }

    String getSelectedAction() { return (String) actionBox.getSelectedItem(); }
    void showForm(String action) { cardLayout.show(cards, action); }
    void setOutput(String text) { output.setText(text); }
    void showError(String message) { JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE); }

    void addActionChangeListener(ActionListener l) { actionBox.addActionListener(l); }
    void addSubmitListener(ActionListener l) { submitBtn.addActionListener(l); }
    void addOwnersListener(ActionListener l) { ownersBtn.addActionListener(l); }
    void addVetsListener(ActionListener l) { vetsBtn.addActionListener(l); }
    void addPetsListener(ActionListener l) { petsBtn.addActionListener(l); }
    void addAppointmentsListener(ActionListener l) { appointmentsBtn.addActionListener(l); }
}