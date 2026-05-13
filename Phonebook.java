import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.lang.ArrayIndexOutOfBoundsException;
import java.util.NoSuchElementException;
import java.util.ArrayList;
class Phonebook {
    public static void main(String[] args) {
        try {
            boolean done = false;
            int lookUps = 0;
            int reverseLookUps = 0;
            PhonebookEntry[] entries = new PhonebookEntry[100];
            Scanner scanEntries = new Scanner(new File("phonebook.text"));
            int index = 0;
            while (scanEntries.hasNext()) {
                entries[index] = PhonebookEntry.read(scanEntries);
                index += 1;
            }
            scanEntries.close();
            Scanner in = new Scanner(System.in);
            while (!done) {
                System.out.print("lookup, reverse-lookup, quit (l/r/q)? ");
                String input = in.next();
                int indexOfEntry = -1;
                switch (input) {
                    case "l":
                        System.out.print("last name? ");
                        String lastName = in.next();
                        System.out.print("first name? ");
                        String firstName = in.next();
                        Name tempName = new Name(firstName, lastName);
                        for (int n = 0; n < entries.length; n += 1) {
                            if (entries[n].getName().equals(tempName)) {
                                indexOfEntry = n;
                                break;
                            }
                        }
                        if (indexOfEntry > -1) {
                            System.out.printf("%s %s's phone number is %s\n\n", firstName, lastName, entries[indexOfEntry].getPhoneNumber().toString());
                        }
                        else {
                            System.out.print("-- Name not found\n\n");
                        }
                        lookUps += 1;
                        break;
		            case "r":
                        System.out.print("phone number (nnn-nnn-nnnn)? ");
                        PhoneNumber tempNumber = new PhoneNumber(in.next());
                        for (int n = 0; n < entries.length; n += 1) {
                            if (entries[n].getPhoneNumber().equals(tempNumber)) {
                                indexOfEntry = n;
                            }
                        }
                        if (indexOfEntry > -1) {
                            System.out.printf("%s belongs to %s %s\n\n", tempNumber.toString(), entries[indexOfEntry].getName().getFirstName(), entries[indexOfEntry].getName().getLastName());
                        }
                        else {
                            System.out.print("-- Phone number not found\n\n");
                        }
                        reverseLookUps += 1;
                        break;
                    case "q":
                        done = true;
                        break;
                    default:
                        System.out.print("\nInvalid input.\n");
                }
            }
            in.close();
            System.out.printf("%d lookups performed\n", lookUps);
            System.out.printf("%d reverse lookups performed", reverseLookUps);
        }
        catch (ArrayIndexOutOfBoundsException e) {
            System.out.print("\n***Exception*** Phonebook capacity exceeded - increase size of underlying array\n");
        }
        catch (IOException e) {
            System.out.print("\n***IOException*** phonebook text (No such file or directory\n");
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
class PhonebookEntry {
        private Name name;
        private PhoneNumber phoneNumber;
        private static int numOfEntries = 0;
        private static ArrayList<Name> names = new ArrayList<>();
        private static ArrayList<PhoneNumber> numbers = new ArrayList<>();
        private static ArrayList<String> dupNames = new ArrayList<>();
        private static ArrayList<String> dupNumbers = new ArrayList<>();
        private static ArrayList<String> dupEntries = new ArrayList<>();
        public PhonebookEntry(Name name, PhoneNumber phoneNumber) {
                this.name = name;
                this.phoneNumber = phoneNumber;
        }
        public Name getName() {
                return name;
        }
        public PhoneNumber getPhoneNumber() {
                return phoneNumber;
        }
        public String toString() {
                return name.toString() + ": " + phoneNumber.toString();
        }
        public boolean equals(Name name, PhoneNumber phoneNumber) {
                return this.name.equals(name) && this.phoneNumber.equals(phoneNumber);
        }
        public static PhonebookEntry read(Scanner sc) {
                try {
                        boolean samePhone = false;
                        boolean sameName = false;
                        int namesIndex = -1;
                        int phonesIndex = -1;
                        String lastName = sc.next();
                        String firstName = sc.next();
                        Name newName = new Name(firstName, lastName);
                        PhoneNumber newNumber = new PhoneNumber(sc.next());
                        PhonebookEntry newEntry = new PhonebookEntry(newName, newNumber);
                        for (int n = 0; n < names.size(); n += 1) {
                                if (names.get(n).equals(newName)) {
                                        namesIndex = n;
                                        sameName = true;
                                        break;
                                }
                        }
                        for (int n = 0; n < numbers.size(); n += 1) {
                                if (numbers.get(n).equals(newNumber)) {
                                        phonesIndex = n;
                                        samePhone = true;
                                        break;
                                }
                        }
                        if (sameName && samePhone && namesIndex == phonesIndex) {
                                dupEntries.add("Duplicate entries for " + newEntry.toString() + " at lines " + (namesIndex + 1) + " and " + (names.size() + 1));
                        }
                        else if (sameName) {
                                dupNames.add("Duplicate names for " + newName.toString() + " at lines " + (namesIndex + 1) + " and " + (names.size() + 1));
                        }
                        else if (samePhone) {
                                dupNumbers.add("Duplicate numbers for " + newNumber.toString() + " at lines " + (phonesIndex + 1) + " and " + (numbers.size() + 1));
                        }
                        names.add(newName);
                        numbers.add(newNumber);
                        numOfEntries += 1;
                        return newEntry;
                }
                catch (NoSuchElementException e) {
                        System.out.println("---");
                        System.out.printf("%d entries processed\n", numOfEntries);
                        System.out.println("Duplicates in file: ");
                        for (String dupName : dupNames) {
                                System.out.printf("%s\n", dupName);
                        }
                        for (String dupNumber : dupNumbers) {
                                System.out.printf("%s\n", dupNumber);
                        }
                        for (String dupEntry : dupEntries) {
                                System.out.printf("%s\n", dupEntry);
                        }
                        throw new NoSuchElementException();
                }
        }
}
class PhoneNumber {
        private static int numbersRead = 0; 
        private String number = "";
        private static ArrayList<String> numbers = new ArrayList<>();
        private static ArrayList<String> duplicates = new ArrayList<>();
        public PhoneNumber(int areaCode, int exchange, int lineNumber) {
                String areaCodeStr = String.valueOf(areaCode);
                String exchangeStr = String.valueOf(exchange);
                String lineNumberStr = String.valueOf(lineNumber);
                number += "(" + areaCodeStr + ")" + exchangeStr + "-" + lineNumberStr;
        }
        public PhoneNumber(int exchange, int lineNumber) {
                String areaCodeStr = "800";
                String exchangeStr = String.valueOf(exchange);
                String lineNumberStr = String.valueOf(lineNumber);
                number += "(" + areaCodeStr + ")" + exchangeStr + "-" + lineNumberStr;
        }
        public PhoneNumber(String number) {
                this.number = number;
        }
        public String getAreaCode() {
                return number.substring(1, 4);
        }
        public String getExchange() {
                return number.substring(5, 8);
        }
	public String getLineNumber() {
                return number.substring(9);
        }
        public boolean isTollFree() {
                return number.substring(1,2).equals("8");
        }
        public String toString() {
                return number;
        }
        public boolean equals(PhoneNumber phoneNumber) {
                if (number.compareTo(phoneNumber.toString()) == 0) return true;
                return false;
        }
        public static PhoneNumber read(Scanner sc) {
                try {
		        String num = sc.next();
                        numbers.add(num);
                        int index1 = numbers.indexOf(num);
                        if (index1 < numbers.size() - 1) {
                                duplicates.add(num + " at lines " + (index1 + 1) + " and " + numbers.size());
                        }
                        for (int n = 0; n < numbers.size(); n += 1) {
                                if (n != index1 && numbers.get(n).equals(num) && n != numbers.lastIndexOf(num)) {
                                        duplicates.add(num + " at lines " + (n + 1) + " and " + numbers.size());
                                }
                        }
                        numbersRead += 1;
                        return new PhoneNumber(num);
                }
                catch (NoSuchElementException e) {
                        System.out.println("---");
                        System.out.printf("%d phone numbers input.\n", numbersRead);
                        System.out.println("Duplicates found in file: ");
                        for (String num : duplicates) {
                                System.out.printf("%s\n", num);
                        }
                        throw new NoSuchElementException();
                }
                
        }
}
class Name {
        public static ArrayList<String> firstNames = new ArrayList<>();
        public static ArrayList<String> lastNames = new ArrayList<>();
        public static ArrayList<String> duplicates = new ArrayList<>();
        private String firstName;
        private String lastName;
        public static int numInputs = 0;
        public Name(String firstName, String lastName) {
                this.firstName = firstName;
                this.lastName = lastName;
        }
        public String toString() {
                return firstName + ", " + lastName;
        }
        public String getFirstName() {
                return firstName;
        }
        public String getLastName() {
                return lastName;
        }
        public boolean equals(Name name) {
                if (this.firstName.equals(name.firstName) &&
                    this.lastName.equals(name.lastName)) {
                            return true;
                    }
                return false;
        }
        public static Name read(Scanner scan) {
                try {
                		String lastName = scan.next();
                		String firstName = scan.next();
                		boolean con1 = firstNames.indexOf(firstName) > -1;
                		boolean con2 = lastNames.indexOf(lastName) > -1;
                		boolean con3 = firstNames.indexOf(firstName) == lastNames.indexOf(lastName);
                		if (con1 && con2 && con3) {
                				duplicates.add(lastName + ", " + firstName + " at lines " + (firstNames.indexOf(firstName) + 1) + " and " + (firstNames.size() + 1));	
                		}
                		lastNames.add(lastName);
                		firstNames.add(firstName);
                		numInputs += 1;
                		return new Name(firstName, lastName);	
                }
                catch (NoSuchElementException e) {
                		System.out.println("---");
                		System.out.printf("%d names input\n", numInputs);
                		System.out.println("Duplicates found in file: ");
                		for (String line : duplicates) {
                			System.out.printf("%s\n", line);	
                		}
                		throw new NoSuchElementException();
                }
        }
}
