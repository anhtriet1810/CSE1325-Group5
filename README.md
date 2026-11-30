# Room Supply Distribution System

CSE 1325 — Final Project Part 2

> Search for **TO FILL IN** to find what the team still has to write.

---

## 1. Project Title and Team Information

- **Project:** Room Supply Distribution System
- **Group:** 5
- **Course:** CSE 1325, Section 003
- **Submitted:** December 1, 2026

| Team member | Student ID |
|---|---|
| Relish Karki | 1002317706 |
| Anh Triet Phung | 1002212256 |
| Angel Ocegueda | 1002270969 |
| Nghia Phuoc Huu Nguyen | 1002303700 |
| Sandesh Dhakal | 1002296037 |
| Ayaan Azmi | 1002287159 |
| Ana Perez | 1002133084 |
| LaTarryn Atkins | 1001727083 |

**TO FILL IN:** confirm the list matches the current group in Canvas.

---

## 2. Project Overview

A Java Swing application for tracking supplies across the rooms of a building. Users draw a map of rooms, record each room's items and quantities, move stock between rooms, and request supplies for a room. Maps are saved to and loaded from files.

- **Problem:** a room may have space for everyone but not enough supplies, and without a record people waste trips checking other rooms.
- **Users:** people who manage a building's inventory (Faculty, Admin) and people who use its rooms (Students).
- **Why it is useful:** shows where every supply is and how many, prevents overfilling a room, and records who requested what and whether it was delivered.

**Access levels:** Students can view maps and request supplies. Faculty and Admin can also create and edit maps, manage items, and fulfill or deny requests.

**Java / OOP concepts:** classes with single responsibilities; encapsulation (private fields, read-only lists, package-private mutators); constructors with validation; enums (`AccessLevel`, `RequestStatus`); inheritance (`JFrame`, `JPanel`); polymorphism (`paintComponent`, `equals`, `hashCode`); interfaces with lambdas (`RoomAction`, `ItemAction`); composition (`Map` → `Room` → `ItemManager` → `Item`); collections; event handling; exceptions for input validation; file I/O.

---

## 3. Key Features and Core Functions

FR-1 to FR-9 keep their Part 1 numbers. FR-6 (Log In) and FR-10 to FR-15 cover functions added or split out during implementation; see Section 11.D.

| Req. | Core function | Java class / method | GUI access | Tests |
|---|---|---|---|---|
| FR-1 | Add Room | `RoomManager.addRoom()` | Add Room | TC-08–11, 35 |
| FR-2 | Remove Room | `RoomManager.removeRoom()` | Remove Room | TC-34 |
| FR-3 | Create Account | `AccountManager.createAccount()` | Login screen → Create Account | TC-01–04 |
| FR-4 | Create Item | `Room.addItem()` | New Item | TC-14–17 |
| FR-5 | Delete Item | `Room.removeItem()` | Delete Item | TC-20 |
| FR-6 | Log In (role-based access) | `AccountManager.login()` | Login screen → Login | TC-05–07, 26, 39 |
| FR-7 | Save Map | `MapFileIO.save()` | Save Map | TC-25, 37 |
| FR-8 | Load Map | `MapFileIO.load()` | Load Map / Open Different Map | TC-26, 36, 38 |
| FR-9 | Move Item | `RoomManager.moveItem()` | Move Item | TC-21–22 |
| FR-10 | Edit Room | `RoomManager.editRoom()` | Edit Room | TC-13, 23 |
| FR-11 | Edit Item | `Room.replaceItem()` | Edit Item | TC-18–19 |
| FR-12 | View Room Details | `Map.roomAt()`, `Room.getItems()` | Click a room | TC-12 |
| FR-13 | Reposition Room | `Room.moveTo()` | Drag a room | TC-24 |
| FR-14 | Request Supplies | `RoomManager.submitRequest()` | Request Supplies | TC-27–28 |
| FR-15 | View / Fulfill / Deny Requests | `RoomManager.fulfillRequest()`, `denyRequest()` | View Requests → Fulfill / Deny | TC-29–33 |

**Main rules:** room numbers are unique; a map holds at most 16 rooms; a room's items can never exceed its item capacity; moving or fulfilling fills the target room first, so a full room leaves both rooms unchanged; invalid input shows an error message and changes nothing.

