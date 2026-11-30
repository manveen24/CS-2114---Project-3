import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Controls the Office Hours application. Coordinates the model and view and
 * handles user menu choices.
 *
 * When two or more TAs are on duty, joining and calling next also ask which
 * TA to use. With one TA, those questions are skipped.
 *
 * @author Jacob Dial
 * @version 2026.11.30
 */
public class OfficeHoursController
{
    private final OfficeHoursModel model;
    private final OfficeHoursView view;
    private boolean running;

    /**
     * Creates an OfficeHoursController.
     *
     * @param model
     *            the office hours model
     * @param view
     *            the office hours view
     * @throws IllegalArgumentException
     *             if either dependency is null
     */
    public OfficeHoursController(OfficeHoursModel model, OfficeHoursView view)
    {
        if (model == null || view == null)
        {
            throw new IllegalArgumentException(
                "Model and view cannot be null.");
        }

        this.model = model;
        this.view = view;
        running = false;
    }


    /**
     * Starts the application and processes menu choices until the user exits or
     * input ends.
     */
    public void run()
    {
        running = true;

        showWaitingList();

        while (running)
        {
            view.displayMenu();

            String choice = view.readLine("Enter your choice: ");

            if (choice == null)
            {
                exit();
                break;
            }

            choice = choice.trim();

            switch (choice)
            {
                case "1":
                    joinRequest();
                    break;

                case "2":
                    showWaitingList();
                    break;

                case "3":
                    callNextRequest();
                    break;

                case "4":
                    cancelRequest();
                    break;

                case "5":
                    addTARequest();
                    break;

                case "6":
                    removeTARequest();
                    break;

                case "7":
                    manageCategories();
                    break;

                case "8":
                    exit();
                    view.displayMessage("Exiting Office Hours. Goodbye!");
                    break;

                default:
                    view.displayMessage(
                        "Invalid choice. Please enter a number from 1 to 8.");
                    break;
            }
        }
    }


    /**
     * Collects student information and adds a request to a TA's line.
     */
    public void joinRequest()
    {
        if (model.getTACount() == 0)
        {
            view.displayMessage("No TAs are on duty. Add a TA first.");
            return;
        }

        String name = view.readLine("Enter your name: ");

        if (name == null)
        {
            exit();
            return;
        }

        String studentId = view.readLine("Enter your student ID: ");

        if (studentId == null)
        {
            exit();
            return;
        }

        String topic = view.readLine("Enter your help topic: ");

        if (topic == null)
        {
            exit();
            return;
        }

        HelpCategory category = readCategory();

        if (category == null)
        {
            exit();
            return;
        }

        // null means "shortest line"; with one TA there is no choice.
        String taName = null;

        if (model.getTACount() > 1)
        {
            taName = readTAChoice(true);

            if (taName == null)
            {
                exit();
                return;
            }

            if (taName.isEmpty())
            {
                taName = null;
            }
        }

        try
        {
            int position =
                model.join(name, studentId, topic, category, taName);
            String assigned = model.getTAFor(studentId);

            view.displayMessage(
                "Successfully joined the waiting line for " + assigned
                    + ". Your position is " + position + ".");

            view.displayMessage("Category: " + category.getLabel()
                + (model.isPriority(category) ? " (priority)" : ""));

            view.displayMessage(
                "Your estimated waiting time is "
                    + model.getEstimatedWaitMinutes(assigned, position)
                    + " minutes.");

            showWaitingList();
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            view.displayMessage("Unable to join: " + e.getMessage());
        }
    }


    /**
     * Shows the help categories and reads the student's choice, asking
     * again after an invalid choice.
     *
     * @return the chosen category, or null if input ended
     */
    private HelpCategory readCategory()
    {
        List<HelpCategory> categories = model.getCategories();

        while (true)
        {
            showCategoryMenu(categories);

            String choice = view.readLine("Choose a category: ");

            if (choice == null)
            {
                return null;
            }

            int number = parseChoice(choice, categories.size());

            if (number == -1)
            {
                view.displayMessage("Invalid category. Category must be a "
                    + "number from 1 to " + categories.size() + ".");
            }
            else
            {
                return categories.get(number - 1);
            }
        }
    }


