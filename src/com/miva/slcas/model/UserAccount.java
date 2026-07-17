package com.miva.slcas.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserAccount {

    public enum Role { MEMBER, ADMIN }

    private final String userId;
    private String name;
    private String email;
    private Role role;

    // composition: a UserAccount HAS-A borrowing history, it isn't one
    private final List<BorrowRecord> borrowHistory = new ArrayList<>();

    public UserAccount(String userId, String name, String email, Role role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public void recordBorrow(String itemId, String itemTitle, LocalDate borrowDate, LocalDate dueDate) {
        borrowHistory.add(new BorrowRecord(itemId, itemTitle, borrowDate, dueDate));
    }

    public void recordReturn(String itemId, LocalDate returnDate) {
        for (int i = borrowHistory.size() - 1; i >= 0; i--) {
            BorrowRecord r = borrowHistory.get(i);
            if (r.getItemId().equals(itemId) && r.isOpen()) {
                r.markReturned(returnDate);
                return;
            }
        }
    }

    public List<BorrowRecord> getOpenLoans() {
        List<BorrowRecord> open = new ArrayList<>();
        for (BorrowRecord r : borrowHistory) {
            if (r.isOpen()) open.add(r);
        }
        return open;
    }

    public List<BorrowRecord> getOverdueLoans(LocalDate today) {
        List<BorrowRecord> overdue = new ArrayList<>();
        for (BorrowRecord r : borrowHistory) {
            if (r.isOverdue(today)) overdue.add(r);
        }
        return overdue;
    }

    public List<BorrowRecord> getBorrowHistory() {
        return borrowHistory;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isAdmin() { return role == Role.ADMIN; }

    @Override
    public String toString() {
        return name + " (" + userId + ") - " + role;
    }
}