---

## 4. Software Requirements

- **JDK:** 11 or newer (tested with OpenJDK 21.0.13)
- **GUI:** Java Swing (included in the JDK)
- **External libraries:** none
- **IDE:** **TO FILL IN** (any Java IDE works)
- **OS:** any system with a JDK

---

## 5. Getting Started

1. Extract `Group5_Part2.zip`. The project is in `SourceCode/`:
   ```
   SourceCode/
   ├── Main.java              ← main class
   ├── TestAll.java, TestFileIO.java
   ├── supplydistribution/    ← application classes
   └── Saved Maps/            ← sample maps
   ```
2. Check the JDK: `java -version`.
3. Open a terminal **in `SourceCode/`** and run:
   ```
   javac -d out Main.java supplydistribution/*.java
   java -cp out Main
   ```
   In an IDE: open the `SourceCode` folder, set the working directory to it, and run `Main.java`.
4. The **Room Supply Distribution System** login window opens. Click **Create Account** first: accounts are not saved between runs.

> Run from `SourceCode/`, otherwise the sample maps in `Saved Maps/` will not be found.

**Automated tests:**
```
javac -d out Main.java TestAll.java TestFileIO.java supplydistribution/*.java
java -cp out TestAll
java -cp out TestFileIO
```

---

## 6. How to Use the Software

**Accounts**
- **Create Account:** enter a username, a password (4+ characters) twice and an account type → OK.
- **Login:** enter the username, account type and password → Login. The main menu opens.

**Main menu:** **Create Map** (Faculty/Admin), **Load Map** (Students open it view-only), **Logout**.

**Rooms** (Faculty/Admin)
- **Add Room:** enter the name, number (a free one is suggested) and capacities → Confirm Room Creation. The room appears in the next free spot.
- **View:** click a room; its details and inventory appear on the right.
- **Edit Room:** select the room → Edit Room → Save Changes.
- **Move on the map:** drag the room.
- **Remove Room:** select the room → Remove Room → Yes.

**Items** (Faculty/Admin; select a room first)
- **New Item:** name, quantity, description → Confirm. A matching name is merged.
- **Edit Item / Delete Item:** select the item in the Inventory list first.
- **Move Item:** choose the destination room and amount → OK.

**Supply requests**
- **Request Supplies** (anyone): select the room → enter item, quantity, reason → Submit Request → **Save Map**.
- **View Requests:** lists every request and its status.
- **Fulfill** (Faculty/Admin): select a pending request → Fulfill → choose a room that has the stock → OK.
- **Deny** (Faculty/Admin): select it → Deny → Yes.

**Files:** **Save Map** writes a `.txt` file to `Saved Maps/`. **Open Different Map** loads another one. **Close Map** with unsaved changes offers Save Map, Don't Save (writes `autosave.txt`) or Cancel.

---

## 7. Final UML Diagram

See **`Group5_FinalUML.pdf`**.

| Class | Responsibility |
|---|---|
| `Main` | Starts the GUI |
| `UserInterface` | Login screen, Create Account form, main menu |
| `MapGUI` (+ `MapCanvas`) | Map screen: toolbar, side panel, dialogs; draws rooms and handles dragging |
| `AccountManager` | Stores accounts; sign-up and login rules |
| `RoomManager` | Rules across rooms: unique numbers, room limit, placement, moving items, supply requests |
| `Map` | Up to 16 rooms and the supply requests |
| `Room` | One room: details, position, capacity rules |
| `ItemManager`, `Item` | A room's items; one item |
| `SupplyRequest` | One request and its status |
| `User` | One account |
| `AccessLevel`, `RequestStatus` | Enums |
| `MapFileIO` | Saves and loads map files |

**Relationships:** `UserInterface` has an `AccountManager` (which holds the `User`s) and opens a `MapGUI`. `MapGUI` uses a `RoomManager`, which manages a `Map`. A `Map` is composed of `Room`s and `SupplyRequest`s; each `Room` has an `ItemManager` holding its `Item`s.

**How they work together:** the GUI only collects input and shows results. Each button calls one method on a manager or model class, which checks the rules and either makes the change or throws an exception whose message the GUI shows.

