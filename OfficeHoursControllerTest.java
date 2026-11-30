import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
 
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
 
/**
 * Tests the OfficeHoursController class.
 *
 * @author Jacob Dial
 * @version 2026.11.09
 */
public class OfficeHoursControllerTest
{
    private OfficeHoursModel model;
    private OfficeHoursView view;
    private OfficeHoursController controller;
    private ByteArrayOutputStream output;
 
    /**
     * Sets up the model, view, and controller before each test.
     */
    @BeforeEach
    public void setUp()
    {
        model = new OfficeHoursModel();
        output = new ByteArrayOutputStream();
 
        view = new OfficeHoursView(new Scanner(""), new PrintStream(output));
 
        controller = new OfficeHoursController(model, view);
    }
 
 
    /**
     * Creates a controller with specific simulated user input.
     *
     * @param input
     *            the simulated console input
     */
    private void createController(String input)
    {
        model = new OfficeHoursModel();
        output = new ByteArrayOutputStream();
 
        view = new OfficeHoursView(new Scanner(input), new PrintStream(output));
 
        controller = new OfficeHoursController(model, view);
    }
 
 
    /**
     * Tests that the constructor creates a controller successfully.
     */
    @Test
    public void testConstructor()
    {
        assertNotNull(controller);
    }
 
 
    /**
     * Tests that a null model is rejected.
     */
    @Test
    public void testNullModel()
    {
        try
        {
            new OfficeHoursController(null, view);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e)
        {
            assertNotNull(e.getMessage());
        }
    }
 
 
    /**
     * Tests that a null view is rejected.
     */
    @Test
    public void testNullView()
    {
        try
        {
            new OfficeHoursController(model, null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e)
        {
            assertNotNull(e.getMessage());
        }
    }
 
 
    /**
     * Tests that a student can successfully join the waiting line.
     */
    @Test
    public void testJoinRequest()
    {
        createController("Jacob\n001\nJava\n4\n");
 
        controller.joinRequest();
 
        assertEquals(1, model.getWaitingCount());
        assertEquals("001", model.getWaitingRequests().get(0).getStudentId());
 
        assertTrue(output.toString().contains("Successfully joined"));
    }
 
 
    /**
     * Tests that invalid student information is rejected.
     */
    @Test
    public void testJoinRequestInvalidInput()
    {
        createController(" \n001\nJava\n4\n");
 
        controller.joinRequest();
 
        assertEquals(0, model.getWaitingCount());
 
        assertTrue(output.toString().contains("Unable to join"));
    }
 
 
    /**
     * Tests that duplicate student IDs are rejected.
     */
    @Test
    public void testJoinRequestDuplicate()
    {
        createController("Alex\n001\nQueues\n4\n");
 
        model.join("Jacob", "001", "Java");
 
        controller.joinRequest();
 
        assertEquals(1, model.getWaitingCount());
 
        assertTrue(output.toString().contains("Unable to join"));
    }
 
 
    /**
     * Tests that EOF during joining exits without adding a request.
     */
    @Test
    public void testJoinRequestEOF()
    {
        createController("Jacob\n");
 
        controller.joinRequest();
 
        assertEquals(0, model.getWaitingCount());
    }
 
 
    /**
     * Tests displaying the waiting list.
     */
    @Test
    public void testShowWaitingList()
    {
        model.join("Jacob", "001", "Java");
        model.join("Alex", "002", "Queues");
 
        controller.showWaitingList();
 
        assertTrue(output.toString().contains("Jacob"));
        assertTrue(output.toString().contains("Alex"));
    }
 
 
    /**
     * Tests displaying an empty waiting list.
     */
    @Test
    public void testShowEmptyWaitingList()
    {
        controller.showWaitingList();
 
        assertEquals(0, model.getWaitingCount());
    }
 
 
    /**
     * Tests calling the next student in the waiting line.
     */
    @Test
    public void testCallNextRequest()
    {
        model.join("Jacob", "001", "Java");
        model.join("Alex", "002", "Queues");
 
        controller.callNextRequest();
 
        assertEquals(1, model.getWaitingCount());
 
        assertEquals("002", model.getWaitingRequests().get(0).getStudentId());
 
        assertTrue(output.toString().contains("Jacob"));
    }
 
 
    /**
     * Tests calling the next student when nobody is waiting.
     */
    @Test
    public void testCallNextRequestEmpty()
    {
        controller.callNextRequest();
 
        assertEquals(0, model.getWaitingCount());
 
        assertTrue(output.toString().contains("No students waiting."));
    }
 
 
    /**
     * Tests successfully canceling a student request.
     */
    @Test
    public void testCancelRequest()
    {
        model.join("Jacob", "001", "Java");
        model.join("Alex", "002", "Queues");
 
        createController("001\n");
 
        model.join("Jacob", "001", "Java");
        model.join("Alex", "002", "Queues");
 
        controller.cancelRequest();
 
        assertEquals(1, model.getWaitingCount());
 
        assertEquals("002", model.getWaitingRequests().get(0).getStudentId());
 
        assertTrue(output.toString().contains("successfully canceled"));
    }
 
 
    /**
     * Tests canceling a student who is not waiting.
     */
    @Test
    public void testCancelRequestNotFound()
    {
        createController("999\n");
 
        controller.cancelRequest();
 
        assertEquals(0, model.getWaitingCount());
 
        assertTrue(output.toString().contains("No matching request."));
    }
 
 
    /**
     * Tests that an invalid cancellation ID is rejected.
     */
    @Test
    public void testCancelRequestInvalidID()
    {
        model.join("Jacob", "001", "Java");
 
        createController(" \n");
 
        model.join("Jacob", "001", "Java");
 
        controller.cancelRequest();
 
        assertEquals(1, model.getWaitingCount());
 
        assertTrue(output.toString().contains("Unable to cancel"));
    }
 
 
    /**
     * Tests that EOF during cancellation exits without changing the queue.
     */
    @Test
    public void testCancelRequestEOF()
    {
        model.join("Jacob", "001", "Java");
 
        createController("");
 
        model.join("Jacob", "001", "Java");
 
        controller.cancelRequest();
 
        assertEquals(1, model.getWaitingCount());
    }
 
 
    /**
     * Tests that an invalid menu choice displays an error.
     */
    @Test
    public void testInvalidMenuChoice()
    {
        createController("9\n8\n");
 
        controller.run();
 
        assertTrue(output.toString().contains("Invalid choice"));
    }
 
 
    /**
     * Tests that choosing option 8 exits the application.
     */
    @Test
    public void testExit()
    {
        createController("8\n");
 
        controller.run();
 
        assertTrue(output.toString().contains("Goodbye"));
    }
 
 
    /**
     * Tests that EOF at the menu exits without throwing an exception.
     */
    @Test
    public void testRunEOF()
    {
        createController("");
 
        controller.run();
 
        assertEquals(0, model.getWaitingCount());
    }


    /**
     * Tests that a priority category joins ahead of regular requests.
     */
    @Test
    public void testJoinPriorityCategory()
    {
        createController("Alex\n002\nExam\n1\n");

        model.join("Jacob", "001", "Java");

        controller.joinRequest();

        assertEquals("002", model.getWaitingRequests().get(0).getStudentId());
        assertEquals(1, model.getPriorityCount());
        assertTrue(output.toString().contains("(priority)"));
        assertTrue(output.toString().contains("[PRIORITY]"));
    }


    /**
     * Tests that a regular category joins behind existing requests.
     */
    @Test
    public void testJoinRegularCategory()
    {
        createController("Alex\n002\nBug\n3\n");

        model.join("Jacob", "001", "Java");

        controller.joinRequest();

        assertEquals("002", model.getWaitingRequests().get(1).getStudentId());
        assertEquals(0, model.getPriorityCount());
        assertTrue(output.toString().contains("Debugging help"));
    }


    /**
     * Tests that an invalid category is rejected and asked again.
     */
    @Test
    public void testJoinInvalidCategoryReprompts()
    {
        createController("Alex\n002\nExam\n9\nabc\n\n2\n");

        controller.joinRequest();

        assertEquals(1, model.getWaitingCount());
        assertEquals(1, model.getPriorityCount());
        assertTrue(output.toString().contains("Invalid category"));
    }


    /**
     * Tests that EOF at the category prompt adds nothing.
     */
    @Test
    public void testJoinEOFAtCategory()
    {
        createController("Alex\n002\nExam\n");

        controller.joinRequest();

        assertEquals(0, model.getWaitingCount());
    }


    /**
     * Tests the full menu flow serving a priority request first.
     */
    @Test
    public void testRunServesPriorityFirst()
    {
        createController(
            "1\nJacob\n001\nJava\n4\n1\nAlex\n002\nExam\n1\n3\n8\n");

        controller.run();

        assertEquals(1, model.getWaitingCount());
        assertEquals("001", model.getWaitingRequests().get(0).getStudentId());
        assertTrue(output.toString().contains("Now serving: Alex"));
    }


    /**
     * Tests adding a TA through the controller.
     */
    @Test
    public void testAddTARequest()
    {
        createController("Maya\n");

        controller.addTARequest();

        assertEquals("[TA 1, Maya]", model.getTANames().toString());
        assertTrue(output.toString().contains("Maya is now on duty."));
        assertTrue(output.toString().contains("=== Maya ==="));
    }


    /**
     * Tests that a duplicate TA name is rejected.
     */
    @Test
    public void testAddTADuplicate()
    {
        createController("ta 1\n");

        controller.addTARequest();

        assertEquals(1, model.getTACount());
        assertTrue(output.toString().contains("Unable to add TA"));
    }


    /**
     * Tests that EOF while adding a TA changes nothing.
     */
    @Test
    public void testAddTAEOF()
    {
        createController("");

        controller.addTARequest();

        assertEquals(1, model.getTACount());
    }


    /**
     * Tests joining a chosen TA when two TAs are on duty.
     */
    @Test
    public void testJoinChoosesTA()
    {
        createController("Ana\n001\nLoops\n4\n2\n");
        model.addTA("Maya");

        controller.joinRequest();

        assertEquals("Maya", model.getTAFor("001"));
        assertTrue(output.toString().contains("Which TA?"));
        assertTrue(output.toString().contains("waiting line for Maya"));
    }


    /**
     * Tests joining the shortest line when two TAs are on duty.
     */
    @Test
    public void testJoinShortestLineChoice()
    {
        createController("Ana\n001\nLoops\n4\n3\n");
        model.addTA("Maya");
        model.join("Ben", "002", "Lists", HelpCategory.CONCEPT, "TA 1");

        controller.joinRequest();

        assertEquals("Maya", model.getTAFor("001"));
        assertTrue(output.toString().contains("Shortest line"));
    }


    /**
     * Tests that an invalid TA choice is asked again.
     */
    @Test
    public void testJoinInvalidTAChoiceReprompts()
    {
        createController("Ana\n001\nLoops\n4\n9\nx\n1\n");
        model.addTA("Maya");

        controller.joinRequest();

        assertEquals("TA 1", model.getTAFor("001"));
        assertTrue(output.toString().contains("Invalid TA choice"));
    }


    /**
     * Tests that EOF at the TA choice adds nothing.
     */
    @Test
    public void testJoinEOFAtTAChoice()
    {
        createController("Ana\n001\nLoops\n4\n");
        model.addTA("Maya");

        controller.joinRequest();

        assertEquals(0, model.getWaitingCount());
    }


    /**
     * Tests that joining with no TAs on duty explains why and adds nothing.
     */
    @Test
    public void testJoinNoTAs()
    {
        createController("Ana\n001\nLoops\n4\n");
        model.removeTA("TA 1");

        controller.joinRequest();

        assertEquals(0, model.getWaitingCount());
        assertTrue(output.toString().contains("No TAs are on duty"));
    }


    /**
     * Tests a chosen TA calling next, including taking from another line.
     */
    @Test
    public void testCallNextChoosesTA()
    {
        createController("2\n");
        model.addTA("Maya");
        model.join("Ana", "001", "Loops", HelpCategory.CONCEPT, "TA 1");

        controller.callNextRequest();

        assertEquals("Ana", model.getCurrentStudent("Maya").getName());
        assertTrue(output.toString().contains("Maya is now helping Ana."));
        assertTrue(output.toString().contains("Now helping: Ana (001)"));
    }


    /**
     * Tests a TA leaving through the controller.
     */
    @Test
    public void testRemoveTARequest()
    {
        createController("2\n");
        model.addTA("Maya");
        model.join("Ana", "001", "Loops", HelpCategory.CONCEPT, "Maya");

        controller.removeTARequest();

        assertEquals("[TA 1]", model.getTANames().toString());
        assertEquals("TA 1", model.getTAFor("001"));
        assertTrue(output.toString().contains("Maya is now off duty. 1 "
            + "waiting student was moved to other lines."));
    }


    /**
     * Tests that the last TA cannot leave while students wait.
     */
    @Test
    public void testRemoveLastTAWithStudents()
    {
        createController("1\n");
        model.join("Ana", "001", "Loops");

        controller.removeTARequest();

        assertEquals(1, model.getTACount());
        assertTrue(output.toString().contains("Unable to remove TA"));
    }


    /**
     * Tests the full menu flow with two TAs.
     */
    @Test
    public void testRunWithTwoTAs()
    {
        createController("5\nMaya\n"
            + "1\nAna\n001\nLoops\n4\n1\n"
            + "1\nBen\n002\nExam\n1\n2\n"
            + "3\n2\n6\n1\n2\n8\n");

        controller.run();

        assertEquals("[Maya]", model.getTANames().toString());
        assertEquals("Ana", model.getWaitingRequests("Maya").get(0).getName());
        assertTrue(output.toString().contains("Maya is now helping Ben."));
        assertTrue(output.toString().contains("Goodbye"));
    }


    /**
     * Tests making a regular category priority through the menu, which
     * re-sorts the waiting line.
     */
    @Test
    public void testTogglePriority()
    {
        createController("1\n3\n");
        model.join("Ana", "001", "Loops", HelpCategory.CONCEPT);
        model.join("Ben", "002", "Bug", HelpCategory.DEBUGGING);

        controller.manageCategories();

        assertTrue(model.isPriority(HelpCategory.DEBUGGING));
        assertEquals("002", model.getWaitingRequests().get(0).getStudentId());
        assertTrue(output.toString().contains(
            "Debugging help is now priority. Waiting lines were re-sorted."));
    }


    /**
     * Tests making a priority category regular through the menu.
     */
    @Test
    public void testTogglePriorityOff()
    {
        createController("1\n1\n");

        controller.manageCategories();

        assertFalse(model.isPriority(HelpCategory.DUE_TODAY));
        assertTrue(output.toString().contains("is now regular"));
    }


    /**
     * Tests adding a priority category, re-asking after a bad yes/no
     * answer, and joining it.
     */
    @Test
    public void testAddCategoryAndJoin()
    {
        createController("2\nProject 4 help\nmaybe\ny\n"
            + "Ana\n001\nP4\n5\n");

        controller.manageCategories();
        controller.joinRequest();

        assertEquals(5, model.getCategories().size());
        assertEquals("Project 4 help",
            model.getCategoryFor("001").getLabel());
        assertEquals(1, model.getPriorityCount());
        assertTrue(output.toString().contains("Please answer y or n."));
        assertTrue(output.toString().contains(
            "Added category: Project 4 help (priority)"));
        assertTrue(output.toString().contains("5. Project 4 help [priority]"));
    }


    /**
     * Tests that a duplicate category is rejected.
     */
    @Test
    public void testAddDuplicateCategory()
    {
        createController("2\nconcept HELP\nn\n");

        controller.manageCategories();

        assertEquals(4, model.getCategories().size());
        assertTrue(output.toString().contains("Unable to add category"));
    }


    /**
     * Tests removing a category through the menu.
     */
    @Test
    public void testRemoveCategory()
    {
        createController("3\n2\n");

        controller.manageCategories();

        assertFalse(model.getCategories().contains(
            HelpCategory.QUICK_QUESTION));
        assertTrue(output.toString().contains(
            "Removed category: Quick question"));
    }


    /**
     * Tests that a category with waiting students cannot be removed.
     */
    @Test
    public void testRemoveCategoryInUse()
    {
        createController("3\n4\n");
        model.join("Ana", "001", "Loops", HelpCategory.CONCEPT);

        controller.manageCategories();

        assertTrue(model.getCategories().contains(HelpCategory.CONCEPT));
        assertTrue(output.toString().contains("Unable to remove category"));
    }


    /**
     * Tests the Back option and an invalid option.
     */
    @Test
    public void testManageCategoriesBackAndInvalid()
    {
        createController("4\n");
        controller.manageCategories();
        assertEquals(4, model.getCategories().size());

        createController("9\n");
        controller.manageCategories();
        assertTrue(output.toString().contains("Invalid choice"));
    }


    /**
     * Tests that EOF in category management changes nothing.
     */
    @Test
    public void testManageCategoriesEOF()
    {
        createController("");
        controller.manageCategories();

        createController("2\nNew one\n");
        controller.manageCategories();

        assertEquals(4, model.getCategories().size());
    }


    /**
     * Tests reaching category management from the main menu.
     */
    @Test
    public void testRunManageCategories()
    {
        createController("7\n1\n4\n8\n");

        controller.run();

        assertTrue(model.isPriority(HelpCategory.CONCEPT));
        assertTrue(output.toString().contains("Goodbye"));
    }
}
