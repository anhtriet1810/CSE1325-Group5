# Room Supply Distribution and Equipment Storage

A Java Swing application that lets you create and manage maps, add and remove rooms from the maps, add, remove and transfer items in rooms, and request supplies for a room.

## Table of Contents

1. Project Title and Team Information
2. Project Overview
3. Key Features and Core Functions
4. Software Requirements
5. Getting Started
6. How to Use the Software
7. Final UML Diagram
8. Testing Checklist
9. Known Limitations and Unresolved Issues
10. Future Enhancements
11. Development Record
12. References

---

## 1. Project Title and Team Information

- **Project title:** Room Supply Distribution and Equipment Storage
- **Course:** CSE 1325 — Object-Oriented Programming, Section 003
- **Group number:** 5
- **Date submitted:** **December 1, 2026**
- **Required submission date:** December 1, 2026

| Team member            | Student ID | Status   |
| ---------------------- | ---------- | -------- |
| Angel Ocegueda         | 1002270969 | Active   |
| Anh Triet Phung        | 1002212256 | Active   |
| Sandesh Dhakal         | 1002296037 | Active   |
| Nghia Phuoc Huu Nguyen | 1002303700 | Active   |
| LaTarryn Atkins        | 1001727083 | Active   |
| Relish Karki           | 1002317706 | Active   |
| Ayaan Azmi             | 1002287159 | Inactive |
| Ana Perez              | 1002133084 | Active   |

---

## 2. Project Overview

**What it does.** Users draw a map of a building's rooms, record each room's items and quantities, move stock between rooms, and request supplies for a room. Maps are saved to and loaded from files.

- **Problem:** a room may have space for everyone but not enough supplies, and without a record people waste trips checking other rooms.
- **Users:** people who manage a building's inventory (Faculty, Admin) and people who use its rooms (Students).
- **Why it is useful:** shows where every supply is and how many, prevents overfilling a room, and records who requested what and whether it was delivered.

**Access levels:** Students can view maps and request supplies. Faculty and Admin can also create and edit maps, manage items, and fulfill or deny requests.

**Java / OOP concepts:** classes with single responsibilities; encapsulation (private fields, read-only lists, package-private mutators); constructors with validation; enums (`AccessLevel`, `RequestStatus`); inheritance (`JFrame`, `JPanel`); polymorphism (`paintComponent`, `equals`, `hashCode`); interfaces with lambdas (`RoomAction`, `ItemAction`); composition (`Map` → `Room` → `ItemManager` → `Item`); collections; event handling; exceptions for input validation; file I/O.

---

## 3. Key Features and Core Functions

FR-1 to FR-9 keep their Part 1 numbers. FR-6 (Log In) and FR-10 to FR-15 cover functions added or split out during implementation; see Section 11.D.

| Requirement | Core function                  | Java class / method                             | GUI access                     | Test cases             |
| ----------- | ------------------------------ | ----------------------------------------------- | ------------------------------ | ---------------------- |
| FR-1        | Add Room                       | `RoomManager.addRoom()`                         | Add Room                       | TC-08–11, TC-35        |
| FR-2        | Remove Room                    | `RoomManager.removeRoom()`                      | Remove Room                    | TC-34                  |
| FR-3        | Create Account                 | `AccountManager.createAccount()`                | Create Account                 | TC-01–04               |
| FR-4        | Create Item                    | `Room.addItem()`                                | New Item                       | TC-14–17               |
| FR-5        | Delete Item                    | `Room.removeItem()`                             | Delete Item                    | TC-20                  |
| FR-6        | Log In (role-based access)     | `AccountManager.login()`                        | Login                          | TC-05–07, TC-26, TC-39 |
| FR-7        | Save Map (was "Export Map")    | `MapFileIO.save()`                              | Save Map                       | TC-25, TC-37           |
| FR-8        | Load Map                       | `MapFileIO.load()`                              | Load Map / Open Different Map  | TC-26, TC-36, TC-38    |
| FR-9        | Move Item                      | `RoomManager.moveItem()`                        | Move Item                      | TC-21–22               |
| FR-10       | Edit Room                      | `RoomManager.editRoom()`                        | Edit Room                      | TC-13, TC-23           |
| FR-11       | Edit Item                      | `Room.replaceItem()`                            | Edit Item                      | TC-18–19               |
| FR-12       | View Room Details              | `Map.roomAt()`, `Room.getItems()`               | Click a room                   | TC-12                  |
| FR-13       | Reposition Room                | `Room.moveTo()`                                 | Drag a room                    | TC-24                  |
| FR-14       | Request Supplies               | `RoomManager.submitRequest()`                   | Request Supplies               | TC-27–28               |
| FR-15       | View / Fulfill / Deny Requests | `RoomManager.fulfillRequest()`, `denyRequest()` | View Requests → Fulfill / Deny | TC-29–33               |

