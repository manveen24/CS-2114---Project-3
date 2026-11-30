import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Model for an office hours session with one or more TAs. Each TA has a
 * separate WaitingLine. The model validates requests, keeps student
 * identifiers unique across every line, assigns students to lines, moves
 * students when a TA leaves, and calculates waiting estimates.
 *
 * Rules:
 * - A student joins a chosen TA's line, or the shortest line.
 * - Within a line, priority requests are served first, FIFO within each
 *   level, with aging (see WaitingLine).
 * - A TA whose line is empty calls the next student from the busiest line.
 * - Calling the next student ends the TA's previous session.
 * - When a TA leaves, their waiting students move to the shortest
 *   remaining lines in service order, keeping their priority.
 * - The help categories, and which of them are priority, are a session
 *   setting that any TA can change. When priority settings change, every
 *   line is re-sorted to match: priority first, arrival order within each
 *   level.
 *
 * A new model starts with one TA, named DEFAULT_TA_NAME, so a single-TA
 * session behaves exactly like the original FIFO line.
 *
 * The model never reads input or prints output. It returns values or throws
 * exceptions, and the controller decides how to present them.
 *
 * @author Luke
 * @version 2026.11.30
 */
public class OfficeHoursModel {
    /** Name of the TA a new model starts with. */
    public static final String DEFAULT_TA_NAME = "TA 1";

    private static final int ESTIMATED_HELP_MINUTES = 30;

    private final List<TeachingAssistant> tas;
    private final List<HelpCategory> categories;
    private final Set<HelpCategory> priorityCategories;

    /** Category and arrival order of each waiting student, by ID. */
    private final Map<String, WaitingInfo> waitingInfo;
    private long nextArrival;

    /**
     * Creates a model with one TA on duty, the default help categories, and
     * no students waiting. Due today / exam prep and Quick question start
     * as priority categories.
     */
    public OfficeHoursModel() {
        tas = new ArrayList<>();
        categories = HelpCategory.defaults();
        priorityCategories = new HashSet<>();
        priorityCategories.add(HelpCategory.DUE_TODAY);
        priorityCategories.add(HelpCategory.QUICK_QUESTION);
        waitingInfo = new HashMap<>();
        nextArrival = 0;
        addTA(DEFAULT_TA_NAME);
    }


    // ----------------------------------------------------------------------
    // Help categories
    // ----------------------------------------------------------------------

    /**
     * Returns the session's help categories, in menu order.
     *
     * @return a new list of categories
     */
    public List<HelpCategory> getCategories() {
        return new ArrayList<>(categories);
    }


    /**
     * Reports whether a category is currently priority.
     *
     * @param category
     *            the category to check
     * @return true if requests in that category are served first
     */
    public boolean isPriority(HelpCategory category) {
        return priorityCategories.contains(category);
    }


    /**
     * Adds a new help category at the end of the menu.
     *
     * @param label
     *            the category's label
     * @param priority
     *            true to make the new category priority
     * @throws IllegalArgumentException
     *             if the label is invalid
     * @throws IllegalStateException
     *             if a category with that label (ignoring case) exists
     */
    public void addCategory(String label, boolean priority) {
        HelpCategory category = new HelpCategory(label);
        if (categories.contains(category)) {
            throw new IllegalStateException(
                "A category with that name already exists.");
        }
        categories.add(category);
        if (priority) {
            priorityCategories.add(category);
        }
    }


    /**
     * Removes a help category. A category cannot be removed while students
     * in it are waiting, and the last category cannot be removed.
     *
     * @param label
     *            the category's label (case is ignored)
     * @throws IllegalArgumentException
     *             if no category has that label
     * @throws IllegalStateException
     *             if it is the last category or students in it are
     *             waiting; nothing is changed
     */
    public void removeCategory(String label) {
        HelpCategory category = requireCategory(label);

        if (categories.size() == 1) {
            throw new IllegalStateException(
                "The last category cannot be removed.");
        }
        for (WaitingInfo info : waitingInfo.values()) {
            if (info.category.equals(category)) {
                throw new IllegalStateException(
                    "Students in that category are still waiting.");
            }
        }

        categories.remove(category);
        priorityCategories.remove(category);
    }


