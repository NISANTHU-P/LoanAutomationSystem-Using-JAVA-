import java.util.*;
import java.time.*;

// ------------------- User Class -------------------
abstract class User {
    protected String username;
    protected String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }
    public String getUsername() { return username; }
    public boolean login(String uname, String pass) { return username.equals(uname) && password.equals(pass); }
    public abstract void showMenu(Scanner sc, LoanSystem system);
}

// ------------------- Customer Class -------------------
class Customer extends User {
    private List<Loan> loans = new ArrayList<>();
    private double annualIncome;
    private double propertyValue;
    private int age;
    private int cibilScore;
    private String employmentType;

    public Customer(String username, String password, double annualIncome, double propertyValue, int age, int cibilScore, String employmentType) {
        super(username, password);
        this.annualIncome = annualIncome;
        this.propertyValue = propertyValue;
        this.age = age;
        this.cibilScore = cibilScore;
        this.employmentType = employmentType;
    }

    public double getAnnualIncome() { return annualIncome; }
    public double getPropertyValue() { return propertyValue; }
    public int getCibilScore() { return cibilScore; }
    public int getAge() { return age; }
    public String getEmploymentType() { return employmentType; }

    // ---------------- Apply Loan ----------------
    public void applyLoan(Scanner sc, LoanSystem system) {
        System.out.println("Enter Loan Type (Home/Personal/Education/Vehicle/Business): ");
        String type = sc.nextLine().trim();
        System.out.println("Enter Principal Amount (Rs): ");
        double principal = readPositiveDouble(sc);
        System.out.println("Enter Tenure (in years): ");
        int years = readPositiveInt(sc);

        // Interest rate by type (system rule)
        double rate = LoanSystem.rateForType(type);

        boolean rejected = false;
        StringBuilder reason = new StringBuilder("Loan Application Rejected:");

        // Income rule
        if (annualIncome < 200000) { // Rs2,00,000
            reason.append(" Annual income too low (< Rs2,00,000).");
            rejected = true;
        }

        // Age rules
        if (type.equalsIgnoreCase("Education")) {
            if (age < 16) { reason.append(" Age below minimum (16) for Education Loan."); rejected = true; }
        } else {
            if (age < 21) { reason.append(" Age below minimum (21) for this Loan."); rejected = true; }
        }

        // CIBIL
        if (cibilScore < 650) { reason.append(" CIBIL score too low (< 650)."); rejected = true; }

        // Property backing for > 7L
        if (principal > 700000 && propertyValue < (principal * 0.8)) {
            reason.append(" Property value insufficient (needs ≥ 80% of loan for loans > Rs7,00,000).");
            rejected = true;
        }

        // Repayment capacity: EMI ≤ 40% of monthly income
        double tentativeEmi = Loan.calculateEMI(principal, rate, years);
        double monthlyIncome = annualIncome / 12.0;
        if (tentativeEmi > (monthlyIncome * 0.40)) {
            reason.append(String.format(" EMI (Rs%.2f) exceeds 40%% of monthly income (Rs%.2f).", tentativeEmi, monthlyIncome));
            rejected = true;
        }

        if (rejected) {
            System.out.println(reason.toString());
            return;
        }

        Loan loan = new Loan(type, principal, years, rate, this);
        loans.add(loan);
        system.addLoan(loan);
        System.out.println("Loan Application Submitted. Loan ID: " + loan.getLoanId() + " (Status: Pending)");
    }

    // ---------------- View Loans ----------------
    public void viewLoans() {
        if (loans.isEmpty()) { System.out.println("No active loans."); return; }
        for (Loan loan : loans) { loan.displayLoanSummary(); }
    }

    // ---------------- View Amortization ----------------
    public void viewAmortization(Scanner sc) {
        if (loans.isEmpty()) { System.out.println("No loans."); return; }
        System.out.print("Enter Loan ID to view schedule: ");
        int id = readPositiveInt(sc);
        Loan target = findMyLoan(id);
        if (target == null) { System.out.println("Loan not found."); return; }
        target.printAmortizationSchedule();
    }

    // ---------------- Repayment ----------------
    public void repayEMI(Scanner sc) {
        if (loans.isEmpty()) { System.out.println("No active loans."); return; }
        System.out.print("Enter Loan ID: ");
        int id = readPositiveInt(sc);
        Loan l = findMyLoan(id);
        if (l == null) { System.out.println("Loan not found."); return; }
        if (!l.isApproved()) { System.out.println("Loan is not approved yet."); return; }
        System.out.print("Is this payment late? (yes/no): ");
        boolean late = sc.nextLine().trim().equalsIgnoreCase("yes");
        l.payOneEMI(late);
    }

    private Loan findMyLoan(int id) {
        for (Loan l : loans) if (l.getLoanId() == id) return l;
        return null;
    }

