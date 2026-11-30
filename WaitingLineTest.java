import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests one TA's WaitingLine: priority order, FIFO within each level, the
 * aging rule, removal, and service-order snapshots.
 *
 * @author Luke
 * @version 2026.11.16
 */
public class WaitingLineTest
{
    private WaitingLine line;

    /**
     * Creates an empty line before each test.
     */
    @BeforeEach
    public void setUp()
    {
        line = new WaitingLine();
    }


    /**
     * Tests that a new line is empty.
     */
    @Test
    public void testNewLine()
    {
        assertTrue(line.isEmpty());
        assertEquals(0, line.size());
        assertEquals(0, line.getPriorityCount());
        assertTrue(line.getServiceOrder().isEmpty());
    }


    /**
     * Tests FIFO order for regular requests.
     */
    @Test
    public void testRegularFifo()
    {
        assertEquals(1, line.add(regular("a")));
        assertEquals(2, line.add(regular("b")));
        assertEquals(3, line.add(regular("c")));

        assertEquals("a", line.callNext().getStudentId());
        assertEquals("b", line.callNext().getStudentId());
        assertEquals("c", line.callNext().getStudentId());
        assertTrue(line.isEmpty());
    }


    /**
     * Tests that priority requests go ahead of regular requests.
     */
    @Test
    public void testPriorityFirst()
    {
        line.add(regular("a"));
        line.add(regular("b"));

        assertEquals(1, line.add(priority("p")));
        assertEquals("p,a,b", ids(line.getServiceOrder()));
        assertEquals(1, line.getPriorityCount());
        assertEquals("p", line.callNext().getStudentId());
    }


    /**
     * Tests that a regular request is served after AGING_LIMIT priority
     * requests in a row.
     */
    @Test
    public void testAgingServesRegularAfterLimit()
    {
        assertEquals(3, WaitingLine.AGING_LIMIT);

        line.add(regular("r"));
        for (int i = 1; i <= 5; i++)
        {
            line.add(priority("p" + i));
        }

        assertEquals("p1,p2,p3,r,p4,p5", ids(line.getServiceOrder()));
        assertEquals("p1,p2,p3,r,p4,p5", ids(serveAll()));
    }


    /**
     * Tests that aging repeats for each regular request.
     */
    @Test
    public void testAgingRepeats()
    {
        line.add(regular("r1"));
        line.add(regular("r2"));
        for (int i = 1; i <= 7; i++)
        {
            line.add(priority("p" + i));
        }

        assertEquals("p1,p2,p3,r1,p4,p5,p6,r2,p7",
            ids(line.getServiceOrder()));
        assertEquals("p1,p2,p3,r1,p4,p5,p6,r2,p7", ids(serveAll()));
    }


    /**
     * Tests that priority requests served with no regular request waiting
     * do not count toward aging.
     */
    @Test
    public void testNoAgingWithoutRegularWaiting()
    {
        line.add(priority("p1"));
        line.add(priority("p2"));
        line.callNext();
        line.callNext();

        line.add(regular("r"));
        line.add(priority("p3"));
        line.add(priority("p4"));
        line.add(priority("p5"));

        assertEquals("p3,p4,p5,r", ids(line.getServiceOrder()));
    }


    /**
     * Tests that the aging count carries over when new priority requests
     * arrive between calls.
     */
    @Test
    public void testAgingCountCarriesOver()
    {
        line.add(regular("r"));
        line.add(priority("p1"));
        line.add(priority("p2"));
        line.callNext();
        line.callNext();

        line.add(priority("p3"));
        line.add(priority("p4"));

        assertEquals("p3,r,p4", ids(line.getServiceOrder()));
        assertEquals(4, line.add(priority("p5")));
    }


    /**
     * Tests that the aging count resets when the regular level empties by
     * cancellation.
     */
    @Test
    public void testAgingResetsWhenRegularEmpties()
    {
        line.add(regular("r"));
        line.add(priority("p1"));
        line.add(priority("p2"));
        line.callNext();
        line.callNext();

        assertTrue(line.remove("r"));

        line.add(regular("s"));
        line.add(priority("p3"));
        line.add(priority("p4"));
        line.add(priority("p5"));

        assertEquals("p3,p4,p5,s", ids(line.getServiceOrder()));
    }