    /**
     * Makes a category priority or regular, then re-sorts every line to
     * match: priority requests first, arrival order within each level.
     *
     * @param label
     *            the category's label (case is ignored)
     * @param priority
     *            true for priority, false for regular
     * @throws IllegalArgumentException
     *             if no category has that label
     */
    public void setPriority(String label, boolean priority) {
        HelpCategory category = requireCategory(label);

        if (priority) {
            priorityCategories.add(category);
        }
        else {
            priorityCategories.remove(category);
        }

        resortLines();
    }


    /**
     * Returns the category of a waiting student.
     *
     * @param studentId
     *            the student's identifier (normalized before comparing)
     * @return the category, or null if the student is not waiting
     * @throws IllegalArgumentException
     *             if the identifier is invalid
     */
    public HelpCategory getCategoryFor(String studentId) {
        WaitingInfo info = waitingInfo.get(normalize(studentId));
        return info == null ? null : info.category;
    }


    // ----------------------------------------------------------------------
    // TAs
    // ----------------------------------------------------------------------

    /**
     * Puts a new TA on duty with an empty line. New TAs are listed last.
     *
     * @param name
     *            the TA's name
     * @throws IllegalArgumentException
     *             if the name is invalid
     * @throws IllegalStateException
     *             if a TA with that name (ignoring case) is already on duty
     */
    public void addTA(String name) {
        TeachingAssistant ta = new TeachingAssistant(name);
        if (findTA(ta.getName()) != null) {
            throw new IllegalStateException(
                "A TA with that name is already on duty.");
        }
        tas.add(ta);
    }


    /**
     * Takes a TA off duty. Their waiting students move, in service order,
     * to the shortest remaining lines and keep their priority.
     *
     * @param name
     *            the TA's name (case is ignored)
     * @return how many waiting students were moved
     * @throws IllegalArgumentException
     *             if no TA with that name is on duty
     * @throws IllegalStateException
     *             if this is the last TA and students are still waiting;
     *             nothing is changed
     */
    public int removeTA(String name) {
        TeachingAssistant leaving = requireTA(name);

        if (tas.size() == 1 && !leaving.getLine().isEmpty()) {
            throw new IllegalStateException(
                "The last TA cannot leave while students are waiting.");
        }

        tas.remove(leaving);
        List<HelpRequest> moving = leaving.getLine().removeAll();
        for (HelpRequest request : moving) {
            shortestLine().getLine().add(request);
        }
        return moving.size();
    }


    /**
     * Returns the names of the TAs on duty, in the order they arrived.
     *
     * @return a new list of TA names
     */
    public List<String> getTANames() {
        List<String> names = new ArrayList<>();
        for (TeachingAssistant ta : tas) {
            names.add(ta.getName());
        }
        return names;
    }


    /**
     * Returns how many TAs are on duty.
     *
     * @return the number of TAs
     */
    public int getTACount() {
        return tas.size();
    }


    /**
     * Returns the student a TA is currently helping.
     *
     * @param taName
     *            the TA's name (case is ignored)
     * @return the current student, or null if the TA is not helping anyone
     * @throws IllegalArgumentException
     *             if no TA with that name is on duty
     */
    public HelpRequest getCurrentStudent(String taName) {
        return requireTA(taName).getCurrentStudent();
    }


    /**
     * Returns the name of the TA whose line a student is waiting in.
     *
     * @param studentId
     *            the student's identifier (normalized before comparing)
     * @return the TA's name, or null if the student is not waiting
     * @throws IllegalArgumentException
     *             if the identifier is invalid
     */
    public String getTAFor(String studentId) {
        String key = normalize(studentId);
        for (TeachingAssistant ta : tas) {
            if (ta.getLine().contains(key)) {
                return ta.getName();
            }
        }
        return null;
    }


    // ----------------------------------------------------------------------
    // Joining, calling, and canceling
    // ----------------------------------------------------------------------

