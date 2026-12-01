import supplydistribution.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Backend test suite for Group 5 - Room Supply Distribution System.
 * Tests the logic classes the GUI calls: Item, ItemManager, Room, Map,
 * RoomManager, SupplyRequest and User. Map files are tested in TestFileIO.
 *
 * Compile and run from the project folder:
 *   javac -d out Main.java TestAll.java supplydistribution/*.java
 *   java -cp out TestAll
 */
public class TestAll {

    static int passed = 0;
    static int failed = 0;

    static void check(String testName, boolean condition) {
        if (condition) {
            System.out.println("  PASS: " + testName);
            passed++;
        } else {
            System.out.println("  FAIL: " + testName);
            failed++;
        }
    }

    /** Runs the action and checks that it is rejected with a message starting with expectedStart. */
    static void expectError(String testName, Runnable action, String expectedStart) {
        try {
            action.run();
            check(testName + " (no error was thrown)", false);
        } catch (IllegalArgumentException e) {
            boolean ok = e.getMessage() != null && e.getMessage().startsWith(expectedStart);
            check(testName + (ok ? "" : " (message was: " + e.getMessage() + ")"), ok);
        }
    }

    static int quantityOf(Room room, String itemName) {
        Item item = room.findItem(itemName);
        return item == null ? 0 : item.getQuantity();
    }

    public static void main(String[] args) {
        testItem();
        testItemManager();
        testRoom();
        testRoomItems();
        testMap();
        testAddRoom();
        testEditAndRemoveRoom();
        testMoveItem();
        testSupplyRequests();
        testUser();
        testAccounts();
        testIntegration();

        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
        if (failed > 0) System.exit(1);
    }

    // ====================================================================
    static void testItem() {
        System.out.println("\n=== Item ===");
        Item chair = new Item("Chair", 10, "Office chair");
        check("getters return the constructor values",
                chair.getName().equals("Chair") && chair.getQuantity() == 10
                        && chair.getDescription().equals("Office chair"));
        check("toString includes the name", chair.toString().contains("Chair"));
        check("name is trimmed", new Item("  Pen  ", 1, "").getName().equals("Pen"));
        check("blank description becomes \"No description\"",
                new Item("Pen", 1, "   ").getDescription().equals("No description"));
        check("null description becomes \"No description\"",
                new Item("Pen", 1, null).getDescription().equals("No description"));

        expectError("null name rejected", () -> new Item(null, 5, "d"), "Name cannot be null or empty.");
        expectError("blank name rejected", () -> new Item("   ", 5, "d"), "Name cannot be null or empty.");
        expectError("name over 60 characters rejected",
                () -> new Item("A".repeat(61), 5, "d"), "Item name must be 60 characters or less.");
        expectError("zero quantity rejected", () -> new Item("Table", 0, "d"),
                "Quantity cannot be negative or zero.");
        expectError("negative quantity rejected", () -> new Item("Table", -5, "d"),
                "Quantity cannot be negative or zero.");
        expectError("quantity over MAX_QUANTITY rejected",
                () -> new Item("Table", Item.MAX_QUANTITY + 1, "d"), "Quantity cannot exceed 1000000.");
        expectError("description over 200 characters rejected",
                () -> new Item("Table", 1, "x".repeat(201)), "Description must be 200 characters or less.");
        check("name of exactly 60 characters is allowed", new Item("A".repeat(60), 1, "").getName().length() == 60);

        Item copy = chair.withQuantity(3);
        check("withQuantity returns a copy with the new quantity", copy.getQuantity() == 3);
        check("withQuantity leaves the original unchanged", chair.getQuantity() == 10);

        Item same = new Item("Chair", 10, "Office chair");
        check("equals: same values are equal", chair.equals(same));
        check("equals: different values are not equal", !chair.equals(copy));
        check("equal items have the same hashCode", chair.hashCode() == same.hashCode());
        List<Item> list = new ArrayList<>();
        list.add(chair);
        check("ArrayList.contains finds an equal item", list.contains(same));
    }

