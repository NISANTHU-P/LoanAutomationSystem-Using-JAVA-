Loan Automation System - Console-Based Java Project
Overview:

  The Loan Automation System is a console-based Java application developed in adherence to Object-Oriented Programming (OOP) principles.
  It simulates a simplified loan management system for a banking environment, offering functionalities for both customers and staff administrators.

  The system encompasses key banking operations such as loan applications, eligibility assessments, approval and rejection processes, EMI calculations, repayment management, and administrative reporting.

Features:
  User Authentication & Roles

  Secure authentication for both customers and bank staff.

  Role-based access is provided as follows:

  Customer: Apply for loans, view EMI schedules, and track repayment status.

  Staff/Admin: Approve or reject loan applications, manage loan records, and generate reports.

Loan Application:

  Facility to apply for multiple types of loans (Home, Personal, Education, Vehicle, Business).

  Automatic generation of unique loan application IDs.

  Simulation of document uploads for KYC and income verification.

Loan Eligibility Check:

  Assessment of eligibility based on the following parameters:

  Salary / income level

  Age

  Simulated CIBIL score

  Existing loan obligations and repayment capacity

Loan Calculator:

  EMI computation based on loan amount, interest rate, and tenure.

  Generation of a detailed amortization schedule.

Loan Approval Workflow:

  Review of loan applications by staff.

  Automated approval when eligibility criteria are satisfied.

  Provision for manual override by staff members.

  Customer notification regarding approval or rejection status.

Loan Disbursement:

  Simulation of loan disbursement by crediting the customer’s account.

  Generation of a formal loan sanction letter.

Repayment Management:

  Scheduling of EMIs along with due date reminders.

  Auto-debit simulation for EMI deduction from customer account balances.

  Monitoring of overdue payments and application of penalties.

Customer Dashboard:

  Access to loan details, EMI schedules, and payment history.

  Tracking of outstanding balances.

  Option to apply for prepayment or foreclosure.

Admin/Staff Dashboard:

  Management of all loan applications.

  Monitoring of active loans and repayment statuses.

  Report generation (e.g., defaulters, disbursement summaries, repayment collections).

  Dynamic management of interest rates.

Technology Stack:

  Programming Language: Java 

    Concepts Utilized:

      Object-Oriented Programming (Classes, Inheritance, Polymorphism, Encapsulation)

      Java Collections Framework

      Console-Based User Interface

Project Structure
    LoanAutomationSystem/
    │── Main.java             # Entry point of the application
    │── User.java             # Abstract class for common user attributes
    │── Customer.java         # Customer-specific functionalities
    │── Staff.java            # Staff/Admin-specific functionalities
    │── Loan.java             # Loan details and EMI calculation logic
    │── README.md             # Project documentation

How to Run

  Clone the repository or download the source code.

  Compile the Java files:

    javac LoanAutomationSystem.java


  Execute the application:

    java LoanAutomationSystem


  Use the console-based menu to navigate between Customer and Staff functionalities.

Future Enhancements:

  Integration with relational databases (MySQL / PostgreSQL).

  Development of a Graphical User Interface (JavaFX / Swing).

  Integration of real-time credit score APIs.

  SMS/Email notification support for EMI reminders.

  Multi-currency support for international loan management.

Author:

  Developed by Nisanthu
  For academic and demonstration purposes.