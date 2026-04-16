import java.io.*;
import java.net.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class birthdayReminder {

    public static void main(String[] args) {
        // Logic to find events happening in exactly 6 days
        ArrayList<String> matches = findUpcomingEvents("birthdays.txt");

        // If matches found, send the email, if not, terinate (adios mochacho)
        if (!matches.isEmpty()) {
            sendEmail(matches);
        } else {
            System.out.println("No reminders for the next 6 days, in the clear :D");
        }
    }

    private static ArrayList<String> findUpcomingEvents(String fileName) {
        ArrayList<String> matches = new ArrayList<>();
        // Get the current date and add 6 days to get the birthdays to be reminded of
        LocalDate target = LocalDate.now().plusDays(6);
        // Different formats to match dd/mm 
        String targetDate = target.format(DateTimeFormatter.ofPattern("d/M"));
        String targetDatePadded = target.format(DateTimeFormatter.ofPattern("dd/MM"));

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" ", 2);
                if (parts.length == 2 && (parts[0].equals(targetDate) || parts[0].equals(targetDatePadded))) {
                    matches.add(parts[1]);
                }
            }
            // Just check if there is a birthday.txt to actually read from
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        return matches;
    }
    // Send the email via socket connection and Mailhog SMTP server, check it out here (eyes emoji): http://localhost:8025
   private static void sendEmail(ArrayList<String> events) {
    try (Socket socket = new Socket("localhost", 1025);
         PrintWriter out = new PrintWriter(socket.getOutputStream(), true); // 'true' enables auto-flush for println
         BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

        // Initiate handshake between smpt client and server 
        System.out.println("S: " + in.readLine()); // Wait for 220 Greeting
            // Heads up, I flushed  and readlines after every command because it just terminated without it, and I have no idea why, but hey, it works :D
        out.print("HELO localhost\r\n");
        out.flush();
        System.out.println("S: " + in.readLine()); // Wait for 250 OK

        out.print("MAIL FROM:<mailhog.reminder@yadavsbot.com>\r\n");
        out.flush();
        System.out.println("S: " + in.readLine()); // Wait for 250 OK

        out.print("RCPT TO:<reciever@yadavsbot.com>\r\n");
        out.flush();
        System.out.println("S: " + in.readLine()); // Wait for 250 OK

        out.print("DATA\r\n");
        out.flush();
        System.out.println("S: " + in.readLine()); // Wait for 354 Start mail

        // I also included the RFC headers, because I thought it would be fun to do so, and it also makes the email look more legit and not like a scam (sus)
        out.print("Subject: Birthdays\r\n");
        out.print("From: Reminder Bot <mailhog.reminder@yadavsbot.com>\r\n");
        out.print("\r\n"); // Leave a blank line so you can read it better
        
        for (String event : events) {
            out.print("- " + event + "\r\n");
        }
        
        // Wrapping it up here
        out.print(".\r\n"); // End of email
        out.flush();
        System.out.println("S: " + in.readLine()); // Wait for 250 OK (Message accepted)

        out.print("QUIT\r\n");
        out.flush();
        System.out.println("S: " + in.readLine()); // Wait for 221 Closing

    } catch (IOException e) {
        System.err.println("SMTP Error: " + e.getMessage());
    }
}
}