---

## 8. Testing Checklist

**TO FILL IN:** Actual Result, PASS/FAIL, tester and date for each test.

Tests were run in order from a fresh start of the program.

| Test / Req. | Action / Input | Expected Result | Actual / Status | Tester / Date |
|---|---|---|---|---|
| TC-01 / FR-3 | Create Account: alice, pass1, pass1, ADMIN | "Account created. Please log in." | Account is created successfully. The login screen has 'alice' for name and ADMIN role — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-02 / FR-3 | Create Account: bob, abc, abc | "Password must be at least 4 characters." | Warning confirmed: "Password must be at least 4 characters". The username is kept and the password boxes are cleared — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-03 / FR-3 | Create Account: bob, pass1, pass2 | "The passwords do not match." | Warning confirmed: "The password do not match" with nothing is created further. — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-04 / FR-3 | Create Account: alice again | "That username is already taken." | Warning confirmed: "That username is already taken." and nothing is created further. The original username is not affected — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-05 / FR-6 | Login: nobody / pass1 | "Account not found. Please create an account first." | Warning confirmed: "Account not found. Please create an account first" — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-06 / FR-6 | Login: alice / ADMIN / wrong | "Incorrect password or account type." | Warning confirmed: "Incorrect password or account type" with the password box being cleared — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-07 / FR-6 | Login: alice / ADMIN / pass1 | Main menu: "Welcome, alice!" | Logging in successfully with every buttons enabled — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-08 / FR-1 | Create Map → Add Room: Main Storage, 101, 200, 5 | Room appears; "Rooms: 1/16" | Room created successfully with expected information — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-09 / FR-1 | Add Room: Science Lab, 102, 50, 30 | Second room appears; "Rooms: 2/16" | Room created successfully with expected information — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-10 / FR-1 | Add Room with a blank name | "Room name cannot be empty." | Warning confirmed: "Room name cannot be empty" with the form still opens — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-11 / FR-1 | Add Room with number 101 | Room number 101 is already used by "Main Storage". | Warning confirmed with the expected format — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-12 / FR-12 | Click Main Storage, then empty space | Details shown; then "No room selected." | The information box works as expected — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-13 / FR-10 | Edit Science Lab → Chemistry Lab, person cap 25 | New name and capacity shown | Changing information is successful — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-14 / FR-4 | New Item in Main Storage: Beaker, 100 | "Beaker - 100" | The information is shown as expected — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-15 / FR-4 | New Item: beaker, 20 | Merged: "Beaker - 120" | The name is different but it still merges successfully — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-16 / FR-4 | New Item: Chair, 90 | "Not enough capacity in room 101 (80 units free, 90 needed)." | Warning confirmed: The expected response is show with the correct numbers — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-17 / FR-4 | New Item with a blank name | "Name cannot be null or empty." | Warning confirmed: "Name cannot be null of empty" — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-18 / FR-11 | Edit Beaker → 150 | "Beaker - 150" | Changes are done succesfully — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-19 / FR-11 | Edit Beaker → 250 | "That quantity exceeds this room's item capacity." | Warning confirmed: "That quantity exceeds this room's item capacity" with nothing changes further — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-20 / FR-5 | Add Old Stool 5, then Delete Item | Old Stool removed | The changes is completed with the deletion of the old item — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-21 / FR-9 | Move Beaker → Chemistry Lab, 20 | Storage 130, Lab 20 | The transfer is completed successfully with expected results — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-22 / FR-9 | Move Beaker → Chemistry Lab, 40 | "Not enough capacity in room 102 (30 units free, 40 needed)." | Warning confirmed with the expected format — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-23 / FR-10 | Edit Chemistry Lab → item cap 10 | "Item capacity cannot be less than the 20 units already stored in this room." | Not run yet | — |
| TC-24 / FR-13 | Drag a room, then past the edge | Room moves and stops at the border | Not run yet | — |
| TC-25 / FR-7 | Save Map → tc-map.txt | "Map saved successfully." | Not run yet | — |
| TC-26 / FR-6 | Log in as STUDENT stu → Load tc-map.txt | View only; edit buttons disabled; cannot drag | Not run yet | — |
| TC-27 / FR-14 | As stu: Request Supplies with a blank item | "Item name cannot be empty." | Not run yet | — |
| TC-28 / FR-14 | As stu: Chemistry Lab → Chair, 4 → Submit; Save Map | "Request #1 submitted."; "Pending requests: 1" | Not run yet | — |
| TC-29 / FR-15 | As stu: View Requests | #1 PENDING listed; only Close button | Not run yet | — |
| TC-30 / FR-15 | As alice: load map → Fulfill #1 | No other room has 4 "Chair". | Not run yet | — |
| TC-31 / FR-15 | Add Chair 30 to Main Storage → Fulfill #1 | #1 FULFILLED; Lab Chair 4; Storage Chair 26 | Not run yet | — |
| TC-32 / FR-15 | Fulfill #1 again | "Request #1 is already fulfilled." | Not run yet | — |
| TC-33 / FR-15 | Request Projector 1 → Deny → Yes | #2 DENIED | Not run yet | — |
| TC-34 / FR-2 | Add Temp Room 103 → Remove Room → Yes | Room removed; "Rooms: 2/16" | Not run yet | — |
| TC-35 / FR-1 | Add Room with 16 rooms on the map | "The map is full (16 rooms maximum). Remove a room first." | Not run yet | — |
| TC-36 / FR-8 | Open Different Map → a non-map text file | "The selected file is not a valid map." | Not run yet | — |
| TC-37 / FR-7 | Close Map with unsaved changes → Cancel, then Don't Save | Cancel keeps the map; Don't Save writes autosave.txt | Not run yet | — |
| TC-38 / Integration | Admin builds and saves → Student requests → Admin fulfills → save, close, reload | All rooms, items, positions and request statuses match | Not run yet | — |
| TC-39 / FR-6 | Close Map → Logout | Empty login screen | Not run yet | — |
| TC-40 / Automated | Run `TestAll` and `TestFileIO` | 139 and 38 passed, 0 failed | All automated passed — **PASS** | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |

