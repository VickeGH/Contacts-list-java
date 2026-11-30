package models;

import java.util.function.Function;

public class Contact {
    private String name;
    private String phone;
    private String email;

    public Contact(String name, String phone, String email) {
        errorCheck(name, Contact::validateName);
        errorCheck(phone, Contact::validatePhone);
        errorCheck(email, Contact::validateEmail);

        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    void errorCheck(String input, Function<String, String> validation) {
        String error = validation.apply(input);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPhone() {
        return phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public static String validateName(String name) {
        // Validates name and returns error message.
        if (name == null || name.trim().isEmpty()) {
            return "Namnet får inte vara tomt.";
        }
        return null;
    }
    public static String validatePhone(String phone) {
        // Validates phone number and returns error message.
        if (phone == null || phone.trim().isEmpty()) {
            return "Telefonnummer får inte vara tomt.";
        }
        return null;
    }
    public static String validateEmail(String email) {
        // Validates email and returns error message.
        if (email == null || email.trim().isEmpty()) {
            return "Email får inte vara tomt.";
        }
        return null;
    }

    public String validate() {
        String error = validateName(name);
        if (error != null) {
            return error;
        }
        error = validatePhone(phone);
        if (error != null) {
            return error;
        }
        return validateEmail(email);
    }

    @Override
    public String toString() {
        return name + ", " + phone + ", " + email;
    }
}
