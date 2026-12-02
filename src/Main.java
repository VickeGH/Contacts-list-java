import models.Contact;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.function.Function;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

public class Main {
    private final Path file = Path.of("contacts.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private final Scanner scanner = new Scanner(System.in);
    private final ArrayList<Contact> contacts = new ArrayList<>();
    private String errorMsg;
    private int index;

    void main() {
            boolean running = true;
            loadContacts();
            while (running) {
                int choice = askChoice("Välj kod för att navigera.", this::showMenu);
                switch (choice) {
                    case 1 -> viewContacts();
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
        IO.println("|| 5. Spara och avsluta           ||");
        IO.println("====================================");
        IO.println();
    }

    void showContacts() {
        clearScreen();
        IO.println("============= Kontakter ============");
        if (contacts.isEmpty()) {
            IO.println("Det finns inga kontakter.");
        } else {
            int i = 1;
            for (Contact contact : contacts) {
                IO.println(i + ". " + contact.getName());
                i++;
            }
        }
        IO.println();
    }

    void showContact() {
        clearScreen();
        IO.println("============== Kontakt =============");
        IO.println("Namn: " + contacts.get(index-1).getName());
        IO.println("Tel: " + contacts.get(index-1).getPhone());
        IO.println("Email: " + contacts.get(index-1).getEmail());
        IO.println();
    }

    void showAddContact() {
        clearScreen();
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
                IO.println(errorMsg + "\n"); // displays error message before prompt if validation fails
            }
            String input = readText(prompt);
            errorMsg = validation.apply(input); // String errorMsg = validateName(input);
            if (errorMsg == null) {
                return input.trim();
            }
        }
    }

    int askChoice(String prompt) {
        // Help-function to use showContacts as standard value in askChoice.
        return askChoice(prompt, this::showContacts);
    }

    int askChoice(String prompt, Runnable showScreen) {
        String input = readValidatedInput(prompt + "\nVal: ", showScreen, this::validateChoice);
        return Integer.parseInt(input);
    }

    String validateChoice(String choice) {
        // Validates choice returns error message.
        try {
            Integer.parseInt(choice.trim());
            return null;
        } catch (NumberFormatException e) {
            return "Ogiltig kod, endast heltal är tillåtna.";
        }
    }

    // program functions

    void viewContacts() {
        if (contacts.isEmpty()) {
            showContacts();
            askContinue();
        } else {
            while (true) {
                index = askChoice("Ange kontaktens index för att visa alla detaljer, eller 0 för att gå tillbaka.");
                if (index == 0) { // 0 = close loop
                    return;
                } else if (index <= contacts.size() && index >= 1) { // real index -> show selected contact
                    showContact();
                    askContinue();
                } else { // bad index -> try again
                    showContacts();
                    showStatement("Det finns ingen kontakt på plats " + index + ". Försök igen.");
                }
            }
        }
    }

    void addContact() {
        String name = readValidatedInput("Namn: ",this::showAddContact,Contact::validateName);
        String phone = readValidatedInput("Tel: ",this::showAddContact,Contact::validatePhone);
        String email = readValidatedInput("Email: ",this::showAddContact,Contact::validateEmail);
        contacts.add(new Contact(name, phone, email));
        index = contacts.size(); // selects the most recent contact
        showContact();
        showStatement("Kontakten är tillagd.");
    }

    void editContact() {
        while (true) {
            index = askChoice("Ange kontaktens index för att redigera, eller 0 för att gå tillbaka.");
            if (index == 0) { // 0 = close loop
                return;
            } else if (index <= contacts.size() && index >= 1) { // real index -> next options (new loop)
                boolean running = true;
                while (running) {
                    int option = askChoice("Vill du redigera; 1. Namn, 2: Telefon, 3: Email? (0: Gå tillbaka)",
                            this::showContact);
                    switch (option) {
                        case 0 -> running = false;
                        case 1 -> contacts.get(index - 1).setName(readValidatedInput("Ange nytt namn: ",
                                        this::showContact, Contact::validateName));
                        case 2 -> contacts.get(index - 1).setPhone(readValidatedInput("Ange nytt nummer: ",
                                        this::showContact, Contact::validatePhone));
                        case 3 -> contacts.get(index - 1).setEmail(readValidatedInput("Ange ny email: ",
                                        this::showContact, Contact::validateEmail));
                        default -> {
                            showContact();
                            showStatement("Okänd kod. Vänligen försök igen.");
                        }
                    }
                }
            } else { // bad index -> try again
                showContacts();
                showStatement("Det finns ingen kontakt på plats " + index + ". Försök igen.");
            }
        }
    }

    void removeContact() {
        while (true) {
            index = askChoice("Ange kontaktens index för att ta bort den, eller 0 för att gå tillbaka.");
            if (index == 0) { // 0 = close loop
                return;
            } else if (index <= contacts.size() && index >= 1) { // real index -> next options (new loop)
                boolean running = true;
                while (running) {
                    int choice = askChoice("Kontakten för " + contacts.get(index - 1).getName() +
                            " kommer tas bort.\n1. Godkänn, 0. Avbryt", this::showContact);
                    showContact();
                    switch (choice) {
                        case 0 -> running = false;
                        case 1 -> {
                            showStatement("Kontakten för " + contacts.get(index - 1).getName() + " tas bort.");
                            contacts.remove(index - 1);
                        }
                        default -> showStatement("Okänd kod. Försök igen.");
                    }
                }
            } else { // bad index -> try again
                showContacts();
                showStatement("Det finns ingen kontakt på plats " + index + ". Försök igen.");
            }
        }
    }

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
            int skipped = 0; // used to count how many contacts could not load.
            for (Contact contact : array) {
                if (contact != null && contact.validate() == null) {
                    contacts.add(contact);
                } else skipped++;
            }
            if (skipped != 0) { // displays how many contacts could not load.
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