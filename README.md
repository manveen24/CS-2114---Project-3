# Project 3 — Office Hours Queue

**CS 2114 · Deliverable 5 — Final Build & Lightning Demo**

## Overview

Office Hours Queue is a Java console application that manages office hours with one or more TAs. Each TA has a separate waiting line. Students join with their name, student ID, help topic, and help category, and choose a TA or the shortest line. TAs can view the lines, call the next student, cancel a request, arrive or leave during the session, and adjust the help categories and their priority.

Student IDs must be unique among active waiting requests across all lines. The application validates request details before adding a student to a line.

## Features and Changes From the Specification

The original specification served every student in first-in, first-out (FIFO) order. We added category-based priority so time-sensitive requests and quick questions could be addressed sooner. Students at the same priority level are still served in arrival order, and aging keeps regular requests from waiting indefinitely.

| Feature | Behavior |
| --- | --- |
| MVP | Join the line, view the waiting list, call the next student, and cancel a waiting request. |
| D4 change feature — Estimated wait times | Display an estimated wait for each student based on the current service order. |
| Stretch goal — Category-based priority | Serve priority requests before regular requests and preserve FIFO order within each priority level. |
| Aging | At most three priority requests are served in a row while a regular request is waiting. The oldest regular request is then served next. |
| Change since D4 — Multiple TAs | Each TA has a separate waiting line. Students join a chosen TA's line or the shortest line. A TA whose line is empty calls the next student from the busiest line. When a TA leaves, their waiting students move to the shortest remaining lines and keep their priority. Calling the next student ends the TA's previous session. |
| TA-adjustable categories | TAs can change which categories are priority, add new categories, and remove unused ones. When priority settings change, every waiting line is re-sorted to match. |

An earlier prototype let the TA manually promote a waiting student. We switched to student-selected help categories so priority follows a consistent rule instead of a TA's judgment about an individual student. TAs control the rule itself: which categories are priority. The session starts with these default categories:

| Help category | Default priority level |
| --- | --- |
| Due today / exam prep | Priority |
| Quick question (under 5 minutes) | Priority |
| Debugging help | Regular |
| Concept help | Regular |

A category cannot be removed while students in it are waiting, and the last category cannot be removed. Category changes last for the current session.

Priority requests appear with a `[PRIORITY]` label in the waiting list. Estimated waits are based on each student's position in their TA's line and can vary with the actual length of help sessions.

## Project Structure

The application follows Model–View–Controller (MVC).

| Class | Responsibility |
| --- | --- |
| `OfficeHoursApp` | Creates the Model, View, and Controller and starts the application. |
| `OfficeHoursController` | Routes console actions to the Model and passes updated results to the View. |
| `OfficeHoursView` | Handles console input and displays menus, queue information, estimated waits, and messages. |
| `OfficeHoursModel` | Manages the TAs on duty, assigns students to lines, keeps IDs unique across lines, stores the session's categories and priority settings, and calculates estimated waits. |
| `TeachingAssistant` | Stores a TA's name, their waiting line, and the student they are currently helping. |
| `WaitingLine` | Stores one TA's line as two `LinkedQueue` instances and applies the priority and aging service rule. |
| `HelpRequest` | Stores a validated, immutable student help request and its priority. |
| `HelpCategory` | Represents a help category by its label and provides the four default categories. |
| `LinkedQueue<T>` | Implements a generic FIFO queue using private linked nodes. |

Each TA's `WaitingLine` uses two `LinkedQueue` instances, one for priority requests and one for regular requests. Its `callNext()` serves the priority queue first unless the aging limit has been reached. `getServiceOrder()` applies the same rule without changing the line, so the displayed order and estimated waits always match the order students will be called. The Model keeps a list of `TeachingAssistant` objects and remembers each waiting student's category and arrival order, so it can re-sort the lines when priority settings change.

The Controller coordinates actions between the View and the Model. After a queue action, it retrieves updated information from the Model and passes it to the View for display. This lets us test service order and estimated waits directly in the Model without running the console.

## Compile and Run

### Build in Eclipse

1. Clone or download this repository.
2. In Eclipse, select **File → Import → General → Existing Projects into Workspace** and choose the project folder.
3. Make sure the project uses the JDK configured for CS 2114.
4. If JUnit 5 is missing, right-click the project and select **Build Path → Add Libraries → JUnit → JUnit 5**. Add any course libraries referenced by the project’s build path.
5. Select **Project → Build Project**. If **Build Automatically** is enabled, Eclipse builds the project when files change.

### Run the Application

1. In the Package Explorer, right-click `OfficeHoursApp.java`.
2. Select **Run As → Java Application**.
3. Follow the menu in the Eclipse Console:
   1. Join waiting line
   2. View waiting line
   3. Call next student
   4. Cancel request
   5. TA arrives (add a TA)
   6. TA leaves
   7. Manage categories
   8. Exit
4. When joining, select a help category. With two or more TAs on duty, also choose a TA or **Shortest line**. The session starts with one TA, `TA 1`. The waiting display shows each TA's line, who they are helping, the service order, and estimated waits.

