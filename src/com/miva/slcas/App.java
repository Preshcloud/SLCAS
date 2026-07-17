package com.miva.slcas;

import com.miva.slcas.controller.BorrowController;
import com.miva.slcas.controller.LibraryManager;
import com.miva.slcas.gui.MainWindow;
import com.miva.slcas.gui.UITheme;
import com.miva.slcas.model.*;
import com.miva.slcas.utils.FileHandler;
import com.miva.slcas.utils.IDGenerator;

import javax.swing.*;
import java.io.IOException;

/**
 * Composition root: builds the database, controllers, and file handler,
 * loads any saved data, seeds a small demo catalogue the first time the
 * app runs with nothing on disk yet, and hands off to the Swing GUI.
 */
public class App {

    public static void main(String[] args) {
        UITheme.apply();

        LibraryDatabase database = new LibraryDatabase();
        LibraryManager manager = new LibraryManager(database);
        FileHandler fileHandler = new FileHandler("data");

        try {
            fileHandler.loadAll(database);
        } catch (IOException e) {
            System.err.println("Could not load saved data, starting fresh: " + e.getMessage());
        }

        if (database.getItemCount() == 0) {
            seedDemoData(database);
        }

        BorrowController borrowController = new BorrowController(database, manager.getMostFrequentCache());

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(manager, borrowController, fileHandler);
            window.setVisible(true);
        });
    }

    private static void seedDemoData(LibraryDatabase database) {
        database.addItem(new Book(IDGenerator.nextItemId("BK"), "Clean Code", "Robert C. Martin", 2008, "9780132350884", "Software Engineering"));
        database.addItem(new Book(IDGenerator.nextItemId("BK"), "Things Fall Apart", "Chinua Achebe", 1958, "9780385474542", "Fiction"));
        database.addItem(new Book(IDGenerator.nextItemId("BK"), "Introduction to Algorithms", "Thomas H. Cormen", 2009, "9780262033848", "Computer Science"));
        database.addItem(new Magazine(IDGenerator.nextItemId("MG"), "National Geographic", "Various", 2023, 245, "National Geographic Society"));
        database.addItem(new Magazine(IDGenerator.nextItemId("MG"), "TIME", "Various", 2023, 12, "TIME USA"));
        database.addItem(new Journal(IDGenerator.nextItemId("JN"), "Journal of Machine Learning Research", "Various Authors", 2022, "Vol. 23", "1533-7928"));
        database.addItem(new Journal(IDGenerator.nextItemId("JN"), "ACM Transactions on Software Engineering", "Various Authors", 2021, "Vol. 30", "1049-331X"));

        database.addUser(new UserAccount(IDGenerator.nextUserId(), "Ada Obi", "ada.obi@miva.edu.ng", UserAccount.Role.MEMBER));
        database.addUser(new UserAccount(IDGenerator.nextUserId(), "Femi Balogun", "femi.balogun@miva.edu.ng", UserAccount.Role.MEMBER));
        database.addUser(new UserAccount(IDGenerator.nextUserId(), "Chika Nwosu", "chika.nwosu@miva.edu.ng", UserAccount.Role.ADMIN));
    }
}
