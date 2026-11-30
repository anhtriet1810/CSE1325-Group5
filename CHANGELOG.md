# Changelog

Room Supply Distribution System — CSE 1325, Group 5.
Entries are listed from oldest to newest.

---

## Oct 11, 2026

**Nghia Nguyen Phuoc Huu** — Backend implementation (committed Oct 15–17)

- Started the backend system from the Part 1 design.
- Built `Item`: name, quantity and description with getters and setters, `equals()` and `toString()`.
- Built `Room`: room number, name, type, person capacity, item capacity, x/y location and a list of items.
  - Adding an item checks the room's item capacity and merges items with the same name (ignoring case).
  - Items can be removed whole or by name and quantity.
  - `getCurrentItemCount()` totals the units stored.
- Built `Map`: name, width and height (each between 10 and 1000) and the list of rooms.
- Built `RoomManager`:
  - Add a room (rejects duplicate room numbers and positions outside the map).
  - Remove a room.
  - Edit a room (item capacity cannot go below the units stored).
  - Move a quantity of an item from one room to another (checks the destination's capacity first).
- Added the `AccessLevel` enum (STUDENT, FACULTY, ADMIN) and a `User` class (name, email, password, access level and a password check).
- Added `Main.java` with a console demo: creates a map with two rooms, adds 15 chairs to the lab and moves 5 of them to storage.
- Updated `README.md` to follow the Part 1 proposal.

---

## Oct 29, 2026

- Changed the logic for the `equals()` method in `Item.java` to now take another `Item` instead of a generic `Object`.

---

## Nov 12, 2026

- Added comments to many of the class files.
- Changed a lot of exception throwing in `Item.java` and `ItemManager.java` to instead print to `System.err` and set default values, since there are no try/catch blocks in the rest of the back end.
- Commented out the import `javax.swing.border.TitledBorder` in `MapGUI.java` since it is not used.
- Merged the `Item.java` file from the GUI code into the back end.
- Reorganized a lot of the file structure and turned most of the code into a package.
- In many of the frontend files, changed the role-related `String` into an `AccessLevel` from `AccessLevel.java`.

---

## Nov 17, 2026

**Relish Karki** — Software Integration (America/Chicago)

- **Option B:** keep the GUI as the source of truth (`RoomView`, `MapGUI`, `MapFileIO`, `UserInterface`, `User`); backend helpers stay for UML / debug.
- `Main.java`: the default path only launches `UserInterface.UserInterfaceAppears()`; the optional `--demo` flag runs the old console RoomManager/ItemManager smoke demo.
- Fixed `ItemManager.addItem`: on a name match (case-insensitive) quantities are merged; previously `editItem` was called with the same values and never added the quantity.
- `Room.removeItem(String, int)` now matches item names case-insensitively (aligned with `RoomView` / `MapGUI`).
- Added `ModelBridge` with `RoomView` ↔ `Room` conversion helpers and a thin `moveItem` wrapper over `RoomManager` (`MapGUI` unchanged).
- Item name validation: backend `Item.setName` still defaults empty/null/too-long names to `"Unnamed"` (Angel, Nov 12). `MapGUI` validates before constructing `Item`, so GUI paths are unaffected. Documented; no throw change that would break `MapGUI`.

---

## Nov 26, 2026

**Sandesh Dhakal** — Debugging and testing session

- Fixed login errors and a map that opened blank.
- Renamed the "Export" button to "Save Map".
- Added a "Request Supplies" button to the main menu. It only showed a confirmation message (replaced with the real feature on Nov 29).
- Added the first backend test suites, `TestAll.java` and `TestFileIO.java`, and the sample maps `building-map.txt` and `building-map1.txt`.

---

## Nov 29, 2026

**Nghia Nguyen Phuoc Huu** — Integration, supply requests and testing

### Build

- Stopped tracking compiled `.class` files and added `.gitignore` (`*.class`, `out/`, `build/`, `.DS_Store`).

### Item and ItemManager

- `Item`: invalid values now throw `IllegalArgumentException` with a message instead of being silently replaced (reverses the Nov 12 change).
  - Names are trimmed.
  - Limits: 60 characters for names, 0 to 1,000,000 for quantity, 200 characters for descriptions.
  - A blank description still becomes "No description".
- `Item`: `equals(Object)` and `hashCode()` replace `equals(Item)` (reverses the Oct 29 change). The `equals(Item)` overload was not used by `ArrayList.contains` / `indexOf`, so items could not be found in lists.
- `ItemManager`: deleting an item that is not in the list, and renaming an item to a name another item already uses, now throw an error instead of being ignored. `getItems()` returns a read-only list.

### Room, Map and RoomManager

- `Room` rewritten to hold all single-room rules:
  - Name of 1–40 characters, number 0–99,999, item and person capacity 0–1,000,000.
  - Item capacity cannot drop below the units stored.
  - The room always stays inside the map.
  - Items are kept in an `ItemManager`.
  - The unused `type` field was removed.
- `Map` rewritten as the fixed 720×500 map area with up to 16 rooms. Only `RoomManager` can add or remove rooms (package-private methods).
- `RoomManager` rewritten to hold the rules that involve several rooms:
  - Unique room numbers and the 16-room limit.
  - Automatic placement in a free spot and a suggested next room number.
  - Moving items between rooms (the target is filled first, so a full room changes nothing).

### GUI connected to the backend

- Removed `ModelBridge` (it was never called) and `RoomView`.
- `MapGUI` and `MapFileIO` now use `RoomManager`, `Map` and `Room` directly, so every GUI button calls the logic classes (reverses the Nov 17 "Option B" plan).

### Supply requests

- Supply requests are now a real feature: new `SupplyRequest` class and `RequestStatus` enum (PENDING, FULFILLED, DENIED).
  - Any role can request supplies for a selected room on the map.
  - Faculty and Admin can fulfill a request (the stock is moved in from another room) or deny it.
  - Requests follow a renumbered room, and removing a room denies its pending requests.
  - The old main-menu stub was removed.
- `MapFileIO`: map files are now version 3 and also store supply requests. Version 1 and 2 files still load. Broken files are rejected with the line number.

### Accounts

- Added `AccountManager`: account creation and login rules moved out of `UserInterface`, which now only collects input and shows the result.

### Tests and wording

- Rewrote `TestAll.java` (139 checks) and `TestFileIO.java` (38 checks) for the current classes. `TestFileIO` now writes to a temporary folder instead of a fixed `/tmp` path.
- Removed the "Prototype" wording from the login and main menu screens.
