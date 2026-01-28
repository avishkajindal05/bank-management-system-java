import java.io.*;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/* =========================
   USER CLASS
========================= */
class User {
    private String username;
    private String password;
    private double balance;

    private double fixedDepositBalance;
    private double fixedDepositNo;
    private LocalDate fdStartDate;
    private LocalDate fdEndDate;

    public User(String username, String password, double balance, double fixedDepositBalance) {
        this.username = username;
        this.password = password;
        this.balance = balance;
        this.fixedDepositBalance = fixedDepositBalance;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public double getFixedDepositBalance() { return fixedDepositBalance; }
    public double getFixedDepositNo() { return fixedDepositNo; }
    public LocalDate getFdStartDate() { return fdStartDate; }
    public LocalDate getFdEndDate() { return fdEndDate; }

    public void setFixedDeposit(double balance, double fdNo, LocalDate start, LocalDate end) {
        this.fixedDepositBalance = balance;
        this.fixedDepositNo = fdNo;
        this.fdStartDate = start;
        this.fdEndDate = end;
    }
}

/* =========================
   BANK MANAGEMENT SYSTEM
========================= */
class BankManagementSystem {
    private List<User> users = new ArrayList<>();
    private String currentUser = null;

    private static final String FILE_PATH = "user_records.txt";
    private static final double FD_INTEREST_RATE = 0.075; // 7.5% annually

    public BankManagementSystem() {
        loadDataFromFile();
    }

    /* -------- Utility -------- */
    private boolean isUserLoggedIn() {
        if (currentUser == null) {
            System.out.println("Please login first.");
            return false;
        }
        return true;
    }

    private User getUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    /* -------- Core Features -------- */
    public void registerUser(String username, String password, double initialDeposit) {
        users.add(new User(username, password, initialDeposit, 0.0));
        saveDataToFile();
        System.out.println("User registered successfully.");
    }

    public boolean loginUser(String username, String password) {
        loadDataFromFile();

        for (User user : users) {
            if (user.getUsername().equals(username) &&
                user.getPassword().equals(password)) {

                currentUser = username;
                System.out.println("Login successful.");
                displayAccountInformation();
                return true;
            }
        }
        System.out.println("Invalid username or password.");
        return false;
    }

    public void displayAccountInformation() {
        if (!isUserLoggedIn()) return;

        User user = getUserByUsername(currentUser);
        System.out.println("Account Information");
        System.out.println("Username: " + user.getUsername());
        System.out.println("Current Balance: " + user.getBalance());
        System.out.println("Fixed Deposit Balance: " + user.getFixedDepositBalance());
    }

    public void depositMoney(double amount) {
        if (!isUserLoggedIn()) return;

        User user = getUserByUsername(currentUser);
        user.setBalance(user.getBalance() + amount);
        saveDataToFile();
        System.out.println("Deposit successful.");
    }

    public void withdrawMoney(double amount) {
        if (!isUserLoggedIn()) return;

        User user = getUserByUsername(currentUser);
        if (user.getBalance() >= amount) {
            user.setBalance(user.getBalance() - amount);
            saveDataToFile();
            System.out.println("Withdrawal successful.");
        } else {
            System.out.println("Insufficient balance.");
        }
    }

    public void transferToFixedDeposit(double amount) {
        if (!isUserLoggedIn()) return;

        if (amount < 10000) {
            System.out.println("Minimum FD amount is 10,000.");
            return;
        }

        User user = getUserByUsername(currentUser);

        if (user.getBalance() < amount) {
            System.out.println("Insufficient balance.");
            return;
        }

        // Deduct from balance
        user.setBalance(user.getBalance() - amount);

        // Apply 7.5% annual interest
        double maturityAmount = amount + (amount * FD_INTEREST_RATE);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusYears(1);
        double fdNo = System.currentTimeMillis();

        user.setFixedDeposit(maturityAmount, fdNo, startDate, endDate);
        saveDataToFile();

        System.out.println("Fixed Deposit created successfully.");
        System.out.println("Maturity Amount (7.5% p.a.): " + maturityAmount);
    }

    public void displayFixedDepositInformation() {
        if (!isUserLoggedIn()) return;

        User user = getUserByUsername(currentUser);

        if (user.getFixedDepositBalance() <= 0 ||
            user.getFdStartDate() == null) {

            System.out.println("No fixed deposit found for this account.");
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        System.out.println("Fixed Deposit Information");
        System.out.println("FD Number: " + user.getFixedDepositNo());
        System.out.println("FD Balance (Maturity): " + user.getFixedDepositBalance());
        System.out.println("Start Date: " + user.getFdStartDate().format(fmt));
        System.out.println("End Date: " + user.getFdEndDate().format(fmt));
    }

    /* -------- File Handling -------- */
    private void loadDataFromFile() {
        users.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 4) {
                    users.add(new User(
                        data[0],
                        data[1],
                        Double.parseDouble(data[2]),
                        Double.parseDouble(data[3])
                    ));
                }
            }
        } catch (IOException e) {
            // File may not exist on first run — safe to ignore
        }
    }

    private void saveDataToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (User user : users) {
                writer.write(user.getUsername() + "," +
                             user.getPassword() + "," +
                             user.getBalance() + "," +
                             user.getFixedDepositBalance());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving data.");
        }
    }
}

/* =========================
   MENU / MAIN CLASS
========================= */
public class BankManagementSystemMenu {
    private static BankManagementSystem bankSystem = new BankManagementSystem();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean exit = false;

        while (!exit) {
            printMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> registerUser();
                case 2 -> loginUser();
                case 3 -> bankSystem.displayAccountInformation();
                case 4 -> withdrawMoney();
                case 5 -> depositMoney();
                case 6 -> transferToFixedDeposit();
                case 7 -> bankSystem.displayFixedDepositInformation();
                case 8 -> exit = true;
                default -> System.out.println("Invalid choice.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n----- Bank Management System Menu -----");
        System.out.println("1. Register User");
        System.out.println("2. Login User");
        System.out.println("3. Display Account Information");
        System.out.println("4. Withdraw Money");
        System.out.println("5. Deposit Money");
        System.out.println("6. Transfer to Fixed Deposit");
        System.out.println("7. Display Fixed Deposit Information");
        System.out.println("8. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void registerUser() {
        System.out.print("Username: ");
        String u = scanner.nextLine();
        System.out.print("Password: ");
        String p = scanner.nextLine();
        System.out.print("Initial Deposit: ");
        double d = scanner.nextDouble();
        scanner.nextLine();
        bankSystem.registerUser(u, p, d);
    }

    private static void loginUser() {
        System.out.print("Username: ");
        String u = scanner.nextLine();
        System.out.print("Password: ");
        String p = scanner.nextLine();
        bankSystem.loginUser(u, p);
    }

    private static void withdrawMoney() {
        System.out.print("Amount: ");
        double a = scanner.nextDouble();
        scanner.nextLine();
        bankSystem.withdrawMoney(a);
    }

    private static void depositMoney() {
        System.out.print("Amount: ");
        double a = scanner.nextDouble();
        scanner.nextLine();
        bankSystem.depositMoney(a);
    }

    private static void transferToFixedDeposit() {
        System.out.print("Amount: ");
        double a = scanner.nextDouble();
        scanner.nextLine();
        bankSystem.transferToFixedDeposit(a);
    }
}
