package com.miva.slcas.utils;

import com.miva.slcas.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes the LibraryDatabase to two JSON files on disk
 * (items.json, users.json), using JsonUtil rather than an external
 * library. Every method is defensive about missing/corrupt files and
 * throws IOException up to the caller, which the GUI turns into a
 * dialog box rather than letting the app crash.
 */
public class FileHandler {

    private final Path itemsFile;
    private final Path usersFile;

    public FileHandler(String dataDirectory) {
        this.itemsFile = Path.of(dataDirectory, "items.json");
        this.usersFile = Path.of(dataDirectory, "users.json");
    }

    public Path getItemsFile() { return itemsFile; }
    public Path getUsersFile() { return usersFile; }

    // ---------------- saving ----------------

    public void saveAll(LibraryDatabase db) throws IOException {
        saveItems(db);
        saveUsers(db);
    }

    public void saveItems(LibraryDatabase db) throws IOException {
        List<Object> itemList = new ArrayList<>();
        for (LibraryItem item : db.getAllItems()) {
            itemList.add(itemToMap(item));
        }
        Files.createDirectories(itemsFile.getParent());
        Files.writeString(itemsFile, JsonUtil.write(itemList), StandardCharsets.UTF_8);
    }

    public void saveUsers(LibraryDatabase db) throws IOException {
        List<Object> userList = new ArrayList<>();
        for (UserAccount user : db.getAllUsers()) {
            userList.add(userToMap(user));
        }
        Files.createDirectories(usersFile.getParent());
        Files.writeString(usersFile, JsonUtil.write(userList), StandardCharsets.UTF_8);
    }

    // ---------------- loading ----------------

    public void loadAll(LibraryDatabase db) throws IOException {
        loadItems(db);
        loadUsers(db);
    }

    @SuppressWarnings("unchecked")
    public void loadItems(LibraryDatabase db) throws IOException {
        if (!Files.exists(itemsFile)) return;
        String text = Files.readString(itemsFile, StandardCharsets.UTF_8);
        if (text.isBlank()) return;
        List<Object> itemList = (List<Object>) JsonUtil.parse(text);
        int maxSeen = 0;
        for (Object o : itemList) {
            Map<String, Object> map = (Map<String, Object>) o;
            LibraryItem item = mapToItem(map);
            db.addItem(item);
            maxSeen = Math.max(maxSeen, extractNumericSuffix(item.getId()));
        }
        IDGenerator.fastForwardItemCounter(maxSeen);
    }

    @SuppressWarnings("unchecked")
    public void loadUsers(LibraryDatabase db) throws IOException {
        if (!Files.exists(usersFile)) return;
        String text = Files.readString(usersFile, StandardCharsets.UTF_8);
        if (text.isBlank()) return;
        List<Object> userList = (List<Object>) JsonUtil.parse(text);
        int maxSeen = 0;
        for (Object o : userList) {
            Map<String, Object> map = (Map<String, Object>) o;
            UserAccount user = mapToUser(map);
            db.addUser(user);
            maxSeen = Math.max(maxSeen, extractNumericSuffix(user.getUserId()));
        }
        IDGenerator.fastForwardUserCounter(maxSeen);
    }