**Main rules:** room numbers are unique; a map holds at most 16 rooms; a room's items can never exceed its item capacity; moving or fulfilling fills the target room first, so a full room leaves both rooms unchanged; invalid input shows an error message and changes nothing.

---

## 4. Software Requirements

- **Java:** JDK 11 or newer. Developed and tested with OpenJDK 21.0.12 (Windows 11) and OpenJDK 21.0.13 (macOS).
- **GUI framework:** Java Swing (included in the JDK)
- **IDE used:** Visual Studio Code (the October prototype was also tested in Eclipse)
- **External libraries:** none; only the project's own `supplydistribution` package
- **Build tools / special configuration:** none
- **Operating systems:** Windows 11 and macOS (any system with a JDK works)

---

## 5. Getting Started

1. **Extract** `Group5_Part2.zip`. The Java project is the `SourceCode` folder (the project's root folder, `CSE1325-Group5` in the repository).
2. **Check the files.** The root folder must contain `Main.java`, the folder `supplydistribution`, and the folder `Saved Maps` (sample maps). `supplydistribution` must contain:
   `AccessLevel.java`, `AccountManager.java`, `Item.java`, `ItemManager.java`, `Map.java`, `MapFileIO.java`, `MapGUI.java`, `RequestStatus.java`, `Room.java`, `RoomManager.java`, `SupplyRequest.java`, `User.java`, `UserInterface.java`
3. **Check the JDK** in a terminal (Windows: Command Prompt or PowerShell): `java -version` should show 11 or newer.
4. **Compile.** Open a terminal in the root folder and run:
   ```
   javac -d compiled Main.java supplydistribution/*.java
   ```
   This creates a folder called `compiled` holding the `.class` files.
5. **Run**, staying in the root folder:
   ```
   java -cp compiled Main
   ```
   The main application class is **`Main`** (`Main.java`).
6. **What appears:** a login window titled **Room Supply Distribution System**. Accounts are kept only while the program is running, so click **Create Account** first (see Section 6).

> **Run from the root folder, not from inside `compiled`.** The program looks for the `Saved Maps` folder in the folder it is started from; started anywhere else, the sample maps will not appear in the Load Map dialog.

**In Visual Studio Code:** open the root folder (File → Open Folder), install the _Extension Pack for Java_ if asked, open `Main.java` and click **Run**. VS Code runs it from the root folder.

**Automated tests** (optional), from the root folder:

```
javac -d compiled Main.java TestAll.java TestFileIO.java supplydistribution/*.java
java -cp compiled TestAll
java -cp compiled TestFileIO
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

**Major classes and responsibilities**

| Class                          | Responsibility                                                                           |
| ------------------------------ | ---------------------------------------------------------------------------------------- |
| `Main`                         | Starts the GUI                                                                           |
| `UserInterface`                | Login screen, Create Account form, main menu                                             |
| `MapGUI` (+ `MapCanvas`)       | Map screen: toolbar, side panel, dialogs; draws rooms and handles dragging               |
| `AccountManager`               | Stores accounts; sign-up and login rules                                                 |
| `RoomManager`                  | Rules across rooms: unique numbers, room limit, placement, moving items, supply requests |
| `Map`                          | Up to 16 rooms and the supply requests                                                   |
| `Room`                         | One room: details, position, capacity rules                                              |
| `ItemManager`, `Item`          | A room's items; one item                                                                 |
| `SupplyRequest`                | One request and its status                                                               |
| `User`                         | One account                                                                              |
| `AccessLevel`, `RequestStatus` | Enums                                                                                    |
| `MapFileIO`                    | Saves and loads map files                                                                |

**Relationships between the classes:** `UserInterface` has an `AccountManager` (which holds the `User`s) and opens a `MapGUI`. `MapGUI` uses a `RoomManager`, which manages a `Map`. A `Map` is composed of `Room`s and `SupplyRequest`s; each `Room` has an `ItemManager` holding its `Item`s.

**How the classes work together:** the GUI only collects input and shows results. Each button calls one method on a manager or model class, which checks the rules and either makes the change or throws an exception whose message the GUI shows.

---

## 8. Testing Checklist

Testing was done in two rounds.

### Round 1 — GUI prototype (Ana Perez, October 27–28, 2026)

**Version:** GUI files.zip prototype (Group5GUITesting). **Environment:** macOS, Eclipse, JavaSE-21.
These tests were originally numbered TC-01 – TC-15; they are listed here as **PT-01 – PT-15** so their IDs do not clash with Round 2. The FR numbers are the Part 1 numbers in use at the time.

| Test / Req.                            | Action / Input                                                                                             | Expected Result                                                   | Actual Result / Status                                                                            |
| -------------------------------------- | ---------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| PT-01 / FR-1                           | As Admin, click Add Room. Enter Lab, room 101, item capacity 20, person capacity 25. Confirm Room Creation | Lab Room 101 appears on the map; room count increases from 1 to 2 | Lab Room 101 appeared with items 0/20; room count showed 2/16 — **PASS**                          |
| PT-02 / FR-2                           | Select Lab room 101, click Remove Room, confirm Yes                                                        | Lab disappears; Storage remains; room count becomes 1/16          | Lab disappeared; Storage remained at 5/500; room count showed 1/16 — **PASS**                     |
| PT-03 / FR-3 (Part 1)                  | Select Lab Room 101 and click New Item                                                                     | Item form opens with item name, quantity and description fields   | The form opened with item name, quantity and description fields — **PASS**                        |
| PT-04 / FR-4                           | In Lab 101, enter Rolling Chair, quantity 15, description Office Chairs. Confirm                           | Item appears in Lab's inventory with quantity 15                  | "Rolling Chair - 15" appeared; Lab showed 15/20 units — **PASS**                                  |
| PT-05 / FR-5                           | Select Lab 101, select Rolling Chair - 10, click Delete Item, confirm Yes                                  | Item disappears; Lab shows 0/20; Storage unchanged                | Inventory emptied; Lab showed 0/20 and Storage stayed 5/500 — **PASS**                            |
| PT-06 / FR-6 (Part 1)                  | Confirm the valid item creation form                                                                       | Item creation form closes                                         | The form closed and returned to the map — **PASS**                                                |
| PT-07 / FR-7                           | Click Export Map; save as AnaTestMap.txt in Saved Maps                                                     | Map file is saved                                                 | Success message appeared; saved file could be loaded — **PASS**                                   |
| PT-08 / FR-8                           | Close Map, click Load Map, open AnaTestMap.txt                                                             | Both rooms return with saved quantities                           | Storage showed 5/500; Lab showed 10/20; room count 2/16 — **PASS**                                |
| PT-09 / FR-9                           | Select Rolling Chair in Lab 101. Click Move Item, choose Storage 100, enter 5, OK                          | Lab keeps 10 chairs; Storage receives 5                           | Lab showed 10/20 and Storage showed 5/500 — **PASS**                                              |
| PT-10 / FR-1                           | Leave room name blank; room 101, item capacity 20, person capacity 25; confirm                             | Error appears; no room is added                                   | "Room name cannot be empty" appeared; room count stayed 1/16 — **PASS**                           |
| PT-11 / FR-1                           | Add Test Room with number 100, item capacity 20, person capacity 25. Confirm                               | Duplicate number error; no room added                             | "Room number 100 is already used by Storage" appeared; count stayed 1/16 — **PASS**               |
| PT-12 / FR-4                           | Leave item name blank, quantity 1, description "Test"; Confirm                                             | Error appears; no item is added                                   | "Item name cannot be empty" appeared; inventory stayed at 5 Rolling Chairs — **PASS**             |
| PT-13 / FR-4                           | In Storage (5 items, capacity 500), add "Test Item" quantity 496, description "capacity test". Confirm     | Capacity error; item not added; inventory stays at 5              | "Not enough capacity in room 100 (495 units free, 496 needed)." appeared; stayed 5/500 — **PASS** |
| PT-14 / FR-8                           | Open Different Map; select InvalidMap.txt containing "This is not a valid map"                             | Invalid file is rejected with an error                            | "The selected file is not a valid map. Missing or unknown map header" appeared — **PASS**         |
| PT-15 / FR-1, 4, 9, 7, 8 (integration) | Create Lab 101; add 15 Rolling Chairs; move 5 to Storage 100; export to AnaTestMap.txt; close and reload   | Both rooms and inventories restored: Lab 10 chairs, Storage 5     | Reloaded map showed both rooms, 10 chairs in Lab and 5 in Storage — **PASS**                      |
| BE-01 / FR-9                           | Run `Main` in group5Testing to move 5 items from Lab (15 items) to empty Storage                           | Lab before 15; Lab after 10; Storage after 5                      | Console displayed 15, 10 and 5 — **PASS**                                                         |

**Round 1 summary:** Ana Perez ran 15 GUI prototype tests and 1 backend test on October 27–28, 2026. All 16 passed. The GUI and backend were tested separately, so the final integrated application was retested in Round 2.

### Round 2 — Final integrated application (November 29, 2026)

Tests were run in order from a fresh start of the program; later tests use data from earlier ones.

| Test / Req.         | Action / Input                                                                   | Expected Result                                                               | Actual Result / Status                                                                                                                                                                                               | Tester / Date                         |
| ------------------- | -------------------------------------------------------------------------------- | ----------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------- |
| TC-01 / FR-3        | Create Account: alice, pass1, pass1, ADMIN                                       | "Account created. Please log in."                                             | Account is created successfully. The login screen has 'alice' for name and ADMIN role — **PASS**                                                                                                                     | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-02 / FR-3        | Create Account: bob, abc, abc                                                    | "Password must be at least 4 characters."                                     | Warning confirmed: "Password must be at least 4 characters". The username is kept and the password boxes are cleared — **PASS**                                                                                      | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-03 / FR-3        | Create Account: bob, pass1, pass2                                                | "The passwords do not match."                                                 | Warning confirmed: "The password do not match" with nothing is created further. — **PASS**                                                                                                                           | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-04 / FR-3        | Create Account: alice again                                                      | "That username is already taken."                                             | Warning confirmed: "That username is already taken." and nothing is created further. The original username is not affected — **PASS**                                                                                | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-05 / FR-6        | Login: nobody / pass1                                                            | "Account not found. Please create an account first."                          | Warning confirmed: "Account not found. Please create an account first" — **PASS**                                                                                                                                    | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-06 / FR-6        | Login: alice / ADMIN / wrong                                                     | "Incorrect password or account type."                                         | Warning confirmed: "Incorrect password or account type" with the password box being cleared — **PASS**                                                                                                               | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-07 / FR-6        | Login: alice / ADMIN / pass1                                                     | Main menu: "Welcome, alice!"                                                  | Logging in successfully with every buttons enabled — **PASS**                                                                                                                                                        | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-08 / FR-1        | Create Map → Add Room: Main Storage, 101, 200, 5                                 | Room appears; "Rooms: 1/16"                                                   | Room created successfully with expected information — **PASS**                                                                                                                                                       | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-09 / FR-1        | Add Room: Science Lab, 102, 50, 30                                               | Second room appears; "Rooms: 2/16"                                            | Room created successfully with expected information — **PASS**                                                                                                                                                       | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-10 / FR-1        | Add Room with a blank name                                                       | "Room name cannot be empty."                                                  | Warning confirmed: "Room name cannot be empty" with the form still opens — **PASS**                                                                                                                                  | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-11 / FR-1        | Add Room with number 101                                                         | Room number 101 is already used by "Main Storage".                            | Warning confirmed with the expected format — **PASS**                                                                                                                                                                | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-12 / FR-12       | Click Main Storage, then empty space                                             | Details shown; then "No room selected."                                       | The information box works as expected — **PASS**                                                                                                                                                                     | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-13 / FR-10       | Edit Science Lab → Chemistry Lab, person cap 25                                  | New name and capacity shown                                                   | Changing information is successful — **PASS**                                                                                                                                                                        | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-14 / FR-4        | New Item in Main Storage: Beaker, 100                                            | "Beaker - 100"                                                                | The information is shown as expected — **PASS**                                                                                                                                                                      | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-15 / FR-4        | New Item: beaker, 20                                                             | Merged: "Beaker - 120"                                                        | The name is different but it still merges successfully — **PASS**                                                                                                                                                    | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-16 / FR-4        | New Item: Chair, 90                                                              | "Not enough capacity in room 101 (80 units free, 90 needed)."                 | Warning confirmed: The expected response is show with the correct numbers — **PASS**                                                                                                                                 | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-17 / FR-4        | New Item with a blank name                                                       | "Name cannot be null or empty."                                               | Warning confirmed: "Name cannot be null of empty" — **PASS**                                                                                                                                                         | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-18 / FR-11       | Edit Beaker → 150                                                                | "Beaker - 150"                                                                | Changes are done succesfully — **PASS**                                                                                                                                                                              | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-19 / FR-11       | Edit Beaker → 250                                                                | "That quantity exceeds this room's item capacity."                            | Warning confirmed: "That quantity exceeds this room's item capacity" with nothing changes further — **PASS**                                                                                                         | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-20 / FR-5        | Add Old Stool 5, then Delete Item                                                | Old Stool removed                                                             | The changes is completed with the deletion of the old item — **PASS**                                                                                                                                                | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-21 / FR-9        | Move Beaker → Chemistry Lab, 20                                                  | Storage 130, Lab 20                                                           | The transfer is completed successfully with expected results — **PASS**                                                                                                                                              | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-22 / FR-9        | Move Beaker → Chemistry Lab, 40                                                  | "Not enough capacity in room 102 (30 units free, 40 needed)."                 | Warning confirmed with the expected format — **PASS**                                                                                                                                                                | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |
| TC-23 / FR-10       | Edit Chemistry Lab → item cap 10                                                 | "Item capacity cannot be less than the 20 units already stored in this room." | An error appeared when I tried to lower the item capacity to 10. Chemistry Lab stilled showed 20/50 after edit was canceled. — **PASS**                                                                              | Ana Perez / Nov 30, 2026              |
| TC-24 / FR-13       | Drag a room, then past the edge                                                  | Room moves and stops at the border                                            | Chemistry Lab moved when dragged and stopped at the right border. Showed " Unsaved changes" — **PASS**                                                                                                               | Ana Perez / Nov 30, 2026              |
| TC-25 / FR-7        | Save Map → tc-map.txt                                                            | "Map saved successfully."                                                     | The map saved as tc-map.txt . The message " Map saved successfully" message appeared, and " Unsaved Changes" disappeared from the status bar. — **PASS**                                                             | Ana Perez / Nov 30, 2026              |
| TC-26 / FR-6        | Log in as STUDENT stu → Load tc-map.txt                                          | View only; edit buttons disabled; cannot drag                                 | The student account loaded tc-map.txt in view only mode. Create map and the item/room editing buttons were disabled. Attempting to drag Chemistry Lab did not move it. — **PASS**                                    | Ana Perez / Nov 30, 2026              |
| TC-27 / FR-14       | As stu: Request Supplies with a blank item                                       | "Item name cannot be empty."                                                  | Submitting a blank item name showed " item name cannot be empty." The form stayed open and no request was created. — **PASS**                                                                                        | Ana Perez / Nov 30, 2026              |
| TC-28 / FR-14       | As stu: Chemistry Lab → Chair, 4 → Submit; Save Map                              | "Request #1 submitted."; "Pending requests: 1"                                | Request #1 for 4 chairs was submitted. The status bar showed 1 pending request, and the map saved. — **PASS**                                                                                                        | Ana Perez / Nov 30, 2026              |
| TC-29 / FR-15       | As stu: View Requests                                                            | #1 PENDING listed; only Close button                                          | Reques # 1 showed as PENDING for 4 chairs in room 102. The student account only showed a close button. — **PASS**                                                                                                    | Ana Perez / Nov 30, 2026              |
| TC-30 / FR-15       | As alice: load map → Fulfill #1                                                  | No other room has 4 "Chair".                                                  | The app reported that no other room had 4 chairs and prompted me to add stock or deny the request. Request #1 stayed PENDING. — **PASS**                                                                             | Ana Perez / Nov 30, 2026              |
| TC-31 / FR-15       | Add Chair 30 to Main Storage → Fulfill #1                                        | #1 FULFILLED; Lab Chair 4; Storage Chair 26                                   | Request #1 was fulfilled. Chemistry Lab received 4 Chairs, Main Storage had 26 Chairs left, and pending requests dropeed to 0 — **PASS**                                                                             | Ana Perez / Nov 30, 2026              |
| TC-32 / FR-15       | Fulfill #1 again                                                                 | "Request #1 is already fulfilled."                                            | The app showed "Request #1 is already fulfilled" when I tried to fulfill it again. No additional chairs moved. — **PASS**                                                                                            | Ana Perez / Nov 30, 2026              |
| TC-33 / FR-15       | Request Projector 1 → Deny → Yes                                                 | #2 DENIED                                                                     | Request #2 showed DENIED. Main Storage stayed at 156/200 and Chemistry Lab stayed at 24/50. — **PASS**                                                                                                               | Ana Perez / Nov 30, 2026              |
| TC-34 / FR-2        | Add Temp Room 103 → Remove Room → Yes                                            | Room removed; "Rooms: 2/16"                                                   | Temp Room 103 disappeared after I confirmed removal. The Status bar returned to "Rooms: 2/16 " — **PASS**                                                                                                            | Ana Perez / Nov 30, 2026              |
| TC-35 / FR-1        | Add Room with 16 rooms on the map                                                | "The map is full (16 rooms maximum). Remove a room first."                    | The app displayed " The map is full( 16 rooms maximum). Remove a room first." The room count stayed at 16/16. — **PASS**                                                                                             | Ana Perez / Nov 30, 2026              |
| TC-36 / FR-8        | Open Different Map → a non-map text file                                         | "The selected file is not a valid map."                                       | The app rejected notes.txt and displayed " Missing or unknown map header." The current map stayed open. — **PASS**                                                                                                   | Ana Perez / Nov 30, 2026              |
| TC-37 / FR-7        | Close Map with unsaved changes → Cancel, then Don't Save                         | Cancel keeps the map; Don't Save writes autosave.txt                          | Cancel kept the map open. CHoosing Don't save created SavedMaps/autosave.txt and returned me to the main menu. — **PASS**                                                                                            | Ana Perez / Nov 30, 2026              |
| TC-38 / Integration | Admin builds and saves → Student requests → Admin fulfills → save, close, reload | All rooms, items, positions and request statuses match                        | Reloaded tc-map.tct restored both rooms in the saved position. Main Storage had 130 beakers and 26 chairs. Chemistry Lab had 20 beakers and 4 chairs. Request #1 was FULFILLED and Request #2 was DENIED. — **PASS** | Ana Perez / Nov 30, 2026              |
| TC-39 / FR-6        | Close Map → Logout                                                               | Empty login screen                                                            | Logout returned me to the login screen with both fields empty. — **PASS**                                                                                                                                            | Ana Perez / Nov 30, 2026              |
| TC-40 / Automated   | Run `TestAll` and `TestFileIO`                                                   | 139 and 38 passed, 0 failed                                                   | All automated passed — **PASS**                                                                                                                                                                                      | Nghia Nguyen Phuoc Huu / Nov 29, 2026 |

**Automated tests:** `TestAll` (139 checks: every model and manager class, valid and invalid input, one end-to-end workflow) and `TestFileIO` (38 checks: save/load, old file versions, 13 kinds of broken file).

**Retests of corrected bugs:** BUG-01 → TestAll Item; BUG-02 → TC-17; BUG-03 → TestAll ItemManager; BUG-04 → TC-08–24; BUG-05 → TC-27–33; BUG-06, BUG-07 → TC-40; BUG-08 → TC-05–08; BUG-09 → TestAll Item (quantity 0 rejected) and loading a map file with quantity 0 (rejected: "Line 3: Quantity cannot be negative or zero."); BUG-10 → closing the window with unsaved changes (prompt appears; Cancel keeps the window open).

**Round 2 summary:** all 40 tests PASS — TC-01 – TC-22 by Nghia Nguyen Phuoc Huu (Nov 29), TC-23 – TC-39 by Ana Perez (Nov 30), TC-40 automated (177 of 177 checks). No failures and no unresolved issues.

---

## 9. Known Limitations and Unresolved Issues

- Accounts are stored in memory only and are lost when the program closes.
- Anyone can sign up as Admin; the access level is not verified.
- The map is a fixed 720×500 with at most 16 rooms, all the same size.
- Rooms can be dragged on top of each other.
- Requests are saved in the map file, so a Student must click Save Map after requesting.
- A request is fulfilled from one room only, never split or partly fulfilled.
- "Don't Save" always overwrites the same `autosave.txt`.
- There is no search across rooms.
- The program must be started from the project's root folder to find the `Saved Maps` folder.

---

## 10. Future Enhancements

- Save accounts to a file with hashed passwords, and have an Admin approve Faculty/Admin accounts.
- Search items across all rooms and warn when stock runs low.
- Prevent overlapping rooms; allow different room sizes and larger maps.
- Fulfill a request from several rooms or in part.
- Export inventory and request history as CSV reports.

---

## 11. Development Record

### A. Team Members and Contributions

| Team member            | Assigned responsibilities                       | Actual contributions                                                                                                                                                                                                                                                              |
| ---------------------- | ----------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Angel Ocegueda         | Requirements, documentation, README, submission | Requirements, UML diagram, README; merged the GUI into the backend as the `supplydistribution` package; comments and changelog (Nov 12)                                                                                                                                           |
| Anh Triet Phung        | UML diagram                                     | Created the repository; created initial UML diagram design; kept the UML diagram updated throughout the project                                                                                                                                                                   |
| Sandesh Dhakal         | Debugging                                       | Fixed login errors and the blank map, renamed Export to Save Map, added the first test suites and sample maps; GUI code review: identified 4 bugs by static analysis, fixed 3, added Request Supplies feature to main menu for all roles (Nov 26)
| Nghia Phuoc Huu Nguyen | Backend; final integration and testing          | Built the original backend (Oct 11–17); integrated the GUI with the backend, reviewed the code, fixed validation in `Item` and `RoomManager`, updated the test suites, set up `.gitignore`; ran Round 2 tests and the automated suites; FR mapping, changelog and README (Nov 29) |
| LaTarryn Atkins        | GUI development                                 | GUI code, backend code                                                                                                                                                                                                                                                            |
| Relish Karki           | Integration of components                       | First integration (Nov 17): `Main` launches the GUI, `ModelBridge`, `ItemManager.addItem` merge fix                                                                                                                                                                               |
| Ayaan Azmi             | **ABSENT**                                      | **ABSENT**                                                                                                                                                                                                                                                                        |
| Ana Perez              | Testing and checklist                           | Ran the 15 GUI prototype tests and the backend transfer test (Round 1, Oct 27–28); ran Round 2 tests TC-23 – TC-39 (Nov 30)                                                                                                                                                       |

### B. Implementation Progress

| Stage / Date          | Work completed                                                                   | Decisions / integration                                               |
| --------------------- | -------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
| Backend / Oct 11–17   | Backend model: `Item`, `Room`, `Map`, `RoomManager`, `AccessLevel`, `User`       | Followed the Part 1 UML                                               |
| GUI / Oct 27          | GUI: login, map screen, saving                                                   | GUI built separately with its own `RoomView`                          |
| Testing / Oct 27–28   | 15 GUI prototype tests and a separate backend transfer test; all passed          | GUI and backend tested separately; the integrated app needs retesting |
| Merge / Nov 12        | GUI and backend merged into the `supplydistribution` package                     | Roles changed from strings to `AccessLevel`                           |
| Integration / Nov 17  | `Main` launches the GUI; `ModelBridge` added                                     | GUI's `RoomView` kept as the source of truth                          |
| Debugging / Nov 26    | GUI code review: 4 bugs identified, 3 fixed; Request Supplies added to main menu for all roles; testNdebug branch created and pushed                    |                                                                       |Bugs found by static analysis; fixes in `UserInterface.java` and `MapGUI.java` 
| Integration / Nov 29  | GUI connected to the backend; supply requests; `AccountManager`; tests rewritten | One set of rules in the logic classes                                 |
| Testing / Nov 29 - 30 | Round 2 testing of the final application, UML, README                            |                                                                       |


### C. Bugs and Technical Problems

<<<<<<< HEAD
**TO FILL IN:** how each bug was found and what the team learned.

| Issue ID / Problem                                                      | Cause                                                            | Solution / Verification                                                          |
| ----------------------------------------------------------------------- | ---------------------------------------------------------------- | -------------------------------------------------------------------------------- |
| BUG-01: items not found in lists                                        | `equals(Item)` overload; `ArrayList` calls `equals(Object)`      | Overrode `equals(Object)` and `hashCode()`; TestAll                              |
| BUG-02: invalid item input saved silently                               | Setters replaced bad values with defaults                        | Throw an exception and show the message; TC-17                                   |
| BUG-03: deleting a missing item or renaming to a taken name was ignored | No checks in `ItemManager`                                       | Added checks with messages; TestAll                                              |
| BUG-04: GUI did not use the backend                                     | GUI had its own `RoomView` and rules; `ModelBridge` never called | GUI now calls `RoomManager`/`Room`; removed `RoomView`, `ModelBridge`; TC-08–24  |
| BUG-05: Request Supplies only showed a message                          | Feature not implemented                                          | Added `SupplyRequest`, saved with the map; TC-27–33                              |
| BUG-06: tests did not compile; fixed `/tmp` path                        | Tests used old classes                                           | Rewrote tests; temporary folder; TC-40                                           |
| BUG-07: `.class` files committed to git                                 | Builds without `-d`                                              | Removed; added `.gitignore`; clean build                                         |
| BUG-08: login errors and blank map                                      | Vague error on login showed same message whether account missing or password wrong; new map auto-created a Storage room | Fixed Dec 1 (Sandesh): login now says "Account not found" vs "Incorrect password"; new map starts blank;                                         | Fixed Nov 26; TC-05–08                                                           |
=======
| Issue ID / Problem                                                                | Cause                                                             | Solution / Verification                                                                 |
| --------------------------------------------------------------------------------- | ----------------------------------------------------------------- | --------------------------------------------------------------------------------------- |
| BUG-01: items not found in lists                                                  | `equals(Item)` overload; `ArrayList` calls `equals(Object)`       | Overrode `equals(Object)` and `hashCode()`; TestAll                                     |
| BUG-02: invalid item input saved silently                                         | Setters replaced bad values with defaults                         | Throw an exception and show the message; TC-17                                          |
| BUG-03: deleting a missing item or renaming to a taken name was ignored           | No checks in `ItemManager`                                        | Added checks with messages; TestAll                                                     |
| BUG-04: GUI did not use the backend                                               | GUI had its own `RoomView` and rules; `ModelBridge` never called  | GUI now calls `RoomManager`/`Room`; removed `RoomView`, `ModelBridge`; TC-08–24         |
| BUG-05: Request Supplies only showed a message                                    | Feature not implemented                                           | Added `SupplyRequest`, saved with the map; TC-27–33                                     |
| BUG-06: tests did not compile; fixed `/tmp` path                                  | Tests used old classes                                            | Rewrote tests; temporary folder; TC-40                                                  |
| BUG-07: `.class` files committed to git                                           | Builds without `-d`                                               | Removed; added `.gitignore`; clean build                                                |
| BUG-08: login errors and blank map                                                | **TO FILL IN** (Sandesh)                                          | Fixed Nov 26; TC-05–08                                                                  |
>>>>>>> 17d43f0 (docs: update on the REAME file on the absent student)
| BUG-09: an item with quantity 0 (from a map file) crashed Edit Item and Move Item | `Item` allowed quantity 0, but the GUI quantity fields start at 1 | `Item` now rejects quantity 0, so such a file is rejected with its line number; TestAll |
| BUG-10: window close skipped the unsaved-changes warning                          | `EXIT_ON_CLOSE` bypassed the map's close handler                  | Window close uses the existing save/autosave/cancel prompt; build and tests pass        |

### D. Design Changes from Part 1

| Original design                                                             | Final design                                                                                                                                                                    | Reason / effect                                                               |
| --------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------- |
| GUI used `RoomView` + `ModelBridge`                                         | GUI uses `Room`, `Map`, `RoomManager` directly                                                                                                                                  | Removed a duplicate set of rules; every action goes through the logic classes |
| `Room` had a `type`                                                         | Removed                                                                                                                                                                         | Never used by the GUI                                                         |
| `Map` had a name and custom size                                            | Fixed 720×500, max 16 rooms                                                                                                                                                     | Matches the drawn map; rooms always fit                                       |
| Room rules inside `MapGUI`                                                  | Moved to `RoomManager`                                                                                                                                                          | Separates GUI and logic; rules are testable                                   |
| Invalid values replaced with defaults                                       | Exceptions with messages                                                                                                                                                        | Users see why input was rejected                                              |
| Request Supplies was a menu message                                         | `SupplyRequest` + `RequestStatus`, made on the map screen                                                                                                                       | Requests are stored, saved, fulfilled, denied                                 |
| Map file version 2                                                          | Version 3 adds requests; old versions still load                                                                                                                                | Requests saved with the map                                                   |
| `User` had email and `String` password; accounts checked in the GUI         | `User` has username, role, `char[]` password; new `AccountManager`                                                                                                              | Separates GUI and logic; passwords can be wiped from memory                   |
| Part 1 FR-3 "bring up a room's Item Manager" and FR-6 "remove it from view" | No separate window: clicking a room shows its details and inventory in the side panel (FR-12); clicking empty space deselects it. FR-3 is now Create Account and FR-6 is Log In | The side panel shows the inventory without opening and closing a window       |
| Part 1 FR-7 "Export Map"                                                    | Renamed **Save Map** (same function)                                                                                                                                            | Clearer button name                                                           |
| Part 1 FR-1 to FR-9 only                                                    | Added FR-10 Edit Room, FR-11 Edit Item, FR-12 View Room Details, FR-13 Reposition Room, FR-14 Request Supplies, FR-15 View / Fulfill / Deny Requests                            | Functions needed for a complete application; each has its own tests           |

These changes are shown in the final UML.

---

## 12. References

- Oracle, _Java SE 21 API Specification_: https://docs.oracle.com/en/java/javase/21/docs/api/
- Oracle, _The Java Tutorials — Creating a GUI With Swing_: https://docs.oracle.com/javase/tutorial/uiswing/
- CSE 1325 Final Project Guidelines and the Cat Manager README example.
