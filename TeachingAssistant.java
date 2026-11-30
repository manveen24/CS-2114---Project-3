/**
 * A TA on duty: a name, their own waiting line, and the student they are
 * currently helping.
 *
 * @author Luke
 * @version 2026.11.16
 */
public class TeachingAssistant {
    private final String name;
    private final WaitingLine line;
    private HelpRequest currentStudent;

    /**
     * Creates a TA with an empty line who is not helping anyone.
     *
     * @param name
     *            the TA's name, 1 to 60 characters after trimming
     * @throws IllegalArgumentException
     *             if the name is invalid
     */
    public TeachingAssistant(String name) {
        this.name = HelpRequest.validateField(name, "TA name", 60);
        line = new WaitingLine();
        currentStudent = null;
    }


    /**
     * Returns the TA's trimmed name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }


    /**
     * Returns this TA's waiting line.
     *
     * @return the line
     */
    public WaitingLine getLine() {
        return line;
    }


    /**
     * Returns the student this TA is helping.
     *
     * @return the current student, or null if none
     */
    public HelpRequest getCurrentStudent() {
        return currentStudent;
    }


    /**
     * Records the student this TA is now helping. Starting a new session
     * ends the previous one.
     *
     * @param student
     *            the student now being helped
     */
    public void setCurrentStudent(HelpRequest student) {
        currentStudent = student;
    }


    /**
     * Checks whether this TA has the given name, ignoring case and
     * surrounding spaces.
     *
     * @param otherName
     *            the name to compare
     * @return true if the names match
     */
    public boolean hasName(String otherName) {
        return otherName != null && name.equalsIgnoreCase(otherName.trim());
    }
}
