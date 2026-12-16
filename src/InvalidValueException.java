import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class InvalidValueException extends Exception {
    public InvalidValueException(String message) {
        super(message);
    }

    // check if a value is in a certain range
    public static void checkRange(String field, int value, int min, int max) throws InvalidValueException {
        if (value >= min && value <= max) return;
        if (max == Integer.MAX_VALUE)
            throw new InvalidValueException(field + " must be at least " + min + ", got " + value + ".");
        throw new InvalidValueException(field + " must be between " + min + " and " + max + ", got " + value + ".");
    }

    // check if value is positive
    public static void checkPositive(String field, int value) throws InvalidValueException {
        checkRange(field, value, 1, Integer.MAX_VALUE);
    }

    // check if the text is a real date and time
    public static void checkDate(String field, String value) throws InvalidValueException {
        try {
            LocalDateTime.parse(value, Appointment.DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidValueException(field + " must be a real date like 2026-12-20 10:00, got \"" + value + "\".");
        }
    }
}