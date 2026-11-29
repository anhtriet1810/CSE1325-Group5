import supplydistribution.AccessLevel;
import supplydistribution.Item;
import supplydistribution.MapFileIO;
import supplydistribution.Room;
import supplydistribution.RoomManager;
import supplydistribution.SupplyRequest;
import supplydistribution.UserInterface;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Automated GUI test: launches the real application and drives it like a user
 * (buttons, dialogs, file chooser, mouse drags), then checks what is shown on
 * screen and written to files. Covers the test cases in README Section 8.
 *
 * Needs a desktop (not headless). It writes map files into "Saved Maps" in the
 * CURRENT folder, so run it from a scratch copy, not from the project folder:
 *
 *   javac -d out Main.java GuiTest.java supplydistribution/*.java
 *   mkdir /tmp/guitest && cp -R "Saved Maps" /tmp/guitest/ && cd /tmp/guitest
 *   java -cp <project>/out GuiTest [screenshotFolder]
 */
public class GuiTest {

    // ======================================================================
    // Results
    // ======================================================================

    private static final List<String[]> results = new ArrayList<>();
    private static String currentTc = "";
    private static boolean currentOk = true;
    private static final StringBuilder currentNotes = new StringBuilder();
    private static File shots;

    private static void begin(String tc, String what) {
        currentTc = tc + " — " + what;
        currentOk = true;
        currentNotes.setLength(0);
        System.out.println("\n### " + currentTc);
    }

    private static void check(String what, boolean ok, String actual) {
        System.out.println("  " + (ok ? "ok  " : "FAIL") + "  " + what + (actual == null ? "" : "  →  " + actual));
        if (!ok) {
            currentOk = false;
            currentNotes.append(what).append(" (actual: ").append(actual).append("); ");
        }
    }

    private static void end() {
        results.add(new String[]{currentTc, currentOk ? "PASS" : "FAIL", currentNotes.toString()});
    }

    // ======================================================================
    // Swing helpers (the test runs on the main thread; Swing work on the EDT)
    // ======================================================================

