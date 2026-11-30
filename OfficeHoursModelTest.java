import java.util.List;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
 
/**
 * Tests the office hours rules in OfficeHoursModel without a view or
 * controller.
 *
 * @author Luke
 * @version 2026.11.09
 */
public class OfficeHoursModelTest
{
    private OfficeHoursModel model;
 
    /**
     * Creates an empty model before each test.
     */
    @BeforeEach
    public void setUp()
    {
        model = new OfficeHoursModel();
    }
 
 
    /**
     * Tests that a new model starts empty.
     */
    @Test
    public void testNewModel()
    {
        assertTrue(model.isEmpty());
        assertEquals(0, model.getWaitingCount());
        assertTrue(model.getWaitingRequests().isEmpty());
    }
 
 
    /**
     * Tests that join returns one-based positions.
     */
    @Test
    public void testJoinPositions()
    {
        assertEquals(1, model.join("Ana", "Ab01", "Loops"));
        assertEquals(2, model.join("Ben", "B02", "Queues"));
        assertEquals(3, model.join("Cal", "C03", "Recursion"));
        assertEquals(3, model.getWaitingCount());
        assertFalse(model.isEmpty());
        assertEquals("ab01,b02,c03", ids());
    }
 
 
    /**
     * Tests that callNext serves students in FIFO order.
     */
    @Test
    public void testCallNextFifo()
    {
        model.join("Ana", "Ab01", "Loops");
        model.join("Ben", "B02", "Queues");
 
        assertEquals("Ana", model.callNext().getName());
        assertEquals(1, model.getWaitingCount());
        assertEquals("Ben", model.callNext().getName());
        assertEquals(0, model.getWaitingCount());
        assertTrue(model.isEmpty());
    }
 
 
    /**
     * Tests that callNext on an empty line throws.
     */
    @Test
    public void testCallNextEmpty()
    {
        try
        {
            model.callNext();
            fail("Expected NoSuchElementException.");
        }
        catch (NoSuchElementException exception)
        {
            assertNotNull(exception.getMessage());
        }
 
        assertEquals(0, model.getWaitingCount());
    }
 
 
    /**
     * Tests that duplicates are rejected after trimming and case
     * normalization, without changing the line.
     */
    @Test
    public void testDuplicateRejected()
    {
        model.join("Ana", "Ab01", "Loops");
        model.join("Ben", "B02", "Queues");
 
        String[] duplicates = { "Ab01", " ab01 ", "AB01", "  aB01" };
 
        for (String duplicate : duplicates)
        {
            try
            {
                model.join("Other", duplicate, "Topic");
                fail("Expected IllegalStateException.");
            }
            catch (IllegalStateException exception)
            {
                assertNotNull(exception.getMessage());
            }
 
            assertEquals(2, model.getWaitingCount());
            assertEquals("ab01,b02", ids());
        }
    }
 
 
    /**
     * Tests that invalid joins leave the line unchanged.
     */
    @Test
    public void testInvalidJoinUnchanged()
    {
        model.join("Ana", "Ab01", "Loops");
 
        assertInvalidJoin(null, "X1", "Topic");
        assertInvalidJoin("Ben", null, "Topic");
        assertInvalidJoin("Ben", "X1", null);
        assertInvalidJoin(" ", "X1", "Topic");
        assertInvalidJoin("Ben", "   ", "Topic");
        assertInvalidJoin("Ben", "X1", "");
        assertInvalidJoin("Ben", "X\t1", "Topic");
        assertInvalidJoin("Ben", "1234567890123456789012345678901", "Topic");
    }
 
 
    /**
     * Tests canceling the front request.
     */
    @Test
    public void testCancelFront()
    {
        joinThree();
 
        assertTrue(model.cancel("A1"));
        assertEquals(2, model.getWaitingCount());
        assertEquals("b2,c3", ids());
    }
 
 
    /**
     * Tests canceling a middle request.
     */
    @Test
    public void testCancelMiddle()
    {
        joinThree();
 
        assertTrue(model.cancel(" b2 "));
        assertEquals(2, model.getWaitingCount());
        assertEquals("a1,c3", ids());
    }
 
 
    /**
     * Tests canceling the rear request.
     */
    @Test
    public void testCancelRear()
    {
        joinThree();
 
        assertTrue(model.cancel("C3"));
        assertEquals(2, model.getWaitingCount());
        assertEquals("a1,b2", ids());
    }
 
 
    /**
     * Tests canceling the only request.
     */
    @Test
    public void testCancelOnly()
    {
        model.join("Ana", "Ab01", "Loops");
 
        assertTrue(model.cancel("ab01"));
        assertTrue(model.isEmpty());
        assertEquals(0, model.getWaitingCount());
        assertEquals("", ids());
    }
 
 
    /**
     * Tests that canceling an absent valid identifier returns false.
     */
    @Test
    public void testCancelAbsent()
    {
        joinThree();
 
        assertFalse(model.cancel("zz99"));
        assertEquals(3, model.getWaitingCount());
        assertEquals("a1,b2,c3", ids());
 
        OfficeHoursModel empty = new OfficeHoursModel();
        assertFalse(empty.cancel("a1"));
        assertEquals(0, empty.getWaitingCount());
    }
 
 
    /**
     * Tests that invalid cancellation identifiers leave the line unchanged.
     */
    @Test
    public void testInvalidCancelUnchanged()
    {
        joinThree();
 
        assertInvalidCancel(null);
        assertInvalidCancel("");
        assertInvalidCancel("   ");
        assertInvalidCancel("a\n1");
        assertInvalidCancel("1234567890123456789012345678901");
    }
 
 
    /**
     * Tests that a served student can join again.
     */
    @Test
    public void testRejoinAfterServe()
    {
        model.join("Ana", "Ab01", "Loops");
        model.join("Ben", "B02", "Queues");
        model.callNext();
 
        assertFalse(model.isWaiting("ab01"));
        assertEquals(2, model.join("Ana", "AB01", "Loops"));
        assertEquals("b02,ab01", ids());
    }
 
 
    /**
     * Tests that a canceled student can join again.
     */
    @Test
    public void testRejoinAfterCancel()
    {
        model.join("Ana", "Ab01", "Loops");
        model.cancel("ab01");
 
        assertEquals(1, model.join("Ana", " AB01 ", "Loops"));
        assertEquals("ab01", ids());
    }
 
 
    /**
     * Tests isWaiting with normalized identifiers.
     */
    @Test
    public void testIsWaiting()
    {
        model.join("Ana", "Ab01", "Loops");
 
        assertTrue(model.isWaiting("ab01"));
        assertTrue(model.isWaiting(" AB01 "));
        assertFalse(model.isWaiting("b02"));
    }
 
 
    /**
     * Tests that a returned snapshot does not expose the queue.
     */
    @Test
    public void testSnapshotIndependence()
    {
        model.join("Ana", "Ab01", "Loops");
        model.join("Ben", "B02", "Queues");
 
        List<HelpRequest> snapshot = model.getWaitingRequests();
        snapshot.clear();
 
        assertEquals(2, model.getWaitingCount());
        assertEquals("ab01,b02", ids());
    }
 
 
    /**
     * Tests that the count stays correct through a mix of operations.
     */
    @Test
    public void testCountsThroughOperations()
    {
        model.join("Ana", "Ab01", "Loops");
        assertEquals(1, model.getWaitingCount());
 
        model.join("Ben", "B02", "Queues");
        assertEquals(2, model.getWaitingCount());
 
        model.callNext();
        assertEquals(1, model.getWaitingCount());
 
        model.cancel("absent");
        assertEquals(1, model.getWaitingCount());
 
        model.cancel("b02");
        assertEquals(0, model.getWaitingCount());
 
        model.join("Ana", "AB01", "Loops");
        assertEquals(1, model.getWaitingCount());
    }
 
 
    /**
     * Runs the README demonstration sequence against the model.
     */
    @Test
    public void testReadmeDemonstration()
    {
        assertEquals(1, model.join("Ana", "Ab01", "Loops"));
        assertEquals(2, model.join("Ben", "B02", "Queues"));
        assertEquals("ab01,b02", ids());
 
        try
        {
            model.join("Other", " ab01 ", "Topic");
            fail("Expected IllegalStateException.");
        }
        catch (IllegalStateException exception)
        {
            assertNotNull(exception.getMessage());
        }
 
        assertEquals("Ana", model.callNext().getName());
        assertEquals("b02", ids());
        assertTrue(model.cancel("b02"));
        assertTrue(model.isEmpty());
 
        try
        {
            model.callNext();
            fail("Expected NoSuchElementException.");
        }
        catch (NoSuchElementException exception)
        {
            assertNotNull(exception.getMessage());
        }
 
        assertEquals(1, model.join("Ana", "AB01", "Loops"));
    }
 
 
    // ----------------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------------
 
