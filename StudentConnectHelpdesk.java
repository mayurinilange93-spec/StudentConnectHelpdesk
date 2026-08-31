import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

// ============================================================
// STUDENTCONNECT - COLLEGE HELP DESK SYSTEM
// Java Internship Project
// Core Java + OOP
// ============================================================

public class StudentConnectHelpdesk {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Ticket> tickets = new ArrayList<>();

    static int nextTicketId = 1001;

    public static void main(String[] args) {

        showWelcomeScreen();

        while (true) {

            showMainMenu();

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    createTicket();
                    break;

                case 2:
                    updateTicket();
                    break;

                case 3:
                    viewTicket();
                    break;

                case 4:
                    searchTicket();
                    break;

                case 5:
                    updateTicketStatus();
                    break;

                case 6:
                    addResolution();
                    break;

                case 7:
                    dashboard();
                    break;

                case 8:
                    viewAllTickets();
                    break;

                case 9:
                    System.out.println();
                    System.out.println("==============================================");
                    System.out.println(" Thank you for using StudentConnect Helpdesk!");
                    System.out.println("==============================================");
                    return;

                default:
                    System.out.println(
                            "\n[ERROR] Invalid choice. Please select 1 to 9."
                    );
            }
        }
    }

    // ========================================================
    // WELCOME SCREEN
    // ========================================================

    static void showWelcomeScreen() {

        System.out.println();
        System.out.println("======================================================");
        System.out.println("          [STUDENTCONNECT HELPDESK]");
        System.out.println("        College IT & Student Support System");
        System.out.println("======================================================");
        System.out.println("        Your problem. Our responsibility.");
        System.out.println("======================================================");
    }

    // ========================================================
    // MAIN MENU
    // ========================================================

    static void showMainMenu() {

        System.out.println();
        System.out.println("========== STUDENTCONNECT MENU ==========");
        System.out.println("1. Create Support Ticket");
        System.out.println("2. Update Ticket");
        System.out.println("3. View Ticket");
        System.out.println("4. Search Ticket");
        System.out.println("5. Update Ticket Status");
        System.out.println("6. Add Resolution");
        System.out.println("7. Helpdesk Dashboard");
        System.out.println("8. View All Tickets");
        System.out.println("9. Exit");
        System.out.println("========================================");
    }

    // ========================================================
    // CREATE TICKET
    // ========================================================

    static void createTicket() {

        System.out.println();
        System.out.println("=============== CREATE SUPPORT TICKET ===============");

        String studentName =
                readNonEmpty("Enter Student Name: ");

        String studentId =
                readNonEmpty("Enter Student ID: ");

        String email;

        while (true) {

            email = readNonEmpty("Enter Email: ");

            if (isValidEmail(email)) {
                break;
            }

            System.out.println(
                    "[ERROR] Invalid email. Example: student@gmail.com"
            );
        }

        String title;

        while (true) {

            title = readNonEmpty("Enter Ticket Title: ");

            if (title.length() >= 5) {
                break;
            }

            System.out.println(
                    "[ERROR] Ticket title must contain at least 5 characters."
            );
        }

        String description =
                readNonEmpty("Describe your problem: ");

        Category category = selectCategory();

        Priority priority = selectPriority();

        User student =
                new User(studentName, studentId, email);

        Ticket ticket =
                new Ticket(
                        nextTicketId,
                        student,
                        title,
                        description,
                        category,
                        priority
                );

        // Automatically assign support staff
        ticket.setAssignedTo(assignStaff(category));

        tickets.add(ticket);

        System.out.println();
        System.out.println("================================================");
        System.out.println("       [SUCCESS] TICKET CREATED SUCCESSFULLY");
        System.out.println("================================================");
        System.out.println("Ticket ID     : #" + ticket.getTicketId());
        System.out.println("Student       : " + studentName);
        System.out.println("Category      : " + category);
        System.out.println("Priority      : " + priority);
        System.out.println("Assigned To   : " + ticket.getAssignedTo());
        System.out.println("Status        : " + ticket.getStatus());
        System.out.println("Created At    : " + ticket.getCreatedAt());
        System.out.println("================================================");

        nextTicketId++;
    }

    // ========================================================
    // UPDATE TICKET
    // ========================================================

    static void updateTicket() {

        System.out.println();
        System.out.println("================ UPDATE TICKET =================");

        int id = readInt("Enter Ticket ID: ");

        Ticket ticket = findTicket(id);

        if (ticket == null) {

            System.out.println("[ERROR] Ticket not found.");
            return;
        }

        if (ticket.getStatus() == Status.CLOSED) {

            System.out.println(
                    "[ERROR] Closed tickets cannot be modified."
            );

            return;
        }

        System.out.println();
        ticket.shortDisplay();

        System.out.println();
        System.out.println("What would you like to update?");
        System.out.println("1. Ticket Title");
        System.out.println("2. Description");
        System.out.println("3. Category");
        System.out.println("4. Priority");
        System.out.println("5. Cancel");

        int choice = readInt("Enter choice: ");

        switch (choice) {

            case 1:

                String title =
                        readNonEmpty("Enter new title: ");

                if (title.length() < 5) {

                    System.out.println(
                            "[ERROR] Title must contain at least 5 characters."
                    );

                    return;
                }

                ticket.setTitle(title);

                System.out.println(
                        "[OK] Ticket title updated."
                );

                break;

            case 2:

                String description =
                        readNonEmpty("Enter new description: ");

                ticket.setDescription(description);

                System.out.println(
                        "[OK] Description updated."
                );

                break;

            case 3:

                Category category = selectCategory();

                ticket.setCategory(category);

                ticket.setAssignedTo(
                        assignStaff(category)
                );

                System.out.println(
                        "[OK] Category and assigned staff updated."
                );

                break;

            case 4:

                Priority priority = selectPriority();

                ticket.setPriority(priority);

                System.out.println(
                        "[OK] Priority updated."
                );

                break;

            case 5:

                System.out.println(
                        "Update cancelled."
                );

                break;

            default:

                System.out.println(
                        "❌ Invalid choice."
                );
        }
    }

    // ========================================================
    // VIEW SINGLE TICKET
    // ========================================================

    static void viewTicket() {

        System.out.println();
        System.out.println("================ VIEW TICKET =================");

        int id = readInt("Enter Ticket ID: ");

        Ticket ticket = findTicket(id);

        if (ticket == null) {

            System.out.println(
                    "[ERROR] Ticket #" + id + " does not exist."
            );

            return;
        }

        ticket.displayFull();
    }

    // ========================================================
    // SEARCH TICKET
    // ========================================================

    static void searchTicket() {

        System.out.println();
        System.out.println("================ SEARCH TICKETS =================");

        System.out.println("1. Search by Ticket ID");
        System.out.println("2. Search by Student Name");
        System.out.println("3. Search by Student ID");
        System.out.println("4. Search by Category");
        System.out.println("5. Search by Priority");
        System.out.println("6. Search by Status");

        int choice = readInt("Enter choice: ");

        boolean found = false;

        switch (choice) {

            case 1:

                int id = readInt("Enter Ticket ID: ");

                Ticket ticket = findTicket(id);

                if (ticket != null) {

                    ticket.displayFull();
                    found = true;
                }

                break;

            case 2:

                String name =
                        readNonEmpty("Enter Student Name: ");

                for (Ticket t : tickets) {

                    if (t.getStudent()
                            .getName()
                            .toLowerCase()
                            .contains(name.toLowerCase())) {

                        t.shortDisplay();
                        found = true;
                    }
                }

                break;

            case 3:

                String studentId =
                        readNonEmpty("Enter Student ID: ");

                for (Ticket t : tickets) {

                    if (t.getStudent()
                            .getStudentId()
                            .equalsIgnoreCase(studentId)) {

                        t.shortDisplay();
                        found = true;
                    }
                }

                break;

            case 4:

                Category category = selectCategory();

                for (Ticket t : tickets) {

                    if (t.getCategory() == category) {

                        t.shortDisplay();
                        found = true;
                    }
                }

                break;

            case 5:

                Priority priority = selectPriority();

                for (Ticket t : tickets) {

                    if (t.getPriority() == priority) {

                        t.shortDisplay();
                        found = true;
                    }
                }

                break;

            case 6:

                Status status = selectStatus();

                for (Ticket t : tickets) {

                    if (t.getStatus() == status) {

                        t.shortDisplay();
                        found = true;
                    }
                }

                break;

            default:

                System.out.println(
                        " Invalid choice."
                );

                return;
        }

        if (!found) {

            System.out.println(
                    "\n No matching tickets found."
            );
        }
    }

    // ========================================================
    // UPDATE STATUS
    // ========================================================

    static void updateTicketStatus() {

        System.out.println();
        System.out.println("================ UPDATE STATUS =================");

        int id = readInt("Enter Ticket ID: ");

        Ticket ticket = findTicket(id);

        if (ticket == null) {

            System.out.println(
                    "Ticket not found."
            );

            return;
        }

        System.out.println(
                "Current Status: " + ticket.getStatus()
        );

        System.out.println();
        System.out.println("Allowed workflow:");
        System.out.println("OPEN → IN PROGRESS → RESOLVED → CLOSED");

        Status newStatus = selectStatus();

        if (isValidStatusChange(
                ticket.getStatus(),
                newStatus)) {

            ticket.setStatus(newStatus);

            System.out.println();
            System.out.println(
                    "[OK] Status changed successfully."
            );

            System.out.println(
                    "New Status: " + newStatus
            );

        } else {

            System.out.println();
            System.out.println(
                    "[ERROR] Invalid status transition."
            );

            System.out.println(
                    "Please follow: OPEN → IN PROGRESS → RESOLVED → CLOSED"
            );
        }
    }

    // ========================================================
    // RESOLUTION
    // ========================================================

    static void addResolution() {

        System.out.println();
        System.out.println("================ RESOLVE TICKET =================");

        int id = readInt("Enter Ticket ID: ");

        Ticket ticket = findTicket(id);

        if (ticket == null) {

            System.out.println(
                    "[ERROR] Ticket not found."
            );

            return;
        }

        if (ticket.getStatus() == Status.CLOSED) {

            System.out.println(
                    "[ERROR] Closed ticket cannot be resolved again."
            );

            return;
        }

        String resolution =
                readNonEmpty(
                        "Enter resolution / support notes: "
                );

        ticket.setResolution(resolution);

        ticket.setStatus(Status.RESOLVED);

        System.out.println();
        System.out.println(
                "[OK] Ticket #" + id +
                " has been marked as RESOLVED."
        );
    }

    // ========================================================
    // DASHBOARD
    // ========================================================

    static void dashboard() {

        System.out.println();
        System.out.println("=================================================");
        System.out.println("             [DASHBOARD] HELPDESK DASHBOARD");
        System.out.println("=================================================");

        int open = 0;
        int progress = 0;
        int resolved = 0;
        int closed = 0;

        int critical = 0;
        int high = 0;

        for (Ticket ticket : tickets) {

            switch (ticket.getStatus()) {

                case OPEN:
                    open++;
                    break;

                case IN_PROGRESS:
                    progress++;
                    break;

                case RESOLVED:
                    resolved++;
                    break;

                case CLOSED:
                    closed++;
                    break;
            }

            if (ticket.getPriority() == Priority.CRITICAL) {
                critical++;
            }

            if (ticket.getPriority() == Priority.HIGH) {
                high++;
            }
        }

        System.out.println("Total Tickets       : " + tickets.size());
        System.out.println("----------------------------------------------");
        System.out.println("[OPEN] Open         : " + open);
        System.out.println("[PROGRESS] In Progress : " + progress);
        System.out.println("[RESOLVED] Resolved : " + resolved);
        System.out.println("[CLOSED] Closed     : " + closed);
        System.out.println("----------------------------------------------");
        System.out.println("[CRITICAL] Critical : " + critical);
        System.out.println("[HIGH] High Priority: " + high);
        System.out.println("=================================================");
    }

    // ========================================================
    // VIEW ALL
    // ========================================================

    static void viewAllTickets() {

        System.out.println();
        System.out.println("================ ALL TICKETS =================");

        if (tickets.isEmpty()) {

            System.out.println(
                    "[INFO] No tickets available."
            );

            return;
        }

        for (Ticket ticket : tickets) {

            ticket.shortDisplay();
        }
    }

    // ========================================================
    // CATEGORY
    // ========================================================

    static Category selectCategory() {

        while (true) {

            System.out.println();
            System.out.println("Select Category:");
            System.out.println("1. Academic");
            System.out.println("2. Technical / IT");
            System.out.println("3. Examination");
            System.out.println("4. Fees & Accounts");
            System.out.println("5. Library");
            System.out.println("6. Hostel");
            System.out.println("7. Other");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    return Category.ACADEMIC;

                case 2:
                    return Category.TECHNICAL;

                case 3:
                    return Category.EXAMINATION;

                case 4:
                    return Category.FEES;

                case 5:
                    return Category.LIBRARY;

                case 6:
                    return Category.HOSTEL;

                case 7:
                    return Category.OTHER;

                default:

                    System.out.println(
                            "[ERROR] Invalid category."
                    );
            }
        }
    }

    // ========================================================
    // PRIORITY
    // ========================================================

    static Priority selectPriority() {

        while (true) {

            System.out.println();
            System.out.println("Select Priority:");
            System.out.println("1. Low");
            System.out.println("2. Medium");
            System.out.println("3. High");
            System.out.println("4. Critical");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    return Priority.LOW;

                case 2:
                    return Priority.MEDIUM;

                case 3:
                    return Priority.HIGH;

                case 4:
                    return Priority.CRITICAL;

                default:

                    System.out.println(
                            "[ERROR] Invalid priority."
                    );
            }
        }
    }

    // ========================================================
    // STATUS
    // ========================================================

    static Status selectStatus() {

        while (true) {

            System.out.println();
            System.out.println("1. Open");
            System.out.println("2. In Progress");
            System.out.println("3. Resolved");
            System.out.println("4. Closed");

            int choice =
                    readInt("Select status: ");

            switch (choice) {

                case 1:
                    return Status.OPEN;

                case 2:
                    return Status.IN_PROGRESS;

                case 3:
                    return Status.RESOLVED;

                case 4:
                    return Status.CLOSED;

                default:

                    System.out.println(
                            "[ERROR] Invalid status."
                    );
            }
        }
    }

    // ========================================================
    // VALID STATUS WORKFLOW
    // ========================================================

    static boolean isValidStatusChange(
            Status current,
            Status next) {

        if (current == Status.OPEN &&
                next == Status.IN_PROGRESS) {

            return true;
        }

        if (current == Status.IN_PROGRESS &&
                next == Status.RESOLVED) {

            return true;
        }

        if (current == Status.RESOLVED &&
                next == Status.CLOSED) {

            return true;
        }

        // Allow staying on same status
        if (current == next) {
            return true;
        }

        return false;
    }

    // ========================================================
    // AUTOMATIC STAFF ASSIGNMENT
    // ========================================================

    static String assignStaff(Category category) {

        switch (category) {

            case TECHNICAL:
                return "IT Support Team";

            case ACADEMIC:
                return "Academic Support Team";

            case EXAMINATION:
                return "Examination Cell";

            case FEES:
                return "Accounts Department";

            case LIBRARY:
                return "Library Support";

            case HOSTEL:
                return "Hostel Administration";

            default:
                return "Student Support Desk";
        }
    }

    // ========================================================
    // FIND TICKET
    // ========================================================

    static Ticket findTicket(int id) {

        for (Ticket ticket : tickets) {

            if (ticket.getTicketId() == id) {

                return ticket;
            }
        }

        return null;
    }

    // ========================================================
    // INPUT METHODS
    // ========================================================

    static String readNonEmpty(String message) {

        while (true) {

            System.out.print(message);

            String input =
                    sc.nextLine().trim();

            if (!input.isEmpty()) {

                return input;
            }

            System.out.println(
                    "[ERROR] Input cannot be empty."
            );
        }
    }

    static int readInt(String message) {

        while (true) {

            System.out.print(message);

            String input =
                    sc.nextLine().trim();

            try {

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "[ERROR] Please enter a valid number."
                );
            }
        }
    }

    static boolean isValidEmail(String email) {

        return email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
        );
    }
}


