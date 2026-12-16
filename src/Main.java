import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;
import javax.swing.JOptionPane;

public class Main {
    static final String SETTINGS_FILE = "db.properties";

    public static void main(String[] args) {
        try {
            Clinic clinic = new DatabaseClinic("Vet Clinic", readSettings());
            ClinicView view = new ClinicView(clinic.getName());
            new ClinicController(clinic, view);
            view.setVisible(true);
        } catch (IOException | DatabaseException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // url, user and password of the database
    private static Properties readSettings() throws IOException {
        Properties settings = new Properties();
        try (FileReader in = new FileReader(SETTINGS_FILE)) {
            settings.load(in);
        }
        return settings;
    }
}