**Automated tests:** `TestAll` (139 checks: every model and manager class, valid and invalid input, one end-to-end workflow) and `TestFileIO` (38 checks: save/load, old file versions, 13 kinds of broken file).

**Retests:** BUG-01 → TestAll Item; BUG-02 → TC-17; BUG-03 → TestAll ItemManager; BUG-04 → TC-08–24; BUG-05 → TC-27–33; BUG-06, BUG-07 → TC-40; BUG-08 → TC-05–08.

**Summary (current progress):** 23 of 40 tests run, all PASS (TC-01 – TC-22 manual, TC-40 automated: 177 of 177 checks). TC-23 – TC-39 not run yet. No failures so far.

**TO FILL IN:** update this summary once TC-23 – TC-39 are run.

---

## 9. Known Issues or Limitations

- Accounts are stored in memory only and are lost when the program closes.
- Anyone can sign up as Admin; the access level is not verified.
- The map is a fixed 720×500 with at most 16 rooms, all the same size.
- Rooms can be dragged on top of each other.
- Requests are saved in the map file, so a Student must click Save Map after requesting.
- A request is fulfilled from one room only, never split or partly fulfilled.
- "Don't Save" always overwrites the same `autosave.txt`.
- There is no search across rooms.

---

## 10. Future Enhancements

- Save accounts to a file with hashed passwords, and have an Admin approve Faculty/Admin accounts.
- Search items across all rooms and warn when stock runs low.
- Prevent overlapping rooms; allow different room sizes and larger maps.
- Fulfill a request from several rooms or in part.
- Export inventory and request history as CSV reports.

---

## 11. Team Credits and Development Record

### A. Contributions

**TO FILL IN:** each member's assigned responsibilities and the specific work they actually did.

| Member | Assigned responsibilities | Actual contributions |
|---|---|---|
| Relish Karki | | |
| Anh Triet Phung | | |
| Angel Ocegueda | | |
| Nghia Phuoc Huu Nguyen | | |
| Sandesh Dhakal | | |
| Ayaan Azmi | | |
| Ana Perez | | |
| LaTarryn Atkins | | |

### B. Implementation Progress

