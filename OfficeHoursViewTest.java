
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for OfficeHoursView.
 *
 * @author Shrey Agarwal
 * @version 2026-11-16
 */
public class OfficeHoursViewTest {

    private OfficeHoursView view;
    private ByteArrayOutputStream output;

    @BeforeEach
    public void setUp() {
        output = new ByteArrayOutputStream();
        view = new OfficeHoursView(
            new Scanner("1\nShrey\n"),
            new PrintStream(output));
    }

    @Test
    public void testDisplayMenu() {
        view.displayMenu();

        String result = output.toString();

        assertTrue(result.contains("Join waiting line"));
        assertTrue(result.contains("View waiting line"));
        assertTrue(result.contains("Call next student"));
        assertTrue(result.contains("Cancel request"));
        assertTrue(result.contains("Exit"));
    }

    @Test
    public void testReadLine() {
        assertEquals("1", view.readLine("Choice: "));
        assertEquals("Shrey", view.readLine("Name: "));
        assertTrue(output.toString().contains("Choice: "));
    }

    @Test
    public void testReadLineEOF() {
        OfficeHoursView emptyView = new OfficeHoursView(
            new Scanner(""), new PrintStream(output));

        assertNull(emptyView.readLine("Choice: "));
    }

    @Test
    public void testDisplayMessage() {
        view.displayMessage("Successfully joined");

        assertTrue(output.toString().contains(
            "Successfully joined"));
    }

    @Test
    public void testDisplayCalledRequest() {
        HelpRequest request = new HelpRequest(
            "Shrey", "123", "Java");

        view.displayCalledRequest(request);

        String result = output.toString();

        assertTrue(result.contains("Shrey"));
        assertTrue(result.contains("123"));
        assertTrue(result.contains("Java"));
    }

    @Test
    public void testDisplayWaitingList() {
        ArrayList<HelpRequest> requests = new ArrayList<>();

        requests.add(new HelpRequest("Shrey", "123", "Java"));
        requests.add(new HelpRequest("Jacob", "456", "Queues"));

        view.displayWaitingList(requests, 2);

        String result = output.toString();

        assertTrue(result.contains("Shrey"));
        assertTrue(result.contains("Jacob"));
        assertTrue(result.contains("Total students: 2"));
    }

    @Test
    public void testEmptyWaitingList() {
        ArrayList<HelpRequest> requests = new ArrayList<>();

        view.displayWaitingList(requests, 0);

        assertTrue(output.toString().contains(
            "No students waiting."));
    }

    @Test
    public void testEstimatedWaitingTimes() {
        ArrayList<HelpRequest> requests = new ArrayList<>();

        requests.add(new HelpRequest("Shrey", "123", "Java"));
        requests.add(new HelpRequest("Jacob", "456", "Queues"));

        view.displayWaitingList(
            requests, 2, Arrays.asList(0, 10));

        String result = output.toString();

        assertTrue(result.contains("Estimated wait: 0 minutes"));
        assertTrue(result.contains("Estimated wait: 10 minutes"));
    }

    @Test
    public void testInvalidWaitingList() {
        assertThrows(IllegalArgumentException.class,
            () -> view.displayWaitingList(null, 0));
    }

    @Test
    public void testInvalidEstimatedWait() {
        ArrayList<HelpRequest> requests = new ArrayList<>();

        requests.add(new HelpRequest("Shrey", "123", "Java"));

        assertThrows(IllegalArgumentException.class,
            () -> view.displayWaitingList(
                requests, 1, Arrays.asList(-5)));
    }

    @Test
    public void testNullConstructorInput() {
        assertThrows(IllegalArgumentException.class,
            () -> new OfficeHoursView(
                null, new PrintStream(output)));
    }

    @Test
    public void testNullMessage() {
        assertThrows(IllegalArgumentException.class,
            () -> view.displayMessage(null));
    }

    @Test
    public void testPriorityTagInWaitingList() {
        ArrayList<HelpRequest> requests = new ArrayList<>();

        requests.add(new HelpRequest("Shrey", "123", "Java", true));
        requests.add(new HelpRequest("Jacob", "456", "Queues"));

        view.displayWaitingList(requests, 2);

        String result = output.toString();

        assertTrue(result.contains("1. [PRIORITY] Shrey"));
        assertTrue(result.contains("2. Jacob"));
    }