    /**
     * Adds three requests with identifiers a1, b2, and c3.
     */
    private void joinThree()
    {
        model.join("Ana", "A1", "Loops");
        model.join("Ben", "B2", "Queues");
        model.join("Cal", "C3", "Recursion");
    }
 
 
    /**
     * Returns the waiting identifiers in order, separated by commas.
     *
     * @return the ordered identifiers
     */
    private String ids()
    {
        StringBuilder result = new StringBuilder();
 
        for (HelpRequest request : model.getWaitingRequests())
        {
            if (result.length() > 0)
            {
                result.append(",");
            }
            result.append(request.getStudentId());
        }
 
        return result.toString();
    }
 
 
    /**
     * Verifies that an invalid join throws and changes nothing.
     *
     * @param name
     *            the name to try
     * @param studentId
     *            the identifier to try
     * @param topic
     *            the topic to try
     */
    private void assertInvalidJoin(String name, String studentId, String topic)
    {
        int count = model.getWaitingCount();
        String before = ids();
 
        try
        {
            model.join(name, studentId, topic);
            fail("Expected IllegalArgumentException.");
        }
        catch (IllegalArgumentException exception)
        {
            assertNotNull(exception.getMessage());
        }
 
        assertEquals(count, model.getWaitingCount());
        assertEquals(before, ids());
    }
 
 
    /**
     * Verifies that an invalid cancellation throws and changes nothing.
     *
     * @param studentId
     *            the identifier to try
     */
    private void assertInvalidCancel(String studentId)
    {
        int count = model.getWaitingCount();
        String before = ids();
 
        try
        {
            model.cancel(studentId);
            fail("Expected IllegalArgumentException.");
        }
        catch (IllegalArgumentException exception)
        {
            assertNotNull(exception.getMessage());
        }
 
        assertEquals(count, model.getWaitingCount());
        assertEquals(before, ids());
    }

