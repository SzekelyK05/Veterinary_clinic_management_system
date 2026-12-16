import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Properties;

// a Veterinary that also writes every change to PostgreSQL.
// The rules, searches, sorting and bills are inherited; only the changes are overridden.
public class DatabaseClinic extends Veterinary {
    private final Properties settings;

    public DatabaseClinic(String name, Properties settings) {
        super(name);
        this.settings = settings;
        try {
            loadAll();
        } catch (SQLException | InvalidValueException e) {
            throw new DatabaseException("Could not load the clinic from the database: " + e.getMessage());
        }
    }

    // ---------- changes: first the rules and lists in Veterinary, then the database ----------

    @Override
    public Owner registerOwner(String name, String email, int id, String address) throws InvalidValueException {
        try (Connection c = connect()) {
            Owner owner = super.registerOwner(name, email, id, address);
            execute(c, "INSERT INTO owner (id, name, email, address) VALUES (?, ?, ?, ?)", id, name, email, address);
            c.commit();
            return owner;
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    @Override
    public void removeOwner(int id) {
        try (Connection c = connect()) {
            super.removeOwner(id);
            execute(c, "DELETE FROM owner WHERE id = ?", id);
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    @Override
    public void addVeterinarian(Veterinarian vet) {
        try (Connection c = connect()) {
            super.addVeterinarian(vet);
            execute(c, "INSERT INTO veterinarian (id, name, email, specialization_id) VALUES (?, ?, ?, ?)",
                    vet.getId(), vet.getName(), vet.getEmail(),
                    findOrAdd(c, "specialization", vet.getSpecialization()));
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    @Override
    public void removeVeterinarian(int id) {
        try (Connection c = connect()) {
            super.removeVeterinarian(id);
            execute(c, "DELETE FROM veterinarian WHERE id = ?", id);
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    @Override
    public void registerPet(Pet pet) {
        // a cat has no breed and a dog has no indoor value: those columns stay empty
        Boolean indoor = pet instanceof Cat ? ((Cat) pet).isIndoor() : null;
        String breed = pet instanceof Dog ? ((Dog) pet).getBreed() : null;
        try (Connection c = connect()) {
            super.registerPet(pet);
            execute(c, "INSERT INTO pet (id, name, age, weight, owner_id, species, indoor, breed)"
                            + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    pet.getId(), pet.getName(), pet.getAge(), pet.getWeight(), pet.getOwner().getId(),
                    pet.getSpecies(), indoor, breed);
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    @Override
    public void removePet(int id) {
        try (Connection c = connect()) {
            super.removePet(id);
            execute(c, "DELETE FROM pet WHERE id = ?", id);
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    @Override
    public void scheduleAppointment(int id, String date, int duration, int petId, int vetId)
            throws InvalidValueException {
        try (Connection c = connect()) {
            super.scheduleAppointment(id, date, duration, petId, vetId);
            execute(c, "INSERT INTO appointment (id, date, duration, pet_id, veterinarian_id) VALUES (?, ?, ?, ?, ?)",
                    id, LocalDateTime.parse(date, Appointment.DATE_FORMAT), duration, petId, vetId);
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    @Override
    public void cancelAppointment(int id) {
        try (Connection c = connect()) {
            super.cancelAppointment(id);
            execute(c, "DELETE FROM appointment WHERE id = ?", id);
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    // several tables change here; commit() at the end makes it all or nothing
    @Override
    public void diagnose(int appointmentId, Problem problem, Treatment treatment) {
        try (Connection c = connect()) {
            super.diagnose(appointmentId, problem, treatment);
            execute(c, "INSERT INTO problem (id, name, severity) VALUES (?, ?, ?)",
                    problem.getId(), problem.getName(), problem.getSeverity());
            execute(c, "INSERT INTO treatment (id, description, cost) VALUES (?, ?, ?)",
                    treatment.getId(), treatment.getDescription(), treatment.getCost());
            // "Amoxicillin, Meloxicam" is stored as two medicines
            for (String medicine : treatment.getMedication().split(",")) {
                if (medicine.trim().isEmpty()) continue;
                execute(c, "INSERT INTO treatment_medication (treatment_id, medication_id) VALUES (?, ?)"
                        + " ON CONFLICT DO NOTHING", treatment.getId(), findOrAdd(c, "medication", medicine.trim()));
            }
            execute(c, "UPDATE appointment SET problem_id = ?, treatment_id = ? WHERE id = ?",
                    problem.getId(), treatment.getId(), appointmentId);
            c.commit();
        } catch (SQLException e) {
            throw notSaved(e);
        }
    }

    // ---------- reading ----------

    // builds a new clinic from the tables, then replaces the lists, so a failed read changes nothing
    private void loadAll() throws SQLException, InvalidValueException {
        Veterinary loaded = new Veterinary(getName());
        try (Connection c = connect()) {
            try (PreparedStatement st = c.prepareStatement("SELECT * FROM owner ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next())
                    loaded.registerOwner(rs.getString("name"), rs.getString("email"), rs.getInt("id"),
                            rs.getString("address"));
            }
            try (PreparedStatement st = c.prepareStatement(
                    "SELECT v.id, v.name, v.email, s.name AS specialization FROM veterinarian v"
                            + " JOIN specialization s ON s.id = v.specialization_id ORDER BY v.id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next())
                    loaded.addVeterinarian(new Veterinarian(rs.getString("name"), rs.getString("email"),
                            rs.getInt("id"), rs.getString("specialization")));
            }
            try (PreparedStatement st = c.prepareStatement("SELECT * FROM pet ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id"), age = rs.getInt("age"), weight = rs.getInt("weight");
                    String name = rs.getString("name");
                    Owner owner = loaded.findOwner(rs.getInt("owner_id"));
                    loaded.registerPet(rs.getString("species").equals("Cat")
                            ? new Cat(id, name, age, weight, owner, rs.getBoolean("indoor"))
                            : new Dog(id, name, age, weight, owner, rs.getString("breed")));
                }
            }
            try (PreparedStatement st = c.prepareStatement(
                    "SELECT a.*, p.name AS problem, p.severity, t.description, t.cost,"
                            + " (SELECT string_agg(m.name, ', ' ORDER BY m.name) FROM treatment_medication tm"
                            + "  JOIN medication m ON m.id = tm.medication_id WHERE tm.treatment_id = t.id) AS medication"
                            + " FROM appointment a"
                            + " LEFT JOIN problem p ON p.id = a.problem_id"
                            + " LEFT JOIN treatment t ON t.id = a.treatment_id ORDER BY a.id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String date = rs.getObject("date", LocalDateTime.class).format(Appointment.DATE_FORMAT);
                    loaded.scheduleAppointment(id, date, rs.getInt("duration"), rs.getInt("pet_id"),
                            rs.getInt("veterinarian_id"));
                    if (rs.getObject("problem_id") == null) continue;   // upcoming
                    String medication = rs.getString("medication");
                    loaded.diagnose(id,
                            new Problem(rs.getInt("problem_id"), rs.getString("problem"), rs.getInt("severity")),
                            new Treatment(rs.getInt("treatment_id"), rs.getString("description"),
                                    medication == null ? "" : medication, rs.getInt("cost")));
                }
            }
        }
        getOwners().clear();
        getOwners().addAll(loaded.getOwners());
        getVeterinarians().clear();
        getVeterinarians().addAll(loaded.getVeterinarians());
        getPets().clear();
        getPets().addAll(loaded.getPets());
        getAppointments().clear();
        getAppointments().addAll(loaded.getAppointments());
    }

    // ---------- helpers ----------

    // nothing is stored until commit(); closing without commit() undoes everything
    private Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(settings.getProperty("url"),
                settings.getProperty("user"), settings.getProperty("password"));
        c.setAutoCommit(false);
        return c;
    }

    // fills in the ? marks in order and runs the statement
    private static void execute(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement st = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) st.setObject(i + 1, values[i]);
            st.executeUpdate();
        }
    }

    // the id of the row with this name, which is added if it is new.
    // table is always a fixed name from this class, never something the user typed
    private static int findOrAdd(Connection c, String table, String name) throws SQLException {
        try (PreparedStatement st = c.prepareStatement("SELECT id FROM " + table + " WHERE lower(name) = lower(?)")) {
            st.setString(1, name);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        try (PreparedStatement st = c.prepareStatement("INSERT INTO " + table + " (name) VALUES (?) RETURNING id")) {
            st.setString(1, name);
            try (ResultSet rs = st.executeQuery()) {
                rs.next();
                return rs.getInt("id");
            }
        }
    }

    // the lists already contain the change the database refused, so they are read again
    private DatabaseException notSaved(SQLException e) {
        try {
            loadAll();
        } catch (SQLException | InvalidValueException ignored) {
            // no connection: connect() failed before the lists were changed, so they are still right
        }
        if ("23503".equals(e.getSQLState()))   // PostgreSQL's code for a foreign key violation
            return new DatabaseException("Not possible: other records in the database"
                    + " (for example vaccinations) are linked to it.");
        return new DatabaseException("The change was not saved: " + e.getMessage());
    }
}