### Run the Tests

1. Right-click the project or its test package in Eclipse.
2. Select **Run As → JUnit Test**.
3. Review the results in the JUnit panel. To run a single test class, right-click its file and select **Run As → JUnit Test**.

## What the Tests Cover

| Area | Behavior checked |
| --- | --- |
| Request validation | Valid inputs are accepted and normalized. Invalid fields and duplicate active IDs are rejected. |
| Priority and FIFO | Priority requests are called first. Requests at the same priority level preserve arrival order. |
| Aging | `WaitingLineTest` checks that a regular request is served after three priority requests in a row, that the displayed service order always matches the calling order, and that removal keeps the remaining order. |
| Multiple TAs | `OfficeHoursModelTest` checks joining a chosen TA or the shortest line, unique IDs across lines, calling from the busiest line when a TA's line is empty, current-student tracking, TAs leaving, and sessions with no TAs. |
| Category management | Tests check adding and removing categories, rejecting duplicates and categories in use, changing priority settings, and re-sorting every waiting line in arrival order. |
| Estimated waits | `OfficeHoursModelTest` and `EstimatedWaitTest` check estimates against service order in each TA's line, changes after queue actions, and behavior when the line is empty. |
| Queue operations | Interleaved enqueue and dequeue operations preserve FIFO order. The queue can accept a new request after the last entry is removed. |
| Console input | Invalid menu, help-category, TA, and yes/no choices are asked again so the user can continue. Tests also cover end-of-input behavior at each prompt. |

## Lightning Demo

1. Run `OfficeHoursApp` and add two regular requests. Display their arrival order and estimated waits.
2. Add a request with the **Due today / exam prep** category. Show how its priority changes the service order and estimated waits.
3. Try joining with a student ID already in the line. Show the error message and confirm that the waiting list stays the same.
4. Add a second TA with option 5. Have each TA call a student, showing two TAs helping separate students at the same time. Display the remaining lines and cancel a waiting request.
5. Use option 7 to make **Debugging help** a priority category. Show that the waiting lines re-sort immediately.
6. Run the JUnit suite and point out the tests for priority order, aging, multiple TAs, and estimated waits.

## Team Attribution

| Class or test file | Team member | Contribution |
| --- | --- | --- |
| `HelpRequest.java` | Manveen Sidhu | Drafted and revised the immutable request class and its input validation. |
| `HelpRequestTest.java` | Manveen Sidhu | Drafted and revised tests for valid and invalid request data. |
| `OfficeHoursApp.java` | Manveen Sidhu | Drafted and revised the application entry point that sets up MVC. |
| `HelpCategory.java` | Luke Stabler | Integrated and tested the help category class and default categories. |
| `HelpCategoryTest.java` | Luke Stabler | Reviewed and ran tests for category labels, equality, and defaults. |
| `LinkedQueue.java` | Luke Stabler | Integrated and tested the linked FIFO queue and its private node implementation. |
| `LinkedQueueTest.java` | Luke Stabler | Reviewed and ran tests for queue operations. |
| `OfficeHoursModel.java` | Luke Stabler | Integrated and tested the Model's TA management, line assignment, category settings, and wait-estimate logic. |
| `OfficeHoursModelTest.java` | Luke Stabler | Reviewed and ran tests for service order, multiple TAs, category settings, and estimated waits. |
| `WaitingLine.java` | Luke Stabler | Integrated and tested the per-TA line with priority and aging. |
| `WaitingLineTest.java` | Luke Stabler | Reviewed and ran tests for priority order and aging. |
| `TeachingAssistant.java` | Luke Stabler | Integrated and tested the TA class. |
| `EstimatedWaitTest.java` | [Team member] | [Contribution] |
| `OfficeHoursView.java` | Shrey Agarwal; Luke Stabler | Shrey worked on the console interface with ChatGPT assistance. Luke integrated the TA, category, and priority displays. |
| `OfficeHoursViewTest.java` | Shrey Agarwal; Luke Stabler | Shrey worked on tests for the console interface with ChatGPT assistance. Luke integrated tests for the new displays. |
| `OfficeHoursController.java` | Jacob Dial; Luke Stabler | Jacob drafted and revised menu routing and coordination between the Model and View. Luke integrated the TA, category, and priority actions. |
| `OfficeHoursControllerTest.java` | Jacob Dial; Luke Stabler | Jacob drafted and revised tests for Controller actions and input handling. Luke integrated tests for the new actions. |

## GenAI Use

Through D4, we used ChatGPT to help draft and review the MVC specification, evaluate proposed prototype changes, and suggest normal and invalid-input test cases. We also used it for parts of `HelpRequest`, its tests, and README wording. One question we asked was whether `HelpRequest` needed edits for estimated waits. In our design, the Model calculates the estimate from the current service order.

Since D4, we used ChatGPT to revise this README, draft and restyle our slides, and revise an individual reflection.