    /**
     * Displays the given categories with their current priority settings.
     *
     * @param categories
     *            the categories, in menu order
     */
    private void showCategoryMenu(List<HelpCategory> categories)
    {
        List<String> labels = new ArrayList<>();
        List<Boolean> priorities = new ArrayList<>();

        for (HelpCategory category : categories)
        {
            labels.add(category.getLabel());
            priorities.add(model.isPriority(category));
        }

        view.displayCategoryMenu(labels, priorities);
    }


    /**
     * Lets a TA change a category's priority, add a category, or remove
     * one. Priority changes re-sort every waiting line.
     */
    public void manageCategories()
    {
        showCategoryMenu(model.getCategories());
        view.displayCategoryOptions();

        String choice = view.readLine("Choose an option: ");

        if (choice == null)
        {
            exit();
            return;
        }

        switch (choice.trim())
        {
            case "1":
                togglePriority();
                break;

            case "2":
                addCategoryRequest();
                break;

            case "3":
                removeCategoryRequest();
                break;

            case "4":
                break;

            default:
                view.displayMessage(
                    "Invalid choice. Please enter a number from 1 to 4.");
                break;
        }
    }


    /**
     * Switches a chosen category between priority and regular.
     */
    private void togglePriority()
    {
        HelpCategory category = readCategory();

        if (category == null)
        {
            exit();
            return;
        }

        boolean nowPriority = !model.isPriority(category);
        model.setPriority(category.getLabel(), nowPriority);

        view.displayMessage(category.getLabel() + " is now "
            + (nowPriority ? "priority" : "regular")
            + ". Waiting lines were re-sorted.");

        showWaitingList();
    }


    /**
     * Collects a label and priority setting and adds a category.
     */
    private void addCategoryRequest()
    {
        String label = view.readLine("Enter the new category name: ");

        if (label == null)
        {
            exit();
            return;
        }

        Boolean priority = readYesNo("Should it be priority? (y/n): ");

        if (priority == null)
        {
            exit();
            return;
        }

        try
        {
            model.addCategory(label, priority);

            view.displayMessage("Added category: " + label.trim()
                + (priority ? " (priority)" : ""));
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            view.displayMessage("Unable to add category: " + e.getMessage());
        }
    }


    /**
     * Asks which category to remove and removes it.
     */
    private void removeCategoryRequest()
    {
        HelpCategory category = readCategory();

        if (category == null)
        {
            exit();
            return;
        }

        try
        {
            model.removeCategory(category.getLabel());

            view.displayMessage("Removed category: " + category.getLabel());
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            view.displayMessage(
                "Unable to remove category: " + e.getMessage());
        }
    }


    /**
     * Reads a yes or no answer, asking again after anything else.
     *
     * @param prompt
     *            the question to show
     * @return true for yes, false for no, or null if input ended
     */
    private Boolean readYesNo(String prompt)
    {
        while (true)
        {
            String answer = view.readLine(prompt);

            if (answer == null)
            {
                return null;
            }

            String trimmed = answer.trim().toLowerCase();

            if (trimmed.equals("y") || trimmed.equals("yes"))
            {
                return true;
            }

            if (trimmed.equals("n") || trimmed.equals("no"))
            {
                return false;
            }

            view.displayMessage("Please answer y or n.");
        }
    }


    /**
     * Shows the TAs on duty and reads a choice by number, asking again after
     * an invalid choice.
     *
     * @param allowShortest
     *            true to offer a "Shortest line" option after the TAs
     * @return the chosen TA's name, "" for the shortest line, or null if
     *         input ended
     */
    private String readTAChoice(boolean allowShortest)
    {
        List<String> names = model.getTANames();
        List<Integer> counts = new ArrayList<>();

        for (String taName : names)
        {
            counts.add(model.getWaitingCount(taName));
        }

        int options = names.size() + (allowShortest ? 1 : 0);

        while (true)
        {
            view.displayTAMenu(names, counts, allowShortest);

            String choice = view.readLine("Choose a TA: ");

            if (choice == null)
            {
                return null;
            }

            int number = parseChoice(choice, options);

            if (number == -1)
            {
                view.displayMessage("Invalid TA choice. Please enter a number "
                    + "from 1 to " + options + ".");
            }
            else if (number <= names.size())
            {
                return names.get(number - 1);
            }
            else
            {
                return "";
            }
        }
    }


