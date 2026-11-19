# Use Case UC-07: Register a Return

* **Primary Actor:** Librarian
* **Secondary Actors:** Mail server
* **Scope:** Library system
* **Level:** User goal
* **Preconditions:** The member is physically present at the desk with at least one borrowed book copy. The copy is currently recorded as "loaned" in the system.
* **Postconditions (Success):** The loan is closed, the copy status is updated (either "available" or "on hold"), and any late-return penalties or reservation notifications are triggered.

## Main Success Scenario
1. The member hands a returned book copy to the librarian.
2. The librarian scans the copy's barcode.
3. The system retrieves the active loan record and verifies the return date against the due date.
4. The system closes the loan and marks the copy as available.
5. The librarian places the copy on the return cart.
*(Steps 1–5 repeat for each copy returned by the member.)*

## Extensions (Alternative Flows)
* **3a. The copy is returned after the due date (late return):**
  1. Extension point **late return** is triggered: the system executes **Suspend the member**.
  2. Flow resumes at step 4.
* **4a. The book title has an active reservation from another member:**
  1. The system marks the copy status as "reserved / on hold" instead of "available".
  2. The system triggers the **Mail server** to send a pickup notification to the member who placed the reservation.
  3. The librarian sets the copy aside on the reservation shelf.