    // ====================================================================
    static void testItemManager() {
        System.out.println("\n=== ItemManager ===");
        ItemManager im = new ItemManager();
        Item desk = im.createItem("Desk", 5, "Wooden desk");
        check("createItem builds an item but does not add it",
                desk.getName().equals("Desk") && im.getItems().isEmpty());

        im.addItem(desk);
        check("addItem adds to the list", im.getItems().size() == 1);
        im.addItem(new Item("desk", 3, "another desk"));
        check("addItem merges a duplicate name (ignoring case)", im.getItems().size() == 1);
        check("merged quantity is 5 + 3 = 8", im.getItems().get(0).getQuantity() == 8);
        expectError("merging past MAX_QUANTITY is rejected",
                () -> im.addItem(new Item("Desk", Item.MAX_QUANTITY, "")), "Quantity cannot exceed");
        check("failed merge left the quantity at 8", im.getItems().get(0).getQuantity() == 8);

        Item pen = new Item("Pen", 2, "Blue pen");
        im.addItem(pen);
        im.editItem(pen, "Marker", 4, "Black");
        check("editItem replaces the item", im.getItems().get(1).getName().equals("Marker")
                && im.getItems().get(1).getQuantity() == 4);
        Item marker = im.getItems().get(1);
        expectError("editItem to a name another item uses is rejected",
                () -> im.editItem(marker, "DESK", 1, ""), "An item named \"DESK\" already exists");

        im.deleteItem(marker);
        check("deleteItem removes the item", im.getItems().size() == 1);
        expectError("deleteItem of an item not in the list is rejected",
                () -> im.deleteItem(marker), "Item \"Marker\" is not in this room.");

        boolean readOnly = false;
        try {
            im.getItems().clear();
        } catch (UnsupportedOperationException e) {
            readOnly = true;
        }
        check("getItems is read-only", readOnly && im.getItems().size() == 1);
    }

    // ====================================================================
    static void testRoom() {
        System.out.println("\n=== Room (details and position) ===");
        Room lab = new Room("  Lab  ", 101, 20, 25, 10, 20);
        check("getters return the constructor values", lab.getNumber() == 101
                && lab.getItemCapacity() == 20 && lab.getPersonCapacity() == 25
                && lab.getX() == 10 && lab.getY() == 20);
        check("room name is trimmed", lab.getName().equals("Lab"));
        check("toString is \"number - name\"", lab.toString().equals("101 - Lab"));

        expectError("blank room name rejected", () -> new Room("  ", 1, 10, 1, 0, 0), "Room name cannot be empty.");
        expectError("room name over 40 characters rejected",
                () -> new Room("R".repeat(41), 1, 10, 1, 0, 0), "Room name must be");
        expectError("negative room number rejected", () -> new Room("A", -1, 10, 1, 0, 0), "Room number must be");
        expectError("room number over 99999 rejected", () -> new Room("A", 100_000, 10, 1, 0, 0), "Room number must be");
        expectError("negative item capacity rejected", () -> new Room("A", 1, -1, 1, 0, 0), "Item capacity must be");
        expectError("negative person capacity rejected", () -> new Room("A", 1, 10, -1, 0, 0), "Person capacity must be");

        lab.moveTo(3000, -50);
        check("moveTo keeps the room inside the map",
                lab.getX() == Map.WIDTH - Room.WIDTH && lab.getY() == 0);
        check("getBounds matches position and size",
                lab.getBounds().equals(new java.awt.Rectangle(lab.getX(), lab.getY(), Room.WIDTH, Room.HEIGHT)));

        lab.addItem(new Item("Chair", 15, ""));
        expectError("item capacity below what is stored is rejected",
                () -> lab.update("Lab", 101, 10, 25), "Item capacity cannot be less than the 15 units");
        check("failed update changed nothing", lab.getItemCapacity() == 20);
    }