    // ----------------------------------------------------------------------
    // Priority by category
    // ----------------------------------------------------------------------

    /**
     * Tests that the three-argument join uses a regular category.
     */
    @Test
    public void testDefaultJoinIsRegular()
    {
        model.join("Ana", "A1", "Loops");

        assertEquals(0, model.getPriorityCount());
        assertFalse(model.getWaitingRequests().get(0).isUrgent());
    }


    /**
     * Tests that priority categories go ahead of regular requests.
     */
    @Test
    public void testPriorityCategoryServedFirst()
    {
        assertEquals(1, model.join("Ana", "A1", "Loops",
            HelpCategory.CONCEPT));
        assertEquals(2, model.join("Ben", "B2", "Queues",
            HelpCategory.DEBUGGING));
        assertEquals(1, model.join("Cal", "C3", "Exam",
            HelpCategory.DUE_TODAY));

        assertEquals("c3,a1,b2", ids());
        assertEquals(1, model.getPriorityCount());
        assertTrue(model.getWaitingRequests().get(0).isUrgent());
        assertEquals("Cal", model.callNext().getName());
        assertEquals("Ana", model.callNext().getName());
        assertEquals("Ben", model.callNext().getName());
    }


    /**
     * Tests that both priority categories share one FIFO level.
     */
    @Test
    public void testFifoWithinPriorityLevel()
    {
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT);
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);
        model.join("Ben", "B2", "Queues", HelpCategory.DEBUGGING);
        model.join("Dee", "D4", "Syntax", HelpCategory.QUICK_QUESTION);

        assertEquals("c3,d4,a1,b2", ids());
        assertEquals(5, model.join("Eve", "E5", "Lists",
            HelpCategory.CONCEPT));
        assertEquals(3, model.join("Fay", "F6", "Due",
            HelpCategory.QUICK_QUESTION));
        assertEquals("c3,d4,f6,a1,b2,e5", ids());
    }


    /**
     * Tests that a null category is rejected without a change.
     */
    @Test
    public void testNullCategoryRejected()
    {
        model.join("Ana", "A1", "Loops");

        assertThrows(IllegalArgumentException.class,
            () -> model.join("Ben", "B2", "Queues", null));

        assertEquals("a1", ids());
        assertEquals(1, model.getWaitingCount());
    }


    /**
     * Tests that duplicates are rejected across both priority levels.
     */
    @Test
    public void testDuplicateAcrossLevels()
    {
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);
        model.join("Ana", "A1", "Loops");

        assertThrows(IllegalStateException.class,
            () -> model.join("Other", "c3", "Topic"));
        assertThrows(IllegalStateException.class,
            () -> model.join("Other", " A1 ", "Topic",
                HelpCategory.QUICK_QUESTION));

        assertEquals("c3,a1", ids());
    }


    /**
     * Tests canceling a priority request.
     */
    @Test
    public void testCancelPriority()
    {
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);
        model.join("Dee", "D4", "Syntax", HelpCategory.QUICK_QUESTION);
        model.join("Ana", "A1", "Loops");

        assertTrue(model.cancel("c3"));
        assertEquals("d4,a1", ids());
        assertEquals(1, model.getPriorityCount());
        assertFalse(model.isWaiting("c3"));
    }


    /**
     * Tests that callNext falls back to regular requests once the priority
     * level is empty.
     */
    @Test
    public void testCallNextAfterPriorityEmpties()
    {
        model.join("Ana", "A1", "Loops");
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);

        assertEquals("Cal", model.callNext().getName());
        assertEquals(0, model.getPriorityCount());
        assertEquals("Ana", model.callNext().getName());
        assertTrue(model.isEmpty());
        assertThrows(NoSuchElementException.class, () -> model.callNext());
    }


    /**
     * Tests that a served priority student can rejoin in a regular
     * category.
     */
    @Test
    public void testRejoinInDifferentCategory()
    {
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);
        model.callNext();

        assertEquals(1, model.join("Cal", "C3", "Exam",
            HelpCategory.CONCEPT));
        assertFalse(model.getWaitingRequests().get(0).isUrgent());
    }


    /**
     * Tests that wait estimates follow priority service order.
     */
    @Test
    public void testEstimatesFollowPriorityOrder()
    {
        model.join("Ana", "A1", "Loops");
        model.join("Ben", "B2", "Queues", HelpCategory.QUICK_QUESTION);

        assertEquals("b2,a1", ids());
        assertEquals("[0, 30]", model.getEstimatedWaitTimes().toString());
        assertEquals(30, model.getEstimatedWaitMinutes(2));
    }


    /**
     * Tests a long interleaving of joins, calls, and cancellations across
     * both levels.
     */
    @Test
    public void testInterleavedPriorityOperations()
    {
        model.join("Ana", "A1", "Loops");
        model.join("Ben", "B2", "Queues", HelpCategory.QUICK_QUESTION);
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);
        model.join("Dee", "D4", "Bug", HelpCategory.DEBUGGING);

        assertEquals("b2,c3,a1,d4", ids());
        assertEquals("Ben", model.callNext().getName());
        assertTrue(model.cancel("a1"));
        model.join("Eve", "E5", "Lists", HelpCategory.DUE_TODAY);

        assertEquals("c3,e5,d4", ids());
        assertEquals(2, model.getPriorityCount());
        assertEquals(3, model.getWaitingCount());
    }

    // ----------------------------------------------------------------------
    // Multiple TAs
    // ----------------------------------------------------------------------

    /**
     * Tests that a new model starts with one default TA.
     */
    @Test
    public void testDefaultTA()
    {
        assertEquals(1, model.getTACount());
        assertEquals("[" + OfficeHoursModel.DEFAULT_TA_NAME + "]",
            model.getTANames().toString());
        assertNull(model.getCurrentStudent("TA 1"));
    }


    /**
     * Tests adding TAs, including trimming and arrival order.
     */
    @Test
    public void testAddTA()
    {
        model.addTA("  Maya ");
        model.addTA("Omar");

        assertEquals(3, model.getTACount());
        assertEquals("[TA 1, Maya, Omar]", model.getTANames().toString());
        assertEquals(0, model.getWaitingCount("maya"));
    }


    /**
     * Tests rejecting invalid and duplicate TA names without a change.
     */
    @Test
    public void testAddTAInvalid()
    {
        model.addTA("Maya");

        assertThrows(IllegalArgumentException.class, () -> model.addTA(null));
        assertThrows(IllegalArgumentException.class, () -> model.addTA("  "));
        assertThrows(IllegalArgumentException.class,
            () -> model.addTA("M\taya"));
        assertThrows(IllegalStateException.class, () -> model.addTA("MAYA"));

        assertEquals("[TA 1, Maya]", model.getTANames().toString());
    }


    /**
     * Tests joining a chosen TA's line.
     */
    @Test
    public void testJoinChosenTA()
    {
        model.addTA("Maya");

        assertEquals(1, model.join("Ana", "A1", "Loops",
            HelpCategory.CONCEPT, "maya"));
        assertEquals(2, model.join("Ben", "B2", "Lists",
            HelpCategory.CONCEPT, "Maya"));

        assertEquals("Maya", model.getTAFor("a1"));
        assertEquals(0, model.getWaitingCount("TA 1"));
        assertEquals(2, model.getWaitingCount("Maya"));
    }


    /**
     * Tests that joining without a TA picks the shortest line, with ties
     * going to the TA who arrived first.
     */
    @Test
    public void testJoinShortestLine()
    {
        model.addTA("Maya");

        model.join("Ana", "A1", "Loops");
        model.join("Ben", "B2", "Lists");
        model.join("Cal", "C3", "Trees");

        assertEquals("TA 1", model.getTAFor("a1"));
        assertEquals("Maya", model.getTAFor("b2"));
        assertEquals("TA 1", model.getTAFor("c3"));
    }


    /**
     * Tests that joining an unknown TA is rejected without a change.
     */
    @Test
    public void testJoinUnknownTA()
    {
        assertThrows(IllegalArgumentException.class,
            () -> model.join("Ana", "A1", "Loops",
                HelpCategory.CONCEPT, "Nobody"));

        assertTrue(model.isEmpty());
    }


    /**
     * Tests that an identifier can only wait in one line.
     */
    @Test
    public void testDuplicateAcrossTALines()
    {
        model.addTA("Maya");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");

        assertThrows(IllegalStateException.class,
            () -> model.join("Ana", " a1 ", "Loops",
                HelpCategory.CONCEPT, "Maya"));

        assertEquals(1, model.getWaitingCount());
        assertEquals(0, model.getWaitingCount("Maya"));
    }


    /**
     * Tests that each TA serves their own line and that calling next sets
     * the current student.
     */
    @Test
    public void testCallNextOwnLine()
    {
        model.addTA("Maya");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");
        model.join("Ben", "B2", "Lists", HelpCategory.CONCEPT, "Maya");

        assertEquals("Ben", model.callNext("Maya").getName());
        assertEquals("Ben", model.getCurrentStudent("Maya").getName());
        assertEquals("Ana", model.callNext("TA 1").getName());
        assertEquals("Ana", model.getCurrentStudent("TA 1").getName());
    }


    /**
     * Tests that calling next again ends the previous session.
     */
    @Test
    public void testCallNextReplacesCurrentStudent()
    {
        model.join("Ana", "A1", "Loops");
        model.join("Ben", "B2", "Lists");

        model.callNext("TA 1");
        model.callNext("TA 1");

        assertEquals("Ben", model.getCurrentStudent("TA 1").getName());
    }


    /**
     * Tests that a TA with an empty line takes from the busiest line.
     */
    @Test
    public void testIdleTATakesFromBusiestLine()
    {
        model.addTA("Maya");
        model.addTA("Omar");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");
        model.join("Ben", "B2", "Lists", HelpCategory.CONCEPT, "Maya");
        model.join("Cal", "C3", "Trees", HelpCategory.CONCEPT, "Maya");

        assertEquals("Ben", model.callNext("Omar").getName());
        assertEquals("Ben", model.getCurrentStudent("Omar").getName());
        assertEquals(1, model.getWaitingCount("Maya"));
        assertEquals(1, model.getWaitingCount("TA 1"));
    }


    /**
     * Tests that an idle TA breaks a tie by taking from the TA who arrived
     * first, and serves priority first within that line.
     */
    @Test
    public void testIdleTATieAndPriority()
    {
        model.addTA("Maya");
        model.addTA("Omar");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");
        model.join("Ben", "B2", "Exam", HelpCategory.DUE_TODAY, "TA 1");
        model.join("Cal", "C3", "Trees", HelpCategory.CONCEPT, "Maya");
        model.join("Dee", "D4", "Bug", HelpCategory.DEBUGGING, "Maya");

        assertEquals("Ben", model.callNext("Omar").getName());
    }


    /**
     * Tests calling next when every line is empty.
     */
    @Test
    public void testCallNextAllEmpty()
    {
        model.addTA("Maya");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "Maya");
        model.callNext("Maya");

        assertThrows(NoSuchElementException.class,
            () -> model.callNext("TA 1"));
        assertNull(model.getCurrentStudent("TA 1"));
        assertEquals("Ana", model.getCurrentStudent("Maya").getName());
    }


    /**
     * Tests TA lookups with an unknown name.
     */
    @Test
    public void testUnknownTALookups()
    {
        assertThrows(IllegalArgumentException.class,
            () -> model.callNext("Nobody"));
        assertThrows(IllegalArgumentException.class,
            () -> model.getWaitingRequests("Nobody"));
        assertThrows(IllegalArgumentException.class,
            () -> model.getCurrentStudent(null));
        assertThrows(IllegalArgumentException.class,
            () -> model.removeTA("Nobody"));
        assertEquals(1, model.getTACount());
    }


    /**
     * Tests that a leaving TA's students move to the shortest lines in
     * service order and keep their priority.
     */
    @Test
    public void testRemoveTAMovesStudents()
    {
        model.addTA("Maya");
        model.addTA("Omar");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");
        model.join("Ben", "B2", "Lists", HelpCategory.CONCEPT, "Maya");
        model.join("Cal", "C3", "Trees", HelpCategory.CONCEPT, "Maya");
        model.join("Dee", "D4", "Exam", HelpCategory.DUE_TODAY, "Maya");

        assertEquals(3, model.removeTA("maya"));

        assertEquals("[TA 1, Omar]", model.getTANames().toString());
        assertEquals(4, model.getWaitingCount());
        assertEquals("Omar", model.getTAFor("d4"));
        assertEquals("TA 1", model.getTAFor("b2"));
        assertEquals("Omar", model.getTAFor("c3"));
        assertTrue(model.getWaitingRequests("Omar").get(0).isUrgent());
        assertEquals(1, model.getPriorityCount());
    }


    /**
     * Tests that the last TA cannot leave while students wait.
     */
    @Test
    public void testRemoveLastTAWithStudents()
    {
        model.join("Ana", "A1", "Loops");

        assertThrows(IllegalStateException.class,
            () -> model.removeTA("TA 1"));

        assertEquals(1, model.getTACount());
        assertEquals("a1", ids());
    }


    /**
     * Tests the session with no TAs on duty.
     */
    @Test
    public void testNoTAsOnDuty()
    {
        assertEquals(0, model.removeTA("TA 1"));
        assertEquals(0, model.getTACount());

        assertThrows(IllegalStateException.class,
            () -> model.join("Ana", "A1", "Loops"));
        assertThrows(NoSuchElementException.class, () -> model.callNext());
        assertTrue(model.isEmpty());
        assertTrue(model.getWaitingRequests().isEmpty());

        model.addTA("Maya");
        assertEquals(1, model.join("Ana", "A1", "Loops"));
    }


    /**
     * Tests that cancel finds a request in any TA's line.
     */
    @Test
    public void testCancelAcrossTALines()
    {
        model.addTA("Maya");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");
        model.join("Ben", "B2", "Lists", HelpCategory.CONCEPT, "Maya");

        assertTrue(model.cancel("B2"));
        assertFalse(model.isWaiting("b2"));
        assertEquals(0, model.getWaitingCount("Maya"));
        assertFalse(model.cancel("B2"));
    }


    /**
     * Tests estimates per TA line and the combined list.
     */
    @Test
    public void testEstimatesPerTALine()
    {
        model.addTA("Maya");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");
        model.join("Ben", "B2", "Lists", HelpCategory.CONCEPT, "TA 1");
        model.join("Cal", "C3", "Trees", HelpCategory.CONCEPT, "Maya");

        assertEquals("[0, 30]", model.getEstimatedWaitTimes("TA 1").toString());
        assertEquals("[0]", model.getEstimatedWaitTimes("Maya").toString());
        assertEquals("[0, 30, 0]", model.getEstimatedWaitTimes().toString());
        assertEquals(30, model.getEstimatedWaitMinutes("TA 1", 2));
        assertThrows(IllegalArgumentException.class,
            () -> model.getEstimatedWaitMinutes("Maya", 2));
        assertThrows(IllegalArgumentException.class,
            () -> model.getEstimatedWaitMinutes(3));
    }


    /**
     * Tests aging through the model: a regular student is served after
     * three priority students in a row.
     */
    @Test
    public void testAgingThroughModel()
    {
        model.join("Ana", "A1", "Loops");
        model.join("P1", "P1", "Exam", HelpCategory.DUE_TODAY);
        model.join("P2", "P2", "Exam", HelpCategory.DUE_TODAY);
        model.join("P3", "P3", "Exam", HelpCategory.QUICK_QUESTION);
        model.join("P4", "P4", "Exam", HelpCategory.DUE_TODAY);

        assertEquals("p1,p2,p3,a1,p4", ids());
        assertEquals("P1", model.callNext().getName());
        assertEquals("P2", model.callNext().getName());
        assertEquals("P3", model.callNext().getName());
        assertEquals("Ana", model.callNext().getName());
        assertEquals("P4", model.callNext().getName());
    }


    // ----------------------------------------------------------------------
    // TA-adjustable categories
    // ----------------------------------------------------------------------

    /**
     * Tests the default categories and priority settings.
     */
    @Test
    public void testDefaultCategorySettings()
    {
        assertEquals(HelpCategory.defaults(), model.getCategories());
        assertTrue(model.isPriority(HelpCategory.DUE_TODAY));
        assertTrue(model.isPriority(HelpCategory.QUICK_QUESTION));
        assertFalse(model.isPriority(HelpCategory.DEBUGGING));
        assertFalse(model.isPriority(HelpCategory.CONCEPT));
    }


    /**
     * Tests that changing a returned category list does not change the
     * model.
     */
    @Test
    public void testCategoriesSnapshot()
    {
        model.getCategories().clear();

        assertEquals(4, model.getCategories().size());
    }


    /**
     * Tests adding categories and joining them.
     */
    @Test
    public void testAddCategory()
    {
        model.addCategory(" Project 4 ", true);
        model.addCategory("Lab help", false);

        assertEquals(6, model.getCategories().size());
        assertEquals("Project 4", model.getCategories().get(4).getLabel());
        assertTrue(model.isPriority(new HelpCategory("project 4")));
        assertFalse(model.isPriority(new HelpCategory("Lab help")));

        model.join("Ana", "A1", "Loops");
        assertEquals(1, model.join("Ben", "B2", "P4",
            new HelpCategory("Project 4")));
        assertEquals("b2,a1", ids());
    }


    /**
     * Tests rejecting invalid and duplicate categories without a change.
     */
    @Test
    public void testAddCategoryInvalid()
    {
        assertThrows(IllegalArgumentException.class,
            () -> model.addCategory(null, true));
        assertThrows(IllegalArgumentException.class,
            () -> model.addCategory("  ", true));
        assertThrows(IllegalStateException.class,
            () -> model.addCategory("debugging HELP", true));

        assertEquals(4, model.getCategories().size());
        assertFalse(model.isPriority(HelpCategory.DEBUGGING));
    }


    /**
     * Tests that joining an unknown category is rejected.
     */
    @Test
    public void testJoinUnknownCategory()
    {
        assertThrows(IllegalArgumentException.class,
            () -> model.join("Ana", "A1", "Loops",
                new HelpCategory("Not a category")));

        assertTrue(model.isEmpty());
    }


    /**
     * Tests removing categories.
     */
    @Test
    public void testRemoveCategory()
    {
        model.removeCategory("quick question (under 5 minutes)");

        assertEquals(3, model.getCategories().size());
        assertFalse(model.isPriority(HelpCategory.QUICK_QUESTION));
        assertThrows(IllegalArgumentException.class,
            () -> model.join("Ana", "A1", "Q", HelpCategory.QUICK_QUESTION));
    }


    /**
     * Tests that a category with waiting students cannot be removed, but
     * can be once they leave.
     */
    @Test
    public void testRemoveCategoryInUse()
    {
        model.join("Ana", "A1", "Bug", HelpCategory.DEBUGGING);

        assertThrows(IllegalStateException.class,
            () -> model.removeCategory("Debugging help"));
        assertTrue(model.getCategories().contains(HelpCategory.DEBUGGING));

        model.callNext();
        model.removeCategory("Debugging help");
        assertFalse(model.getCategories().contains(HelpCategory.DEBUGGING));
    }


    /**
     * Tests that the last category cannot be removed and unknown ones are
     * rejected.
     */
    @Test
    public void testRemoveLastAndUnknownCategory()
    {
        model.removeCategory("Due today / exam prep");
        model.removeCategory("Quick question (under 5 minutes)");
        model.removeCategory("Debugging help");

        assertThrows(IllegalStateException.class,
            () -> model.removeCategory("Concept help"));
        assertThrows(IllegalArgumentException.class,
            () -> model.removeCategory("Nope"));
        assertThrows(IllegalArgumentException.class,
            () -> model.removeCategory(null));
        assertEquals(1, model.getCategories().size());
    }


    /**
     * Tests that the default join still works after Concept help is
     * removed.
     */
    @Test
    public void testDefaultJoinWithoutConcept()
    {
        model.removeCategory("Concept help");

        model.join("Ana", "A1", "Loops");

        assertEquals(HelpCategory.DEBUGGING, model.getCategoryFor("a1"));
    }


    /**
     * Tests that making a category priority re-sorts waiting students and
     * keeps arrival order within each level.
     */
    @Test
    public void testSetPriorityResorts()
    {
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT);
        model.join("Ben", "B2", "Bug", HelpCategory.DEBUGGING);
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);
        model.join("Dee", "D4", "Bug", HelpCategory.DEBUGGING);

        assertEquals("c3,a1,b2,d4", ids());

        model.setPriority("debugging help", true);

        assertEquals("b2,c3,d4,a1", ids());
        assertEquals(3, model.getPriorityCount());
        assertTrue(model.getWaitingRequests().get(0).isUrgent());
        assertEquals("[0, 30, 60, 90]",
            model.getEstimatedWaitTimes().toString());
    }


    /**
     * Tests that making a category regular moves its students back by
     * arrival order.
     */
    @Test
    public void testSetPriorityOffResorts()
    {
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT);
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);
        model.join("Ben", "B2", "Bug", HelpCategory.DEBUGGING);

        model.setPriority("Due today / exam prep", false);

        assertEquals("a1,c3,b2", ids());
        assertEquals(0, model.getPriorityCount());
        assertFalse(model.getWaitingRequests().get(1).isUrgent());
    }


    /**
     * Tests that re-sorting works in every TA's line and keeps students
     * in their own line.
     */
    @Test
    public void testSetPriorityAcrossTALines()
    {
        model.addTA("Maya");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "TA 1");
        model.join("Ben", "B2", "Bug", HelpCategory.DEBUGGING, "TA 1");
        model.join("Cal", "C3", "Lists", HelpCategory.CONCEPT, "Maya");
        model.join("Dee", "D4", "Bug", HelpCategory.DEBUGGING, "Maya");

        model.setPriority("Debugging help", true);

        assertEquals("B2", model.getWaitingRequests("TA 1").get(0)
            .getStudentId().toUpperCase());
        assertEquals("d4", model.getWaitingRequests("Maya").get(0)
            .getStudentId());
        assertEquals("TA 1", model.getTAFor("a1"));
    }


    /**
     * Tests that an unknown category cannot be changed.
     */
    @Test
    public void testSetPriorityUnknown()
    {
        assertThrows(IllegalArgumentException.class,
            () -> model.setPriority("Nope", true));
        assertThrows(IllegalArgumentException.class,
            () -> model.setPriority(null, true));
    }


    /**
     * Tests that setting a category to its current value changes nothing.
     */
    @Test
    public void testSetPrioritySameValue()
    {
        model.join("Ana", "A1", "Loops");
        model.join("Cal", "C3", "Exam", HelpCategory.DUE_TODAY);

        model.setPriority("Due today / exam prep", true);

        assertEquals("c3,a1", ids());
    }


    /**
     * Tests getCategoryFor across join, call, and cancel.
     */
    @Test
    public void testCategoryForLifecycle()
    {
        model.join("Ana", "A1", "Loops", HelpCategory.DEBUGGING);
        model.join("Ben", "B2", "Lists", HelpCategory.CONCEPT);

        assertEquals(HelpCategory.DEBUGGING, model.getCategoryFor(" a1 "));
        assertNull(model.getCategoryFor("zz"));

        model.callNext();
        model.cancel("b2");

        assertNull(model.getCategoryFor("a1"));
        assertNull(model.getCategoryFor("b2"));
    }


    /**
     * Tests that students moved by a TA leaving keep their category and
     * are re-sorted correctly later.
     */
    @Test
    public void testResortAfterTALeaves()
    {
        model.addTA("Maya");
        model.join("Ana", "A1", "Loops", HelpCategory.CONCEPT, "Maya");
        model.join("Ben", "B2", "Bug", HelpCategory.DEBUGGING, "Maya");
        model.removeTA("Maya");

        model.setPriority("Debugging help", true);

        assertEquals("b2,a1", ids());
        assertEquals(HelpCategory.DEBUGGING, model.getCategoryFor("b2"));
    }
}