// ============================================================
// USER CLASS
// ============================================================

class User {

    private String name;
    private String studentId;
    private String email;

    public User(
            String name,
            String studentId,
            String email) {

        this.name = name;
        this.studentId = studentId;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getEmail() {
        return email;
    }
}


// ============================================================
// TICKET CLASS
// ============================================================

class Ticket {

    private int ticketId;

    private User student;

    private String title;
    private String description;

    private Category category;
    private Priority priority;
    private Status status;

    private String assignedTo;
    private String resolution;

    private String createdAt;

    public Ticket(
            int ticketId,
            User student,
            String title,
            String description,
            Category category,
            Priority priority) {

        this.ticketId = ticketId;
        this.student = student;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;

        this.status = Status.OPEN;

        this.resolution = "Not resolved yet.";

        this.createdAt =
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern(
                                "dd-MM-yyyy HH:mm"
                        )
                );
    }

    public int getTicketId() {
        return ticketId;
    }

    public User getStudent() {
        return student;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public Priority getPriority() {
        return priority;
    }

    public Status getStatus() {
        return status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public void shortDisplay() {

        System.out.println(
                "------------------------------------------------------------"
        );

        System.out.println(
                "ID: #" + ticketId +
                " | Student: " + student.getName() +
                " | Title: " + title
        );

        System.out.println(
                "Category: " + category +
                " | Priority: " + priority +
                " | Status: " + status
        );
    }

    public void displayFull() {

        System.out.println();
        System.out.println(
                "================================================="
        );

        System.out.println(
                "                 [TICKET #" + ticketId + "]"
        );

        System.out.println(
                "================================================="
        );

        System.out.println(
                "Student Name    : " + student.getName()
        );

        System.out.println(
                "Student ID      : " + student.getStudentId()
        );

        System.out.println(
                "Email           : " + student.getEmail()
        );

        System.out.println(
                "-------------------------------------------------"
        );

        System.out.println(
                "Title           : " + title
        );

        System.out.println(
                "Description     : " + description
        );

        System.out.println(
                "Category        : " + category
        );

        System.out.println(
                "Priority        : " + priority
        );

        System.out.println(
                "Status          : " + status
        );

        System.out.println(
                "Assigned To     : " + assignedTo
        );

        System.out.println(
                "Created At      : " + createdAt
        );

        System.out.println(
                "Resolution      : " + resolution
        );

        System.out.println(
                "================================================="
        );
    }
}


// ============================================================
// ENUMS
// ============================================================

enum Category {

    ACADEMIC,
    TECHNICAL,
    EXAMINATION,
    FEES,
    LIBRARY,
    HOSTEL,
    OTHER
}


enum Priority {

    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}


enum Status {

    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}