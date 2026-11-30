import com.google.gson.JsonSyntaxException;
import models.Contact;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.function.Function;

public class Main {
    private final Path file = Path.of("contacts.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private final Scanner scanner = new Scanner(System.in);
    private final ArrayList<Contact> contacts = new ArrayList<>();
    private String errorMsg;

    void main() {
            boolean running = true;
            loadContacts();

            while (running) {
                int choice = askChoice("Välj kod för att navigera.", this::showMenu);

                switch (choice) {
                    case 1 -> {
                        showContacts();
                        askContinue();
                    }
                    case 2 -> addContact();
                    case 3 -> editContact();
                    case 4 -> removeContact();
                    case 5 -> running = endProgram();
                    default -> {
                        showMenu();
                        showStatement("Okänd kod. Vänligen försök igen.");
                    }
                }
            }
    }

    // UI functions

    void clearScreen() {
        IO.println();
        IO.print("\u001B[H\u001B[2J");
        IO.println();
    }

    void showMenu() {
        clearScreen();
        IO.println("=========== Kontaktboken ===========");
        IO.println("|| 1. Visa kontakter              ||");
        IO.println("|| 2. Lägg till ny kontakt        ||");
        IO.println("|| 3. Redigera befintlig kontakt  ||");
        IO.println("|| 4. Ta bort befintlig kontakt   ||");
        IO.println("|| 5. Avsluta programmet          ||");
        IO.println("====================================");
        IO.println();
    }

    void showContacts() {
        clearScreen();
        //IO.println("=========== Kontaktboken ===========");
        IO.println("============= Kontakter ============");
        IO.println(" index: Namn, Telefonnummer, Email  ");
        IO.println("====================================");
        if (contacts.isEmpty()) {
            IO.println("Det finns inga kontakter.");
        } else {
            int i = 1;
            for (Contact contact : contacts) {
                IO.println(i + ". " + contact);
                i++;
            }
        }
        IO.println();
    }

    void showAddContact() {
        clearScreen();
        //IO.println("=========== Kontaktboken ===========");
        IO.println("======= Lägg till ny kontakt =======");
        IO.println();
    }

    void showStatement(String statement){
        IO.println(statement);
        IO.println();
        askContinue();
    }

    // Input functions

    void askContinue() {
        IO.print("Tryck Enter för att fortsätta...");
        scanner.nextLine();
        IO.println();
    }

    String readText(String prompt) {
        IO.print(prompt);
        return scanner.nextLine();
    }

    String readValidatedInput(String prompt, Runnable showScreen, Function<String, String> validation) {
        // Updates screen, reads and validates an input from the user in response to the prompt.
        // Takes showScreen and validation methods as arguments, which makes this method usable
        // both when adding and editing any of the contact information.
        // Type Runnable is for any void method.
        // Type Function<String, String> is for any String method, where a String is an argument.
        while (true) { // Example: You want to add a name when creating a new contact -
            showScreen.run(); // showAddContact();
            if (errorMsg != null){
                IO.println(errorMsg); // displays error message before prompt if validation fails
            }
            String input = readText(prompt);
            errorMsg = validation.apply(input); // String errorMsg = validateName(input);
            if (errorMsg == null) {
                return input;
            }
        }
    }

    int askChoice(String prompt) {
        // Help-function to use showContacts as standard value in askChoice.
        return askChoice(prompt, this::showContacts);
    }

    int askChoice(String prompt, Runnable showScreen) {
        String input = readValidatedInput(prompt + "\nVal: ", showScreen, this::validateChoice);
        return Integer.parseInt(input.trim());
    }

    String validateChoice(String choice) {
        // Validates choice returns error message.
        try {
            int test = Integer.parseInt(choice.trim());
            return null;
        } catch (NumberFormatException e) {
            return "Ogiltig kod, endast heltal är tillåtna.";
        }
    }

    // CRUD functions

    void addContact() {
        String name = readValidatedInput("Namn: ",this::showAddContact,Contact::validateName);
        String phone = readValidatedInput("Tel: ",this::showAddContact,Contact::validatePhone);
        String email = readValidatedInput("Email: ",this::showAddContact,Contact::validateEmail);
        contacts.add(new Contact(name, phone, email));
        IO.println();
        showStatement("Kontakten är tillagd.");
    }

    void editContact() {
        boolean running = true;
        while (running) {
            int index = askChoice("Ange kontaktens index för att redigera, eller 0 för att gå tillbaka.");

            if (index == 0) {
                running = false;
            } else if (index <= contacts.size() && index >= 1) {
                index--;
                int option = askChoice("Vill du redigera; 1. Namn, 2: Telefon, 3: Email? (0: Avbryt)");

                switch (option) {
                    case 0 -> showStatement("Redigering avbruten.");
                    case 1 -> contacts.get(index).setName(readValidatedInput("Ange nytt namn: ",this::showContacts,Contact::validateName));
                    case 2 -> contacts.get(index).setPhone(readValidatedInput("Ange nytt nummer: ",this::showContacts,Contact::validatePhone));
                    case 3 -> contacts.get(index).setEmail(readValidatedInput("Ange ny email: ",this::showContacts,Contact::validateEmail));
                    default -> showStatement("Okänd kod. Redigering avbruten.");
                }
            } else {
                showContacts();
                showStatement("Det finns ingen kontakt på plats " + index + ". Försök igen.");
            }
        }
    }

    void removeContact() {
        boolean running = true;
        while (running) {
            int index = askChoice("Ange kontaktens index för att ta bort den, eller 0 för att gå tillbaka.");

            if (index == 0) {
                running = false;
            } else if (index <= contacts.size() && index >= 1) {
                index--;
                int choice = askChoice("Kontakten för " + contacts.get(index).getName() + " kommer tas bort." +
                        "\n1. Godkänn, 0. Avbryt");

                showContacts();
                switch (choice) {
                    case 0 -> showStatement("Borttagning avbruten.");
                    case 1 -> {
                        showStatement("Kontakten för " + contacts.get(index).getName() + " tas bort.");
                        contacts.remove(index);
                    }
                    default -> showStatement("Okänd kod. Borttagning avbruten.");
                }
            } else {
                showContacts();
                showStatement("Det finns ingen kontakt på plats " + index + ". Försök igen.");
            }
        }
    }

    // Save, Load and End functions

    void loadContacts() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            String text = Files.readString(file);
            Contact[] array = gson.fromJson(text, Contact[].class);
            if (array == null) {
                return;
            }
            int skipped = 0;
            for (Contact contact : array) {
                if (contact != null && contact.validate() == null) {
                    contacts.add(contact);
                } else skipped++;
            }
            if (skipped != 0) {
                clearScreen();
                IO.println("%d av %d kontakter kunde inte läsas in.".formatted(skipped, array.length));
                askContinue();
            }
        } catch (IOException | JsonSyntaxException e) {
            clearScreen();
            IO.println("Det gick inte att läsa befintliga kontakter: " + e.getMessage());
            askContinue();
        }
    }

    void saveContacts() {
        try {
            Files.writeString(file, gson.toJson(contacts));
            IO.println("Kontaktboken sparades.");
        } catch (IOException e) {
            IO.println("Det gick inte att spara kontaktboken. fel: " + e);
        }
    }

    boolean endProgram() {
        showMenu();
        saveContacts();
        IO.println("Nu avslutas programmet. Hejdå!");
        return false;
    }
}