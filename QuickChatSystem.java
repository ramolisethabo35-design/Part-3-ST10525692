import java.util.*;
import java.io.*;

public class QuickChatSystem {

    // ================= USER =================
    static class User {
        String username, password;
        String firstName, lastName;

        User(String u, String p, String f, String l) {
            username  = u;
            password  = p;
            firstName = f;
            lastName  = l;
        }

        String getFullName() {
            return firstName + " " + lastName;
        }
    }

    // ================= MESSAGE =================
    static class Message {

        String recipient;
        String text;
        String id;
        String hash;

        static int counter = 1;

        static ArrayList<String> sentMessagesArray    = new ArrayList<>();
        static ArrayList<String> disregardedMessages  = new ArrayList<>();
        static ArrayList<String> storedMessagesArray  = new ArrayList<>();
        static ArrayList<String> messageHashArray     = new ArrayList<>();
        static ArrayList<String> messageIDArray       = new ArrayList<>();
        static ArrayList<String> sentMessages         = new ArrayList<>();

        static String senderName = "";

        Message(String r, String t) {
            long randomNum = (long)(Math.random() * 9000000000L) + 1000000000L;
            id = "" + randomNum;

            recipient = r;
            text      = (t.length() > 250) ? t.substring(0, 250) : t;
            hash      = createMessageHash();
            counter++;
        }

        boolean checkMessageID() {
            return id.length() <= 10;
        }

        // Fixed: returns correct strings, actually checks +27 and length == 12
        String checkRecipientCell() {
            if (recipient.startsWith("+27") && recipient.length() == 12) {
                return "Cell number accepted.";
            }
            return "Invalid cell number.";
        }

        String createMessageHash() {
            String idPart  = id.substring(0, 2);
            String[] words = text.trim().split(" ");
            String first   = words[0].toUpperCase();
            String last    = words[words.length - 1].toUpperCase();
            return idPart + ":" + counter + ":" + first + last;
        }

        // Fixed: return strings now match guide exactly
        String sentMessage() {
            String entry = id + "\t" + hash + "\t" + recipient + "\t" + text + "\t" + senderName;

            while (true) {
                System.out.println("\n========== MESSAGE OPTIONS ==========");
                System.out.println("1) Send");
                System.out.println("2) Discard");
                System.out.println("3) Store for later");
                System.out.print("Choose option: ");

                String choice = QuickChatSystem.sc.nextLine().trim();

                switch (choice) {
                    case "1":
                        sentMessages.add(entry);
                        sentMessagesArray.add(entry);
                        messageIDArray.add(id);
                        messageHashArray.add(hash);
                        return "Message successfully sent.";

                    case "2":
                        disregardedMessages.add(entry);
                        return "Press 0 to delete the message.";

                    case "3":
                        storeMessage();
                        storedMessagesArray.add(entry);
                        messageIDArray.add(id);
                        messageHashArray.add(hash);
                        return "Message successfully stored.";

                    default:
                        System.out.println("Invalid choice. Please select 1, 2 or 3.");
                }
            }
        }

        void storeMessage() {
            String json =
                "{\n" +
                "\"messageID\":\"" + id         + "\",\n" +
                "\"sender\":\""    + senderName + "\",\n" +
                "\"recipient\":\"" + recipient  + "\",\n" +
                "\"message\":\""   + text       + "\",\n" +
                "\"hash\":\""      + hash       + "\"\n"  +
                "}\n";

            try (FileWriter fw = new FileWriter("stored_messages.json", true)) {
                fw.write(json);
            } catch (Exception e) {
                System.out.println("File error: " + e.getMessage());
            }
        }

        static String printMessages() {
            if (sentMessages.isEmpty()) return "No messages sent this session.";
            StringBuilder sb = new StringBuilder();
            for (String m : sentMessages) sb.append(m).append("\n");
            return sb.toString();
        }

        static int returnTotalMessages() {
            return sentMessages.size();
        }