    // ====================================================================
    static void testRoomItems() {
        System.out.println("\n=== Room (New / Edit / Delete Item) ===");
        Room lab = new Room("Lab", 101, 20, 5, 0, 0);
        check("new room is empty", lab.getTotalQuantity() == 0 && lab.getRemainingCapacity() == 20);

        lab.addItem(new Item("Chair", 5, "rolling"));
        lab.addItem(new Item("chair", 3, "rolling"));
        check("adding the same name merges (5 + 3 = 8)", lab.getItems().size() == 1 && lab.getTotalQuantity() == 8);
        check("findItem ignores case", lab.findItem("CHAIR") != null && lab.findItem("Desk") == null);

        expectError("adding more than the free capacity is rejected",
                () -> lab.addItem(new Item("Table", 15, "")), "Not enough capacity in room 101 (12 units free, 15 needed).");
        check("failed add changed nothing", lab.getTotalQuantity() == 8 && lab.getItems().size() == 1);

        lab.addItem(new Item("Pen", 10, "blue"));
        lab.replaceItem(1, new Item("Marker", 12, "black"));
        check("replaceItem (Edit Item) changes the item", lab.getItems().get(1).getName().equals("Marker")
                && lab.getTotalQuantity() == 20);
        expectError("edit over capacity is rejected",
                () -> lab.replaceItem(1, new Item("Marker", 13, "")), "That quantity exceeds this room's item capacity.");
        expectError("edit to another item's name is rejected",
                () -> lab.replaceItem(1, new Item("Chair", 1, "")), "An item named \"Chair\" already exists");

        lab.reduceItem(1, 2);
        check("reduceItem removes some units", quantityOf(lab, "Marker") == 10);
        expectError("reduceItem by 0 is rejected", () -> lab.reduceItem(1, 0), "Amount must be between 1 and 10.");
        expectError("reduceItem by more than stored is rejected", () -> lab.reduceItem(1, 11), "Amount must be between 1 and 10.");
        lab.reduceItem(1, 10);
        check("reducing to 0 removes the item", lab.findItem("Marker") == null && lab.getItems().size() == 1);

        lab.removeItem(0);
        check("removeItem (Delete Item) removes it", lab.getItems().isEmpty() && lab.getTotalQuantity() == 0);
    }

    // ====================================================================
    static void testMap() {
        System.out.println("\n=== Map ===");
        Map map = new Map();
        RoomManager rm = new RoomManager(map);
        check("new map has no rooms or requests", map.getRoomCount() == 0 && map.getRequests().isEmpty());
        check("size and limits", Map.WIDTH == 720 && Map.HEIGHT == 500 && Map.MAX_ROOMS == 16);

        Room a = rm.addRoom("A", 101, 10, 1);
        Room b = rm.addRoom("B", 102, 10, 1);
        check("findRoom finds by number", map.findRoom(102) == b && map.findRoom(999) == null);
        check("roomAt finds the room under a point", map.roomAt(a.getX() + 5, a.getY() + 5) == a
                && map.roomAt(Map.WIDTH - 1, Map.HEIGHT - 1) == null);
        b.moveTo(a.getX(), a.getY());
        check("roomAt picks the room drawn on top", map.roomAt(a.getX() + 5, a.getY() + 5) == b);
        check("toString shows the room count", map.toString().contains("Rooms: 2/16"));

        boolean readOnly = false;
        try {
            map.getRooms().clear();
        } catch (UnsupportedOperationException e) {
            readOnly = true;
        }
        check("getRooms is read-only (rooms change only through RoomManager)", readOnly && map.getRoomCount() == 2);
    }

    // ====================================================================
    static void testAddRoom() {
        System.out.println("\n=== RoomManager (Add Room) ===");
        RoomManager rm = new RoomManager(new Map());
        check("first suggested number is 101", rm.nextRoomNumber() == 101);
        Room lab = rm.addRoom("Lab", 101, 50, 20);
        Room store = rm.addRoom("Storage", 102, 100, 5);
        check("addRoom adds two rooms", rm.getMap().getRoomCount() == 2);
        check("rooms are placed in the first free slots",
                lab.getX() == 15 && lab.getY() == 15 && store.getX() == 190 && store.getY() == 15);
        check("next suggested number is 103", rm.nextRoomNumber() == 103);

        expectError("duplicate room number rejected",
                () -> rm.addRoom("Copy", 101, 10, 1), "Room number 101 is already used by \"Lab\".");
        expectError("invalid input from the form is rejected",
                () -> rm.addRoom("", 103, 10, 1), "Room name cannot be empty.");
        check("failed adds changed nothing", rm.getMap().getRoomCount() == 2);

        for (int i = 3; i <= Map.MAX_ROOMS; i++) rm.addRoom("R" + i, 200 + i, 10, 1);
        check("16 rooms fit on the map", rm.getMap().getRoomCount() == 16);
        expectError("17th room rejected", rm::checkCanAddRoom, "The map is full (16 rooms maximum).");
        expectError("addRoom also rejects the 17th room",
                () -> rm.addRoom("Extra", 999, 10, 1), "The map is full");

        RoomManager loader = new RoomManager(new Map());
        loader.placeRoom(new Room("Kept", 5, 10, 1, 300, 200));
        check("placeRoom keeps the saved position", loader.getMap().findRoom(5).getX() == 300);
        expectError("placeRoom rejects a duplicate number",
                () -> loader.placeRoom(new Room("Dup", 5, 10, 1, 0, 0)), "Room number 5 is already used");
    }

