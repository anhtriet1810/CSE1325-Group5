import supplydistribution.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Tests MapFileIO save/load round-trips and rejection of invalid map files.
 *
 * Run from the project root (so "Saved Maps/test-map.txt" can be found):
 *   javac -d out Main.java TestAll.java TestFileIO.java supplydistribution/*.java
 *   java -cp out TestFileIO
 */
public class TestFileIO {

    static int passed = 0;
    static int failed = 0;

    static void check(String name, boolean cond) {
        if (cond) { System.out.println("  PASS: " + name); passed++; }
        else       { System.out.println("  FAIL: " + name); failed++; }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("group5-filetest");

        System.out.println("\n=== MapFileIO Round-Trip Tests ===");

        RoomManager rm = new RoomManager(new Map());
        Room r1 = rm.addRoom("Science Lab", 101, 50, 30);
        r1.addItem(new Item("Microscope", 10, "High-power optical"));
        r1.addItem(new Item("Beaker", 25, "Glass 500ml"));
        Room r2 = rm.addRoom("Main Storage", 102, 200, 5);
        r2.addItem(new Item("Chair", 50, "Rolling office chair"));
        r2.moveTo(300, 250);

        Path savePath = dir.resolve("test-save.txt");
        MapFileIO.save(savePath, rm.getMap());
        check("save creates file", Files.exists(savePath));
        check("no temporary file left behind", !Files.exists(dir.resolve("test-save.txt.tmp")));

        Map loaded = MapFileIO.load(savePath);
        check("room count round-trips", loaded.getRoomCount() == 2);

        Room lab = loaded.findRoom(101);
        Room store = loaded.findRoom(102);
        check("room 101 found", lab != null);
        check("room 101 details round-trip", lab != null && "Science Lab".equals(lab.getName())
                && lab.getItemCapacity() == 50 && lab.getPersonCapacity() == 30);
        check("room 101 position round-trips", lab != null && lab.getX() == r1.getX() && lab.getY() == r1.getY());
        check("room 101 has 2 items", lab != null && lab.getItems().size() == 2);
        check("Microscope round-trips", lab != null && lab.indexOf("Microscope") >= 0
                && lab.getItems().get(lab.indexOf("Microscope")).getQuantity() == 10);
        check("room 102 position round-trips", store != null && store.getX() == 300 && store.getY() == 250);
        check("Chair round-trips with description", store != null && store.getItems().size() == 1
                && store.getItems().get(0).getDescription().equals("Rolling office chair"));

        // Names with spaces, tabs and symbols (Base64 encoding keeps the tab-separated format safe)
        RoomManager rm2 = new RoomManager(new Map());
        Room r3 = rm2.addRoom("Room With Spaces", 201, 20, 10);
        r3.addItem(new Item("Item & More\tTab", 3, "Desc with & chars"));
        Path savePath2 = dir.resolve("test-special.txt");
        MapFileIO.save(savePath2, rm2.getMap());
        Map loaded2 = MapFileIO.load(savePath2);
        Room lr = loaded2.findRoom(201);
        check("room name with spaces round-trips", lr != null && "Room With Spaces".equals(lr.getName()));
        check("item name with & and tab round-trips",
                lr != null && "Item & More\tTab".equals(lr.getItems().get(0).getName()));

        System.out.println("\n=== Supply Request Round-Trip ===");
        Room storage2 = rm2.addRoom("Storage", 100, 50, 0);
        storage2.addItem(new Item("Chair", 10, ""));
        SupplyRequest done = rm2.submitRequest("ana", 201, "Chair", 2, "Need\tmore");
        rm2.fulfillRequest(done, storage2);
        rm2.submitRequest("ayaan", 201, "Marker", 5, "");
        Path savePath3 = dir.resolve("test-requests.txt");
        MapFileIO.save(savePath3, rm2.getMap());
        Map loaded3 = MapFileIO.load(savePath3);
        check("both requests round-trip", loaded3.getRequests().size() == 2);
        SupplyRequest first = loaded3.getRequests().get(0);
        check("fulfilled request keeps status, requester and reason",
                first.getStatus() == SupplyRequest.Status.FULFILLED && first.getRequester().equals("ana")
                        && first.getReason().equals("Need\tmore") && first.getQuantity() == 2);
        SupplyRequest second = loaded3.getRequests().get(1);
        check("pending request round-trips with empty reason",
                second.isPending() && second.getId() == 2 && second.getReason().isEmpty());
        check("unknown request status is rejected", rejects(dir,
                "ROOM_MAP_V3\nROOM\tQQ==\t5\t10\t1\t0\t0\nREQUEST\t1\tYQ==\t5\tUGVu\t1\t\tLOST\n"));

        System.out.println("\n=== Invalid File Tests ===");
        check("missing header is rejected", rejects(dir, "NOT_A_MAP\n"));
        check("duplicate room numbers are rejected", rejects(dir,
                "ROOM_MAP_V2\nROOM\tQQ==\t5\t10\t1\t0\t0\nROOM\tQg==\t5\t10\t1\t200\t0\n"));
        check("non-numeric capacity is rejected", rejects(dir, "ROOM_MAP_V2\nROOM\tQQ==\t5\tabc\t1\t0\t0\n"));
        check("item over room capacity is rejected", rejects(dir,
                "ROOM_MAP_V2\nROOM\tQQ==\t5\t10\t1\t0\t0\nITEM\tUGVu\t11\tZA==\n"));
        check("item quantity 0 is rejected", rejects(dir,
                "ROOM_MAP_V2\nROOM\tQQ==\t5\t10\t1\t0\t0\nITEM\tUGVu\t0\tZA==\n"));
        check("item before any room is rejected", rejects(dir, "ROOM_MAP_V2\nITEM\tUGVu\t1\tZA==\n"));

        System.out.println("\n=== Sample Map ===");
        Path sample = Paths.get("Saved Maps", "test-map.txt");
        if (Files.exists(sample)) {
            Map sampleMap = MapFileIO.load(sample);
            check("Saved Maps/test-map.txt loads with 7 rooms", sampleMap.getRoomCount() == 7);
        } else {
            System.out.println("  SKIP: run from the project root to test Saved Maps/test-map.txt");
        }

        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
        System.exit(failed == 0 ? 0 : 1);
    }

    /** True if loading a file with this content throws IOException (and nothing else). */
    static boolean rejects(Path dir, String content) throws IOException {
        Path file = Files.createTempFile(dir, "bad", ".txt");
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        try {
            MapFileIO.load(file);
            return false;
        } catch (IOException expected) {
            return true;
        }
    }
}
