# Project 3 — Office Hours Queue

**CS 2114 · Deliverable 5 — Final Build & Lightning Demo**

## Overview

Office Hours Queue is a Java console application that manages the waiting line for a single TA. Students join with their name, student ID, help topic, and help category. The TA can view the line, call the next student, or cancel a request.

Student IDs must be unique among active requests. Once a student’s request is called or canceled, that student can join again. The program validates requests before adding them to the queue.

## What Changed From the Specification

The original specification served every student in first-in, first-out (FIFO) order. The final build uses category-based priority so time-sensitive requests and quick questions can be addressed sooner. Requests at the same priority level are still served in arrival order.

| Feature | Final behavior |
| --- | --- |
| MVP | Join the line, display the waiting list, call the next student, and cancel a request. |
| D4 change feature — Estimated wait times | Display an estimated wait for each student based on the current service order and an assumed help-session duration. Recalculate estimates as students join, are called, or cancel. |
| Implemented stretch goal — Priority queue | Serve priority requests before regular requests while preserving FIFO order within each priority level. |
| Multiple-TA support | Planned during development. The final build supports one TA per session. |

An earlier prototype let the TA manually promote a student. We switched to student-selected help categories so priority follows a consistent rule at the time a student joins. `HelpCategory` defines the rules:

| Help category | Priority level |
| --- | --- |
| Due today / exam prep | Priority |
| Quick question | Priority |
| Debugging help | Regular |
| Concept help | Regular |

Priority requests appear with a `[PRIORITY]` label in the waiting list. Wait times are estimates and vary with the actual length of each help session.

## Project Structure

The application follows Model–View–Controller (MVC).

| Class | Responsibility |
| --- | --- |
| `OfficeHoursApp` | Creates the Model, View, and Controller and starts the application. |
| `OfficeHoursController` | Routes console actions to the Model and passes updated results to the View. |
| `OfficeHoursView` | Handles console input and displays menus, the waiting line, priorities, estimated waits, and messages. |
| `OfficeHoursModel` | Enforces queue rules, manages priority and regular requests, and calculates estimated waits. |
| `HelpRequest` | Stores a validated, immutable student help request and its priority. |
| `HelpCategory` | Defines the available help categories and their priority levels. |
| `LinkedQueue<T>` | Implements the generic FIFO queue using private linked nodes. |

The Model uses two `LinkedQueue` instances, one for priority requests and one for regular requests. `callNext()` checks the priority queue first. The wait estimate for each student follows that same service order.

The Controller passes updated waiting information from the Model to the View after a queue action. The View formats and displays the information. This lets us test service order and wait estimates directly in the Model without running the console.

## Compile and Run

### Build in Eclipse

1. Clone or download this repository.
2. In Eclipse, go to **File → Import → General → Existing Projects into Workspace** and select the project folder.
3. Make sure the project uses the JDK configured for CS 2114.
4. If JUnit 5 is missing, right-click the project and select **Build Path → Add Libraries → JUnit → JUnit 5**. Add any course libraries referenced by the project’s build path.
5. Select **Project → Build Project**. If **Build Automatically** is enabled, Eclipse builds the project as files change.

### Run the Application

1. In the Package Explorer, right-click `OfficeHoursApp.java`.
2. Select **Run As → Java Application**.
3. Use the Eclipse Console to join the line, view requests, call the next student, or cancel a request. When joining, select a help category from the menu.

### Run the Tests

1. Right-click the project or its test package.
2. Select **Run As → JUnit Test**.
3. Review the JUnit results. To run one test class, right-click its file and select **Run As → JUnit Test**.

## What the Tests Cover

| Area | Behavior checked |
| --- | --- |
| Request validation | Valid inputs are accepted and normalized. Invalid request fields and duplicate active IDs are rejected. |
| Priority and FIFO | Priority requests are called first. Requests at the same priority level preserve arrival order. |
| Estimated waits | `OfficeHoursModelTest` checks estimates against service order and checks how they change after joins, calls, and cancellations. The tests also cover an empty line. |
| Queue operations | Interleaved enqueue and dequeue operations preserve FIFO order. Removing the last entry leaves the queue ready to accept a new request. |
| Console input | Invalid menu or help-category choices are handled so the user can continue. Tests also cover end-of-input behavior. |

## Lightning Demo

1. Run `OfficeHoursApp` and add two regular requests. Display their arrival order and estimated waits.
2. Add a request with the **Due today / exam prep** category. Show that it moves ahead of the regular requests and that their estimated waits update.
3. Try joining again with an ID already in the line. Show the error message and display the queue again.
4. Call the next student, cancel one waiting request, and show the refreshed line.
5. Run the JUnit suite and point out the Model tests for priority order and estimated waits.

## Team Attribution

| Class or test file | Team member | Contribution |
| --- | --- | --- |
| `HelpRequest.java` | Manveen Sidhu | Drafted and revised the immutable request class and its input validation. |
| `HelpRequestTest.java` | Manveen Sidhu | Drafted and revised tests for valid and invalid request data. |
| `OfficeHoursApp.java` | Manveen Sidhu | Drafted and revised the application entry point that sets up MVC. |
| `HelpCategory.java` | Luke Stabler | Drafted and revised the help categories and their priority rules. |
| `HelpCategoryTest.java` | Luke Stabler | Drafted and revised tests for the category priority rules. |
| `LinkedQueue.java` | Luke Stabler | Drafted and revised the linked FIFO queue and its private node implementation. |
| `OfficeHoursModel.java` | Luke Stabler | Drafted and revised the Model’s queue operations, priority service order, and wait-estimate logic. |
| `OfficeHoursModelTest.java` | Luke Stabler | Drafted and revised tests for queue behavior, priority ordering, and estimated waits. |
| `OfficeHoursView.java` | Shrey Agarwal | Worked on the console interface with ChatGPT assistance. |
| `OfficeHoursViewTest.java` | Shrey Agarwal | Worked on tests for the console interface with ChatGPT assistance. |
| `OfficeHoursController.java` | Jacob Dial | Drafted and revised the Controller’s menu routing and coordination between the Model and View. |
| `OfficeHoursControllerTest.java` | Jacob Dial | Drafted and revised tests for Controller actions and input handling. |

## GenAI Use

Through D4, we used ChatGPT to draft and review parts of the MVC specification, think through changes to the prototype, and suggest normal and invalid-input test cases. 

Since D4, we used ChatGPT to revise this README, draft and restyle the presentation slides, prepare speaker notes and the live-demo outline, and help revise an individual reflection.
