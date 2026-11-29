package ClinicQ;
import java.util.Scanner;

public class AppointmentSlot {

    String[] slots = {
        "8:00 AM",
        "8:30 AM",
        "9:00 AM",
        "9:30 AM",
        "10:00 AM"
    };

    public String selectSlot(Scanner input) {

        System.out.println("\n===== AVAILABLE SLOTS =====");

        for (int i = 0; i < slots.length; i++) {
            System.out.println("[" + (i + 1) + "] " + slots[i]);
        }

        System.out.print("Select appointment slot: ");

        int choice = input.nextInt();

        if (choice >= 1 && choice <= slots.length) {
            return slots[choice - 1];
        }

        return null;
    }
}