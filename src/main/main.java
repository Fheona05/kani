package main;

import config.config;
import java.util.Scanner;
import java.util.List;
import java.util.Map;

public class main {
    static Scanner sc = new Scanner(System.in);
    static config db = new config();

    public static void main(String[] args) {
        db.connectDB();

        int choice;
        char cont;

        do {
            System.out.println("\n🏥 HOSPITAL PATIENT RECORD SYSTEM");
            System.out.println("[1] Login");
            System.out.println("[2] Register");
            System.out.println("[3] Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    login();
                    break;

                case 2: 
                    register();
                    break;

                case 3:
                    System.out.println("Exiting system");
                    System.exit(0);
                    break;

                default:
                    System.out.println("❌ Invalid choice.");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }

   
    static void login() {
        System.out.print("Enter Email: ");
        String email = sc.next();
        System.out.print("Enter Password: ");
        String pass = sc.next();

        String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
        List<Map<String, Object>> result = db.fetchRecords(qry, email, pass);

        if (result.isEmpty()) {
            System.out.println("❌ INVALID CREDENTIALS");
        } else {
            Map<String, Object> user = result.get(0);
            String stat = user.get("u_status").toString();
            String type = user.get("u_type").toString();

            if (stat.equals("Pending")) {
                System.out.println("⚠️ Account Pending. Contact Admin!");
            } else {
                System.out.println("✅ LOGIN SUCCESS! Welcome " + user.get("u_name"));

                if (type.equals("Admin")) {
                    adminMenu(user);
                } else if (type.equals("Doctor")) {
                    doctorMenu(user);
                }
            }
        }
    }


    static void register() {
        System.out.print("Enter Name: ");
        String name = sc.next();
        System.out.print("Enter Email: ");
        String email = sc.next();

        
        while (true) {
            String checkQry = "SELECT * FROM tbl_user WHERE u_email = ?";
            List<Map<String, Object>> checkResult = db.fetchRecords(checkQry, email);
            if (checkResult.isEmpty()) {
                break;
            } else {
                System.out.print("❌ Email already exists, enter another: ");
                email = sc.next();
            }
        }

        System.out.print("Enter user Type (1-Admin, 2-Doctor): ");
        int t = sc.nextInt();
        String tp = (t == 1) ? "Admin" : (t == 2) ? "Doctor" : "Patient";

        System.out.print("Enter Password: ");
        String pass = sc.next();
        String status = (tp.equals("Admin")) ? "Approved" : "Pending";

        String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
        db.addRecord(sql, name, email, tp, status, pass);

        System.out.println("✅ Registration Successful. " +
                (tp.equals("Admin") ? "You can log in now." : "Wait for Admin Approval."));
    }
    static void adminMenu(Map<String, Object> user) {
    int choice;
    do {
        System.out.println("\n===== ADMIN DASHBOARD =====");
        System.out.println("Welcome Admin " + user.get("u_name"));
        System.out.println("[1] Approve Accounts");
        System.out.println("[2] View All Users");
        System.out.println("[3] View Patients");
        System.out.println("[4] View Appointments");
        System.out.println("[5] Logout");
        System.out.print("Enter choice: ");
        choice = sc.nextInt();

        switch (choice) {
            case 1:
                // View pending accounts
                String qry = "SELECT * FROM tbl_user WHERE u_status = 'Pending'";
                String[] headers = {"ID", "Name", "Email", "Type", "Status"};
                String[] cols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
                db.viewRecords(qry, headers, cols);

                System.out.print("Enter User ID to Approve: ");
                int id = sc.nextInt();
                String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
                db.updateRecord(sql, "Approved", id);
                System.out.println("✅ User Approved!");
                break;

            case 2:
                // View all users
                String viewUsers = "SELECT * FROM tbl_user";
                String[] uHeaders = {"ID", "Name", "Email", "Type", "Status"};
                String[] uCols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
                db.viewRecords(viewUsers, uHeaders, uCols);
                break;

            case 3:
                // View all patients
                String viewPatients = "SELECT * FROM patients";
                String[] pHeaders = {"Patient ID", "Name", "DOB", "Contact Number"};
                String[] pCols = {"patient_id", "name", "dob", "contact_number"};
                db.viewRecords(viewPatients, pHeaders, pCols);
                break;

            case 4:
                // View all appointments
                String viewAppointments = "SELECT * FROM appointments";
                String[] aHeaders = {"Appointment ID", "Patient ID", "Doctor ID", "Date"};
                String[] aCols = {"appointment_id", "patient_id", "doctor_id", "appointment_date"};
                db.viewRecords(viewAppointments, aHeaders, aCols);
                break;

            case 5:
                System.out.println("Logging out...");
                return;

            default:
                System.out.println("❌ Invalid choice.");
        }
    } while (choice != 5);
}



static void doctorMenu(Map<String, Object> user) {
    int choice;
    do {
        System.out.println("\n===== DOCTOR DASHBOARD =====");
        System.out.println("Welcome Dr. " + user.get("u_name"));
        System.out.println("[1] Manage Patients");
        System.out.println("[2] Manage Appointments");
        System.out.println("[3] Manage Services");
        System.out.println("[4] Logout");
        System.out.print("Enter choice: ");
        choice = sc.nextInt();

        switch (choice) {
            case 1:
                managePatients();
                break;
            case 2:
                manageAppointments();
                break;
            case 3:
                manageServices();
                break;
            case 4:
                System.out.println("Logging out...");
                return;
            default:
                System.out.println("❌ Invalid choice.");
        }
    } while (choice != 4);
}



   


static void managePatients() {
    int c;
    do {
        System.out.println("\n🩺 PATIENT MANAGEMENT");
        System.out.println("[1] View Patients");
        System.out.println("[2] Add Patient");
        System.out.println("[3] Update Patient");
        System.out.println("[4] Delete Patient");
        System.out.println("[5] Back");
        System.out.print("Choose: ");
        c = sc.nextInt();
        sc.nextLine();

        switch (c) {
            case 1: viewPatients(); break;
            case 2: addPatient(); break;
            case 3: updatePatient(); break;
            case 4: deletePatient(); break;
            case 5: System.out.println("⬅️ Back to Admin Dashboard..."); break;
            default: System.out.println("❌ Invalid choice.");
        }
    } while (c != 5);
}


   static void viewPatients() {
    String sql = "SELECT * FROM patients";
    try {
        String[] headers = {"ID", "Name", "DOB", "Contact", "Illness"};
        String[] cols = {"patient_id", "name", "dob", "contact_number", "illness"};
        db.viewRecords(sql, headers, cols);
    } catch (Exception e) {
        System.out.println("❌ " + e.getMessage());
    }
}

static void addPatient() {
    System.out.print("Name: "); 
    String name = sc.nextLine();
    System.out.print("DOB (yyyy-mm-dd): "); 
    String dob = sc.nextLine();
    System.out.print("Contact: "); 
    String contact = sc.nextLine();
    System.out.print("Illness: "); 
    String illness = sc.nextLine();

    String sql = "INSERT INTO patients(name, dob, contact_number, illness) VALUES(?,?,?,?)";
    db.addRecord(sql, name, dob, contact, illness);
    System.out.println("✅ Patient Added!");
}

static void updatePatient() {
    viewPatients();
    System.out.print("Patient ID to update: "); 
    String id = sc.nextLine();
    System.out.print("New Name: "); 
    String name = sc.nextLine();
    System.out.print("New DOB: "); 
    String dob = sc.nextLine();
    System.out.print("New Contact: "); 
    String contact = sc.nextLine();
    System.out.print("New Illness: "); 
    String illness = sc.nextLine();

    String sql = "UPDATE patients SET name=?, dob=?, contact_number=?, illness=? WHERE patient_id=?";
    db.updateRecord(sql, name, dob, contact, illness, id);
    System.out.println("✅ Patient Updated!");
}


    static void deletePatient() {
        viewPatients();
        System.out.print("Patient ID to delete: "); String id = sc.nextLine();
        String sql = "DELETE FROM patients WHERE patient_id=?";
        db.deleteRecord(sql, id);
    }

  
static void manageAppointments() {
    int c;
    do {
        System.out.println("\n📅 APPOINTMENT MANAGEMENT");
        System.out.println("[1] View Appointments");
        System.out.println("[2] Add Appointment");
        System.out.println("[3] Delete Appointment");
        System.out.println("[4] Back");
        System.out.print("Choose: ");
        c = sc.nextInt();
        sc.nextLine();

        switch (c) {
            case 1:
                String sql = "SELECT * FROM appointments";
                String[] headers = {"ID", "Patient ID", "Doctor ID", "Date"};
                String[] cols = {"appointment_id", "patient_id", "doctor_id", "appointment_date"};
                db.viewRecords(sql, headers, cols);
                break;

            case 2:
                
                System.out.println("\n🩺 Existing Patients:");
                String psql = "SELECT * FROM patients";
                String[] pHeaders = {"Patient ID", "Name", "DOB", "Contact"};
                String[] pCols = {"patient_id", "name", "dob", "contact_number"};
                db.viewRecords(psql, pHeaders, pCols);

               
                System.out.println("\n👨‍⚕️ Available Doctors:");
                String dsql = "SELECT * FROM tbl_user WHERE u_type = 'Doctor' AND u_status = 'Approved'";
                String[] dHeaders = {"Doctor ID", "Name", "Email", "Status"};
                String[] dCols = {"u_id", "u_name", "u_email", "u_status"};
                db.viewRecords(dsql, dHeaders, dCols);

            
                System.out.print("Enter Patient ID: ");
                String pid = sc.nextLine();
                System.out.print("Enter Doctor ID: ");
                String did = sc.nextLine();
                System.out.print("Enter Date (yyyy-mm-dd): ");
                String date = sc.nextLine();

                String sqlAdd = "INSERT INTO appointments(patient_id, doctor_id, appointment_date) VALUES(?,?,?)";
                db.addRecord(sqlAdd, pid, did, date);
                System.out.println("✅ Appointment Added!");
                break;

            case 3:
              
                System.out.println("\n📋 Existing Appointments:");
                String vsql = "SELECT * FROM appointments";
                String[] vHeaders = {"ID", "Patient ID", "Doctor ID", "Date"};
                String[] vCols = {"appointment_id", "patient_id", "doctor_id", "appointment_date"};
                db.viewRecords(vsql, vHeaders, vCols);

                System.out.print("Enter Appointment ID to delete: ");
                String aid = sc.nextLine();
                String sqlDel = "DELETE FROM appointments WHERE appointment_id=?";
                db.deleteRecord(sqlDel, aid);
                System.out.println("🗑️ Appointment Deleted!");
                break;
        }
    } while (c != 4);
}



static void manageServices() {
    int c;
    do {
        System.out.println("\n💊 SERVICES MANAGEMENT");
        System.out.println("[1] View Services");
        System.out.println("[2] Add Service");
        System.out.println("[3] Delete Service");
        System.out.println("[4] Back");
        System.out.print("Choose: ");
        c = sc.nextInt();
        sc.nextLine();

        switch (c) {
            case 1: 
                String sql = "SELECT * FROM services";
                String[] headers = {"ID", "Name", "Description", "Cost"};
                String[] cols = {"service_id", "name", "description", "cost"};
                db.viewRecords(sql, headers, cols);
                break;
            case 2: 
                System.out.print("Name: "); String name = sc.nextLine();
                System.out.print("Description: "); String desc = sc.nextLine();
                System.out.print("Cost: "); double cost = Double.parseDouble(sc.nextLine());
                String sqlAdd = "INSERT INTO services(name, description, cost) VALUES(?,?,?)";
                db.addRecord(sqlAdd, name, desc, cost);
                break;
            case 3: 
                System.out.print("Service ID to delete: "); String sid = sc.nextLine();
                String sqlDel = "DELETE FROM services WHERE service_id=?";
                db.deleteRecord(sqlDel, sid);
                break;
            case 4: System.out.println("⬅️ Back to Admin Dashboard..."); break;
            default: System.out.println("❌ Invalid choice.");
        }
    } while (c != 4);
}
}