    @Test
    public void testPriorityInCalledRequest() {
        view.displayCalledRequest(
            new HelpRequest("Shrey", "123", "Java", true));

        assertTrue(output.toString().contains("Priority: yes"));
    }

    @Test
    public void testDisplayCategoryMenu() {
        view.displayCategoryMenu(
            Arrays.asList("Due today / exam prep", "Debugging help"),
            Arrays.asList(true, false));

        String result = output.toString();

        assertTrue(result.contains("1. Due today / exam prep [priority]"));
        assertTrue(result.contains("2. Debugging help"));
        assertFalse(result.contains("Debugging help [priority]"));
    }

    @Test
    public void testInvalidCategoryMenu() {
        assertThrows(IllegalArgumentException.class,
            () -> view.displayCategoryMenu(null, Arrays.asList(true)));
        assertThrows(IllegalArgumentException.class,
            () -> view.displayCategoryMenu(Arrays.asList("A", "B"),
                Arrays.asList(true)));
        assertThrows(IllegalArgumentException.class,
            () -> view.displayCategoryMenu(Arrays.asList((String)null),
                Arrays.asList(true)));
    }

    @Test
    public void testDisplayCategoryOptions() {
        view.displayCategoryOptions();

        String result = output.toString();

        assertTrue(result.contains("1. Change a category's priority"));
        assertTrue(result.contains("2. Add a category"));
        assertTrue(result.contains("3. Remove a category"));
        assertTrue(result.contains("4. Back"));
    }

    @Test
    public void testMenuShowsTAActions() {
        view.displayMenu();

        String result = output.toString();

        assertTrue(result.contains("5. TA arrives"));
        assertTrue(result.contains("6. TA leaves"));
        assertTrue(result.contains("7. Manage categories"));
        assertTrue(result.contains("8. Exit"));
    }

    @Test
    public void testDisplayTAMenu() {
        view.displayTAMenu(Arrays.asList("TA 1", "Maya"),
            Arrays.asList(2, 0), true);

        String result = output.toString();

        assertTrue(result.contains("1. TA 1 (2 waiting)"));
        assertTrue(result.contains("2. Maya (0 waiting)"));
        assertTrue(result.contains("3. Shortest line"));
    }

    @Test
    public void testDisplayTAMenuWithoutShortest() {
        view.displayTAMenu(Arrays.asList("TA 1"), Arrays.asList(1), false);

        assertFalse(output.toString().contains("Shortest line"));
    }

    @Test
    public void testInvalidTAMenu() {
        assertThrows(IllegalArgumentException.class,
            () -> view.displayTAMenu(null, Arrays.asList(1), true));
        assertThrows(IllegalArgumentException.class,
            () -> view.displayTAMenu(Arrays.asList("A", "B"),
                Arrays.asList(1), true));
    }

    @Test
    public void testDisplayTALine() {
        ArrayList<HelpRequest> requests = new ArrayList<>();

        requests.add(new HelpRequest("Jacob", "456", "Queues", true));

        view.displayTALine("Maya",
            new HelpRequest("Shrey", "123", "Java"),
            requests, Arrays.asList(0));

        String result = output.toString();

        assertTrue(result.contains("=== Maya ==="));
        assertTrue(result.contains("Now helping: Shrey (123)"));
        assertTrue(result.contains("Waiting: 1"));
        assertTrue(result.contains("1. [PRIORITY] Jacob"));
        assertTrue(result.contains("Estimated wait: 0 minutes"));
    }

    @Test
    public void testDisplayEmptyTALine() {
        view.displayTALine("Maya", null,
            new ArrayList<>(), new ArrayList<>());

        String result = output.toString();

        assertTrue(result.contains("Now helping: nobody"));
        assertTrue(result.contains("No students waiting."));
    }

    @Test
    public void testInvalidTALine() {
        ArrayList<HelpRequest> requests = new ArrayList<>();
        requests.add(new HelpRequest("Jacob", "456", "Queues"));

        assertThrows(IllegalArgumentException.class,
            () -> view.displayTALine(null, null, requests,
                Arrays.asList(0)));
        assertThrows(IllegalArgumentException.class,
            () -> view.displayTALine("Maya", null, requests,
                new ArrayList<>()));
        assertThrows(IllegalArgumentException.class,
            () -> view.displayTALine("Maya", null, requests,
                Arrays.asList(-1)));
    }
}
