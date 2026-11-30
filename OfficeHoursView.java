
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Handles the console input and output for OfficeHours.
 *
 * @author Shrey Agarwal
 * @version 2026-11-16
 */
public class OfficeHoursView {

    private final Scanner input;
    private final PrintStream output;

    public OfficeHoursView(Scanner input, PrintStream output) {
        if (input == null || output == null) {
            throw new IllegalArgumentException(
                "Input and output cannot be null");
        }

        this.input = input;
        this.output = output;
    }

    public void displayMenu() {
        output.println();
        output.println("=== OfficeHours ===");
        output.println("1. Join waiting line");
        output.println("2. View waiting line");
        output.println("3. Call next student");
        output.println("4. Cancel request");
        output.println("5. TA arrives (add a TA)");
        output.println("6. TA leaves");
        output.println("7. Manage categories");
        output.println("8. Exit");
    }

    /**
     * Displays the numbered help categories, marking priority ones.
     *
     * @param labels
     *            the category labels, in menu order
     * @param priorities
     *            whether each category is currently priority
     * @throws IllegalArgumentException
     *             if either list is null, contains null, or the sizes differ
     */
    public void displayCategoryMenu(
        List<String> labels,
        List<Boolean> priorities) {
        if (labels == null || priorities == null
            || labels.size() != priorities.size()) {
            throw new IllegalArgumentException("Invalid category list");
        }

        output.println("What kind of help do you need?");

        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i) == null || priorities.get(i) == null) {
                throw new IllegalArgumentException(
                    "Category cannot be null");
            }

            output.println("  " + (i + 1) + ". "
                + labels.get(i)
                + (priorities.get(i) ? " [priority]" : ""));
        }
    }

    /**
     * Displays the category management options.
     */
    public void displayCategoryOptions() {
        output.println("Manage categories:");
        output.println("  1. Change a category's priority");
        output.println("  2. Add a category");
        output.println("  3. Remove a category");
        output.println("  4. Back");
    }

    public String readLine(String prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException(
                "Prompt cannot be null");
        }

        output.print(prompt);

        if (!input.hasNextLine()) {
            return null;
        }

        return input.nextLine();
    }

    public void displayMessage(String message) {
        if (message == null) {
            throw new IllegalArgumentException(
                "Message cannot be null");
        }

        output.println(message);
    }

    public void displayCalledRequest(HelpRequest request) {
        if (request == null) {
            throw new IllegalArgumentException(
                "Request cannot be null");
        }

        output.println("Now serving: " + request.getName());
        output.println("Student ID: " + request.getStudentId());
        output.println("Topic: " + request.getTopic());

        if (request.isUrgent()) {
            output.println("Priority: yes");
        }
    }

    /**
     * Displays the waiting list without time estimates.
     */
    public void displayWaitingList(
        List<HelpRequest> requests, int total) {

        displayWaitingList(requests, total, null);
    }


    /**
     * Displays the waiting list with estimated times.
     */
    public void displayWaitingList(
        List<HelpRequest> requests,
        int total,
        List<Integer> estimatedWaitTimes) {

        if (requests == null || total < 0
            || requests.size() != total
            || (estimatedWaitTimes != null
                && estimatedWaitTimes.size() != total)) {

            throw new IllegalArgumentException(
                "Invalid waiting list");
        }

        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i) == null
                || (estimatedWaitTimes != null
                    && (estimatedWaitTimes.get(i) == null
                        || estimatedWaitTimes.get(i) < 0))) {

                throw new IllegalArgumentException(
                    "Invalid waiting list entry");
            }
        }

        output.println();
        output.println("=== Waiting Line ===");
        output.println("Total students: " + total);

        if (requests.isEmpty()) {
            output.println("No students waiting.");
            return;
        }

        printEntries(requests, estimatedWaitTimes);
    }


    /**
     * Displays the TAs on duty as a numbered menu with each line's size.
     *
     * @param taNames
     *            the TA names, in menu order
     * @param waitingCounts
     *            how many students wait in each TA's line
     * @param includeShortest
     *            true to add a final "Shortest line" option
     * @throws IllegalArgumentException
     *             if the lists are null, contain null, or differ in size
     */
    public void displayTAMenu(
        List<String> taNames,
        List<Integer> waitingCounts,
        boolean includeShortest) {

        if (taNames == null || waitingCounts == null
            || taNames.size() != waitingCounts.size()) {
            throw new IllegalArgumentException("Invalid TA list");
        }

        output.println("Which TA?");

        for (int i = 0; i < taNames.size(); i++) {
            if (taNames.get(i) == null || waitingCounts.get(i) == null) {
                throw new IllegalArgumentException("Invalid TA entry");
            }

            output.println("  " + (i + 1) + ". " + taNames.get(i)
                + " (" + waitingCounts.get(i) + " waiting)");
        }

        if (includeShortest) {
            output.println("  " + (taNames.size() + 1) + ". Shortest line");
        }
    }


    /**
     * Displays one TA's line: who they are helping and who is waiting.
     *
     * @param taName
     *            the TA's name
     * @param currentStudent
     *            the student being helped, or null if none
     * @param requests
     *            the waiting requests in service order
     * @param estimatedWaitTimes
     *            estimated waits matching requests
     * @throws IllegalArgumentException
     *             if the name or lists are null, or the lists differ in
     *             size or contain invalid entries
     */
    public void displayTALine(
        String taName,
        HelpRequest currentStudent,
        List<HelpRequest> requests,
        List<Integer> estimatedWaitTimes) {

        if (taName == null || requests == null || estimatedWaitTimes == null
            || requests.size() != estimatedWaitTimes.size()) {
            throw new IllegalArgumentException("Invalid TA line");
        }

        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i) == null || estimatedWaitTimes.get(i) == null
                || estimatedWaitTimes.get(i) < 0) {
                throw new IllegalArgumentException("Invalid waiting list entry");
            }
        }

        output.println();
        output.println("=== " + taName + " ===");
        output.println("Now helping: " + (currentStudent == null ? "nobody"
            : currentStudent.getName() + " ("
                + currentStudent.getStudentId() + ")"));
        output.println("Waiting: " + requests.size());

        if (requests.isEmpty()) {
            output.println("No students waiting.");
            return;
        }

        printEntries(requests, estimatedWaitTimes);
    }


    /**
     * Prints numbered waiting entries with optional estimates.
     */
    private void printEntries(
        List<HelpRequest> requests,
        List<Integer> estimatedWaitTimes) {

        for (int i = 0; i < requests.size(); i++) {
            HelpRequest request = requests.get(i);

            String estimate = estimatedWaitTimes == null ? ""
                : " - Estimated wait: "
                    + estimatedWaitTimes.get(i)
                    + " minutes";

            String tag = request.isUrgent() ? "[PRIORITY] " : "";

            output.println((i + 1) + ". "
                + tag
                + request.getName()
                + " (" + request.getStudentId() + ")"
                + " - " + request.getTopic()
                + estimate);
        }
    }
}