    // ====================================================================
    static void testEditAndRemoveRoom() {
        System.out.println("\n=== RoomManager (Edit Room / Remove Room) ===");
        RoomManager rm = new RoomManager(new Map());
        Room lab = rm.addRoom("Lab", 101, 50, 20);
        rm.addRoom("Storage", 102, 100, 5);
        lab.addItem(new Item("Chair", 15, ""));

        rm.editRoom(lab, "New Lab", 101, 60, 30);
        check("editRoom changes the details (keeping its own number is fine)",
                lab.getName().equals("New Lab") && lab.getItemCapacity() == 60 && lab.getPersonCapacity() == 30);
        rm.editRoom(lab, "New Lab", 110, 60, 30);
        check("editRoom can change the number", lab.getNumber() == 110 && rm.getMap().findRoom(110) == lab);
        expectError("editRoom to another room's number is rejected",
                () -> rm.editRoom(lab, "New Lab", 102, 60, 30), "Room number 102 is already used by \"Storage\".");
        expectError("editRoom below the stored units is rejected",
                () -> rm.editRoom(lab, "New Lab", 110, 10, 30), "Item capacity cannot be less than the 15 units");
        check("failed edits changed nothing", lab.getNumber() == 110 && lab.getItemCapacity() == 60);

        rm.removeRoom(lab);
        check("removeRoom removes the room and its items",
                rm.getMap().getRoomCount() == 1 && rm.getMap().findRoom(110) == null);
        check("a removed room's slot is reused", rm.addRoom("Again", 120, 10, 1).getX() == 15);
    }

    // ====================================================================
    static void testMoveItem() {
        System.out.println("\n=== RoomManager (Move Item) ===");
        RoomManager rm = new RoomManager(new Map());
        Room lab = rm.addRoom("Lab", 101, 50, 20);
        Room office = rm.addRoom("Office", 104, 10, 5);
        lab.addItem(new Item("Chair", 20, "rolling"));

        rm.moveItem(lab, 0, office, 5);
        check("partial move: source 20 -> 15, target 0 -> 5",
                quantityOf(lab, "Chair") == 15 && quantityOf(office, "Chair") == 5);
        check("moved item keeps its description", office.findItem("Chair").getDescription().equals("rolling"));

        expectError("moving 0 units rejected", () -> rm.moveItem(lab, 0, office, 0), "Amount must be between 1 and 15.");
        expectError("moving more than the source has rejected",
                () -> rm.moveItem(lab, 0, office, 16), "Amount must be between 1 and 15.");
        expectError("moving to the same room rejected",
                () -> rm.moveItem(lab, 0, lab, 1), "Choose a different room");
        expectError("moving more than the target can hold rejected",
                () -> rm.moveItem(lab, 0, office, 6), "Not enough capacity in room 104 (5 units free, 6 needed).");
        check("failed moves changed nothing", quantityOf(lab, "Chair") == 15 && quantityOf(office, "Chair") == 5);

        Room big = rm.addRoom("Big", 105, 100, 5);
        rm.moveItem(lab, 0, big, 15);
        check("moving everything removes the item from the source",
                lab.findItem("Chair") == null && quantityOf(big, "Chair") == 15);
    }

