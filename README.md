# Project 3 — Office Hours Queue

**CS 2114 · Deliverable 5 — Final Build & Lightning Demo**

## Overview

Office Hours Queue is a Java console application that manages a shared waiting line for office hours. Students join with their name, student ID, help topic, and help category. TAs can view the waiting line, call the next student, or cancel a request.

Student IDs must be unique among active waiting requests. The application validates request details before adding a student to the line.

## Features and Changes From the Specification

The original specification served every student in first-in, first-out (FIFO) order. We added category-based priority so time-sensitive requests and quick questions could be addressed sooner. Students at the same priority level are still served in arrival order.

| Feature | Behavior |
| --- | --- |
| MVP | Join the line, view the waiting list, call the next student, and cancel a waiting request. |
| D4 change feature — Estimated wait times | Display an estimated wait for each student based on the current service order. |
| Stretch goal — Category-based priority | Serve priority requests before regular requests and preserve FIFO order within each priority level. |
| Change since D4 — Multiple TAs | Support multiple TAs in one office-hours session so more than one student can receive help at the same time. |

An earlier prototype let the TA manually promote a waiting student. We switched to student-selected help categories so the same priority rules apply to every request when it joins the line.

| Help category | Priority level |
| --- | --- |
| Due today / exam prep | Priority |
| Quick question | Priority |
| Debugging help | Regular |
| Concept help | Regular |

Priority requests appear with a `[PRIORITY]` label in the waiting list. Estimated waits can vary with the actual length of help sessions.

## Project Structure

The application follows Model–View–Controller (MVC).

| Class | Responsibility |
| --- | --- |
| `OfficeHoursApp` | Creates the Model, View, and Controller and starts the application. |
| `OfficeHoursController` | Routes console actions to the Model and passes updated results to the View. |
| `OfficeHoursView` | Handles console input and displays menus, queue information, estimated waits, and messages. |
| `OfficeHoursModel` | Manages service order, validates queue operations, and calculates estimated waits. |
| `HelpRequest` | Stores a validated, immutable student help request and its priority. |
| `HelpCategory` | Defines the available help categories and their priority levels. |
| `LinkedQueue<T>` | Implements a generic FIFO queue using private linked nodes. |

The Model uses two `LinkedQueue` instances, one for priority requests and one for regular requests. `callNext()` checks the priority queue first. Estimated waits follow the same service order.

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
3. Follow the menu in the Eclipse Console. When joining the line, select a help category. The waiting list shows the current service order and estimated waits.

### Run the Tests

1. Right-click the project or its test package in Eclipse.
2. Select **Run As → JUnit Test**.
3. Review the results in the JUnit panel. To run a single test class, right-click its file and select **Run As → JUnit Test**.

## What the Tests Cover

| Area | Behavior checked |
| --- | --- |
| Request validation | Valid inputs are accepted and normalized. Invalid fields and duplicate active IDs are rejected. |
| Priority and FIFO | Priority requests are called first. Requests at the same priority level preserve arrival order. |
| Estimated waits | `OfficeHoursModelTest` checks estimates against service order, changes after queue actions, and behavior when the line is empty. |
| Queue operations | Interleaved enqueue and dequeue operations preserve FIFO order. The queue can accept a new request after the last entry is removed. |
| Console input | Invalid menu and help-category choices are handled so the user can continue. Tests also cover end-of-input behavior. |

## Lightning Demo

1. Run `OfficeHoursApp` and add two regular requests. Display their arrival order and estimated waits.
2. Add a request with the **Due today / exam prep** category. Show how its priority changes the service order and estimated waits.
3. Try joining with a student ID already in the line. Show the error message and confirm that the waiting list stays the same.
4. Show two TAs helping separate students during the same session. Display the remaining waiting line and cancel a waiting request.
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
| `OfficeHoursController.java` | Jacob Dial | Drafted and revised menu routing and coordination between the Model and View. |
| `OfficeHoursControllerTest.java` | Jacob Dial | Drafted and revised tests for Controller actions and input handling. |

## GenAI Use

Through D4, we used ChatGPT to help draft and review the MVC specification, evaluate proposed prototype changes, and suggest normal and invalid-input test cases. We also used it for parts of `HelpRequest`, its tests, and README wording. One question we asked was whether `HelpRequest` needed edits for estimated waits. In our design, the Model calculates the estimate from the current service order.

Since D4, we used ChatGPT to revise this README, draft and restyle our slides, and revise an individual reflection.