    private int extractNumericSuffix(String id) {
        try {
            String digits = id.replaceAll("[^0-9]", "");
            return digits.isEmpty() ? 0 : Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ---------------- item <-> map ----------------

    private Map<String, Object> itemToMap(LibraryItem item) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("category", item.getCategory());
        map.put("id", item.getId());
        map.put("title", item.getTitle());
        map.put("author", item.getAuthor());
        map.put("year", (double) item.getYear());
        map.put("available", item.isAvailable());
        map.put("borrowedByUserId", item.getBorrowedByUserId());
        map.put("borrowDate", item.getBorrowDate() == null ? null : item.getBorrowDate().toString());
        map.put("dueDate", item.getDueDate() == null ? null : item.getDueDate().toString());
        map.put("timesBorrowed", (double) item.getTimesBorrowed());
        map.put("reservationQueue", new ArrayList<>(item.getReservationQueue()));

        if (item instanceof Book b) {
            map.put("isbn", b.getIsbn());
            map.put("genre", b.getGenre());
        } else if (item instanceof Magazine m) {
            map.put("issueNumber", (double) m.getIssueNumber());
            map.put("publisher", m.getPublisher());
        } else if (item instanceof Journal j) {
            map.put("volume", j.getVolume());
            map.put("issn", j.getIssn());
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    private LibraryItem mapToItem(Map<String, Object> map) {
        String category = (String) map.get("category");
        String id = (String) map.get("id");
        String title = (String) map.get("title");
        String author = (String) map.get("author");
        int year = ((Double) map.get("year")).intValue();

        LibraryItem item = switch (category) {
            case "Book" -> new Book(id, title, author, year,
                    (String) map.get("isbn"), (String) map.get("genre"));
            case "Magazine" -> new Magazine(id, title, author, year,
                    ((Double) map.get("issueNumber")).intValue(), (String) map.get("publisher"));
            case "Journal" -> new Journal(id, title, author, year,
                    (String) map.get("volume"), (String) map.get("issn"));
            default -> throw new IllegalArgumentException("Unknown item category: " + category);
        };

        boolean available = (Boolean) map.get("available");
        String borrowedBy = (String) map.get("borrowedByUserId");
        LocalDate borrowDate = parseDate((String) map.get("borrowDate"));
        LocalDate dueDate = parseDate((String) map.get("dueDate"));
        int timesBorrowed = map.get("timesBorrowed") == null ? 0 : ((Double) map.get("timesBorrowed")).intValue();
        item.restoreState(available, borrowedBy, borrowDate, dueDate, timesBorrowed);

        List<Object> queue = (List<Object>) map.get("reservationQueue");
        if (queue != null) {
            for (Object userId : queue) {
                item.addReservation((String) userId);
            }
        }
        return item;
    }

    // ---------------- user <-> map ----------------

    private Map<String, Object> userToMap(UserAccount user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("userId", user.getUserId());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("role", user.getRole().name());

        List<Object> history = new ArrayList<>();
        for (BorrowRecord r : user.getBorrowHistory()) {
            Map<String, Object> recordMap = new LinkedHashMap<>();
            recordMap.put("itemId", r.getItemId());
            recordMap.put("itemTitle", r.getItemTitle());
            recordMap.put("borrowDate", r.getBorrowDate().toString());
            recordMap.put("dueDate", r.getDueDate().toString());
            recordMap.put("returnDate", r.getReturnDate() == null ? null : r.getReturnDate().toString());
            history.add(recordMap);
        }
        map.put("borrowHistory", history);
        return map;
    }

    @SuppressWarnings("unchecked")
    private UserAccount mapToUser(Map<String, Object> map) {
        String userId = (String) map.get("userId");
        String name = (String) map.get("name");
        String email = (String) map.get("email");
        UserAccount.Role role = UserAccount.Role.valueOf((String) map.get("role"));
        UserAccount user = new UserAccount(userId, name, email, role);

        List<Object> history = (List<Object>) map.get("borrowHistory");
        if (history != null) {
            for (Object o : history) {
                Map<String, Object> recordMap = (Map<String, Object>) o;
                user.recordBorrow(
                        (String) recordMap.get("itemId"),
                        (String) recordMap.get("itemTitle"),
                        parseDate((String) recordMap.get("borrowDate")),
                        parseDate((String) recordMap.get("dueDate")));
                String returnDateStr = (String) recordMap.get("returnDate");
                if (returnDateStr != null) {
                    user.recordReturn((String) recordMap.get("itemId"), parseDate(returnDateStr));
                }
            }
        }
        return user;
    }

    private LocalDate parseDate(String s) {
        return s == null ? null : LocalDate.parse(s);
    }
}
