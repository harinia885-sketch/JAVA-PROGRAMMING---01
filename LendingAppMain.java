import java.util.*;

// ===== Borrower Class =====
class Borrower {
    private String borrowerId;
    private String name;
    private String region;
    private int creditScore;
    private List<Loan> activeLoans = new ArrayList<>();

    public Borrower(String borrowerId, String name, String region, int creditScore) {
        this.borrowerId = borrowerId;
        this.name = name;
        this.region = region;
        this.creditScore = creditScore;
    }

    public void addLoan(Loan loan) {
        activeLoans.add(loan);
    }

    public String getName() { return name; }

    @Override
    public String toString() {
        return borrowerId + " | " + name + " | Region: " + region + " | Score: " + creditScore;
    }
}

// ===== Lender Class =====
class Lender {
    private String lenderId;
    private String name;
    private double walletBalance;

    public Lender(String lenderId, String name, double walletBalance) {
        this.lenderId = lenderId;
        this.name = name;
        this.walletBalance = walletBalance;
    }

    public boolean fundLoan(Loan loan, double amount) {
        if (walletBalance >= amount) {
            walletBalance -= amount;
            loan.addFunds(amount);
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return lenderId + " | " + name + " | Balance: " + walletBalance;
    }
}

// ===== Loan Base Class =====
class Loan {
    protected String loanId;
    protected Borrower borrower;
    protected double principal;
    protected double fundedAmount;
    protected String status;

    public Loan(String loanId, Borrower borrower, double principal) {
        this.loanId = loanId;
        this.borrower = borrower;
        this.principal = principal;
        this.fundedAmount = 0;
        this.status = "LISTED";
    }

    public void addFunds(double amount) {
        fundedAmount += amount;
        if (fundedAmount >= principal) {
            status = "FUNDED";
        }
    }

    public void disburse() {
        if (status.equals("FUNDED")) {
            status = "DISBURSED";
            borrower.addLoan(this);
        }
    }

    // Overridable schedule
    public String loanSchedule() {
        return "Generic Loan Schedule";
    }

    @Override
    public String toString() {
        return loanId + " | Borrower: " + borrower.getName() +
               " | Principal: " + principal + " | Funded: " + fundedAmount +
               " | Status: " + status;
    }
}

// ===== EducationLoan (Inheritance + Overriding) =====
class EducationLoan extends Loan {
    public EducationLoan(String loanId, Borrower b, double p) {
        super(loanId, b, p);
    }

    @Override
    public String loanSchedule() {
        return "Education Loan: 3 months grace, then EMIs.";
    }
}

// ===== BusinessLoan (Inheritance + Overriding) =====
class BusinessLoan extends Loan {
    public BusinessLoan(String loanId, Borrower b, double p) {
        super(loanId, b, p);
    }

    @Override
    public String loanSchedule() {
        return "Business Loan: Regular EMI from Month 1.";
    }
}

// ===== LendingService Class =====
class LendingService {
    private List<Borrower> borrowers = new ArrayList<>();
    private List<Lender> lenders = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();

    public Borrower registerBorrower(String id, String name, String region, int score) {
        Borrower b = new Borrower(id, name, region, score);
        borrowers.add(b);
        return b;
    }

    public Lender registerLender(String id, String name, double balance) {
        Lender l = new Lender(id, name, balance);
        lenders.add(l);
        return l;
    }

    public Loan createEducationLoan(String id, Borrower b, double principal) {
        Loan loan = new EducationLoan(id, b, principal);
        loans.add(loan);
        return loan;
    }

    public Loan createBusinessLoan(String id, Borrower b, double principal) {
        Loan loan = new BusinessLoan(id, b, principal);
        loans.add(loan);
        return loan;
    }

    public void showAllLoans() {
        for (Loan loan : loans) {
            System.out.println(loan);
        }
    }
}

// ===== Main App =====
public class LendingAppMain {
    public static void main(String[] args) {
        LendingService service = new LendingService();

        // Register
        Borrower b1 = service.registerBorrower("B1", "Ravi", "Chennai", 750);
        Lender l1 = service.registerLender("L1", "Anita", 5000);

        // Create Loan
        Loan eduLoan = service.createEducationLoan("LN1", b1, 2000);
        Loan bizLoan = service.createBusinessLoan("LN2", b1, 3000);

        // Fund Loan
        l1.fundLoan(eduLoan, 2000); // full fund
        eduLoan.disburse();

        // Show loans
        service.showAllLoans();

        // Show schedule
        System.out.println(eduLoan.loanSchedule());
        System.out.println(bizLoan.loanSchedule());
    }
}
