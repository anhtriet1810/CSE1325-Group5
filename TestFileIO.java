import supplydistribution.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

/**
 * Tests saving and loading map files (MapFileIO): a full round trip, older
 * file versions, and files that must be rejected with a clear message.
 * Test files are written to a temporary folder, not to "Saved Maps".
 *
 * Compile and run from the project folder:
 *   javac -d out Main.java TestFileIO.java supplydistribution/*.java
 *   java -cp out TestFileIO
 */
public class TestFileIO {

    static int passed = 0;
    static int failed = 0;

    static void check(String name, boolean cond) {
        if (cond) { System.out.println("  PASS: " + name); passed++; }
        else      { System.out.println("  FAIL: " + name); failed++; }
    }

    // file fields are Base64-encoded, like MapFileIO writes them
    static String b64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    /** Writes a file, tries to load it, and checks it is rejected with a message containing expected. */
    static void expectRejected(Path dir, String testName, String contents, String expected) throws IOException {
        Path file = dir.resolve("bad-" + (passed + failed) + ".txt");
        Files.writeString(file, contents, StandardCharsets.UTF_8);
        try {
            MapFileIO.load(file);
            check(testName + " (file was accepted)", false);
        } catch (IOException e) {
            boolean ok = e.getMessage() != null && e.getMessage().contains(expected);
            check(testName + (ok ? "" : " (message was: " + e.getMessage() + ")"), ok);
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("group5-fileio-test");

        // ================================================================
        System.out.println("\n=== Save and load a full map ===");
        RoomManager rm = new RoomManager(new Map());
        Room lab = rm.addRoom("Science Lab", 101, 50, 30);
        lab.addItem(new Item("Microscope", 10, "High-power optical"));
        lab.addItem(new Item("Beaker", 25, "Glass 500ml"));
        Room store = rm.addRoom("Main Storage", 102, 200, 5);
        store.addItem(new Item("Chair", 50, "Rolling office chair"));
        store.moveTo(400, 300);
        SupplyRequest done = rm.submitRequest("alice", 101, "Chair", 5, "Group work");
        rm.fulfillRequest(done, store);
        rm.submitRequest("bob", 102, "Desk", 2, "");

        Path save = dir.resolve("full-map.txt");
        MapFileIO.save(save, rm.getMap());
        check("save creates the file", Files.exists(save));
        check("file starts with the V3 header", Files.readAllLines(save).get(0).equals("ROOM_MAP_V3"));
        check("no temporary file is left behind", !Files.exists(dir.resolve("full-map.txt.tmp")));

        Map loaded = MapFileIO.load(save);
        Room lab2 = loaded.findRoom(101);
        Room store2 = loaded.findRoom(102);
        check("both rooms load", loaded.getRoomCount() == 2 && lab2 != null && store2 != null);
        check("room details round-trip", lab2.getName().equals("Science Lab")
                && lab2.getItemCapacity() == 50 && lab2.getPersonCapacity() == 30);
        check("room positions round-trip", lab2.getX() == 15 && lab2.getY() == 15
                && store2.getX() == 400 && store2.getY() == 300);
        check("items round-trip (Microscope 10, Beaker 25, Chair 5)", lab2.getItems().size() == 3
                && lab2.findItem("Microscope").getQuantity() == 10
                && lab2.findItem("Beaker").getQuantity() == 25
                && lab2.findItem("Chair").getQuantity() == 5);
        check("descriptions round-trip", lab2.findItem("Beaker").getDescription().equals("Glass 500ml"));
        check("storage has 45 chairs", store2.findItem("Chair").getQuantity() == 45);
        check("requests round-trip with their status",
                loaded.getRequests().toString().equals(rm.getMap().getRequests().toString()));
        check("1 pending request after loading", loaded.getPendingRequestCount() == 1);
        RoomManager rm2 = new RoomManager(loaded);
        check("new requests continue numbering at 3",
                rm2.submitRequest("carol", 101, "Pen", 1, "").getId() == 3);

        // ================================================================
        System.out.println("\n=== Special characters ===");
        RoomManager special = new RoomManager(new Map());
        Room odd = special.addRoom("Room With Spaces & Symbols", 201, 20, 10);
        odd.addItem(new Item("Item & More", 3, "Tab\there, \"quotes\", café"));
        Path specialFile = dir.resolve("special.txt");
        MapFileIO.save(specialFile, special.getMap());
        Room oddLoaded = MapFileIO.load(specialFile).findRoom(201);
        check("room name with spaces and & round-trips", oddLoaded.getName().equals("Room With Spaces & Symbols"));
        check("item name with & round-trips", oddLoaded.findItem("Item & More") != null);
        check("description with a tab, quotes and accents round-trips",
                oddLoaded.findItem("Item & More").getDescription().equals("Tab\there, \"quotes\", café"));

        MapFileIO.save(specialFile, rm.getMap());
        check("saving over an existing file replaces it", MapFileIO.load(specialFile).getRoomCount() == 2);

        // ================================================================
        System.out.println("\n=== Older file versions still load ===");
        String a = b64("Lab A");
        Path v1 = dir.resolve("v1.txt");
        Files.writeString(v1, "ROOM_MAP_V1\nROOM\t" + a + "\t5\t10\t2\nITEM\t" + b64("Pen")
                + "\nROOM\t" + b64("Lab B") + "\t6\t10\t2\n");
        Map v1Map = MapFileIO.load(v1);
        check("V1 file loads (no positions: rooms are placed automatically)", v1Map.getRoomCount() == 2
                && v1Map.findRoom(5).getX() == 15 && v1Map.findRoom(6).getX() == 190);
        check("V1 items load with quantity 1", v1Map.findRoom(5).findItem("Pen").getQuantity() == 1);

        Path v2 = dir.resolve("v2.txt");
        Files.writeString(v2, "ROOM_MAP_V2\nROOM\t" + a + "\t5\t10\t2\t100\t50\nITEM\t" + b64("Pen")
                + "\t3\t" + b64("Blue") + "\n");
        Map v2Map = MapFileIO.load(v2);
        check("V2 file loads with positions and quantities", v2Map.findRoom(5).getX() == 100
                && v2Map.findRoom(5).findItem("Pen").getQuantity() == 3 && v2Map.getRequests().isEmpty());

        // ================================================================
        System.out.println("\n=== Invalid files are rejected with a clear message ===");
        String room = "ROOM\t" + a + "\t5\t10\t2\t0\t0\n";
        String request = "REQUEST\t1\t" + b64("x") + "\t5\t" + b64("Pen") + "\t1\t\t";
        expectRejected(dir, "missing header", "hello\n", "Missing or unknown map header.");
        expectRejected(dir, "empty file", "", "Missing or unknown map header.");
        expectRejected(dir, "text where a number belongs", "ROOM_MAP_V3\nROOM\t" + a + "\tabc\t10\t2\t0\t0\n",
                "Line 2: invalid number.");
        expectRejected(dir, "wrong number of room fields", "ROOM_MAP_V3\nROOM\t" + a + "\t5\t10\n",
                "Line 2: Wrong number of fields for a room.");
        expectRejected(dir, "duplicate room number", "ROOM_MAP_V3\n" + room + "ROOM\t" + b64("Other") + "\t5\t10\t2\t200\t0\n",
                "Line 3: Room number 5 is already used");
        expectRejected(dir, "invalid room value (blank name)", "ROOM_MAP_V3\nROOM\t" + b64(" ") + "\t5\t10\t2\t0\t0\n",
                "Line 2: Room name cannot be empty.");
        expectRejected(dir, "item over the room's capacity", "ROOM_MAP_V3\n" + room + "ITEM\t" + b64("Pen") + "\t11\t\n",
                "Line 3: Not enough capacity in room 5");
        expectRejected(dir, "item before any room", "ROOM_MAP_V3\nITEM\t" + b64("Pen") + "\t1\t\n",
                "Line 2: Unexpected entry.");
        expectRejected(dir, "unknown request status", "ROOM_MAP_V3\n" + room + request + "MAYBE\n",
                "Line 3: Unknown request status \"MAYBE\".");
        expectRejected(dir, "duplicate request number", "ROOM_MAP_V3\n" + room + request + "PENDING\n" + request + "DENIED\n",
                "Line 4: Request #1 appears twice.");
        expectRejected(dir, "request with quantity 0", "ROOM_MAP_V3\n" + room
                + "REQUEST\t1\t" + b64("x") + "\t5\t" + b64("Pen") + "\t0\t\tPENDING\n", "Line 3: Quantity must be between 1");
        expectRejected(dir, "request inside an older V2 file", "ROOM_MAP_V2\n" + room + request + "PENDING\n",
                "Line 3: Unexpected entry.");
        StringBuilder many = new StringBuilder("ROOM_MAP_V3\n");
        for (int i = 1; i <= Map.MAX_ROOMS + 1; i++) many.append("ROOM\t").append(a).append("\t").append(i).append("\t1\t1\t0\t0\n");
        expectRejected(dir, "more than 16 rooms", many.toString(), "Line 18: Too many rooms (maximum 16).");

        boolean missing = false;
        try {
            MapFileIO.load(dir.resolve("does-not-exist.txt"));
        } catch (IOException e) {
            missing = true;
        }
        check("a file that does not exist gives an IOException (shown as an error dialog)", missing);

        // ================================================================
        System.out.println("\n=== Maps in the Saved Maps folder ===");
        Path savedMaps = Paths.get(MapFileIO.FOLDER);
        if (Files.isDirectory(savedMaps)) {
            try (DirectoryStream<Path> files = Files.newDirectoryStream(savedMaps, "*.txt")) {
                for (Path file : files) {
                    try {
                        Map m = MapFileIO.load(file);
                        check(file.getFileName() + " loads (" + m.getRoomCount() + " rooms)", true);
                    } catch (IOException e) {
                        check(file.getFileName() + " loads (" + e.getMessage() + ")", false);
                    }
                }
            }
        } else {
            System.out.println("  SKIP: no " + MapFileIO.FOLDER + " folder here");
        }

        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
        if (failed > 0) System.exit(1);
    }
}