    /**
     * Adds a request to the shortest line in the default category: Concept
     * help if the session has it, otherwise the last category.
     *
     * @param name
     *            the student's name
     * @param studentId
     *            the student's identifier
     * @param topic
     *            the help topic
     * @return the student's one-based position in their TA's line
     * @throws IllegalArgumentException
     *             if any field is invalid; nothing is changed
     * @throws IllegalStateException
     *             if the identifier is already waiting or no TA is on
     *             duty; nothing is changed
     */
    public int join(String name, String studentId, String topic) {
        HelpCategory category = categories.contains(HelpCategory.CONCEPT)
            ? HelpCategory.CONCEPT
            : categories.get(categories.size() - 1);
        return join(name, studentId, topic, category, null);
    }


    /**
     * Adds a request to the shortest line.
     *
     * @param name
     *            the student's name
     * @param studentId
     *            the student's identifier
     * @param topic
     *            the help topic
     * @param category
     *            the kind of help needed, which sets the priority level
     * @return the student's one-based position in their TA's line
     * @throws IllegalArgumentException
     *             if any field is invalid or the category is null; nothing
     *             is changed
     * @throws IllegalStateException
     *             if the identifier is already waiting or no TA is on
     *             duty; nothing is changed
     */
    public int join(
        String name,
        String studentId,
        String topic,
        HelpCategory category) {
        return join(name, studentId, topic, category, null);
    }