    // ====================================================================
    static void testSupplyRequests() {
        System.out.println("\n=== RoomManager (Supply Requests) ===");
        RoomManager rm = new RoomManager(new Map());
        Room lab = rm.addRoom("Lab", 101, 10, 5);
        Room store = rm.addRoom("Store", 102, 100, 2);
        store.addItem(new Item("Chair", 30, "Blue"));

        SupplyRequest r1 = rm.submitRequest("alice", 101, " Chair ", 4, " for class ");
        check("submitRequest creates request #1, PENDING",
                r1.getId() == 1 && r1.getStatus() == RequestStatus.PENDING && r1.isPending());
        check("request stores who, where, what and why", r1.getRequestedBy().equals("alice")
                && r1.getRoomNumber() == 101 && r1.getItemName().equals("Chair")
                && r1.getQuantity() == 4 && r1.getReason().equals("for class"));
        check("map counts 1 pending request", rm.getMap().getPendingRequestCount() == 1);

        expectError("blank item rejected", () -> rm.submitRequest("alice", 101, " ", 1, ""), "Item name cannot be empty.");
        expectError("quantity 0 rejected", () -> rm.submitRequest("alice", 101, "Pen", 0, ""), "Quantity must be between 1");
        expectError("unknown room rejected", () -> rm.submitRequest("alice", 999, "Pen", 1, ""), "Room 999 does not exist.");
        expectError("reason over 200 characters rejected",
                () -> rm.submitRequest("alice", 101, "Pen", 1, "x".repeat(201)), "Reason must be");
        check("failed submits added nothing", rm.getMap().getRequests().size() == 1);

        check("findSourceRooms offers the room with enough stock", rm.findSourceRooms(r1).equals(List.of(store)));
        expectError("fulfilling from the requesting room rejected",
                () -> rm.fulfillRequest(r1, lab), "Choose a different room");
        rm.fulfillRequest(r1, store);
        check("fulfillRequest moves the stock and marks FULFILLED", r1.getStatus() == RequestStatus.FULFILLED
                && quantityOf(lab, "Chair") == 4 && quantityOf(store, "Chair") == 26);
        expectError("fulfilling twice rejected", () -> rm.fulfillRequest(r1, store), "Request #1 is already fulfilled.");
        expectError("denying a fulfilled request rejected", () -> rm.denyRequest(r1), "Request #1 is already fulfilled.");

        SupplyRequest tooBig = rm.submitRequest("bob", 101, "Chair", 20, "");
        expectError("fulfilling past the room's capacity rejected",
                () -> rm.fulfillRequest(tooBig, store), "Not enough capacity in room 101");
        check("failed fulfill changed nothing", tooBig.isPending()
                && quantityOf(lab, "Chair") == 4 && quantityOf(store, "Chair") == 26);
        SupplyRequest desk = rm.submitRequest("bob", 101, "Desk", 1, "");
        check("no source rooms when nobody has the item", rm.findSourceRooms(desk).isEmpty());
        expectError("fulfilling from a room without the item rejected",
                () -> rm.fulfillRequest(desk, store), "Room 102 has no \"Desk\".");
        Room small = rm.addRoom("Small", 103, 10, 1);
        small.addItem(new Item("Desk", 1, ""));
        SupplyRequest twoDesks = rm.submitRequest("bob", 101, "Desk", 2, "");
        expectError("fulfilling from a room with too few rejected",
                () -> rm.fulfillRequest(twoDesks, small), "Room 103 only has 1 \"Desk\" (2 requested).");

        rm.denyRequest(tooBig);
        check("denyRequest marks DENIED", tooBig.getStatus() == RequestStatus.DENIED);

        rm.editRoom(lab, "Lab", 111, 10, 5);
        check("requests follow a renumbered room", r1.getRoomNumber() == 111 && desk.getRoomNumber() == 111);
        check("countPendingRequests counts the room's pending requests", rm.countPendingRequests(lab) == 2);
        rm.removeRoom(lab);
        check("removing a room denies its pending requests", desk.getStatus() == RequestStatus.DENIED
                && twoDesks.getStatus() == RequestStatus.DENIED && r1.getStatus() == RequestStatus.FULFILLED);
        check("request numbers keep counting up", rm.submitRequest("bob", 102, "Pen", 1, "").getId() == 5);

        // a saved file can hold a pending request whose room no longer exists
        SupplyRequest orphan = new SupplyRequest(50, "carol", 777, "Pen", 1, "", RequestStatus.PENDING);
        rm.placeRequest(orphan);
        expectError("a request for a missing room cannot be fulfilled",
                () -> rm.findSourceRooms(orphan), "Room 777 no longer exists. Deny this request instead.");
        expectError("a duplicate request number from a file is rejected",
                () -> rm.placeRequest(new SupplyRequest(50, "x", 102, "Pen", 1, "", RequestStatus.PENDING)),
                "Request #50 appears twice.");
        check("next number continues after the highest (51)", rm.submitRequest("bob", 102, "Pen", 1, "").getId() == 51);
    }

    // ====================================================================
    static void testUser() {
        System.out.println("\n=== User / AccessLevel ===");
        char[] password = "secret".toCharArray();
        User admin = new User("sam", AccessLevel.ADMIN, password);
        check("getters", admin.getUsername().equals("sam") && admin.getRole() == AccessLevel.ADMIN
                && admin.getAccessLevel() == AccessLevel.ADMIN);
        check("correct password matches", admin.passwordMatches("secret".toCharArray()));
        check("wrong password does not match", !admin.passwordMatches("Secret".toCharArray()));
        java.util.Arrays.fill(password, '\0');
        check("User keeps its own copy of the password", admin.passwordMatches("secret".toCharArray()));
        check("three access levels", AccessLevel.values().length == 3);
    }

