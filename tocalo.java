package Tocalo;
import java.util.Scanner;
public class tocalo {

	public static void main(String[] args) {
		Scanner jj = new Scanner(System.in);
        int[][] hotel = new int[7][5]; // 7 floors, 5 rooms per floor
        int choice;

        do {
            // Show menu
            System.out.println("=== HOTEL RESERVATION SYSTEM ===");
            System.out.println("1. View Rooms");
            System.out.println("2. Check In");
            System.out.println("3. Check Out");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            choice = jj.nextInt();

            switch (choice) {
                case 1: // View Rooms
                    for (int i = 0; i < 7; i++) {
                        System.out.print("Floor " + (i + 1) + ": ");
                        for (int j = 0; j < 5; j++) {
                            System.out.print("[" + hotel[i][j] + "]");
                        }
                        System.out.println();
                    }
                    break;

                case 2: // Check In
                    System.out.print("\nEnter floor (1-7): ");
                    int checkInFloor = jj.nextInt() - 1;
                    System.out.print("Enter room (1-5): ");
                    int checkInRoom = jj.nextInt() - 1;

                    if (hotel[checkInFloor][checkInRoom] == 0) {
                        hotel[checkInFloor][checkInRoom] = 1;
                        System.out.println("Check-in successful!");
                    } else {
                        System.out.println("Room already occupied!");
                    }
                    break;

                case 3: // Check Out
                    System.out.print("Enter floor (1-7): ");
                    int checkOutFloor = jj.nextInt() - 1;
                    System.out.print("Enter room (1-5): ");
                    int checkOutRoom = jj.nextInt() - 1;

                    if (hotel[checkOutFloor][checkOutRoom] == 1) {
                        hotel[checkOutFloor][checkOutRoom] = 0;
                        System.out.println("Check-out successful!");
                    } else {
                        System.out.println("Room already empty!");
                    }
                    break;

                case 4: // Exit
                    System.out.println("Exiting system. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
            System.out.println();
        } while (choice != 4);

        jj.close();


	}

}