    private static <T> T edt(Callable<T> c) {
        if (SwingUtilities.isEventDispatchThread()) { // nested helper call: already on the EDT
            try {
                return c.call();
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Exception> error = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    result.set(c.call());
                } catch (Exception e) {
                    error.set(e);
                }
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (error.get() != null) throw new RuntimeException(error.get());
        return result.get();
    }

    private static void edtRun(Runnable r) {
        edt(() -> { r.run(); return null; });
    }

    private static void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) { }
    }

    private static List<Component> all(Container root) {
        List<Component> out = new ArrayList<>();
        for (Component c : root.getComponents()) {
            out.add(c);
            if (c instanceof Container) out.addAll(all((Container) c));
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> find(Container root, Class<T> type) {
        return edt(() -> {
            List<T> out = new ArrayList<>();
            for (Component c : all(root)) if (type.isInstance(c) && c.isShowing()) out.add((T) c);
            return out;
        });
    }

    private static AbstractButton button(Container root, String text) {
        AbstractButton b = edt(() -> {
            AbstractButton prefix = null;
            for (Component c : all(root)) {
                if (c instanceof AbstractButton && c.isShowing()) {
                    String t = ((AbstractButton) c).getText();
                    if (text.equals(t)) return (AbstractButton) c;
                    if (prefix == null && t != null && t.startsWith(text)) prefix = (AbstractButton) c;
                }
            }
            return prefix;
        });
        if (b == null) throw new AssertionError("button not found: " + text);
        return b;
    }

    private static boolean enabled(Container root, String text) {
        AbstractButton b = button(root, text);
        return edt(b::isEnabled);
    }

    /** Clicks without waiting (the click may open a modal dialog). */
    private static void click(AbstractButton b) {
        SwingUtilities.invokeLater(b::doClick);
        pause(150);
    }

    private static JDialog waitDialog(String titlePrefix) {
        long end = System.currentTimeMillis() + 8000;
        while (System.currentTimeMillis() < end) {
            JDialog d = edt(() -> {
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog && w.isShowing()
                            && ((JDialog) w).getTitle() != null && ((JDialog) w).getTitle().startsWith(titlePrefix)) {
                        return (JDialog) w;
                    }
                }
                return null;
            });
            if (d != null) { pause(100); return d; }
            pause(50);
        }
        throw new AssertionError("dialog did not appear: \"" + titlePrefix + "\"; open: " + openDialogs());
    }

    private static String openDialogs() {
        return edt(() -> {
            StringBuilder sb = new StringBuilder();
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && w.isShowing()) sb.append("[").append(((JDialog) w).getTitle()).append("] ");
            }
            return sb.toString();
        });
    }

    /** Presses a dialog button and waits for that dialog to close. */
    private static void press(JDialog d, String text) {
        click(button(d, text));
        long end = System.currentTimeMillis() + 5000;
        while (edt(d::isShowing) && System.currentTimeMillis() < end) pause(50);
    }

    private static String message(JDialog d) {
        return edt(() -> {
            for (Component c : all(d.getContentPane())) {
                if (c instanceof JOptionPane) return String.valueOf(((JOptionPane) c).getMessage());
            }
            return "";
        });
    }

    /** Waits for a message dialog, returns its text and presses OK. */
    private static String ack(String titlePrefix) {
        JDialog d = waitDialog(titlePrefix);
        String msg = message(d);
        press(d, "OK");
        return msg;
    }

    /**
     * Fills a form in order: text fields get Strings, spinners get Integers, and
     * combo boxes select the first entry whose text contains the given String.
     */
    private static void fill(Container form, Object... values) {
        edtRun(() -> {
            List<Component> inputs = new ArrayList<>();
            for (Component c : all(form)) {
                boolean inSpinner = SwingUtilities.getAncestorOfClass(JSpinner.class, c) != null;
                boolean inCombo = SwingUtilities.getAncestorOfClass(JComboBox.class, c) != null;
                if ((c instanceof JTextField && !inSpinner && !inCombo) || c instanceof JSpinner
                        || c instanceof JComboBox) {
                    inputs.add(c);
                }
            }
            for (int i = 0; i < values.length; i++) {
                Component c = inputs.get(i);
                Object v = values[i];
                if (v == null) continue;
                if (c instanceof JSpinner) {
                    ((JSpinner) c).setValue(v);
                } else if (c instanceof JComboBox) {
                    JComboBox<?> box = (JComboBox<?>) c;
                    boolean found = false;
                    for (int k = 0; k < box.getItemCount(); k++) {
                        if (String.valueOf(box.getItemAt(k)).contains(String.valueOf(v))) {
                            box.setSelectedIndex(k);
                            found = true;
                            break;
                        }
                    }
                    if (!found) throw new AssertionError("combo has no entry containing " + v);
                } else {
                    ((JTextComponent) c).setText(String.valueOf(v));
                }
            }
        });
    }

    private static void closeAllDialogs() {
        for (int i = 0; i < 10; i++) {
            boolean any = edt(() -> {
                boolean found = false;
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog && w.isShowing()) { w.dispose(); found = true; }
                }
                return found;
            });
            if (!any) return;
            pause(200);
        }
    }

    private static void snap(Component c, String name) {
        if (shots == null) return;
        try {
            BufferedImage img = edt(() -> {
                BufferedImage image = new BufferedImage(Math.max(1, c.getWidth()), Math.max(1, c.getHeight()),
                        BufferedImage.TYPE_INT_RGB);
                Graphics2D g = image.createGraphics();
                c.paint(g);
                g.dispose();
                return image;
            });
            ImageIO.write(img, "png", new File(shots, name + ".png"));
        } catch (Exception e) {
            System.out.println("  (screenshot failed: " + e + ")");
        }
    }

    // ======================================================================
    // Application-specific helpers
    // ======================================================================

    private static JFrame frame;
    private static Path savedMaps;

    private static JPanel mapGui() {
        return edt(() -> {
            for (Component c : all(frame.getContentPane())) {
                if (c.getClass().getSimpleName().equals("MapGUI") && c.isShowing()) return (JPanel) c;
            }
            return null;
        });
    }

    private static RoomManager manager() {
        return edt(() -> {
            Field f = mapGui().getClass().getDeclaredField("manager");
            f.setAccessible(true);
            return (RoomManager) f.get(mapGui());
        });
    }

    private static Room room(int number) {
        return edt(() -> manager().getMap().findRoom(number));
    }

    private static int roomCount() {
        return edt(() -> manager().getRooms().size());
    }

    private static JComponent canvas() {
        return edt(() -> {
            for (Component c : all(mapGui())) {
                if (c.getClass().getSimpleName().equals("MapCanvas")) return (JComponent) c;
            }
            return null;
        });
    }

    private static String statusText() {
        return edt(() -> {
            for (Component c : all(mapGui())) {
                if (c instanceof JLabel && ((JLabel) c).getText() != null
                        && ((JLabel) c).getText().contains("Rooms:")) return ((JLabel) c).getText();
            }
            return "";
        });
    }

    private static String details() {
        return edt(() -> find(mapGui(), JTextArea.class).get(0).getText());
    }

    @SuppressWarnings("unchecked")
    private static JList<Item> itemList() {
        return edt(() -> (JList<Item>) find(mapGui(), JList.class).get(0));
    }

    private static List<String> items() {
        return edt(() -> {
            List<String> out = new ArrayList<>();
            ListModel<Item> m = itemList().getModel();
            for (int i = 0; i < m.getSize(); i++) out.add(m.getElementAt(i).getName() + " - " + m.getElementAt(i).getQuantity());
            return out;
        });
    }

    private static void selectItem(String name) {
        edtRun(() -> {
            ListModel<Item> m = itemList().getModel();
            for (int i = 0; i < m.getSize(); i++) {
                if (m.getElementAt(i).getName().equalsIgnoreCase(name)) { itemList().setSelectedIndex(i); return; }
            }
            throw new AssertionError("item not in list: " + name);
        });
    }

    private static int qty(Room r, String itemName) {
        return edt(() -> {
            int i = r.indexOf(itemName);
            return i < 0 ? -1 : r.getItems().get(i).getQuantity();
        });
    }

    private static void mouse(Component c, int id, int x, int y) {
        int mods = id == MouseEvent.MOUSE_RELEASED ? 0 : InputEvent.BUTTON1_DOWN_MASK;
        edtRun(() -> c.dispatchEvent(new MouseEvent(c, id, System.currentTimeMillis(), mods, x, y, 1, false,
                MouseEvent.BUTTON1)));
    }

    private static void clickRoom(int number) {
        Room r = room(number);
        int x = edt(r::getX) + 10;
        int y = edt(r::getY) + 10;
        mouse(canvas(), MouseEvent.MOUSE_PRESSED, x, y);
        mouse(canvas(), MouseEvent.MOUSE_RELEASED, x, y);
    }

    private static void drag(int number, int toX, int toY) {
        Room r = room(number);
        int x = edt(r::getX) + 10;
        int y = edt(r::getY) + 10;
        mouse(canvas(), MouseEvent.MOUSE_PRESSED, x, y);
        mouse(canvas(), MouseEvent.MOUSE_DRAGGED, (x + toX) / 2, (y + toY) / 2);
        mouse(canvas(), MouseEvent.MOUSE_DRAGGED, toX, toY);
        mouse(canvas(), MouseEvent.MOUSE_RELEASED, toX, toY);
    }

    private static void login(String user, String pass, AccessLevel level) {
        edtRun(() -> {
            find(frame.getContentPane(), JComboBox.class).get(0).setSelectedItem(level);
            for (JTextField f : find(frame.getContentPane(), JTextField.class)) {
                if (f instanceof JPasswordField) f.setText(pass); else f.setText(user);
            }
        });
        click(button(frame, "Login"));
    }

    private static void logout() {
        click(button(frame, "Logout"));
    }

    private static void createAccount(String user, String pass, String confirm, String level) {
        click(button(frame, "Create Account"));
        JDialog d = waitDialog("Create Account");
        fill(d, user, pass, confirm, level);
        press(d, "OK");
    }

    /** Picks a file in the open file chooser (titled title) and approves it. */
    private static void chooseFile(String title, String fileName) {
        JDialog d = waitDialog(title);
        JFileChooser chooser = find(d, JFileChooser.class).get(0);
        edtRun(() -> {
            chooser.setSelectedFile(savedMaps.resolve(fileName).toFile());
            chooser.approveSelection();
        });
        pause(300);
    }

    private static void saveMapAs(String fileName) {
        click(button(mapGui(), "Save Map"));
        chooseFile("Save Map", fileName);
    }

    private static void addRoom(String name, int number, int itemCap, int personCap) {
        click(button(mapGui(), "Add Room"));
        JDialog d = waitDialog("Add Room");
        fill(d, name, number, itemCap, personCap);
        press(d, "Confirm Room Creation");
    }

    private static void newItem(String name, int quantity, String description) {
        click(button(mapGui(), "New Item"));
        JDialog d = waitDialog("New Item");
        fill(d, name, quantity, description);
        press(d, "Confirm");
    }

    private static void closeMapDontSave() {
        click(button(mapGui(), "Close Map"));
        JDialog d = waitDialog("Unsaved Changes");
        press(d, "Don't Save");
        ack("Message");
    }

    // ======================================================================
    // Test run
    // ======================================================================

    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("GuiTest needs a desktop session (not headless).");
            System.exit(2);
        }
        savedMaps = Paths.get(MapFileIO.FOLDER).toAbsolutePath();
        if (!Files.exists(savedMaps.resolve("test-map.txt"))) {
            System.out.println("Run from a folder containing a copy of \"Saved Maps\" (with test-map.txt).");
            System.exit(2);
        }
        if (args.length > 0) {
            shots = new File(args[0]);
            shots.mkdirs();
        }

        UserInterface.UserInterfaceAppears();
        long end = System.currentTimeMillis() + 10000;
        while (frame == null && System.currentTimeMillis() < end) {
            frame = edt(() -> {
                for (Frame f : Frame.getFrames()) {
                    if (f instanceof JFrame && f.isShowing()) return (JFrame) f;
                }
                return null;
            });
            pause(100);
        }

        String[] tests = {
            "tc00b", "tc01", "tc02", "tc03", "tc05", "tc04", "tc07", "tc08", "tc09", "tc11", "tc16_17",
            "tc18_36", "tc38", "tc19", "tc20", "tc21", "tc22", "tc23", "tc12", "tc15", "tc24", "tc13",
            "tc25", "tc10", "tc26", "tc27", "tc37", "tc14", "tc06_28_29", "tc30_31_32", "tc33", "tc34",
            "tc35"
        };
        for (String t : tests) {
            try {
                GuiTest.class.getDeclaredMethod(t).invoke(null);
            } catch (java.lang.reflect.InvocationTargetException e) {
                Throwable cause = e.getCause();
                check("no unexpected error", false, String.valueOf(cause));
                cause.printStackTrace(System.out);
                closeAllDialogs();
            }
            end();
        }

        System.out.println("\n================ GUI TEST SUMMARY ================");
        int failed = 0;
        for (String[] r : results) {
            System.out.println(String.format("%-4s  %s%s", r[1], r[0], r[2].isEmpty() ? "" : "\n        " + r[2]));
            if (r[1].equals("FAIL")) failed++;
        }
        System.out.println("Passed: " + (results.size() - failed) + "   Failed: " + failed + "   Total: " + results.size());
        edtRun(() -> frame.dispose());
        System.exit(failed == 0 ? 0 : 1);
    }

    // ---- 8.1 launch --------------------------------------------------------

    static void tc00b() {
        begin("TC-00b", "application launches");
        check("main window shown", frame != null, frame == null ? "no window" : frame.getTitle());
        check("title", frame != null && "Room Supply Distribution System".equals(frame.getTitle()), frame.getTitle());
        check("login and create-account buttons", button(frame, "Login") != null && button(frame, "Create Account") != null, null);
        snap(frame.getContentPane(), "01-login");
    }

    // ---- FR-1 / FR-2 accounts -------------------------------------------------

    static void tc01() {
        begin("TC-01 / FR-1", "create account admin1");
        createAccount("admin1", "pass1234", "pass1234", "ADMIN");
        String msg = ack("Account Created");
        check("confirmation", msg.equals("Account created. Please log in."), msg);
        String user = edt(() -> find(frame.getContentPane(), JTextField.class).get(0).getText());
        Object level = edt(() -> find(frame.getContentPane(), JComboBox.class).get(0).getSelectedItem());
        check("login form pre-filled", "admin1".equals(user) && level == AccessLevel.ADMIN, user + " / " + level);
    }

    static void tc02() {
        begin("TC-02 / FR-1", "invalid account input");
        createAccount("", "pass1234", "pass1234", "ADMIN");
        String m1 = ack("Cannot Create Account");
        check("empty username rejected", m1.equals("Enter a username."), m1);
        JDialog d = waitDialog("Create Account");
        fill(d, "newuser", "abc", "abc", "ADMIN");
        press(d, "OK");
        String m2 = ack("Cannot Create Account");
        check("short password rejected", m2.equals("Password must be at least 4 characters."), m2);
        d = waitDialog("Create Account");
        fill(d, "newuser", "pass1234", "pass9999", "ADMIN");
        press(d, "OK");
        String m3 = ack("Cannot Create Account");
        check("mismatched confirmation rejected", m3.equals("The passwords do not match."), m3);
        press(waitDialog("Create Account"), "Cancel");
    }

    static void tc03() {
        begin("TC-03 / FR-1", "duplicate username");
        createAccount("admin1", "pass1234", "pass1234", "ADMIN");
        String m = ack("Cannot Create Account");
        check("duplicate rejected", m.equals("That username is already taken."), m);
        press(waitDialog("Create Account"), "Cancel");
        createAccount("student1", "pass1234", "pass1234", "STUDENT"); // used later
        ack("Account Created");
    }

    static void tc05() {
        begin("TC-05 / FR-2", "invalid logins");
        login("nobody", "pass1234", AccessLevel.ADMIN);
        String m1 = ack("Account Not Found");
        check("unknown user", m1.equals("Account not found. Please create an account first."), m1);
        login("admin1", "wrong", AccessLevel.ADMIN);
        String m2 = ack("Login Unsuccessful");
        check("wrong password", m2.equals("Incorrect password or account type."), m2);
        login("admin1", "pass1234", AccessLevel.STUDENT);
        String m3 = ack("Login Unsuccessful");
        check("wrong account type", m3.equals("Incorrect password or account type."), m3);
    }

    static void tc04() {
        begin("TC-04 / FR-2", "admin login");
        login("admin1", "pass1234", AccessLevel.ADMIN);
        pause(300);
        List<String> labels = edt(() -> {
            List<String> out = new ArrayList<>();
            for (JLabel l : find(frame.getContentPane(), JLabel.class)) out.add(l.getText());
            return out;
        });
        check("welcome message", labels.contains("Welcome, admin1!"), labels.toString());
        check("access level shown", labels.contains("Access level: ADMIN"), labels.toString());
        check("Create Map enabled", enabled(frame, "Create Map"), null);
        snap(frame.getContentPane(), "02-main-menu");
    }

    // ---- FR-3..FR-12 map editing -------------------------------------------

    static void tc07() {
        begin("TC-07 / FR-3", "create new map");
        click(button(frame, "Create Map"));
        pause(400);
        check("map screen shown", mapGui() != null, null);
        check("map is empty", roomCount() == 0, roomCount() + " rooms");
        check("status shows 0/16", statusText().contains("Rooms: 0/16"), statusText());
        String clipped = edt(() -> {
            JPanel gui = mapGui();
            StringBuilder sb = new StringBuilder();
            for (AbstractButton b : find(gui, AbstractButton.class)) {
                Rectangle visible = b.getVisibleRect(); // part not clipped by any parent
                if (visible.width < b.getWidth() || visible.height < b.getHeight()) {
                    sb.append('"').append(b.getText()).append("\" ");
                }
            }
            return sb.toString();
        });
        check("every button fully visible in the default window size", clipped.isEmpty(), "cut off: " + clipped);
    }

    static void tc08() {
        begin("TC-08 / FR-4", "add room Lab A");
        addRoom("Lab A", 101, 50, 20);
        Room r = room(101);
        check("room created", r != null && edt(r::getName).equals("Lab A") && edt(r::getItemCapacity) == 50
                && edt(r::getPersonCapacity) == 20, r == null ? "null" : edt(r::toString));
        check("status updated", statusText().contains("Rooms: 1/16") && statusText().contains("Unsaved changes"), statusText());
        check("new room selected", details().contains("Room: Lab A"), details().replace('\n', '|'));
    }

    static void tc09() {
        begin("TC-09 / FR-4", "invalid room input");
        click(button(mapGui(), "Add Room"));
        JDialog d = waitDialog("Add Room");
        fill(d, "   ", 102, 50, 20);
        press(d, "Confirm Room Creation");
        String m1 = ack("Error");
        check("blank name rejected", m1.equals("Room name cannot be empty."), m1);
        d = waitDialog("Add Room");
        fill(d, "Dup", 101, 50, 20);
        press(d, "Confirm Room Creation");
        String m2 = ack("Error");
        check("duplicate number rejected", m2.equals("Room number 101 is already used by \"Lab A\"."), m2);
        press(waitDialog("Add Room"), "Cancel");
        check("no room added", roomCount() == 1, roomCount() + " rooms");
    }

    static void tc11() {
        begin("TC-11 / FR-5", "edit room");
        click(button(mapGui(), "Edit Room"));
        JDialog d = waitDialog("Edit Room");
        fill(d, "Physics Lab", 101, 60, 20);
        press(d, "Save Changes");
        Room r = room(101);
        check("room updated", edt(r::getName).equals("Physics Lab") && edt(r::getItemCapacity) == 60, edt(r::toString));
        check("details updated", details().contains("Item Capacity: 0 / 60"), details().replace('\n', '|'));
    }

    static void tc16_17() {
        begin("TC-16, TC-17 / FR-9", "add item and merge same name");
        newItem("Chair", 10, "Plastic");
        check("Chair added", items().equals(List.of("Chair - 10")), items().toString());
        check("room count on map", edt(room(101)::totalQuantity) == 10, null);
        newItem("chair", 5, "Plastic");
        check("merged case-insensitively", items().equals(List.of("Chair - 15")), items().toString());
        snap(mapGui(), "03-map-with-items");
    }

    static void tc18_36() {
        begin("TC-18, TC-36 / FR-9, BUG-04", "invalid item input");
        click(button(mapGui(), "New Item"));
        JDialog d = waitDialog("New Item");
        fill(d, "   ", 1, "");
        press(d, "Confirm");
        String m1 = ack("Error");
        check("blank name rejected", m1.equals("Item name cannot be empty."), m1);
        d = waitDialog("New Item");
        fill(d, "A".repeat(61), 1, "");
        press(d, "Confirm");
        String m2 = ack("Error");
        check("61-char name rejected", m2.equals("Item name must be at most 60 characters."), m2);
        d = waitDialog("New Item");
        fill(d, "Big", 100, "");
        press(d, "Confirm");
        String m3 = ack("Error");
        check("over capacity rejected", m3.startsWith("Not enough capacity in room 101 (45 units free, 100 needed)"), m3);
        press(waitDialog("New Item"), "Cancel");
        check("nothing added, no \"Unnamed\"", items().equals(List.of("Chair - 15")), items().toString());
    }

    static void tc38() {
        begin("TC-38 / BUG-01", "Pen + pen merge");
        newItem("Pen", 2, "Blue");
        newItem("pen", 3, "Blue");
        check("one Pen entry with 5", items().equals(List.of("Chair - 15", "Pen - 5")), items().toString());
    }

    static void tc19() {
        begin("TC-19 / FR-10", "edit item");
        selectItem("Chair");
        click(button(mapGui(), "Edit Item"));
        JDialog d = waitDialog("Edit Item");
        fill(d, "Chair", 20, "Blue plastic");
        press(d, "Save Changes");
        Room r = room(101);
        String desc = edt(() -> r.getItems().get(r.indexOf("Chair")).getDescription());
        check("quantity and description changed", qty(r, "Chair") == 20 && desc.equals("Blue plastic"),
                qty(r, "Chair") + ", " + desc);
    }

    static void tc20() {
        begin("TC-20 / FR-10", "rename to existing item name");
        newItem("Desk", 1, "Wood");
        selectItem("Desk");
        click(button(mapGui(), "Edit Item"));
        JDialog d = waitDialog("Edit Item");
        fill(d, "chair", 1, "x");
        press(d, "Save Changes");
        String m = ack("Error");
        check("duplicate name rejected", m.equals("This room already has an item named \"chair\"."), m);
        press(waitDialog("Edit Item"), "Cancel");
        check("Desk unchanged", items().contains("Desk - 1"), items().toString());
    }

    static void tc21() {
        begin("TC-21 / FR-11", "delete item");
        selectItem("Desk");
        click(button(mapGui(), "Delete Item"));
        press(waitDialog("Confirm Delete"), "Yes");
        check("Desk removed", items().equals(List.of("Chair - 20", "Pen - 5")), items().toString());
    }

    static void tc22() {
        begin("TC-22 / FR-12", "move item");
        addRoom("Storage", 102, 50, 5);
        clickRoom(101);
        selectItem("Chair");
        click(button(mapGui(), "Move Item"));
        JDialog d = waitDialog("Move Item");
        fill(d, "102 -", 5);
        press(d, "OK");
        check("source reduced", qty(room(101), "Chair") == 15, String.valueOf(qty(room(101), "Chair")));
        check("destination increased", qty(room(102), "Chair") == 5, String.valueOf(qty(room(102), "Chair")));
    }

    static void tc23() {
        begin("TC-23 / FR-12", "move more than destination can hold");
        clickRoom(102);
        click(button(mapGui(), "Edit Room"));
        JDialog e = waitDialog("Edit Room");
        fill(e, "Storage", 102, 10, 5);
        press(e, "Save Changes");
        clickRoom(101);
        selectItem("Chair");
        click(button(mapGui(), "Move Item"));
        JDialog d = waitDialog("Move Item");
        fill(d, "102 -", 15);
        press(d, "OK");
        String m = ack("Error");
        check("error shown", m.equals("Not enough capacity in room 102 (5 units free, 15 needed)."), m);
        press(waitDialog("Move Item"), "Cancel");
        check("nothing moved", qty(room(101), "Chair") == 15 && qty(room(102), "Chair") == 5,
                qty(room(101), "Chair") + " / " + qty(room(102), "Chair"));
    }

    static void tc12() {
        begin("TC-12 / FR-5", "item capacity below stored units");
        clickRoom(101);
        click(button(mapGui(), "Edit Room"));
        JDialog d = waitDialog("Edit Room");
        fill(d, "Physics Lab", 101, 10, 20);
        press(d, "Save Changes");
        String m = ack("Error");
        check("error shown", m.equals("Item capacity cannot be less than the 20 units already stored in this room."), m);
        press(waitDialog("Edit Room"), "Cancel");
        check("capacity unchanged", edt(room(101)::getItemCapacity) == 60, null);
    }

    static void tc15() {
        begin("TC-15 / FR-8", "drag room past the edge");
        drag(101, 5000, 5000);
        Room r = room(101);
        check("room stopped at map edge", edt(r::getX) == 570 && edt(r::getY) == 400, edt(r::getX) + "," + edt(r::getY));
        check("unsaved changes shown", statusText().contains("Unsaved changes"), statusText());
    }

    static void tc24() {
        begin("TC-24 / FR-13", "save map");
        saveMapAs("tc24");
        String m = ack("Message");
        check("saved message", m.equals("Map saved successfully."), m);
        check("file written with .txt added", Files.exists(savedMaps.resolve("tc24.txt")), null);
        check("unsaved flag cleared", !statusText().contains("Unsaved"), statusText());
    }

    static void tc13() {
        begin("TC-13 / FR-6", "remove room");
        clickRoom(102);
        click(button(mapGui(), "Remove Room"));
        JDialog d = waitDialog("Confirm Remove Room");
        String m = message(d);
        check("warns about its items", m.contains("Its 1 item type(s) will be deleted too."), m.replace('\n', '|'));
        press(d, "Yes");
        check("room removed", room(102) == null && roomCount() == 1, roomCount() + " rooms");
        check("selection cleared", details().startsWith("No room selected."), details().replace('\n', '|'));
    }

    static void tc25() {
        begin("TC-25 / FR-13", "close with unsaved changes → Don't Save");
        click(button(mapGui(), "Close Map"));
        press(waitDialog("Unsaved Changes"), "Don't Save");
        String m = ack("Message");
        check("autosave message", m.equals("Your changes were saved to Saved Maps/autosave.txt."), m);
        check("autosave file exists", Files.exists(savedMaps.resolve("autosave.txt")), null);
        pause(300);
        check("back at main menu", mapGui() == null && edt(() -> button(frame, "Create Map").isShowing()), null);
    }

    static void tc10() {
        begin("TC-10 / FR-4", "16-room limit");
        click(button(frame, "Create Map"));
        pause(400);
        for (int i = 0; i < 16; i++) addRoom("R" + i, 200 + i, 10, 1);
        check("16 rooms added", roomCount() == 16, roomCount() + " rooms");
        snap(mapGui(), "04-full-map");
        click(button(mapGui(), "Add Room"));
        String m = ack("Error");
        check("17th room refused", m.equals("The map is full (16 rooms maximum). Remove a room first."), m);
        closeMapDontSave();
    }

    // ---- FR-14 load --------------------------------------------------------------

    static void tc26() {
        begin("TC-26 / FR-14", "load saved map");
        click(button(frame, "Load Map"));
        chooseFile("Load Map", "tc24.txt");
        String m = ack("Message");
        check("loaded message", m.equals("Map loaded successfully."), m);
        Room lab = room(101);
        Room store = room(102);
        check("2 rooms restored", roomCount() == 2, roomCount() + " rooms");
        check("room 101 restored", lab != null && edt(lab::getName).equals("Physics Lab")
                && edt(lab::getItemCapacity) == 60 && edt(lab::getX) == 570 && edt(lab::getY) == 400,
                lab == null ? "null" : edt(lab::toString));
        check("items restored", lab != null && qty(lab, "Chair") == 15 && qty(lab, "Pen") == 5
                && store != null && qty(store, "Chair") == 5, null);
    }

    static void tc27() {
        begin("TC-27 / FR-14", "load a non-map file");
        try {
            Files.write(savedMaps.resolve("notamap.txt"), "hello, this is not a map\n".getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) { throw new RuntimeException(e); }
        click(button(mapGui(), "Open Different Map"));
        chooseFile("Load Map", "notamap.txt");
        String m = ack("Error");
        check("rejected with message", m.equals("The selected file is not a valid map.\nMissing or unknown map header."),
                m.replace('\n', '|'));
        check("current map kept", roomCount() == 2 && room(101) != null, roomCount() + " rooms");
    }

    static void tc37() {
        begin("TC-37 / BUG-05", "map file with item quantity 0");
        try {
            List<String> lines = Files.readAllLines(savedMaps.resolve("test-map.txt"), StandardCharsets.UTF_8);
            String[] parts = lines.get(2).split("\t", -1);
            parts[2] = "0";
            lines.set(2, String.join("\t", parts));
            Files.write(savedMaps.resolve("zero-qty.txt"), lines, StandardCharsets.UTF_8);
        } catch (Exception e) { throw new RuntimeException(e); }
        click(button(mapGui(), "Open Different Map"));
        chooseFile("Load Map", "zero-qty.txt");
        String m = ack("Error");
        check("rejected with line number", m.equals("The selected file is not a valid map.\nLine 3: Item quantity must be at least 1."),
                m.replace('\n', '|'));
    }

    static void tc14() {
        begin("TC-14 / FR-7", "view room details on sample map");
        click(button(mapGui(), "Open Different Map"));
        chooseFile("Load Map", "test-map.txt");
        ack("Message");
        clickRoom(101);
        String d = details();
        check("details", d.contains("Room: TestRoom1") && d.contains("Number: 101") && d.contains("Item Capacity: 100 / 100")
                && d.contains("Person Capacity: 10") && d.contains("Different items: 4"), d.replace('\n', '|'));
        check("inventory", items().equals(List.of("TestItem1 - 5", "TestItem2 - 11", "TestItem3 - 80", "UniqueTestItem - 4")),
                items().toString());
        snap(mapGui(), "05-sample-map");
        click(button(mapGui(), "Close Map")); // not modified: closes directly
        pause(300);
        logout();
        pause(300);
    }

    // ---- FR-2 student / FR-15 / FR-16 requests ---------------------------------

    static void tc06_28_29() {
        begin("TC-06, TC-28, TC-29 / FR-2, FR-15", "student view-only + request supplies");
        login("student1", "pass1234", AccessLevel.STUDENT);
        pause(300);
        check("Create Map disabled for student", !enabled(frame, "Create Map"), null);
        click(button(frame, "Load Map"));
        chooseFile("Load Map", "test-map.txt");
        ack("Message");
        clickRoom(103);
        check("status says view only", statusText().contains("(view only)"), statusText());
        boolean editDisabled = !enabled(mapGui(), "Add Room") && !enabled(mapGui(), "Edit Room")
                && !enabled(mapGui(), "Remove Room") && !enabled(mapGui(), "New Item");
        check("editing buttons disabled", editDisabled, null);
        check("Request Supplies enabled", enabled(mapGui(), "Request Supplies"), null);
        int x0 = edt(room(101)::getX);
        drag(101, 300, 300);
        check("student cannot drag rooms", edt(room(101)::getX) == x0, String.valueOf(edt(room(101)::getX)));

        click(button(mapGui(), "Request Supplies"));
        JDialog d = waitDialog("Request Supplies");
        fill(d, "103 -", "TestItem1", 3, "lab");
        press(d, "Submit Request");
        String m = ack("Request Submitted");
        check("TC-28 request #1 submitted", m.startsWith("Request #1 submitted."), m.replace('\n', '|'));
        check("pending count on button", button(mapGui(), "Requests").getText().equals("Requests (1 pending)"),
                button(mapGui(), "Requests").getText());

        click(button(mapGui(), "Request Supplies"));
        d = waitDialog("Request Supplies");
        fill(d, "103 -", "", 1, "");
        press(d, "Submit Request");
        String m2 = ack("Error");
        check("TC-29 blank item rejected", m2.equals("Enter the item you need."), m2);
        d = waitDialog("Request Supplies");
        fill(d, "101 -", "TestItem2", 1, "");       // for TC-31 (room 101 is full)
        press(d, "Submit Request");
        ack("Request Submitted");
        click(button(mapGui(), "Request Supplies"));
        d = waitDialog("Request Supplies");
        fill(d, "104 -", "Projector", 1, "");       // for TC-32 (nobody has it)
        press(d, "Submit Request");
        ack("Request Submitted");

        click(button(mapGui(), "Requests"));
        JDialog list = waitDialog("Supply Requests");
        edtRun(() -> find(list, JList.class).get(0).setSelectedIndex(0));
        check("student cannot fulfill/deny", !enabled(list, "Fulfill...") && !enabled(list, "Deny"), null);
        snap(list.getContentPane(), "06-requests-student");
        press(list, "Close");

        saveMapAs("requests");
        String saved = ack("Message");
        check("student can save the map", saved.equals("Map saved successfully."), saved);
        click(button(mapGui(), "Close Map"));
        pause(300);
        logout();
        pause(300);
    }

    @SuppressWarnings("unchecked")
    static void tc30_31_32() {
        begin("TC-30, TC-31, TC-32 / FR-16", "admin fulfills / denies requests");
        login("admin1", "pass1234", AccessLevel.ADMIN);
        pause(300);
        click(button(frame, "Load Map"));
        chooseFile("Load Map", "requests.txt");
        ack("Message");
        check("3 pending requests loaded", button(mapGui(), "Requests").getText().equals("Requests (3 pending)"),
                button(mapGui(), "Requests").getText());

        click(button(mapGui(), "Requests"));
        JDialog list = waitDialog("Supply Requests");
        JList<SupplyRequest> jl = find(list, JList.class).get(0);

        // TC-30
        edtRun(() -> jl.setSelectedIndex(0));
        check("Fulfill enabled for admin", enabled(list, "Fulfill..."), null);
        click(button(list, "Fulfill..."));
        JDialog f = waitDialog("Fulfill Request #1");
        List<String> sources = edt(() -> {
            List<String> out = new ArrayList<>();
            JComboBox<?> box = find(f, JComboBox.class).get(0);
            for (int i = 0; i < box.getItemCount(); i++) out.add(String.valueOf(box.getItemAt(i)));
            return out;
        });
        check("TC-30 source rooms 101 and 102 offered", sources.equals(List.of("101 - TestRoom1", "102 - TestRoom2")),
                sources.toString());
        fill(f, "102 -");
        press(f, "OK");
        String m = ack("Message");
        check("TC-30 fulfilled message", m.equals("Request #1 fulfilled."), m);
        check("TC-30 items moved", qty(room(102), "TestItem1") == 96 && qty(room(103), "TestItem1") == 3,
                qty(room(102), "TestItem1") + " / " + qty(room(103), "TestItem1"));
        check("TC-30 status FULFILLED", edt(() -> jl.getModel().getElementAt(0).getStatus()) == SupplyRequest.Status.FULFILLED, null);

        // TC-31
        edtRun(() -> jl.setSelectedIndex(1));
        click(button(list, "Fulfill..."));
        JDialog f2 = waitDialog("Fulfill Request #2");
        fill(f2, "103 -");
        press(f2, "OK");
        String m2 = ack("Error");
        check("TC-31 full room rejected", m2.equals("Not enough capacity in room 101 (0 units free, 1 needed)."), m2);
        check("TC-31 still PENDING, nothing moved", edt(() -> jl.getModel().getElementAt(1).isPending())
                && qty(room(103), "TestItem2") == 20, null);

        // TC-32
        edtRun(() -> jl.setSelectedIndex(2));
        click(button(list, "Fulfill..."));
        String m3 = ack("Cannot Fulfill");
        check("TC-32 no source message", m3.equals("No other room has 1 units of \"Projector\"."), m3);
        click(button(list, "Deny"));
        press(waitDialog("Confirm Deny"), "Yes");
        check("TC-32 status DENIED", edt(() -> jl.getModel().getElementAt(2).getStatus()) == SupplyRequest.Status.DENIED, null);
        edtRun(() -> jl.setSelectedIndex(2));
        check("TC-32 buttons disabled for denied request", !enabled(list, "Fulfill...") && !enabled(list, "Deny"), null);
        snap(list.getContentPane(), "07-requests-admin");
        press(list, "Close");
        check("pending count updated", button(mapGui(), "Requests").getText().equals("Requests (1 pending)"),
                button(mapGui(), "Requests").getText());
        closeMapDontSave();
    }

    // ---- integration ---------------------------------------------------------------

    static void tc33() {
        begin("TC-33 / Integration", "create, move, save, reload, edit, remove");
        click(button(frame, "Create Map"));
        pause(400);
        addRoom("Storage", 100, 500, 0);
        addRoom("Class", 101, 50, 30);
        clickRoom(100);
        newItem("Chair", 40, "Plastic");
        selectItem("Chair");
        click(button(mapGui(), "Move Item"));
        JDialog d = waitDialog("Move Item");
        fill(d, "101 -", 10);
        press(d, "OK");
        int sx = edt(room(100)::getX), sy = edt(room(100)::getY), cx = edt(room(101)::getX), cy = edt(room(101)::getY);
        saveMapAs("tc33");
        ack("Message");
        click(button(mapGui(), "Close Map"));
        pause(300);
        click(button(frame, "Load Map"));
        chooseFile("Load Map", "tc33.txt");
        ack("Message");
        check("reloaded quantities", qty(room(100), "Chair") == 30 && qty(room(101), "Chair") == 10,
                qty(room(100), "Chair") + " / " + qty(room(101), "Chair"));
        check("reloaded positions", edt(room(100)::getX) == sx && edt(room(100)::getY) == sy
                && edt(room(101)::getX) == cx && edt(room(101)::getY) == cy, null);
        clickRoom(101);
        click(button(mapGui(), "Edit Room"));
        JDialog e = waitDialog("Edit Room");
        fill(e, "Room 101", 101, 50, 30);
        press(e, "Save Changes");
        clickRoom(100);
        click(button(mapGui(), "Remove Room"));
        press(waitDialog("Confirm Remove Room"), "Yes");
        saveMapAs("tc33b");
        ack("Message");
        try {
            supplydistribution.Map saved = MapFileIO.load(savedMaps.resolve("tc33b.txt"));
            Room only = saved.findRoom(101);
            check("tc33b has only Room 101 with Chair 10", saved.getRoomCount() == 1 && only != null
                    && only.getName().equals("Room 101") && qty(only, "Chair") == 10, saved.toString());
        } catch (Exception ex) {
            check("tc33b readable", false, ex.toString());
        }
        click(button(mapGui(), "Close Map"));
        pause(300);
        logout();
        pause(300);
    }

    @SuppressWarnings("unchecked")
    static void tc34() {
        begin("TC-34 / Integration", "student request → admin fulfills → persisted");
        login("student1", "pass1234", AccessLevel.STUDENT);
        pause(300);
        click(button(frame, "Load Map"));
        chooseFile("Load Map", "tc33.txt");
        ack("Message");
        click(button(mapGui(), "Request Supplies"));
        JDialog d = waitDialog("Request Supplies");
        fill(d, "101 -", "Chair", 5, "group work");
        press(d, "Submit Request");
        ack("Request Submitted");
        saveMapAs("tc33");
        press(waitDialog("Confirm Save"), "Yes");
        ack("Message");
        click(button(mapGui(), "Close Map"));
        pause(300);
        logout();
        pause(300);

        login("admin1", "pass1234", AccessLevel.ADMIN);
        pause(300);
        click(button(frame, "Load Map"));
        chooseFile("Load Map", "tc33.txt");
        ack("Message");
        click(button(mapGui(), "Requests"));
        JDialog list = waitDialog("Supply Requests");
        JList<SupplyRequest> jl = find(list, JList.class).get(0);
        String first = edt(() -> jl.getModel().getElementAt(0).toString());
        check("admin sees student's request", first.equals("#1 [PENDING] 5 x Chair -> Room 101 (by student1) - group work"), first);
        edtRun(() -> jl.setSelectedIndex(0));
        click(button(list, "Fulfill..."));
        JDialog f = waitDialog("Fulfill Request #1");
        fill(f, "100 -");
        press(f, "OK");
        ack("Message");
        press(list, "Close");
        check("items moved", qty(room(100), "Chair") == 25 && qty(room(101), "Chair") == 15,
                qty(room(100), "Chair") + " / " + qty(room(101), "Chair"));
        saveMapAs("tc33");
        press(waitDialog("Confirm Save"), "Yes");
        ack("Message");
        try {
            supplydistribution.Map saved = MapFileIO.load(savedMaps.resolve("tc33.txt"));
            SupplyRequest r = saved.getRequests().get(0);
            check("FULFILLED status saved", r.getStatus() == SupplyRequest.Status.FULFILLED
                    && qty(saved.findRoom(100), "Chair") == 25 && qty(saved.findRoom(101), "Chair") == 15, r.toString());
        } catch (Exception ex) {
            check("tc33 readable", false, ex.toString());
        }
    }

    static void tc35() {
        begin("TC-35 / Integration", "unsaved-changes guard");
        drag(100, 300, 300);
        check("map is modified", statusText().contains("Unsaved changes"), statusText());
        click(button(mapGui(), "Open Different Map"));
        press(waitDialog("Unsaved Changes"), "Cancel");
        check("Cancel keeps map and changes", roomCount() == 2 && statusText().contains("Unsaved changes"), statusText());
        click(button(mapGui(), "Open Different Map"));
        press(waitDialog("Unsaved Changes"), "Save Map");
        JDialog chooser = waitDialog("Save Map");
        check("Save Map opens the save dialog first", chooser != null, null);
        edtRun(() -> find(chooser, JFileChooser.class).get(0).cancelSelection());
        pause(300);
        check("cancelled save keeps map and changes", roomCount() == 2 && statusText().contains("Unsaved changes"), statusText());
    }
}