| Date | Work completed | Decisions / integration |
|---|---|---|
| Oct 11–17 | Backend model: `Item`, `Room`, `Map`, `RoomManager`, `AccessLevel`, `User` | Followed the Part 1 UML |
| Oct 27 | GUI: login, map screen, saving | GUI built separately with its own `RoomView` |
| Nov 12 | GUI and backend merged into the `supplydistribution` package | Roles changed from strings to `AccessLevel` |
| Nov 17 | `Main` launches the GUI; `ModelBridge` added | GUI's `RoomView` kept as the source of truth |
| Nov 26 | Testing session: login and blank-map fixes, first test suites | |
| Nov 29 | GUI connected to the backend; supply requests; `AccountManager`; tests rewritten | One set of rules in the logic classes |
| Nov 30 | Manual testing, UML, README | |

### C. Bug and Problem Log

**TO FILL IN:** how each bug was found and what the team learned.

| Bug | Cause | Fix / Verification |
|---|---|---|
| BUG-01: items not found in lists | `equals(Item)` overload; `ArrayList` calls `equals(Object)` | Overrode `equals(Object)` and `hashCode()`; TestAll |
| BUG-02: invalid item input saved silently | Setters replaced bad values with defaults | Throw an exception and show the message; TC-17 |
| BUG-03: deleting a missing item or renaming to a taken name was ignored | No checks in `ItemManager` | Added checks with messages; TestAll |
| BUG-04: GUI did not use the backend | GUI had its own `RoomView` and rules; `ModelBridge` never called | GUI now calls `RoomManager`/`Room`; removed `RoomView`, `ModelBridge`; TC-08–24 |
| BUG-05: Request Supplies only showed a message | Feature not implemented | Added `SupplyRequest`, saved with the map; TC-27–33 |
| BUG-06: tests did not compile; fixed `/tmp` path | Tests used old classes | Rewrote tests; temporary folder; TC-40 |
| BUG-07: `.class` files committed to git | Builds without `-d out` | Removed; added `.gitignore`; clean build |
| BUG-08: login errors and blank map | **TO FILL IN** | Fixed Nov 26; TC-05–08 |

### D. Design Changes from Part 1

| Original | Final | Why / Effect |
|---|---|---|
| GUI used `RoomView` + `ModelBridge` | GUI uses `Room`, `Map`, `RoomManager` directly | Removed a duplicate set of rules; every action goes through the logic classes |
| `Room` had a `type` | Removed | Never used by the GUI |
| `Map` had a name and custom size | Fixed 720×500, max 16 rooms | Matches the drawn map; rooms always fit |
| Room rules inside `MapGUI` | Moved to `RoomManager` | Separates GUI and logic; rules are testable |
| Invalid values replaced with defaults | Exceptions with messages | Users see why input was rejected |
| Request Supplies was a menu message | `SupplyRequest` + `RequestStatus`, made on the map screen | Requests are stored, saved, fulfilled, denied |
| Map file version 2 | Version 3 adds requests; old versions still load | Requests saved with the map |
| `User` had email and `String` password; accounts checked in the GUI | `User` has username, role, `char[]` password; new `AccountManager` | Separates GUI and logic; passwords can be wiped from memory |
| Part 1 FR-3 "bring up a room's Item Manager" and FR-6 "remove it from view" | No separate window: clicking a room shows its details and inventory in the side panel (FR-12); clicking empty space deselects it. FR-3 is now Create Account and FR-6 is Log In | The side panel shows the inventory without opening and closing a window |
| Part 1 FR-7 "Export Map" | Renamed **Save Map** (same function) | Clearer button name |
| Part 1 FR-1 to FR-9 only | Added FR-10 Edit Room, FR-11 Edit Item, FR-12 View Room Details, FR-13 Reposition Room, FR-14 Request Supplies, FR-15 View / Fulfill / Deny Requests | Functions needed for a complete application; each has its own tests |

These changes are shown in the final UML.

---

## 12. References

- Oracle, *Java SE 21 API Specification*: https://docs.oracle.com/en/java/javase/21/docs/api/
- Oracle, *The Java Tutorials — Creating a GUI With Swing*: https://docs.oracle.com/javase/tutorial/uiswing/
- CSE 1325 Final Project Guidelines and the Cat Manager README example.
- **TO FILL IN:** any other resources the team used, including AI tools if the course policy asks for disclosure.
