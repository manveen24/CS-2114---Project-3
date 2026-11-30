import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests HelpCategory labels, equality, and the default categories.
 *
 * @author Luke
 * @version 2026.11.30
 */
public class HelpCategoryTest
{
    /**
     * Tests the default categories and their order.
     */
    @Test
    public void testDefaults()
    {
        List<HelpCategory> defaults = HelpCategory.defaults();

        assertEquals(4, defaults.size());
        assertEquals(HelpCategory.DUE_TODAY, defaults.get(0));
        assertEquals(HelpCategory.QUICK_QUESTION, defaults.get(1));
        assertEquals(HelpCategory.DEBUGGING, defaults.get(2));
        assertEquals(HelpCategory.CONCEPT, defaults.get(3));

        defaults.clear();
        assertEquals(4, HelpCategory.defaults().size());
    }


    /**
     * Tests that labels are trimmed and kept.
     */
    @Test
    public void testLabel()
    {
        HelpCategory category = new HelpCategory("  Project 4 help ");

        assertEquals("Project 4 help", category.getLabel());
        assertEquals("Project 4 help", category.toString());
    }


    /**
     * Tests that equality ignores case and matches hash codes.
     */
    @Test
    public void testEquality()
    {
        HelpCategory a = new HelpCategory("Project help");
        HelpCategory b = new HelpCategory("PROJECT HELP");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new HelpCategory("Exam help"));
        assertNotEquals(a, "Project help");
        assertNotEquals(a, null);
        assertEquals(a, a);
    }


    /**
     * Tests rejecting invalid labels.
     */
    @Test
    public void testInvalidLabels()
    {
        String tooLong = "x".repeat(HelpCategory.MAX_LABEL_LENGTH + 1);
        String[] invalid = { null, "", "   ", "Bad\tlabel", tooLong };

        for (String label : invalid)
        {
            assertThrows(IllegalArgumentException.class,
                () -> new HelpCategory(label));
        }

        String longest = "x".repeat(HelpCategory.MAX_LABEL_LENGTH);
        assertEquals(longest, new HelpCategory(longest).getLabel());
    }
}
