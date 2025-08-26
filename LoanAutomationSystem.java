import java.util.*;

// ------------------- User Class -------------------
abstract class User {
    protected String username;
    protected String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public boolean login(String uname, String pass) {
        return username.equals(uname) && password.equals(pass);
    }

    public abstract void showMenu(Scanner sc, LoanSystem system);
}

// ------------------- Customer Class -------------------
class Customer extends User {
    private List<Loan> loans = new ArrayList<>();
    private double salary;
    private int age;
    private int cibilScore;

    public Customer(String username, String password, double salary, int age, int cibilScore) {
        super(username, password);
        this.salary = salary;
        this.age = age;
        this.cibilScore = cibilScore;
    }

    public void applyLoan(Scanner sc, LoanSystem system) {
        System.out.println("Enter Loan Type (Home/Personal/Education/Vehicle/Business): ");
        String type = sc.nextLine();
        System.out.println("Enter Principal Amount: ");
        double principal = sc.nextDouble();
        System.out.println("Enter Tenure (in years): ");
        int years = sc.nextInt();
        sc.nextLine();

        // Eligibility check
        if (salary < 20000 || age < 21 || cibilScore < 650) {
            System.out.println("Loan Application Rejected: Eligibility criteria not met.");
            return;
        }

        Loan loan = new Loan(type, principal, years, this);
        loans.add(loan);
        system.addLoan(loan);
        System.out.println("Loan Application Submitted. Loan ID: " + loan.getLoanId());
    }

    public void viewLoans() {
        if (loans.isEmpty()) {
            System.out.println("No active loans.");
            return;
        }
        for (Loan loan : loans) {
            loan.displayLoanDetails();
        }
    }

    @Override
    public void showMenu(Scanner sc, LoanSystem system) {
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Apply Loan");
            System.out.println("2. View My Loans");
            System.out.println("3. Logout");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1 -> applyLoan(sc, system);
                case 2 -> viewLoans();
                case 3 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}

// ------------------- Admin Class -------------------
class Admin extends User {
    public Admin(String username, String password) {
        super(username, password);
    }

    @Override
    public void showMenu(Scanner sc, LoanSystem system) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. View All Loan Applications");
            System.out.println("2. Approve/Reject Loan");
            System.out.println("3. Logout");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1 -> system.viewAllLoans();
                case 2 -> {
                    System.out.println("Enter Loan ID to review: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    Loan loan = system.findLoanById(id);
                    if (loan != null) {
                        System.out.println("Approve Loan? (yes/no): ");
                        String ans = sc.nextLine();
                        if (ans.equalsIgnoreCase("yes")) {
                            loan.approveLoan();
                        } else {
                            loan.rejectLoan();
                        }
                    } else {
                        System.out.println("Loan ID not found.");
                    }
                }
                case 3 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}

// ------------------- Loan Class -------------------
class Loan {
    private static int counter = 1000;
    private int loanId;
    private String type;
    private double principal;
    private int tenure; // years
    private double interestRate = 8.5;
    private boolean approved = false;
    private boolean rejected = false;
    private Customer customer; // OWNER of loan

    public Loan(String type, double principal, int tenure, Customer customer) {
        this.loanId = counter++;
        this.type = type;
        this.principal = principal;
        this.tenure = tenure;
        this.customer = customer;
    }

    public int getLoanId() {
        return loanId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void approveLoan() {
        approved = true;
        System.out.println("Loan ID " + loanId + " Approved and Disbursed.");
        generateSanctionLetter();
    }

    public void rejectLoan() {
        rejected = true;
        System.out.println("Loan ID " + loanId + " Rejected.");
    }

    public void generateSanctionLetter() {
        System.out.println("----- Loan Sanction Letter -----");
        System.out.println("Loan ID: " + loanId);
        System.out.println("Customer: " + customer.getUsername());
        System.out.println("Type: " + type);
        System.out.println("Amount: " + principal);
        System.out.println("Tenure: " + tenure + " years");
        System.out.println("Rate: " + interestRate + "%");
        System.out.println("-------------------------------");
    }

    public void displayLoanDetails() {
        System.out.println("\nLoan ID: " + loanId);
        System.out.println("Customer: " + customer.getUsername());
        System.out.println("Type: " + type);
        System.out.println("Principal: " + principal);
        System.out.println("Tenure: " + tenure + " years");
        System.out.println("Interest Rate: " + interestRate + "%");
        System.out.println("Status: " + (approved ? "Approved" : rejected ? "Rejected" : "Pending"));
        if (approved) {
            calculateEMI();
        }
    }

    public void calculateEMI() {
        int months = tenure * 12;
        double monthlyRate = interestRate / 12 / 100;
        double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, months))
                / (Math.pow(1 + monthlyRate, months) - 1);
        System.out.printf("Monthly EMI: %.2f%n", emi);
    }
}

// ------------------- LoanSystem Class -------------------
class LoanSystem {
    private List<User> users = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();

    public void addUser(User user) {
        users.add(user);
    }

    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    public void viewAllLoans() {
        if (loans.isEmpty()) {
            System.out.println("No loans in system.");
            return;
        }
        for (Loan loan : loans) {
            loan.displayLoanDetails();
        }
    }

    public Loan findLoanById(int id) {
        for (Loan loan : loans) {
            if (loan.getLoanId() == id)
                return loan;
        }
        return null;
    }

    public User authenticate(String uname, String pass) {
        for (User u : users) {
            if (u.login(uname, pass))
                return u;
        }
        return null;
    }
}

// ------------------- Main Class -------------------
public class LoanAutomationSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LoanSystem system = new LoanSystem();

        // Preloaded users
        system.addUser(new Customer("nisanthu", "1234", 30000, 25, 700));
        system.addUser(new Customer("cust2", "1234", 15000, 20, 600)); // will fail eligibility
        system.addUser(new Admin("admin", "admin123"));

        while (true) {
            System.out.println("\n--- SBI Loan Automation System ---");
            System.out.print("Enter Username: ");
            String uname = sc.nextLine();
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
    }
}
