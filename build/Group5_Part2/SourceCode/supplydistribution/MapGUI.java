package supplydistribution;
import javax.swing.*;
//import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

/// frontend file

/**
 * Room Supply Distribution System - Map screen.
 */
public class MapGUI extends JPanel {
    private static final long serialVersionUID = 1L;
    //unused due to AccessLevel.java
    //private static final String ROLE_STUDENT = "Student";
    private static final Color SELECTED_FILL = new Color(168, 215, 178);
    private static final Color SELECTED_BORDER = new Color(40, 110, 60);

    /** Called by the Add Room / Edit Room dialog; throws IllegalArgumentException if input is invalid. */
    private interface RoomAction {
        void apply(String name, int number, int itemCapacity, int personCapacity);
    }

    /** Called by the New Item / Edit Item dialog; throws IllegalArgumentException if input is invalid. */
    private interface ItemAction {
        void apply(Item item);
    }

    private final AccessLevel role;
    private final String username;
    private final boolean canEdit;
    private final Runnable onClose;

    private RoomManager manager = new RoomManager(new Map()); // replaced when a map is loaded
    private Room selected;
    private Room listedRoom;   // room whose items are currently in the list
    private boolean dirty;         // unsaved changes?

    private final MapCanvas canvas = new MapCanvas();
    private final JTextArea details = new JTextArea();
    private final DefaultListModel<Item> itemListModel = new DefaultListModel<>();
    private final JList<Item> itemList = new JList<>(itemListModel);
    private final JLabel status = new JLabel();

    private JButton addRoomButton;
    private JButton editRoomButton;
    private JButton removeRoomButton;
    private JButton newItemButton;
    private JButton editItemButton;
    private JButton deleteItemButton;
    private JButton moveItemButton;
    private JButton requestButton;
    private JButton viewRequestsButton;