    /**
     * Tests that add reports the position after aging is applied.
     */
    @Test
    public void testAddPositionUsesAging()
    {
        line.add(regular("r"));
        line.add(priority("p1"));
        line.add(priority("p2"));
        line.add(priority("p3"));

        assertEquals(5, line.add(priority("p4")));
        assertEquals("p1,p2,p3,r,p4", ids(line.getServiceOrder()));
    }


    /**
     * Tests removing from each level keeps the others in order.
     */
    @Test
    public void testRemove()
    {
        line.add(regular("a"));
        line.add(regular("b"));
        line.add(priority("p"));
        line.add(priority("q"));

        assertTrue(line.remove("b"));
        assertTrue(line.remove("p"));
        assertFalse(line.remove("zz"));
        assertEquals("q,a", ids(line.getServiceOrder()));
        assertTrue(line.contains("a"));
        assertFalse(line.contains("b"));
    }


    /**
     * Tests that removeAll returns everyone in service order and empties
     * the line.
     */
    @Test
    public void testRemoveAll()
    {
        line.add(regular("a"));
        line.add(priority("p"));
        line.add(regular("b"));

        List<HelpRequest> removed = line.removeAll();

        assertEquals("p,a,b", ids(removed));
        assertTrue(line.isEmpty());
        assertTrue(removed.get(0).isUrgent());
    }


    /**
     * Tests that the snapshot does not change the line.
     */
    @Test
    public void testServiceOrderIsSnapshot()
    {
        line.add(regular("a"));
        line.add(regular("b"));

        List<HelpRequest> snapshot = line.getServiceOrder();
        snapshot.clear();

        assertEquals(2, line.size());
        assertEquals("a,b", ids(line.getServiceOrder()));
    }


    /**
     * Tests empty and null cases.
     */
    @Test
    public void testInvalidOperations()
    {
        assertThrows(NoSuchElementException.class, () -> line.callNext());
        assertThrows(IllegalArgumentException.class, () -> line.add(null));
        assertTrue(line.isEmpty());
    }


    /**
     * Tests that getServiceOrder always predicts callNext through a long
     * mixed sequence.
     */
    @Test
    public void testSnapshotMatchesServingOrder()
    {
        String[] steps = { "R", "P", "P", "C", "P", "R", "P", "P", "C",
            "C", "P", "R", "C", "P", "P", "P", "C", "C", "C", "C", "C" };
        int next = 0;

        for (String step : steps)
        {
            if (step.equals("C"))
            {
                if (!line.isEmpty())
                {
                    String predicted =
                        line.getServiceOrder().get(0).getStudentId();
                    assertEquals(predicted, line.callNext().getStudentId());
                }
            }
            else
            {
                next++;
                line.add(step.equals("P") ? priority("p" + next)
                    : regular("r" + next));
            }
        }

        assertEquals(ids(line.getServiceOrder()), ids(serveAll()));
    }


    // ----------------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------------

    /**
     * Creates a regular request with the given identifier.
     */
    private HelpRequest regular(String id)
    {
        return new HelpRequest("Student " + id, id, "Topic", false);
    }


    /**
     * Creates a priority request with the given identifier.
     */
    private HelpRequest priority(String id)
    {
        return new HelpRequest("Student " + id, id, "Topic", true);
    }


    /**
     * Serves everyone left and returns them in the order served.
     */
    private List<HelpRequest> serveAll()
    {
        List<HelpRequest> served = new ArrayList<>();
        while (!line.isEmpty())
        {
            served.add(line.callNext());
        }
        return served;
    }


    /**
     * Joins request identifiers with commas.
     */
    private String ids(List<HelpRequest> requests)
    {
        StringBuilder result = new StringBuilder();
        for (HelpRequest request : requests)
        {
            if (result.length() > 0)
            {
                result.append(",");
            }
            result.append(request.getStudentId());
        }
        return result.toString();
    }
}
