package com.miva.slcas.tools;

import com.miva.slcas.controller.BorrowController;
import com.miva.slcas.controller.LibraryManager;
import com.miva.slcas.controller.SortEngine;
import com.miva.slcas.gui.AdminPanel;
import com.miva.slcas.gui.MainWindow;
import com.miva.slcas.model.*;
import com.miva.slcas.utils.FileHandler;
import com.miva.slcas.utils.IDGenerator;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;

/**
 * Build-time helper (NOT part of the submitted application) that drives
 * the real GUI with java.awt.Robot to capture genuine screenshots of each
 * screen for the submission package, running headless under Xvfb.
 */
public class ScreenshotDriver {

    public static void main(String[] args) throws Exception {
        String outDir = args.length > 0 ? args[0] : "screenshots";
        new File(outDir).mkdirs();

        LibraryDatabase database = new LibraryDatabase();
        LibraryManager manager = new LibraryManager(database);
        FileHandler fileHandler = new FileHandler("screenshot_data");

        seed(database);
        BorrowController borrowController = new BorrowController(database, manager.getMostFrequentCache());

        // borrow a couple of items so the table shows colour-coded rows,
        // and force one to be overdue for the "red row" screenshot
        String u1 = database.getAllUsers().get(0).getUserId();
        String u2 = database.getAllUsers().get(1).getUserId();
        String firstBookId = database.getAllItems().get(0).getId();
        String secondBookId = database.getAllItems().get(1).getId();
        borrowController.borrow(u1, firstBookId);
        borrowController.borrow(u2, secondBookId);
        // push the second loan's due date into the past to demonstrate the overdue styling
        LibraryItem overdueItem = database.findItemById(secondBookId);
        overdueItem.restoreState(false, u2, LocalDate.now().minusDays(20), LocalDate.now().minusDays(6), overdueItem.getTimesBorrowed());

        MainWindow[] windowHolder = new MainWindow[1];
        SwingUtilities.invokeAndWait(() -> {
            MainWindow window = new MainWindow(manager, borrowController, fileHandler);
            window.setVisible(true);
            window.enterDashboard();
            windowHolder[0] = window;
        });
        MainWindow window = windowHolder[0];
        Robot robot = new Robot();
        Thread.sleep(600);

        capture(robot, window, outDir + "/01_view_items.png");

        SwingUtilities.invokeAndWait(() -> window.selectTab(1));
        Thread.sleep(300);
        capture(robot, window, outDir + "/02_borrow_return.png");

        SwingUtilities.invokeAndWait(() -> {
            window.selectTab(2);
            window.getAdminPanel().showCard("Add Item");
        });
        Thread.sleep(300);
        capture(robot, window, outDir + "/03_admin_add_item.png");

        SwingUtilities.invokeAndWait(() -> {
            window.getAdminPanel().showCard("Reports");
            window.getAdminPanel().refreshCategoryReportForDemo();
        });
        Thread.sleep(300);
        capture(robot, window, outDir + "/04_admin_reports.png");

        SwingUtilities.invokeAndWait(() -> window.selectTab(3));
        Thread.sleep(300);
        capture(robot, window, outDir + "/05_search_sort.png");

        System.out.println("Screenshots written to " + outDir);
        System.exit(0);
    }

    private static void capture(Robot robot, JFrame frame, String path) throws Exception {
        Rectangle bounds = frame.getBounds();
        BufferedImageWrapper.save(robot.createScreenCapture(bounds), path);
    }

    private static void seed(LibraryDatabase database) {
        database.addItem(new Book(IDGenerator.nextItemId("BK"), "Clean Code", "Robert C. Martin", 2008, "9780132350884", "Software Engineering"));
        database.addItem(new Book(IDGenerator.nextItemId("BK"), "Things Fall Apart", "Chinua Achebe", 1958, "9780385474542", "Fiction"));
        database.addItem(new Book(IDGenerator.nextItemId("BK"), "Introduction to Algorithms", "Thomas H. Cormen", 2009, "9780262033848", "Computer Science"));
        database.addItem(new Book(IDGenerator.nextItemId("BK"), "The Pragmatic Programmer", "Andrew Hunt", 1999, "9780201616224", "Software Engineering"));
        database.addItem(new Magazine(IDGenerator.nextItemId("MG"), "National Geographic", "Various", 2023, 245, "National Geographic Society"));
        database.addItem(new Magazine(IDGenerator.nextItemId("MG"), "TIME", "Various", 2023, 12, "TIME USA"));
        database.addItem(new Journal(IDGenerator.nextItemId("JN"), "Journal of Machine Learning Research", "Various Authors", 2022, "Vol. 23", "1533-7928"));
        database.addItem(new Journal(IDGenerator.nextItemId("JN"), "ACM Transactions on Software Engineering", "Various Authors", 2021, "Vol. 30", "1049-331X"));

        database.addUser(new UserAccount(IDGenerator.nextUserId(), "Ada Obi", "ada.obi@miva.edu.ng", UserAccount.Role.MEMBER));
        database.addUser(new UserAccount(IDGenerator.nextUserId(), "Femi Balogun", "femi.balogun@miva.edu.ng", UserAccount.Role.MEMBER));
        database.addUser(new UserAccount(IDGenerator.nextUserId(), "Chika Nwosu", "chika.nwosu@miva.edu.ng", UserAccount.Role.ADMIN));
    }

    /** Tiny wrapper so the import statement for BufferedImage/ImageIO stays local to one place. */
    private static class BufferedImageWrapper {
        static void save(java.awt.image.BufferedImage image, String path) throws Exception {
            ImageIO.write(image, "png", new File(path));
        }
    }
}