    // ---------------- Edit Details ----------------
    public void editDetails(Scanner sc) {
        while (true) {
            System.out.println("\n--- Edit My Details ---");
            System.out.println("1. Update Annual Income");
            System.out.println("2. Update Property Value");
            System.out.println("3. Update Age");
            System.out.println("4. Update CIBIL Score");
            System.out.println("5. Update Employment Type");
            System.out.println("6. Change Password");
            System.out.println("7. Back");

            int choice = readPositiveInt(sc);
            switch (choice) {
                case 1 -> { System.out.print("Enter new Annual Income: "); annualIncome = readPositiveDouble(sc); System.out.println("Annual Income updated!"); }
                case 2 -> { System.out.print("Enter new Property Value: "); propertyValue = readPositiveDouble(sc); System.out.println("Property Value updated!"); }
                case 3 -> { System.out.print("Enter new Age: "); age = readPositiveInt(sc); System.out.println("Age updated!"); }
                case 4 -> { System.out.print("Enter new CIBIL Score: "); cibilScore = readPositiveInt(sc); System.out.println("CIBIL Score updated!"); }
                case 5 -> { System.out.print("Enter Employment Type (Salaried/Self-Employed): "); employmentType = sc.nextLine().trim(); System.out.println("Employment Type updated!"); }
                case 6 -> { System.out.print("Enter new Password: "); password = sc.nextLine(); System.out.println("Password updated!"); }
                case 7 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    @Override
    public void showMenu(Scanner sc, LoanSystem system) {
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Apply Loan");
            System.out.println("2. View My Loans");
            System.out.println("3. View Amortization Schedule");
            System.out.println("4. Repay EMI");
            System.out.println("5. Edit My Details");
            System.out.println("6. Logout");
            int choice = readPositiveInt(sc);
            switch (choice) {
                case 1 -> applyLoan(sc, system);
                case 2 -> viewLoans();
                case 3 -> viewAmortization(sc);
                case 4 -> repayEMI(sc);
                case 5 -> editDetails(sc);
                case 6 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // Safe numeric reads
    private static int readPositiveInt(Scanner sc) {
        while (true) {
            try { int v = Integer.parseInt(sc.nextLine().trim()); if (v > 0) return v; }
            catch (Exception ignored) {}
            System.out.print("Enter a positive integer: ");
        }
    }
    private static double readPositiveDouble(Scanner sc) {
        while (true) {
            try { double v = Double.parseDouble(sc.nextLine().trim()); if (v > 0) return v; }
            catch (Exception ignored) {}
            System.out.print("Enter a positive number: ");
        }
    }
}

// ------------------- Admin Class -------------------
class Admin extends User {
    public Admin(String username, String password) { super(username, password); }

    @Override
    public void showMenu(Scanner sc, LoanSystem system) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. View All Loan Applications");
            System.out.println("2. Approve/Reject Loan");
            System.out.println("3. Logout");
            int choice = readPositiveInt(sc);
            switch (choice) {
                case 1 -> system.viewAllLoans();
                case 2 -> {
                    System.out.print("Enter Loan ID to review: ");
                    int id = readPositiveInt(sc);
                    Loan loan = system.findLoanById(id);
                    if (loan == null) { System.out.println("Loan ID not found."); break; }
                    if (loan.isProcessed()) { System.out.println("Loan already processed."); break; }

                    System.out.println("Approve Loan? (yes/no): ");
                    String ans = sc.nextLine().trim();
                    if (ans.equalsIgnoreCase("yes")) {
                        loan.approveLoan(); // prints sanction details
                    } else {
                        System.out.println("Provide rejection reason (will be shown to customer): ");
                        String reason = sc.nextLine();
                        loan.rejectLoan(reason);
                    }
                }
                case 3 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static int readPositiveInt(Scanner sc) {
        while (true) {
            try { int v = Integer.parseInt(sc.nextLine().trim()); if (v > 0) return v; }
            catch (Exception ignored) {}
            System.out.print("Enter a positive integer: ");
        }
    }
}

// ------------------- Loan Class -------------------
class Loan {
    private static int counter = 1000;
    private final int loanId;
    private final String type;
    private final double principal;
    private final int tenureYears; // years
    private final double interestRate; // annual %
    private boolean approved = false;
    private boolean rejected = false;
    private boolean processed = false;
    private String rejectionReason = "";
    private final Customer customer;

    // Repayment tracking
    private final int totalEMIs;
    private int emisPaid = 0;
    private double remainingPrincipal;
    private final double monthlyRate;
    private final double emiValue;
    private LocalDate startDate; // when approved
    private static final double LATE_PENALTY_RATE_ON_EMI = 0.02; // 2% of EMI added on late payment

    public Loan(String type, double principal, int tenureYears, double interestRate, Customer customer) {
        this.loanId = counter++;
        this.type = type;
        this.principal = principal;
        this.tenureYears = tenureYears;
        this.interestRate = interestRate;
        this.customer = customer;

        this.totalEMIs = tenureYears * 12;
        this.monthlyRate = interestRate / 12.0 / 100.0;
        this.emiValue = calculateEMI(principal, interestRate, tenureYears);
        this.remainingPrincipal = principal;
    }

    public int getLoanId() { return loanId; }
    public boolean isProcessed() { return processed; }
    public boolean isApproved() { return approved; }

    public static double calculateEMI(double principal, double annualRate, int years) {
        int n = years * 12;
        double r = annualRate / 12.0 / 100.0;
        if (r == 0) return principal / n;
        return (principal * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
    }

    public void approveLoan() {
        this.approved = true;
        this.processed = true;
        this.startDate = LocalDate.now();

        // Print sanction letter with details
        System.out.println("----- Loan Sanction Letter -----");
        System.out.println("Loan ID       : " + loanId);
        System.out.println("Customer      : " + customer.getUsername());
        System.out.println("Type          : " + type);
        System.out.printf ("Amount Disbursed: Rs%.2f%n", principal);
        System.out.printf ("Interest Rate : %.2f%%%n", interestRate);
        System.out.println("Tenure        : " + tenureYears + " years");
        System.out.printf ("Monthly EMI   : Rs%.2f%n", emiValue);
        System.out.printf ("Total Repayment: Rs%.2f%n", (emiValue * totalEMIs));
        System.out.println("First Due Date: " + startDate.plusMonths(1));
        // Show first month breakdown
        double firstMonthInterest = remainingPrincipal * monthlyRate;
        double firstMonthPrincipal = Math.min(emiValue - firstMonthInterest, remainingPrincipal);
        System.out.println("First Month -> Interest: Rs" + String.format("%.2f", firstMonthInterest)
                + " | Principal: Rs" + String.format("%.2f", firstMonthPrincipal));
        System.out.println("--------------------------------");
    }

    public void rejectLoan(String reason) {
        this.rejected = true;
        this.processed = true;
        this.rejectionReason = (reason == null || reason.isBlank()) ? "Not specified" : reason.trim();
        System.out.println("Loan ID " + loanId + " Rejected. Reason: " + this.rejectionReason);
    }

    public void displayLoanSummary() {
        System.out.println("\nLoan ID: " + loanId);
        System.out.println("Customer: " + customer.getUsername());
        System.out.println("Type: " + type);
        System.out.printf ("Principal: Rs%.2f%n", principal);
        System.out.println("Tenure: " + tenureYears + " years");
        System.out.printf ("Interest Rate: %.2f%%%n", interestRate);
        String status = approved ? "Approved" : (rejected ? "Rejected" : "Pending");
        System.out.println("Status: " + status);
        if (rejected) System.out.println("Rejection Reason: " + rejectionReason);
        if (approved) {
            System.out.printf("EMI: Rs%.2f | EMIs Paid: %d/%d | Remaining Principal: Rs%.2f%n",
                    emiValue, emisPaid, totalEMIs, Math.max(0, remainingPrincipal));
        }
    }

    public void payOneEMI(boolean late) {
        if (!approved) { System.out.println("Loan not approved."); return; }
        if (remainingPrincipal <= 0.01) { System.out.println("Loan already closed."); return; }

        // Late penalty added to principal
        double penalty = 0.0;
        if (late) {
            penalty = LATE_PENALTY_RATE_ON_EMI * emiValue;
            remainingPrincipal += penalty;
            System.out.printf("Late payment penalty applied: Rs%.2f%n", penalty);
        }

        // Interest for current month
        double interest = remainingPrincipal * monthlyRate;
        double principalComponent = emiValue - interest;

        if (principalComponent > remainingPrincipal) {
            // Last payment adjustment
            principalComponent = remainingPrincipal;
        }

        remainingPrincipal -= principalComponent;
        emisPaid++;

        System.out.println("----- EMI Payment Receipt -----");
        System.out.printf ("EMI Paid        : Rs%.2f%n", emiValue);
        if (late) System.out.printf("Late Penalty     : Rs%.2f%n", penalty);
        System.out.printf ("Interest Component: Rs%.2f%n", interest);
        System.out.printf ("Principal Component: Rs%.2f%n", principalComponent);
        System.out.printf ("Remaining Principal: Rs%.2f%n", Math.max(0, remainingPrincipal));
        System.out.printf ("EMIs Paid/Total  : %d/%d%n", emisPaid, totalEMIs);
        System.out.println("--------------------------------");

        if (remainingPrincipal <= 0.01) {
            System.out.println(" Loan Closed. No outstanding balance.");
            remainingPrincipal = 0;
        }
    }

    public void printAmortizationSchedule() {
        if (!approved) {
            System.out.println("Loan not approved yet. Schedule will start after approval.");
            return;
        }
        System.out.println("\n------ Amortization Schedule (First 24 months or until closure) ------");
        double bal = remainingPrincipal; // remaining after latest state
        // To show the schedule from NOW, we rebuild a virtual schedule from current state
        // For clarity, we show up to 24 future months.
        for (int i = 1; i <= 24 && bal > 0.01; i++) {
            double interest = bal * monthlyRate;
            double principalComp = Math.min(emiValue - interest, bal);
            bal -= principalComp;
            System.out.printf("Month %2d | Interest: Rs%9.2f | Principal: Rs%9.2f | Balance: Rs%10.2f%n",
                    i, interest, principalComp, Math.max(0, bal));
        }
        System.out.println("---------------------------------------------------------------------");
    }
}

// ------------------- LoanSystem Class -------------------
class LoanSystem {
    private List<User> users = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();

    public void addUser(User user) { users.add(user); }
    public void addLoan(Loan loan) { loans.add(loan); }

    public void viewAllLoans() {
        if (loans.isEmpty()) { System.out.println("No loans in system."); return; }
        for (Loan loan : loans) { loan.displayLoanSummary(); }
    }

    public Loan findLoanById(int id) {
        for (Loan loan : loans) if (loan.getLoanId() == id) return loan;
        return null;
    }

    public User authenticate(String uname, String pass) {
        for (User u : users) if (u.login(uname, pass)) return u;
        return null;
    }

    // Signup new customers
    public Customer signup(Scanner sc) {
        System.out.println("Enter Username: ");
        String uname = sc.nextLine().trim();
        System.out.println("Enter Password: ");
        String pass = sc.nextLine();
        System.out.println("Enter Annual Income (Rs): ");
        double income = readPositiveDouble(sc);
        System.out.println("Enter Property Value (Rs): ");
        double property = readPositiveDouble(sc);
        System.out.println("Enter Age: ");
        int age = readPositiveInt(sc);
        System.out.println("Enter CIBIL Score: ");
        int cibil = readPositiveInt(sc);
        System.out.println("Enter Employment Type (Salaried/Self-Employed): ");
        String emp = sc.nextLine().trim();

        Customer newCustomer = new Customer(uname, pass, income, property, age, cibil, emp);
        addUser(newCustomer);
        System.out.println("Signup Successful! You can now login.");
        return newCustomer;
    }

    // Interest rate by loan type
    public static double rateForType(String type) {
        if (type == null) return 10.5;
        switch (type.trim().toLowerCase()) {
            case "home": return 7.0;
            case "education": return 6.5;
            case "vehicle": return 8.0;
            case "business": return 9.5;
            default: return 10.5; // personal/others
        }
    }

    private static int readPositiveInt(Scanner sc) {
        while (true) {
            try { int v = Integer.parseInt(sc.nextLine().trim()); if (v > 0) return v; }
            catch (Exception ignored) {}
            System.out.print("Enter a positive integer: ");
        }
    }
    private static double readPositiveDouble(Scanner sc) {
        while (true) {
            try { double v = Double.parseDouble(sc.nextLine().trim()); if (v > 0) return v; }
            catch (Exception ignored) {}
            System.out.print("Enter a positive number: ");
        }
    }
}

// ------------------- Main Class (public) -------------------
public class LoanAutomationSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LoanSystem system = new LoanSystem();

        // Preloaded sample users
        system.addUser(new Customer("Mohit", "1234", 500000, 2000000, 30, 720, "Salaried"));
        system.addUser(new Admin("admin", "admin123"));

        while (true) {
            System.out.println("\n--- SBI Loan Automation System ---");
            System.out.println("1. Login");
            System.out.println("2. Sign Up");
            System.out.println("3. Exit");
            int choice = readPositiveInt(sc);

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter Username: ");
                    String uname = sc.nextLine().trim();
                    System.out.print("Enter Password: ");
                    String pass = sc.nextLine();
                    User user = system.authenticate(uname, pass);
                    if (user != null) {
                        System.out.println("Login Successful!");
                        user.showMenu(sc, system);
                    } else {
                        System.out.println("Invalid Credentials.");
                    }
                }
                case 2 -> system.signup(sc);
                case 3 -> {
                    System.out.println("Exiting... Thank you!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static int readPositiveInt(Scanner sc) {
        while (true) {
            try { int v = Integer.parseInt(sc.nextLine().trim()); if (v > 0) return v; }
            catch (Exception ignored) {}
            System.out.print("Enter a positive integer: ");
        }
    }
}
