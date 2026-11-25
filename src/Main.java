import models.Contact;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class Main {
    Path file = Path.of("contacts.json");
    Gson gson = new GsonBuilder().setPrettyPrinting().create();

    Scanner scanner = new Scanner(System.in);
    ArrayList<Contact> contacts = new ArrayList<>();
    String errorMsg;

    void main() {
            boolean running = true;
            loadContacts();

            while (running) {
                showMenu();

                int choice = askChoice("Välj kod för att navigera.");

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

    boolean endProgram() {
        showMenu();
        saveContacts();
        IO.println("Nu avslutas programmet. Hejdå!");
        return false;
    }

    void showStatement(String statement){
        IO.println(statement);
        IO.println();
        askContinue();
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

    void clearScreen() {
        IO.println();
        IO.print("\u001B[H\u001B[2J");
        IO.println();
    }

    void askContinue() {
        IO.print("Tryck Enter för att fortsätta...");
        scanner.nextLine();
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

    void addContact() {
        showAddContact();
        String name = readString("Namn: ");
        while (!validateName(name)) {
            showAddContact();
            IO.println(errorMsg);
            name = readString("Namn: ");
        }
        showAddContact();
        String phone = readString("Tel: ");
        while (!validatePhone(phone)) {
            showAddContact();
            IO.println(errorMsg);
            phone = readString("Tel: ");
        }
        showAddContact();
        String email = readString("Email: ");
        while (!validateEmail(email)) {
            showAddContact();
            IO.println(errorMsg);
            email = readString("Email: ");
        }
        contacts.add(new Contact(name, phone, email));
        IO.println();
        showStatement("Kontakten är tillagd.");
    }

    String readString(String ask){
        IO.print(ask);
        return scanner.nextLine();
    }

    boolean validateName(String name){
        if (name.isBlank()) {
            errorMsg = "Namnet får inte vara tomt.";
            return false;
        }
        return true;
    }
    boolean validatePhone(String name){
        if (name.isBlank()) {
            errorMsg = "Telefonnummer får inte vara tomt.";
            return false;
        }
        return true;
    }
    boolean validateEmail(String name){
        if (name.isBlank()) {
            errorMsg = "Email får inte vara tomt.";
            return false;
        }
        return true;
    }


    void removeContact() {
        boolean running = true;
        while (running) {
            showContacts();

            int index = askChoice("Ange kontaktens index för att ta bort den, eller 0 för att gå tillbaka.");

            if (index == 0) {
                running = false;
            } else if (index <= contacts.size() && index >= 1) {
                showContacts();

                index--;
                IO.println("Kontakten för " + contacts.get(index).getName() + " kommer tas bort.");
                int choice = askChoice("1. Godkänn, 0. Avbryt");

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

    void editContact() {
        boolean running = true;
        while (running) {
            showContacts();

            int index = askChoice("Ange kontaktens index för att redigera, eller 0 för att gå tillbaka.");

            if (index == 0) {
                running = false;
            } else if (index <= contacts.size() && index >= 1) {
                showContacts();

                index--;
                int option = askChoice("Vill du redigera; 1. Namn, 2: Telefon, 3: Email? (0: Avbryt)");

                showContacts();
                switch (option) {
                    case 0 -> showStatement("Redigering avbruten.");
                    case 1 -> {
                        contacts.get(index).setName(readString("Ange nytt namn: "));
                    }
                    case 2 -> contacts.get(index).setPhone(readString("Ange nytt nummer: "));
                    case 3 -> contacts.get(index).setEmail(readString("Ange nytt email: "));
                    default -> showStatement("Okänd kod. Redigering avbruten.");
                }
            } else {
                showContacts();
                showStatement("Det finns ingen kontakt på plats " + index + ". Försök igen.");
            }
        }
    }

    int askChoice(String question) {
        IO.println(question);
        IO.print("Val: ");
        int answer = scanner.nextInt();
        scanner.nextLine();
        return answer;
    }

    void saveContacts() {
        try {
            Files.writeString(file, gson.toJson(contacts));
            IO.println("Kontaktboken sparades.");
        } catch (IOException e) {
            IO.println("Det gick inte att spara kontaktboken. fel: " + e);
        }
    }

    void loadContacts() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            String text = Files.readString(file);
            Contact[] array = gson.fromJson(text, Contact[].class);
            for (Contact contact : array) {
                contacts.add(contact);
            }
        } catch (IOException e) {
            IO.println("Det gick inte att läsa filen");
            askContinue();
        }
    }
}