    /**
     * Converts a menu answer to a number from 1 to max.
     *
     * @param choice
     *            the typed answer
     * @param max
     *            the largest valid number
     * @return the number, or -1 if the answer is not valid
     */
    private int parseChoice(String choice, int max)
    {
        String trimmed = choice.trim();

        for (int number = 1; number <= max; number++)
        {
            if (trimmed.equals(String.valueOf(number)))
            {
                return number;
            }
        }

        return -1;
    }


    /**
     * Displays every TA's line. Uses fresh snapshots from the model.
     */
    public void showWaitingList()
    {
        if (model.getTACount() == 0)
        {
            view.displayMessage("No TAs are on duty.");
            return;
        }

        view.displayMessage("Total students waiting: "
            + model.getWaitingCount());

        for (String taName : model.getTANames())
        {
            view.displayTALine(
                taName,
                model.getCurrentStudent(taName),
                model.getWaitingRequests(taName),
                model.getEstimatedWaitTimes(taName));
        }
    }


    /**
     * Has a TA call their next student. Displays the served request and
     * refreshes the lines.
     */
    public void callNextRequest()
    {
        if (model.getTACount() == 0)
        {
            view.displayMessage("No TAs are on duty.");
            return;
        }

        String taName = model.getTANames().get(0);

        if (model.getTACount() > 1)
        {
            taName = readTAChoice(false);

            if (taName == null)
            {
                exit();
                return;
            }
        }

        try
        {
            HelpRequest request = model.callNext(taName);

            view.displayCalledRequest(request);
            view.displayMessage(taName + " is now helping "
                + request.getName() + ".");

            showWaitingList();
        }
        catch (NoSuchElementException e)
        {
            view.displayMessage("No students waiting.");
        }
    }


    /**
     * Collects a student ID and cancels the matching request.
     */
    public void cancelRequest()
    {
        String studentId = view.readLine("Enter the student ID to cancel: ");

        if (studentId == null)
        {
            exit();
            return;
        }

        try
        {
            boolean canceled = model.cancel(studentId);

            if (canceled)
            {
                view.displayMessage("Request successfully canceled.");
            }
            else
            {
                view.displayMessage("No matching request.");
            }

            showWaitingList();
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            view.displayMessage("Unable to cancel: " + e.getMessage());
        }
    }


    /**
     * Collects a name and puts a new TA on duty.
     */
    public void addTARequest()
    {
        String taName = view.readLine("Enter the arriving TA's name: ");

        if (taName == null)
        {
            exit();
            return;
        }

        try
        {
            model.addTA(taName);

            view.displayMessage(taName.trim() + " is now on duty.");

            showWaitingList();
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            view.displayMessage("Unable to add TA: " + e.getMessage());
        }
    }


    /**
     * Asks which TA is leaving and takes them off duty. Their waiting
     * students move to the other lines.
     */
    public void removeTARequest()
    {
        if (model.getTACount() == 0)
        {
            view.displayMessage("No TAs are on duty.");
            return;
        }

        String taName = readTAChoice(false);

        if (taName == null)
        {
            exit();
            return;
        }

        try
        {
            int moved = model.removeTA(taName);

            view.displayMessage(taName + " is now off duty. " + moved
                + (moved == 1 ? " waiting student was" : " waiting students were")
                + " moved to other lines.");

            showWaitingList();
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            view.displayMessage("Unable to remove TA: " + e.getMessage());
        }
    }


    /**
     * Stops the application.
     */
    public void exit()
    {
        running = false;
    }
}
