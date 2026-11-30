import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A kind of help a student can ask for, identified by its label. Two
 * categories are equal when their labels match, ignoring case.
 *
 * A category does not decide its own priority. Which categories are
 * priority is a session setting that TAs can change, kept by
 * OfficeHoursModel. The constants below are the default categories every
 * session starts with.
 *
 * @author Luke
 * @version 2026.11.30
 */
public final class HelpCategory {
    /** The longest allowed label, after trimming. */
    public static final int MAX_LABEL_LENGTH = 40;

    /** Work due today or preparing for an exam. Priority by default. */
    public static final HelpCategory DUE_TODAY =
        new HelpCategory("Due today / exam prep");

    /** A question expected to take under five minutes. Priority by default. */
    public static final HelpCategory QUICK_QUESTION =
        new HelpCategory("Quick question (under 5 minutes)");

    /** Help finding or fixing a bug. Regular by default. */
    public static final HelpCategory DEBUGGING =
        new HelpCategory("Debugging help");

    /** Help understanding a concept. Regular by default. */
    public static final HelpCategory CONCEPT =
        new HelpCategory("Concept help");

    private final String label;

    /**
     * Creates a category.
     *
     * @param label
     *            the text shown to students, 1 to MAX_LABEL_LENGTH
     *            characters after trimming
     * @throws IllegalArgumentException
     *             if the label is null, blank, too long, or contains
     *             control characters
     */
    public HelpCategory(String label) {
        this.label =
            HelpRequest.validateField(label, "Category", MAX_LABEL_LENGTH);
    }


    /**
     * Returns the default categories, in menu order.
     *
     * @return a new list of the four default categories
     */
    public static List<HelpCategory> defaults() {
        List<HelpCategory> categories = new ArrayList<>();
        categories.add(DUE_TODAY);
        categories.add(QUICK_QUESTION);
        categories.add(DEBUGGING);
        categories.add(CONCEPT);
        return categories;
    }


    /**
     * Returns the text shown to students for this category.
     *
     * @return the trimmed label
     */
    public String getLabel() {
        return label;
    }


    /**
     * Checks whether another object is a category with the same label,
     * ignoring case.
     *
     * @param other
     *            the object to compare
     * @return true if the labels match
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof HelpCategory)) {
            return false;
        }
        return key().equals(((HelpCategory)other).key());
    }


    /**
     * Returns a hash code consistent with equals.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return key().hashCode();
    }


    /**
     * Returns the label in lowercase, used to compare categories.
     */
    private String key() {
        return label.toLowerCase(Locale.ROOT);
    }


    /**
     * Returns the label.
     *
     * @return the label
     */
    @Override
    public String toString() {
        return label;
    }
}
