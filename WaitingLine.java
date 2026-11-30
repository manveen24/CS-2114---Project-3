import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * One TA's waiting line. Requests are kept in two FIFO LinkedQueues, one
 * for priority requests and one for regular requests.
 *
 * Service rule: priority requests are served first, with one fairness
 * exception (aging). At most AGING_LIMIT priority requests are served in a
 * row while a regular request is waiting. After that, the oldest regular
 * request is served next. This keeps regular requests from waiting
 * forever when priority requests keep arriving.
 *
 * This class does not check for duplicate identifiers or validate input;
 * OfficeHoursModel does that before calling it.
 *
 * @author Luke
 * @version 2026.11.16
 */
public class WaitingLine {
    /**
     * The most priority requests served in a row while a regular request
     * is waiting.
     */
    public static final int AGING_LIMIT = 3;

    private final LinkedQueue<HelpRequest> priority;
    private final LinkedQueue<HelpRequest> regular;

    /**
     * Priority requests served in a row while a regular request was
     * waiting. Reset when a regular request is served or when no regular
     * requests remain.
     */
    private int prioritySkips;

    /**
     * Creates an empty line.
     */
    public WaitingLine() {
        priority = new LinkedQueue<>();
        regular = new LinkedQueue<>();
        prioritySkips = 0;
    }


    /**
     * Adds a request at the level given by its urgent flag.
     *
     * @param request
     *            the request to add
     * @return the request's one-based position in service order
     * @throws IllegalArgumentException
     *             if request is null
     */
    public int add(HelpRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }

        if (request.isUrgent()) {
            priority.enqueue(request);
        }
        else {
            regular.enqueue(request);
        }

        List<HelpRequest> order = getServiceOrder();
        for (int i = 0; i < order.size(); i++) {
            if (order.get(i) == request) {
                return i + 1;
            }
        }
        return order.size();
    }


    /**
     * Removes and returns the next request under the service rule.
     *
     * @return the request that was served
     * @throws NoSuchElementException
     *             if the line is empty
     */
    public HelpRequest callNext() {
        if (isEmpty()) {
            throw new NoSuchElementException("No students waiting.");
        }

        if (servePriorityNext(priority.size(), regular.size(),
            prioritySkips)) {
            HelpRequest served = priority.dequeue();
            if (!regular.isEmpty()) {
                prioritySkips++;
            }
            return served;
        }

        prioritySkips = 0;
        return regular.dequeue();
    }


    /**
     * Returns the waiting requests in the exact order callNext() would
     * serve them, including the aging rule. The line is not changed.
     *
     * @return the requests, next to be served first
     */
    public List<HelpRequest> getServiceOrder() {
        List<HelpRequest> priorityLeft = priority.toList();
        List<HelpRequest> regularLeft = regular.toList();
        List<HelpRequest> order = new ArrayList<>();
        int skips = prioritySkips;

        while (!priorityLeft.isEmpty() || !regularLeft.isEmpty()) {
            if (servePriorityNext(priorityLeft.size(), regularLeft.size(),
                skips)) {
                order.add(priorityLeft.remove(0));
                if (!regularLeft.isEmpty()) {
                    skips++;
                }
            }
            else {
                order.add(regularLeft.remove(0));
                skips = 0;
            }
        }
        return order;
    }


    /**
     * Checks whether a request with the given normalized identifier is in
     * this line.
     *
     * @param key
     *            a normalized student identifier
     * @return true if a matching request is waiting here
     */
    public boolean contains(String key) {
        return indexOf(priority, key) >= 0 || indexOf(regular, key) >= 0;
    }


    /**
     * Removes the request with the given normalized identifier, keeping
     * every other request in its original order.
     *
     * @param key
     *            a normalized student identifier
     * @return true if a request was removed, false if none matched
     */
    public boolean remove(String key) {
        if (indexOf(priority, key) >= 0) {
            removeFrom(priority, key);
            return true;
        }
        if (indexOf(regular, key) >= 0) {
            removeFrom(regular, key);
            if (regular.isEmpty()) {
                prioritySkips = 0;
            }
            return true;
        }
        return false;
    }


    /**
     * Removes every request and returns them in service order. Used when a
     * TA goes off duty and their students move to other lines.
     *
     * @return the removed requests, next to be served first
     */
    public List<HelpRequest> removeAll() {
        List<HelpRequest> order = getServiceOrder();
        while (!priority.isEmpty()) {
            priority.dequeue();
        }
        while (!regular.isEmpty()) {
            regular.dequeue();
        }
        prioritySkips = 0;
        return order;
    }


    /**
     * Returns how many requests are waiting in this line.
     *
     * @return the number of waiting requests
     */
    public int size() {
        return priority.size() + regular.size();
    }


    /**
     * Returns how many priority requests are waiting in this line.
     *
     * @return the number of waiting priority requests
     */
    public int getPriorityCount() {
        return priority.size();
    }


    /**
     * Checks whether this line is empty.
     *
     * @return true if no requests are waiting
     */
    public boolean isEmpty() {
        return priority.isEmpty() && regular.isEmpty();
    }


    // ----------------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------------

    /**
     * The service rule in one place: serve priority unless there is none,
     * or unless a regular request is waiting and the aging limit has been
     * reached.
     */
    private static boolean servePriorityNext(
        int priorityWaiting,
        int regularWaiting,
        int skips) {
        if (priorityWaiting == 0) {
            return false;
        }
        return regularWaiting == 0 || skips < AGING_LIMIT;
    }


    /**
     * Returns the index of the request matching a key, or -1.
     */
    private static int indexOf(LinkedQueue<HelpRequest> queue, String key) {
        List<HelpRequest> snapshot = queue.toList();
        for (int i = 0; i < snapshot.size(); i++) {
            if (snapshot.get(i).getStudentId().equals(key)) {
                return i;
            }
        }
        return -1;
    }


    /**
     * Removes the first request matching a key, rotating through the queue
     * exactly once so every other request keeps its order. The caller must
     * check that a match exists first.
     */
    private static void removeFrom(
        LinkedQueue<HelpRequest> queue,
        String key) {
        int originalSize = queue.size();
        boolean removed = false;
        for (int i = 0; i < originalSize; i++) {
            HelpRequest request = queue.dequeue();
            if (!removed && request.getStudentId().equals(key)) {
                removed = true;
            }
            else {
                queue.enqueue(request);
            }
        }
    }
}