    /**
     * Adds a request to a chosen TA's line, or to the shortest line.
     *
     * @param name
     *            the student's name
     * @param studentId
     *            the student's identifier
     * @param topic
     *            the help topic
     * @param category
     *            the kind of help needed, which sets the priority level
     * @param taName
     *            the TA to join, or null for the shortest line
     * @return the student's one-based position in their TA's line
     * @throws IllegalArgumentException
     *             if any field is invalid, the category is null or not in
     *             this session, or no TA has that name; nothing is changed
     * @throws IllegalStateException
     *             if the identifier is already waiting or no TA is on
     *             duty; nothing is changed
     */
    public int join(
        String name,
        String studentId,
        String topic,
        HelpCategory category,
        String taName) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }

        if (!categories.contains(category)) {
            throw new IllegalArgumentException(
                "Unknown category: " + category.getLabel());
        }

        // Every check happens before any line changes.
        HelpRequest request = new HelpRequest(
            name, studentId, topic, isPriority(category));

        if (tas.isEmpty()) {
            throw new IllegalStateException("No TAs are on duty.");
        }

        TeachingAssistant ta =
            taName == null ? shortestLine() : requireTA(taName);

        if (isWaiting(request.getStudentId())) {
            throw new IllegalStateException(
                "A request with that identifier is already waiting.");
        }

        int position = ta.getLine().add(request);
        waitingInfo.put(request.getStudentId(),
            new WaitingInfo(category, nextArrival++));
        return position;
    }


    /**
     * Has the first TA on duty call their next student. With one TA this is
     * the original single-line behavior.
     *
     * @return the request that was served
     * @throws NoSuchElementException
     *             if no TA is on duty or no students are waiting
     */
    public HelpRequest callNext() {
        if (tas.isEmpty()) {
            throw new NoSuchElementException("No TAs are on duty.");
        }
        return callNext(tas.get(0).getName());
    }


    /**
     * Has a TA call their next student. If the TA's own line is empty, they
     * take the next student from the busiest line. The served student
     * becomes the TA's current student, ending the previous session.
     *
     * @param taName
     *            the TA calling (case is ignored)
     * @return the request that was served
     * @throws IllegalArgumentException
     *             if no TA with that name is on duty
     * @throws NoSuchElementException
     *             if no students are waiting in any line; nothing is
     *             changed
     */
    public HelpRequest callNext(String taName) {
        TeachingAssistant ta = requireTA(taName);

        TeachingAssistant source =
            ta.getLine().isEmpty() ? busiestLine() : ta;

        if (source.getLine().isEmpty()) {
            throw new NoSuchElementException("No students waiting.");
        }

        HelpRequest served = source.getLine().callNext();
        waitingInfo.remove(served.getStudentId());
        ta.setCurrentStudent(served);
        return served;
    }


    /**
     * Removes the waiting request with the given identifier from whichever
     * line it is in, keeping everyone else in order.
     *
     * @param studentId
     *            the identifier to cancel (normalized before comparing)
     * @return true if a request was removed, false if none matched
     * @throws IllegalArgumentException
     *             if the identifier is invalid; nothing is changed
     */
    public boolean cancel(String studentId) {
        String key = normalize(studentId);
        for (TeachingAssistant ta : tas) {
            if (ta.getLine().remove(key)) {
                waitingInfo.remove(key);
                return true;
            }
        }
        return false;
    }


    /**
     * Checks whether a request with the given identifier is waiting in any
     * line.
     *
     * @param studentId
     *            the identifier to look for (normalized before comparing)
     * @return true if a matching request is waiting
     * @throws IllegalArgumentException
     *             if the identifier is invalid
     */
    public boolean isWaiting(String studentId) {
        return getTAFor(studentId) != null;
    }


    // ----------------------------------------------------------------------
    // Snapshots and counts
    // ----------------------------------------------------------------------

    /**
     * Returns every waiting request, grouped by TA in arrival order and in
     * service order within each TA's line. Changing the returned list does
     * not change the model.
     *
     * @return the waiting requests
     */
    public List<HelpRequest> getWaitingRequests() {
        List<HelpRequest> all = new ArrayList<>();
        for (TeachingAssistant ta : tas) {
            all.addAll(ta.getLine().getServiceOrder());
        }
        return all;
    }


    /**
     * Returns one TA's waiting requests in service order.
     *
     * @param taName
     *            the TA's name (case is ignored)
     * @return a new list of that TA's waiting requests
     * @throws IllegalArgumentException
     *             if no TA with that name is on duty
     */
    public List<HelpRequest> getWaitingRequests(String taName) {
        return requireTA(taName).getLine().getServiceOrder();
    }


    /**
     * Returns how many students are waiting across all lines.
     *
     * @return the number of waiting requests
     */
    public int getWaitingCount() {
        int count = 0;
        for (TeachingAssistant ta : tas) {
            count += ta.getLine().size();
        }
        return count;
    }


    /**
     * Returns how many students are waiting in one TA's line.
     *
     * @param taName
     *            the TA's name (case is ignored)
     * @return the number of waiting requests in that line
     * @throws IllegalArgumentException
     *             if no TA with that name is on duty
     */
    public int getWaitingCount(String taName) {
        return requireTA(taName).getLine().size();
    }


    /**
     * Returns how many priority requests are waiting across all lines.
     *
     * @return the number of waiting priority requests
     */
    public int getPriorityCount() {
        int count = 0;
        for (TeachingAssistant ta : tas) {
            count += ta.getLine().getPriorityCount();
        }
        return count;
    }


    /**
     * Checks whether every line is empty.
     *
     * @return true if no students are waiting
     */
    public boolean isEmpty() {
        return getWaitingCount() == 0;
    }


    // ----------------------------------------------------------------------
    // Waiting estimates
    // ----------------------------------------------------------------------

    /**
     * Calculates the estimated wait for a position in a line. Each TA works
     * through their own line, so the estimate depends only on the
     * position.
     *
     * @param position
     *            a one-based position that exists in at least one line
     * @return estimated waiting time in minutes
     * @throws IllegalArgumentException
     *             if no line has that position
     */
    public int getEstimatedWaitMinutes(int position) {
        int longest = 0;
        for (TeachingAssistant ta : tas) {
            longest = Math.max(longest, ta.getLine().size());
        }
        if (position < 1 || position > longest) {
            throw new IllegalArgumentException("Invalid waiting position.");
        }
        return (position - 1) * ESTIMATED_HELP_MINUTES;
    }


    /**
     * Calculates the estimated wait for a position in one TA's line.
     *
     * @param taName
     *            the TA's name (case is ignored)
     * @param position
     *            a one-based position in that line
     * @return estimated waiting time in minutes
     * @throws IllegalArgumentException
     *             if no TA has that name or the position is not in the line
     */
    public int getEstimatedWaitMinutes(String taName, int position) {
        if (position < 1 || position > getWaitingCount(taName)) {
            throw new IllegalArgumentException("Invalid waiting position.");
        }
        return (position - 1) * ESTIMATED_HELP_MINUTES;
    }


    /**
     * Returns estimated waits matching getWaitingRequests(), each based on
     * the student's position in their own TA's line.
     *
     * @return list of estimated waiting times in minutes
     */
    public List<Integer> getEstimatedWaitTimes() {
        List<Integer> estimates = new ArrayList<>();
        for (TeachingAssistant ta : tas) {
            estimates.addAll(getEstimatedWaitTimes(ta.getName()));
        }
        return estimates;
    }


    /**
     * Returns estimated waits matching getWaitingRequests(taName).
     *
     * @param taName
     *            the TA's name (case is ignored)
     * @return list of estimated waiting times in minutes
     * @throws IllegalArgumentException
     *             if no TA with that name is on duty
     */
    public List<Integer> getEstimatedWaitTimes(String taName) {
        int size = getWaitingCount(taName);
        List<Integer> estimates = new ArrayList<>();
        for (int position = 1; position <= size; position++) {
            estimates.add((position - 1) * ESTIMATED_HELP_MINUTES);
        }
        return estimates;
    }


    // ----------------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------------

    /**
     * Validates and normalizes an identifier using HelpRequest's shared
     * rule, so every operation compares identifiers the same way.
     */
    private String normalize(String studentId) {
        return HelpRequest.normalizeStudentId(studentId);
    }


    /**
     * Returns the session category with a label, or throws.
     */
    private HelpCategory requireCategory(String label) {
        if (label != null) {
            for (HelpCategory category : categories) {
                if (category.getLabel().toLowerCase(Locale.ROOT).equals(
                    label.trim().toLowerCase(Locale.ROOT))) {
                    return category;
                }
            }
        }
        throw new IllegalArgumentException(
            "No category named \"" + label + "\".");
    }


    /**
     * Rebuilds every line so each request's level matches the current
     * priority settings. Within each line, requests are re-added in the
     * order they originally joined, so FIFO holds within each level. The
     * aging count starts over.
     */
    private void resortLines() {
        for (TeachingAssistant ta : tas) {
            List<HelpRequest> waiting = ta.getLine().removeAll();
            waiting.sort(Comparator.comparingLong(
                request -> waitingInfo.get(request.getStudentId()).arrival));

            for (HelpRequest old : waiting) {
                HelpCategory category =
                    waitingInfo.get(old.getStudentId()).category;
                ta.getLine().add(new HelpRequest(old.getName(),
                    old.getStudentId(), old.getTopic(), isPriority(category)));
            }
        }
    }


    /**
     * Returns the TA with a name, ignoring case, or null.
     */
    private TeachingAssistant findTA(String name) {
        for (TeachingAssistant ta : tas) {
            if (ta.hasName(name)) {
                return ta;
            }
        }
        return null;
    }


    /**
     * Returns the TA with a name, or throws if none is on duty.
     */
    private TeachingAssistant requireTA(String name) {
        TeachingAssistant ta = findTA(name);
        if (ta == null) {
            throw new IllegalArgumentException(
                "No TA named \"" + name + "\" is on duty.");
        }
        return ta;
    }


    /**
     * Returns the TA with the fewest waiting students; ties go to the TA
     * who arrived first. Requires at least one TA.
     */
    private TeachingAssistant shortestLine() {
        TeachingAssistant best = tas.get(0);
        for (TeachingAssistant ta : tas) {
            if (ta.getLine().size() < best.getLine().size()) {
                best = ta;
            }
        }
        return best;
    }


    /**
     * Returns the TA with the most waiting students; ties go to the TA who
     * arrived first. Requires at least one TA.
     */
    private TeachingAssistant busiestLine() {
        TeachingAssistant best = tas.get(0);
        for (TeachingAssistant ta : tas) {
            if (ta.getLine().size() > best.getLine().size()) {
                best = ta;
            }
        }
        return best;
    }


    /**
     * What the model remembers about a waiting student so lines can be
     * re-sorted when priority settings change.
     */
    private static class WaitingInfo {
        private final HelpCategory category;
        private final long arrival;

        /**
         * Creates the record.
         *
         * @param category
         *            the student's help category
         * @param arrival
         *            when the student joined, as a counter
         */
        private WaitingInfo(HelpCategory category, long arrival) {
            this.category = category;
            this.arrival = arrival;
        }
    }
}
