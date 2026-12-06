package hostel.service;

import java.time.*;
import java.time.format.*;

/** All input checks live here so every screen validates the same way (no duplicated rules). */
public final class Validator {
    public static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private Validator() {}

    public static String required(String field, String value) {
        if (value == null || value.isBlank()) throw new ValidationException(field + " is required.");
        return value.trim();
    }

    public static String name(String field, String value) {
        String v = required(field, value);
        if (!v.matches("[A-Za-z .'-]{3,50}"))
            throw new ValidationException(field + " must be 3-50 letters (no digits or symbols).");
        return v;
    }

    /** Accepts 12345-1234567-1 or 1234512345671; stores digits only. */
    public static String cnic(String value) {
        String digits = required("CNIC", value).replace("-", "");
        if (!digits.matches("\\d{13}")) throw new ValidationException("CNIC must have exactly 13 digits.");
        return digits;
    }

    public static String email(String value) {
        String v = required("Email", value);
        if (!v.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) throw new ValidationException("Email address is not valid.");
        return v;
    }

    public static String phone(String field, String value) {
        String v = required(field, value);
        if (!v.matches("03\\d{9}")) throw new ValidationException(field + " must look like 03001234567.");
        return v;
    }

    /** Strict parsing: impossible dates such as 45/02/2000 or 30/02/2000 are rejected. */
    public static LocalDate date(String field, String value) {
        try {
            return LocalDate.parse(required(field, value), DATE);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " is not a real date. Use dd/MM/yyyy, e.g. 15/08/2005.");
        }
    }

    public static LocalDate dateOfBirth(String value) {
        LocalDate dob = date("Date of birth", value);
        int age = Period.between(dob, LocalDate.now()).getYears();
        if (age < 16 || age > 40) throw new ValidationException("Applicant age must be between 16 and 40.");
        return dob;
    }

    public static LocalDateTime dateTime(String field, String value) {
        try {
            return LocalDateTime.parse(required(field, value), DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " is not a real date/time. Use dd/MM/yyyy HH:mm.");
        }
    }

    public static double number(String field, String value, double min, double max) {
        double n;
        try {
            n = Double.parseDouble(required(field, value));
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
        if (n < min || n > max) throw new ValidationException(field + " must be between " + min + " and " + max + ".");
        return n;
    }

    public static String document(String value) {
        String v = required("Supporting document", value);
        if (!v.toLowerCase().matches(".+\\.(pdf|jpg|jpeg|png)")) {
            throw new ValidationException("Supporting document must be a PDF, JPG or PNG file.");
        }
        return v;
    }
}