        // ================= FILE LOAD =================
        public static void loadStoredMessagesFromFile() {
            storedMessagesArray.clear();
            File file = new File("stored_messages.json");
            if (!file.exists()) return;

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                String id = "", hash = "", rec = "", msg = "", sender = "";

                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    if      (line.contains("messageID")) id     = jsonValue(line);
                    else if (line.contains("sender"))    sender = jsonValue(line);
                    else if (line.contains("recipient")) rec    = jsonValue(line);
                    else if (line.contains("message"))   msg    = jsonValue(line);
                    else if (line.contains("hash"))      hash   = jsonValue(line);
                    else if (line.contains("}")) {
                        storedMessagesArray.add(id + "\t" + hash + "\t" + rec + "\t" + msg + "\t" + sender);
                        id = hash = rec = msg = sender = "";
                    }
                }
            } catch (Exception e) {
                System.out.println("File read error: " + e.getMessage());
            }
        }

        static String jsonValue(String line) {
            try {
                int c = line.indexOf(":");
                return line.substring(c + 1).replace("\"", "").replace(",", "").trim();
            } catch (Exception e) {
                return "";
            }
        }

        // ================= FEATURES =================
        public static String displayStoredSenderRecipient() {
            if (storedMessagesArray.isEmpty()) return "No stored messages found.";
            StringBuilder sb = new StringBuilder();
            for (String s : storedMessagesArray) {
                String[] p = s.split("\t");
                if (p.length >= 5)
                    sb.append("Sender: ").append(p[4])
                      .append(" | Recipient: ").append(p[2]).append("\n");
            }
            return sb.toString();
        }

        public static String getLongestMessage() {
            String longest = "";
            for (String s : sentMessagesArray) {
                String[] p = s.split("\t");
                if (p.length >= 4 && p[3].length() > longest.length())
                    longest = p[3];
            }
            return longest.isEmpty() ? "No messages found." : longest;
        }

        public static String searchMessageByID(String idSearch) {
            for (String s : sentMessagesArray) {
                String[] p = s.split("\t");
                if (p.length >= 4 && p[0].equals(idSearch))
                    return "Recipient: " + p[2] + "\nMessage: " + p[3];
            }
            return "Message not found.";
        }

        public static String searchMessagesByRecipient(String r) {
            StringBuilder sb = new StringBuilder();
            for (String s : sentMessagesArray) {
                String[] p = s.split("\t");
                if (p.length >= 4 && p[2].equals(r))
                    sb.append(p[3]).append("\n");
            }
            return sb.length() == 0 ? "No messages found for this recipient." : sb.toString();
        }

        public static String deleteMessageByHash(String h) {
            Iterator<String> it = storedMessagesArray.iterator();
            while (it.hasNext()) {
                String s   = it.next();
                String[] p = s.split("\t");
                if (p.length >= 4 && p[1].equalsIgnoreCase(h)) {
                    it.remove();
                    return "Deleted message: " + p[3];
                }
            }
            return "Hash is not found.";
        }

        public static String displayFullReport() {
            if (sentMessagesArray.isEmpty()) return "No messages to display.";
            StringBuilder sb = new StringBuilder();
            for (String s : sentMessagesArray) {
                String[] p = s.split("\t");
                if (p.length >= 4)
                    sb.append("Hash: ").append(p[1])
                      .append(" | Rec: ").append(p[2])
                      .append(" | Msg: ").append(p[3]).append("\n");
            }
            return sb.toString();
        }
    }

    // ================= SYSTEM =================
    static Scanner sc = new Scanner(System.in);
    static User    user;
    static boolean loggedIn = false;

    static void register() {
        System.out.print("Username: ");
        String u = sc.nextLine();
        System.out.print("Password: ");
        String p = sc.nextLine();
        System.out.print("First name: ");
        String f = sc.nextLine();
        System.out.print("Last name: ");
        String l = sc.nextLine();
        user = new User(u, p, f, l);
        System.out.println("Registered!");
    }

    static void login() {
        System.out.print("Username: ");
        String u = sc.nextLine();
        System.out.print("Password: ");
        String p = sc.nextLine();

        if (user != null && user.username.equals(u) && user.password.equals(p)) {
            loggedIn = true;
            Message.senderName = user.getFullName();
            System.out.println("Welcome " + Message.senderName);
        } else {
            System.out.println("Login has failed.");
        }
    }

    // Fixed: now uses checkRecipientCell(), asks how many messages, loops that many times
    static void sendMessage() {
        if (!loggedIn) return;

        // Ask how many messages here when user picks Send
        System.out.print("How many messages do you want to send? ");
        int numMessages;
        try {
            numMessages = Integer.parseInt(sc.nextLine().trim());
            if (numMessages <= 0) {
                System.out.println("Please enter a number greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return;
        }

        int sent = 0;
        while (sent < numMessages) {

            System.out.print("Recipient (+27...): ");
            String r = sc.nextLine();

            // Fixed: now uses checkRecipientCell() instead of inline check
            Message tempMsg = new Message(r, "placeholder");
            if (!tempMsg.checkRecipientCell().equals("Cell number has been accepted.")) {
                System.out.println(tempMsg.checkRecipientCell());
                continue;
            }

            System.out.print("Message: ");
            String m = sc.nextLine();

            Message msg = new Message(r, m);
            System.out.println(msg.sentMessage());
            sent++;
        }
    }

    static void viewMessages() {
        System.out.println(Message.printMessages());
        System.out.println("Total messages you sent: " + Message.returnTotalMessages());
    }

    // ================= STORED MENU =================
    static void storedMenu() {
        Message.loadStoredMessagesFromFile();

        while (true) {
            System.out.println("\n=== STORED MESSAGES MENU ===");
            System.out.println("a) Sender + Recipient");
            System.out.println("b) Longest message");
            System.out.println("c) Search by ID");
            System.out.println("d) Search by recipient");
            System.out.println("e) Delete by hash");
            System.out.println("f) Full report");
            System.out.println("q) Back");
            System.out.print("Choose option: ");

            String c = sc.nextLine().toLowerCase().trim();

            switch (c) {
                case "a": System.out.println(Message.displayStoredSenderRecipient()); break;
                case "b": System.out.println(Message.getLongestMessage()); break;
                case "c":
                    System.out.print("Enter Message ID: ");
                    System.out.println(Message.searchMessageByID(sc.nextLine()));
                    break;
                case "d":
                    System.out.print("Enter Recipient (+27...): ");
                    System.out.println(Message.searchMessagesByRecipient(sc.nextLine()));
                    break;
                case "e":
                    System.out.print("Enter Hash: ");
                    System.out.println(Message.deleteMessageByHash(sc.nextLine()));
                    break;
                case "f": System.out.println(Message.displayFullReport()); break;
                case "q": return;
                default:  System.out.println("Invalid option. Choose a-f or q.");
            }
        }
    }

    // ================= SYSTEM MENU =================
    static void systemMenu() {
        while (true) {
            System.out.println("\n=== QUICKCHAT MENU ===");
            System.out.println("1) Send Message");
            System.out.println("2) View Messages");
            System.out.println("3) Stored Messages");
            System.out.println("4) Logout");
            System.out.print("Choose option: ");

            String c = sc.nextLine();

            switch (c) {
                case "1": sendMessage(); break;
                case "2": viewMessages(); break;
                case "3": storedMenu(); break;
                case "4":
                    // Fixed: print session summary before logout
                    System.out.println("\n── Session Summary ──");
                    System.out.println(Message.printMessages());
                    System.out.println("Total messages sent: " + Message.returnTotalMessages());
                    loggedIn = false;
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== WELCOME TO QUICKCHAT ===");
            System.out.println("1) New User (Register)");
            System.out.println("2) Existing User (Login)");
            System.out.println("3) Exit");
            System.out.print("Choose option: ");

            String c = sc.nextLine();

            switch (c) {
                case "1": register(); break;
                case "2":
                    login();
                    if (loggedIn) systemMenu();
                    break;
                case "3": return;
                default:  System.out.println("Invalid choice.");
            }
        }
    }
}