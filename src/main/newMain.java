package main;

import config.config;
import java.util.Scanner;
import java.util.List;
import java.util.Map;

public class newMain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        config db = new config();
        db.connectDB();

        while (true) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    login(db, sc);
                    break;
                case 2:
                    register(db, sc);
                    break;
                case 3:
                    System.out.println("Exiting system...");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    public static void login(config db, Scanner sc) {
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: ");
        String pass = sc.nextLine();

        String sql = "SELECT * FROM tbl_user WHERE u_email=? AND u_pass=?";
        List<Map<String, Object>> users = db.fetchRecords(sql, email, pass);

        if (!users.isEmpty()) {
            Map<String, Object> user = users.get(0);
            System.out.println("\n===== LOGIN SUCCESSFUL =====");
            System.out.println("Welcome, " + user.get("u_name"));
            System.out.println("Role: " + user.get("u_type"));
            System.out.println("Status: " + user.get("u_status"));
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    public static void register(config db, Scanner sc) {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: ");
        String pass = sc.nextLine();
        System.out.print("Enter role (Admin/User): ");
        String role = sc.nextLine();

        String status = (role.equalsIgnoreCase("Admin")) ? "Approved" : "Pending";

        String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
        db.addRecord(sql, name, email, role, status, pass);

        System.out.println("Registration successful! Status: " + status);
    }
}