    /**
     * @param user         the logged-in user (a STUDENT can view the map and request supplies only)
     * @param loadExisting true = ask for a map file right away; false = start a new map
     * @param onClose      run when the user closes the map (or cancels the initial load)
     */
    public MapGUI(User user, boolean loadExisting, Runnable onClose) {
        super(new BorderLayout(8, 8));
        this.role = user.getRole();
        this.username = user.getUsername();
        this.canEdit = !AccessLevel.STUDENT.equals(role);
        this.onClose = onClose != null ? onClose : () -> { };
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(buildToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(canvas), BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);
        status.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));
        add(status, BorderLayout.SOUTH);

        if (loadExisting) {
            // Later, so the panel is already on screen when the file chooser opens.
            SwingUtilities.invokeLater(() -> {
                if (!loadMapFromChooser()) this.onClose.run();
            });
        }
        // A new map starts blank (no default room).
        refreshAll();
    }

    // ======================================================================
    // Building the screen
    // ======================================================================

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        addRoomButton = new JButton("Add Room");
        editRoomButton = new JButton("Edit Room");
        removeRoomButton = new JButton("Remove Room");
        JButton exportButton = new JButton("Save Map");
        JButton openButton = new JButton("Open Different Map");
        JButton closeButton = new JButton("Close Map");
        requestButton = new JButton("Request Supplies");
        viewRequestsButton = new JButton("Requests");
        bar.add(addRoomButton);
        bar.add(editRoomButton);
        bar.add(removeRoomButton);
        bar.add(Box.createHorizontalStrut(16));
        bar.add(requestButton);
        bar.add(viewRequestsButton);
        bar.add(Box.createHorizontalStrut(16));
        bar.add(exportButton);
        bar.add(openButton);
        bar.add(closeButton);

        addRoomButton.addActionListener(e -> addRoom());
        editRoomButton.addActionListener(e -> editRoom());
        removeRoomButton.addActionListener(e -> removeRoom());
        exportButton.addActionListener(e -> exportMap());
        openButton.addActionListener(e -> openDifferentMap());
        closeButton.addActionListener(e -> closeMap());
        requestButton.addActionListener(e -> requestSupplies());
        viewRequestsButton.addActionListener(e -> viewRequests());
        return bar;
    }

    private JPanel buildSidePanel() {
        JPanel side = new JPanel(new BorderLayout(6, 6));
        side.setPreferredSize(new Dimension(250, 0));

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setRows(7);
        details.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane detailsPane = new JScrollPane(details);
        detailsPane.setBorder(BorderFactory.createTitledBorder("Room Details"));

        newItemButton = new JButton("New Item");
        editItemButton = new JButton("Edit Item");
        deleteItemButton = new JButton("Delete Item");
        moveItemButton = new JButton("Move Item");
        newItemButton.addActionListener(e -> newItem());
        editItemButton.addActionListener(e -> editItem());
        deleteItemButton.addActionListener(e -> deleteItem());
        moveItemButton.addActionListener(e -> moveItem());

        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemList.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean hasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, hasFocus);
                if (value instanceof Item) {
                    Item item = (Item) value;
                    label.setText(item.getName() + " - " + item.getQuantity());
                    label.setToolTipText(item.getDescription().isEmpty() ? null : item.getDescription());
                }
                return label;
            }
        });
        itemList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateButtons();
        });
        JScrollPane itemPane = new JScrollPane(itemList);
        itemPane.setBorder(BorderFactory.createTitledBorder("Inventory (hover for description)"));

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.add(newItemButton);
        buttons.add(editItemButton);
        buttons.add(deleteItemButton);
        buttons.add(moveItemButton);

        side.add(detailsPane, BorderLayout.NORTH);
        side.add(itemPane, BorderLayout.CENTER);
        side.add(buttons, BorderLayout.SOUTH);
        return side;
    }

    // ======================================================================
    // Refreshing the screen
    // ======================================================================

    private void select(Room room) {
        selected = room;
        refreshAll();
    }

    /** Call after any change to the map data. */
    private void changed() {
        dirty = true;
        refreshAll();
    }

    private void refreshAll() {
        refreshDetails();
        updateButtons();
        updateStatus();
        canvas.repaint();
    }

    private void refreshDetails() {
        int keep = (listedRoom == selected) ? itemList.getSelectedIndex() : -1;
        itemListModel.clear();
        listedRoom = selected;
        if (selected == null) {
            details.setText("No room selected.\n\nClick a room on the map to see its details.");
            return;
        }
        details.setText("Room: " + selected.getName()
                + "\nNumber: " + selected.getNumber()
                + "\nItem Capacity: " + selected.totalQuantity() + " / " + selected.getItemCapacity()
                + "\nPerson Capacity: " + selected.getPersonCapacity()
                + "\nDifferent items: " + selected.getItems().size());
        for (Item item : selected.getItems()) itemListModel.addElement(item);
        if (keep >= 0 && keep < itemListModel.size()) itemList.setSelectedIndex(keep);
    }

    private void updateButtons() {
        boolean hasRoom = selected != null;
        boolean hasItem = hasRoom && itemList.getSelectedIndex() >= 0;
        addRoomButton.setEnabled(canEdit);
        editRoomButton.setEnabled(canEdit && hasRoom);
        removeRoomButton.setEnabled(canEdit && hasRoom);
        newItemButton.setEnabled(canEdit && hasRoom);
        editItemButton.setEnabled(canEdit && hasItem);
        deleteItemButton.setEnabled(canEdit && hasItem);
        moveItemButton.setEnabled(canEdit && hasItem && manager.getRooms().size() > 1);
        requestButton.setEnabled(!manager.getRooms().isEmpty()); // every role may request
        int pending = manager.pendingRequestCount();
        viewRequestsButton.setText(pending > 0 ? "Requests (" + pending + " pending)" : "Requests");
    }

    private void updateStatus() {
        status.setText("Access level: " + role + (canEdit ? "" : " (view only)")
                + "   |   Rooms: " + manager.getRooms().size() + "/" + Map.MAX_ROOMS
                + (dirty ? "   |   Unsaved changes" : ""));
    }

    // ======================================================================
    // Rooms
    // ======================================================================

    private void addRoom() {
        try {
            manager.checkCanAddRoom(); // say "map full" before showing the form
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
            return;
        }
        promptRoom("Add Room", "Confirm Room Creation", null, (name, number, itemCap, personCap) -> {
            selected = manager.addRoom(name, number, itemCap, personCap);
            changed();
        });
    }

    private void editRoom() {
        if (selected == null) return;
        promptRoom("Edit Room", "Save Changes", selected, (name, number, itemCap, personCap) -> {
            manager.editRoom(selected, name, number, itemCap, personCap);
            changed();
        });
    }

    private void removeRoom() {
        if (selected == null) return;
        int count = selected.getItems().size();
        String message = "Remove room " + selected + "?"
                + (count > 0 ? "\nIts " + count + " item type(s) will be deleted too." : "");
        if (JOptionPane.showConfirmDialog(this, message, "Confirm Remove Room",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        manager.removeRoom(selected);
        selected = null;
        changed();
    }

    /** Shows the room form until the input is accepted by the action (true) or the user cancels (false). */
    private boolean promptRoom(String title, String confirmLabel, Room existing, RoomAction action) {
        JTextField name = new JTextField(existing == null ? "" : existing.getName());
        JSpinner number = new JSpinner(new SpinnerNumberModel(
                existing == null ? manager.nextRoomNumber() : existing.getNumber(), 0, Room.MAX_NUMBER, 1));
        JSpinner itemCap = new JSpinner(new SpinnerNumberModel(
                existing == null ? 100 : existing.getItemCapacity(), 0, Room.MAX_CAPACITY, 1));
        JSpinner personCap = new JSpinner(new SpinnerNumberModel(
                existing == null ? 10 : existing.getPersonCapacity(), 0, Room.MAX_CAPACITY, 1));
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Room Name:"));
        form.add(name);
        form.add(new JLabel("Room Number:"));
        form.add(number);
        form.add(new JLabel("Item Capacity (units):"));
        form.add(itemCap);
        form.add(new JLabel("Person Capacity:"));
        form.add(personCap);

        Object[] options = {confirmLabel, "Cancel"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(this, form, title, JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice != 0) return false;
            try {
                action.apply(name.getText(), spinnerValue(number), spinnerValue(itemCap), spinnerValue(personCap));
                return true;
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        }
    }

    // ======================================================================
    // Items
    // ======================================================================

    private void newItem() {
        if (selected == null) return;
        promptItem("New Item (free capacity: " + selected.remainingCapacity() + ")", "Confirm", null, item -> {
            selected.addItem(item);
            changed();
        });
    }

    private void editItem() {
        int index = itemList.getSelectedIndex();
        if (selected == null || index < 0) return;
        Item existing = selected.getItems().get(index);
        promptItem("Edit Item", "Save Changes", existing, item -> {
            selected.replaceItem(index, item);
            changed();
        });
    }

    private void deleteItem() {
        int index = itemList.getSelectedIndex();
        if (selected == null || index < 0) return;
        if (JOptionPane.showConfirmDialog(this, "Delete selected item?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        selected.removeItem(index);
        changed();
    }

    /** Moves some (or all) units of the selected item to another room. */
    private void moveItem() {
        Room source = selected;
        int index = itemList.getSelectedIndex();
        if (source == null || index < 0) return;
        Item item = source.getItems().get(index);

        List<Room> targets = new ArrayList<>(manager.getRooms());
        targets.remove(source);
        if (targets.isEmpty()) {
            error("Add another room first.");
            return;
        }
        String[] labels = new String[targets.size()];
        for (int i = 0; i < labels.length; i++) {
            Room t = targets.get(i);
            labels[i] = t + "  (free: " + t.remainingCapacity() + ")";
        }
        JComboBox<String> destination = new JComboBox<>(labels);
        JSpinner amount = new JSpinner(new SpinnerNumberModel(1, 1, item.getQuantity(), 1));
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Move \"" + item.getName() + "\" to:"));
        form.add(destination);
        form.add(new JLabel("Amount (1 to " + item.getQuantity() + "):"));
        form.add(amount);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Move Item",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            Room target = targets.get(destination.getSelectedIndex());
            int n = spinnerValue(amount);
            try {
                manager.moveItem(source, index, target, n); // nothing changes if this throws
                changed();
                return;
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        }
    }

    /** Shows the item form until the action accepts it (true) or the user cancels (false). */
    private boolean promptItem(String title, String confirmLabel, Item existing, ItemAction action) {
        JTextField name = new JTextField(existing == null ? "" : existing.getName());
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(
                existing == null ? 1 : existing.getQuantity(), 1, Item.MAX_QUANTITY, 1));
        JTextField description = new JTextField(existing == null ? "" : existing.getDescription());
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Item Name:"));
        form.add(name);
        form.add(new JLabel("Quantity:"));
        form.add(quantity);
        form.add(new JLabel("Description:"));
        form.add(description);

        Object[] options = {confirmLabel, "Cancel"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(this, form, title, JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice != 0) return false;
            try {
                action.apply(new Item(name.getText(), spinnerValue(quantity), description.getText()));
                return true;
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        }
    }

    // ======================================================================
    // Supply requests
    // ======================================================================

    /** Any user: ask for units of an item to be delivered to a room. */
    private void requestSupplies() {
        List<Room> rooms = manager.getRooms();
        if (rooms.isEmpty()) return;
        JComboBox<Room> room = new JComboBox<>(rooms.toArray(new Room[0]));
        if (selected != null) room.setSelectedItem(selected);
        JTextField itemName = new JTextField();
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, Item.MAX_QUANTITY, 1));
        JTextField reason = new JTextField();
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Deliver to room:"));
        form.add(room);
        form.add(new JLabel("Item needed:"));
        form.add(itemName);
        form.add(new JLabel("Quantity:"));
        form.add(quantity);
        form.add(new JLabel("Reason (optional):"));
        form.add(reason);

        Object[] options = {"Submit Request", "Cancel"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(this, form, "Request Supplies", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice != 0) return;
            try {
                Room target = (Room) room.getSelectedItem();
                SupplyRequest request = manager.submitRequest(username, target.getNumber(),
                        itemName.getText(), spinnerValue(quantity), reason.getText());
                changed();
                JOptionPane.showMessageDialog(this, "Request #" + request.getId() + " submitted.\n"
                        + "Save the map so Faculty/Admin users can see it.", "Request Submitted",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        }
    }

    /** Lists all requests; Faculty/Admin users can fulfill or deny pending ones. */
    private void viewRequests() {
        DefaultListModel<SupplyRequest> model = new DefaultListModel<>();
        JList<SupplyRequest> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setVisibleRowCount(12);
        Runnable reload = () -> {
            int keep = list.getSelectedIndex();
            model.clear();
            for (SupplyRequest r : manager.getMap().getRequests()) model.addElement(r);
            if (keep >= 0 && keep < model.size()) list.setSelectedIndex(keep);
        };
        reload.run();

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Supply Requests",
                Dialog.ModalityType.APPLICATION_MODAL);
        JButton fulfill = new JButton("Fulfill...");
        JButton deny = new JButton("Deny");
        JButton close = new JButton("Close");
        Runnable updateRequestButtons = () -> {
            SupplyRequest r = list.getSelectedValue();
            boolean actionable = canEdit && r != null && r.isPending();
            fulfill.setEnabled(actionable);
            deny.setEnabled(actionable);
        };
        list.addListSelectionListener(e -> updateRequestButtons.run());
        updateRequestButtons.run();

        fulfill.addActionListener(e -> {
            fulfillRequest(dialog, list.getSelectedValue());
            reload.run();
            updateRequestButtons.run();
        });
        deny.addActionListener(e -> {
            SupplyRequest r = list.getSelectedValue();
            if (r == null || JOptionPane.showConfirmDialog(dialog, "Deny request #" + r.getId() + "?",
                    "Confirm Deny", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                manager.denyRequest(r);
                changed();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            reload.run();
            updateRequestButtons.run();
        });
        close.addActionListener(e -> dialog.dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        buttons.add(fulfill);
        buttons.add(deny);
        buttons.add(close);
        String hint = model.isEmpty() ? "No requests yet. Use \"Request Supplies\" to make one."
                : canEdit ? "Select a pending request, then Fulfill (moves the items) or Deny."
                : "Faculty and Admin users fulfill or deny requests.";
        JLabel hintLabel = new JLabel(hint);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));

        JPanel content = new JPanel(new BorderLayout(6, 6));
        content.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        content.add(hintLabel, BorderLayout.NORTH);
        content.add(new JScrollPane(list), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setSize(620, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true); // blocks until closed
    }

    /** Asks which room to take the items from, then moves them to the requesting room. */
    private void fulfillRequest(Component parent, SupplyRequest request) {
        if (request == null) return;
        List<Room> sources = manager.possibleSources(request);
        if (sources.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No other room has " + request.getQuantity()
                    + " units of \"" + request.getItemName() + "\".", "Cannot Fulfill", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JComboBox<Room> source = new JComboBox<>(sources.toArray(new Room[0]));
        JPanel form = new JPanel(new GridLayout(1, 2, 8, 8));
        form.add(new JLabel("Take " + request.getQuantity() + " x " + request.getItemName() + " from:"));
        form.add(source);
        if (JOptionPane.showConfirmDialog(parent, form, "Fulfill Request #" + request.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            manager.fulfillRequest(request, (Room) source.getSelectedItem());
            changed();
            JOptionPane.showMessageDialog(parent, "Request #" + request.getId() + " fulfilled.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ======================================================================
    // Export / load / close
    // ======================================================================

    /** @return true if the map was saved */
    private boolean exportMap() {
        File directory = new File(MapFileIO.FOLDER).getAbsoluteFile();
        if (!directory.exists() && !directory.mkdirs()) {
            error("Could not create the " + MapFileIO.FOLDER + " folder.");
            return false;
        }
        JFileChooser chooser = new JFileChooser(directory);
        chooser.setDialogTitle("Save Map");
        chooser.setFileFilter(new FileNameExtensionFilter("Map files (*.txt)", "txt"));
        chooser.setSelectedFile(new File(directory, "my-map.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;

        File chosen = chooser.getSelectedFile().getAbsoluteFile();
        if (!chosen.getName().toLowerCase().endsWith(".txt")) {
            chosen = new File(chosen.getParentFile(), chosen.getName() + ".txt");
        }
        Path file = chosen.toPath();
        if (Files.exists(file) && JOptionPane.showConfirmDialog(this, "Overwrite existing file?",
                "Confirm Save", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return false;
        try {
            MapFileIO.save(file, manager.getMap());
        } catch (IOException ex) {
            error("Export failed: " + ex.getMessage());
            return false;
        }
        dirty = false;
        refreshAll();
        JOptionPane.showMessageDialog(this, "Map saved successfully.");
        return true;
    }

    /** @return true if a map was loaded; false if cancelled or the file was not a valid map */
    private boolean loadMapFromChooser() {
        JFileChooser chooser = new JFileChooser(new File(MapFileIO.FOLDER).getAbsoluteFile());
        chooser.setDialogTitle("Load Map");
        chooser.setFileFilter(new FileNameExtensionFilter("Map files (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return false;
        try {
            manager = new RoomManager(MapFileIO.load(chooser.getSelectedFile().toPath()));
            selected = null;
            dirty = false;
            refreshAll();
            JOptionPane.showMessageDialog(this, "Map loaded successfully.");
            return true;
        } catch (IOException ex) {
            error("The selected file is not a valid map.\n" + ex.getMessage());
            return false;
        }
    }

    private void openDifferentMap() {
        if (!resolveUnsavedChanges()) return;
        loadMapFromChooser();
    }

    private void closeMap() {
        if (resolveUnsavedChanges()) onClose.run();
    }

    /**
     * If there are unsaved changes, lets the user export, or continue (which writes an
     * autosave file), or cancel.
     * @return true if it is safe to leave the current map
     */
    private boolean resolveUnsavedChanges() {
        if (!dirty) return true;
        Object[] options = {"Save Map", "Don't Save", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
                "This map has unsaved changes.\n\"Don't Save\" keeps a copy in "
                        + MapFileIO.FOLDER + "/" + MapFileIO.AUTOSAVE_FILE + ".",
                "Unsaved Changes", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[0]);
        if (choice == 0) return exportMap(); // "Save Map"
        if (choice == 1) return autosave();
        return false;
    }

    private boolean autosave() {
        try {
            MapFileIO.save(Paths.get(MapFileIO.FOLDER, MapFileIO.AUTOSAVE_FILE), manager.getMap());
        } catch (IOException ex) {
            error("Autosave failed: " + ex.getMessage());
            return false;
        }
        dirty = false;
        JOptionPane.showMessageDialog(this, "Your changes were saved to "
                + MapFileIO.FOLDER + "/" + MapFileIO.AUTOSAVE_FILE + ".");
        return true;
    }

    // ======================================================================
    // Small helpers
    // ======================================================================

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Reads a spinner, committing any text the user typed but has not confirmed yet. */
    private static int spinnerValue(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException ignored) {
            // keep the last valid value
        }
        return ((Number) spinner.getValue()).intValue();
    }

    private static String fit(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) return text;
        String shortened = text;
        while (shortened.length() > 1 && fm.stringWidth(shortened + "...") > maxWidth) {
            shortened = shortened.substring(0, shortened.length() - 1);
        }
        return shortened + "...";
    }

    // ======================================================================
    // The map itself
    // ======================================================================

    /** Draws the rooms as rectangles; click to select, drag to move (when editing is allowed). */
    private class MapCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        private Room dragging;
        private int offsetX;
        private int offsetY;
        private boolean moved;

        MapCanvas() {
            setPreferredSize(new Dimension(Map.WIDTH, Map.HEIGHT));
            setBackground(new Color(245, 245, 240));
            setBorder(BorderFactory.createLineBorder(Color.GRAY));
            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    Room hit = manager.getMap().roomAt(e.getX(), e.getY());
                    select(hit); // clicking empty space deselects
                    if (hit != null && canEdit) {
                        dragging = hit;
                        offsetX = e.getX() - hit.getX();
                        offsetY = e.getY() - hit.getY();
                        moved = false;
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (dragging == null) return;
                    dragging.moveTo(e.getX() - offsetX, e.getY() - offsetY);
                    moved = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (dragging != null && moved) changed();
                    dragging = null;
                    moved = false;
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Font normal = getFont();
            Font bold = normal.deriveFont(Font.BOLD);

            if (manager.getRooms().isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("No rooms on this map yet.", 20, 30);
            }
            for (Room room : manager.getRooms()) {
                boolean isSelected = room == selected;
                int x = room.getX();
                int y = room.getY();
                g2.setColor(isSelected ? SELECTED_FILL : Color.WHITE);
                g2.fillRoundRect(x, y, Room.WIDTH, Room.HEIGHT, 12, 12);
                g2.setColor(isSelected ? SELECTED_BORDER : Color.DARK_GRAY);
                g2.setStroke(new BasicStroke(isSelected ? 3f : 1.5f));
                g2.drawRoundRect(x, y, Room.WIDTH, Room.HEIGHT, 12, 12);

                g2.setColor(Color.BLACK);
                g2.setFont(bold);
                drawCentered(g2, room.getName(), x, y + 30);
                g2.setFont(normal);
                drawCentered(g2, "Room " + room.getNumber(), x, y + 52);
                drawCentered(g2, "Items: " + room.totalQuantity() + "/" + room.getItemCapacity(), x, y + 72);
            }
            g2.dispose();
        }

        private void drawCentered(Graphics2D g2, String text, int roomX, int baselineY) {
            FontMetrics fm = g2.getFontMetrics();
            String shown = fit(text, fm, Room.WIDTH - 12);
            g2.drawString(shown, roomX + (Room.WIDTH - fm.stringWidth(shown)) / 2, baselineY);
        }
    }
}