    // ====================================================================
    static void testAccounts() {
        System.out.println("\n=== AccountManager (Create Account / Login) ===");
        AccountManager am = new AccountManager();
        User sam = am.createAccount("  sam  ", AccessLevel.ADMIN, "pass1".toCharArray(), "pass1".toCharArray());
        check("createAccount returns the user (username trimmed)",
                sam.getUsername().equals("sam") && sam.getRole() == AccessLevel.ADMIN && am.getAccountCount() == 1);

        expectError("blank username rejected",
                () -> am.createAccount(" ", AccessLevel.STUDENT, "pass1".toCharArray(), "pass1".toCharArray()),
                "Enter a username.");
        expectError("duplicate username rejected (also with spaces around it)",
                () -> am.createAccount(" sam", AccessLevel.STUDENT, "pass1".toCharArray(), "pass1".toCharArray()),
                "That username is already taken.");
        expectError("password shorter than 4 rejected",
                () -> am.createAccount("amy", AccessLevel.STUDENT, "abc".toCharArray(), "abc".toCharArray()),
                "Password must be at least 4 characters.");
        expectError("passwords that do not match rejected",
                () -> am.createAccount("amy", AccessLevel.STUDENT, "pass1".toCharArray(), "pass2".toCharArray()),
                "The passwords do not match.");
        expectError("missing account type rejected",
                () -> am.createAccount("amy", null, "pass1".toCharArray(), "pass1".toCharArray()),
                "Choose an account type.");
        check("failed sign-ups added nothing", am.getAccountCount() == 1);
        check("a password of exactly 4 characters is allowed",
                am.createAccount("amy", AccessLevel.STUDENT, "abcd".toCharArray(), "abcd".toCharArray()) != null);

        check("login with the right details returns the user",
                am.login(" sam ", AccessLevel.ADMIN, "pass1".toCharArray()) == sam);
        expectError("login with an unknown username rejected",
                () -> am.login("nobody", AccessLevel.ADMIN, "pass1".toCharArray()),
                "Account not found. Please create an account first.");
        expectError("login with the wrong password rejected",
                () -> am.login("sam", AccessLevel.ADMIN, "wrong".toCharArray()),
                "Incorrect password or account type.");
        expectError("login with the wrong account type rejected",
                () -> am.login("sam", AccessLevel.STUDENT, "pass1".toCharArray()),
                "Incorrect password or account type.");
        expectError("passwords are case-sensitive",
                () -> am.login("sam", AccessLevel.ADMIN, "PASS1".toCharArray()),
                "Incorrect password or account type.");
    }

    // ====================================================================
    /** One complete workflow through several classes, as the GUI would do it. */
    static void testIntegration() {
        System.out.println("\n=== Integration: build a map, request, fulfill, edit, move ===");
        RoomManager rm = new RoomManager(new Map());
        Room storage = rm.addRoom("Main Storage", rm.nextRoomNumber(), 200, 2);
        Room lab = rm.addRoom("Science Lab", rm.nextRoomNumber(), 40, 30);
        storage.addItem(new Item("Beaker", 100, "Glass 500ml"));
        storage.addItem(new Item("Microscope", 10, "Optical"));
        check("step 1: two rooms with stock", rm.getMap().getRoomCount() == 2 && storage.getTotalQuantity() == 110);

        SupplyRequest request = rm.submitRequest("student1", lab.getNumber(), "beaker", 25, "Chem lab");
        rm.fulfillRequest(request, rm.findSourceRooms(request).get(0));
        check("step 2: request fulfilled from storage",
                quantityOf(lab, "Beaker") == 25 && quantityOf(storage, "Beaker") == 75
                        && request.getStatus() == RequestStatus.FULFILLED);

        rm.editRoom(lab, "Chemistry Lab", lab.getNumber(), 60, 30);
        rm.moveItem(storage, storage.getItems().indexOf(storage.findItem("Microscope")), lab, 4);
        check("step 3: edited lab and moved 4 microscopes", lab.getName().equals("Chemistry Lab")
                && quantityOf(lab, "Microscope") == 4 && lab.getTotalQuantity() == 29
                && storage.getTotalQuantity() == 81);

        lab.reduceItem(lab.getItems().indexOf(lab.findItem("Beaker")), 5);
        check("step 4: used 5 beakers", quantityOf(lab, "Beaker") == 20);
        check("step 5: totals add up (no units lost or created)",
                lab.getTotalQuantity() + storage.getTotalQuantity() == 110 - 5);
    }
}
