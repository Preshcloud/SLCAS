package com.miva.slcas.gui;

import com.miva.slcas.controller.BorrowController;
import com.miva.slcas.controller.LibraryManager;
import com.miva.slcas.controller.SearchEngine;
import com.miva.slcas.controller.SortEngine;
import com.miva.slcas.model.UserAccount;
import com.miva.slcas.utils.FileHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * The application's top-level JFrame. Its content pane uses a CardLayout
 * to switch between a welcome screen and the main dashboard (the "switching
 * screens" requirement); the dashboard itself is a BorderLayout with a
 * JTabbedPane in the centre and a status bar along the bottom. A
 * javax.swing.Timer polls for overdue items every 20 seconds and updates
 * the status bar / pops a one-off reminder dialog when new items go overdue.
 */
public class MainWindow extends JFrame {

    private static final String CARD_WELCOME = "welcome";
    private static final String CARD_DASHBOARD = "dashboard";

    private final LibraryManager manager;
    private final BorrowController borrowController;
    private final FileHandler fileHandler;
    private final SearchEngine searchEngine = new SearchEngine();
    private final SortEngine sortEngine = new SortEngine();

    private final CardLayout rootCardLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootCardLayout);

    private ViewItemsPanel viewItemsPanel;
    private BorrowPanel borrowPanel;
    private AdminPanel adminPanel;
    private SearchSortPanel searchSortPanel;
    private JTabbedPane tabbedPane;
    private final JLabel statusBar = new JLabel("Ready.");

    private int lastKnownOverdueCount = -1;

    public MainWindow(LibraryManager manager, BorrowController borrowController, FileHandler fileHandler) {
        super("Smart Library Circulation & Automation System (SLCAS)");
        this.manager = manager;
        this.borrowController = borrowController;
        this.fileHandler = fileHandler;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        rootPanel.add(buildWelcomeCard(), CARD_WELCOME);
        rootPanel.add(buildDashboardCard(), CARD_DASHBOARD);
        setContentPane(rootPanel);

        setJMenuBar(buildMenuBar());
        startOverdueTimer();

        rootCardLayout.show(rootPanel, CARD_WELCOME);
    }

    private JPanel buildWelcomeCard() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.PANEL_BG);
        JPanel inner = new JPanel();
        inner.setBackground(UITheme.PANEL_BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Smart Library Circulation & Automation System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(UITheme.ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("COS 202 \u2014 Advanced OOP, Data Structures, Algorithms & GUI Programming");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.BOLD, 13f));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton enterButton = new JButton("Enter Library System");
        enterButton.setMnemonic('E');
        enterButton.setBackground(UITheme.ACCENT);
        enterButton.setForeground(Color.WHITE);
        enterButton.setFont(enterButton.getFont().deriveFont(Font.BOLD, 14f));
        enterButton.setFocusPainted(false);
        enterButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        enterButton.addActionListener(e -> enterDashboard());

        inner.add(title);
        inner.add(Box.createVerticalStrut(10));
        inner.add(subtitle);
        inner.add(Box.createVerticalStrut(30));
        inner.add(enterButton);

        panel.add(inner);
        return panel;
    }

    private JPanel buildDashboardCard() {
        JPanel panel = new JPanel(new BorderLayout());

        viewItemsPanel = new ViewItemsPanel(manager);
        borrowPanel = new BorrowPanel(manager, borrowController);
        adminPanel = new AdminPanel(manager, fileHandler, this::refreshAll);
        searchSortPanel = new SearchSortPanel(manager, searchEngine, sortEngine);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("View Items", viewItemsPanel);
        tabs.addTab("Borrow/Return", borrowPanel);
        tabs.addTab("Admin", adminPanel);
        tabs.addTab("Search & Sort", searchSortPanel);
        tabs.setMnemonicAt(0, KeyEvent.VK_1);
        tabs.setMnemonicAt(1, KeyEvent.VK_2);
        tabs.setMnemonicAt(2, KeyEvent.VK_3);
        tabs.setMnemonicAt(3, KeyEvent.VK_4);
        this.tabbedPane = tabs;

        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        statusBar.setFont(statusBar.getFont().deriveFont(Font.BOLD));
        statusBar.setOpaque(true);
        statusBar.setBackground(UITheme.ACCENT_LIGHT);

        panel.add(tabs, BorderLayout.CENTER);
        panel.add(statusBar, BorderLayout.SOUTH);
        return panel;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');

        JMenuItem saveItem = new JMenuItem("Save Data");
        saveItem.setMnemonic('S');
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> saveData());

        JMenuItem loadItem = new JMenuItem("Reload Data");
        loadItem.setMnemonic('L');
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        loadItem.addActionListener(e -> loadData());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setMnemonic('X');
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> {
            saveData();
            System.exit(0);
        });

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('H');
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Smart Library Circulation & Automation System\nCOS 202 group/individual project.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private void saveData() {
        try {
            fileHandler.saveAll(manager.getDatabase());
            statusBar.setText("Data saved.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save data: " + ex.getMessage(), "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        try {
            fileHandler.loadAll(manager.getDatabase());
            refreshAll();
            statusBar.setText("Data reloaded from disk.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not load data: " + ex.getMessage(), "Load failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Skips the welcome card and jumps straight to the dashboard. Public
     *  so it can be reused for deep-linking (e.g. a future "remember me"
     *  option) as well as by the screenshot/demo driver. */
    public void enterDashboard() {
        rootCardLayout.show(rootPanel, CARD_DASHBOARD);
        refreshAll();
    }

    public void selectTab(int index) {
        if (tabbedPane != null) tabbedPane.setSelectedIndex(index);
    }

    public AdminPanel getAdminPanel() {
        return adminPanel;
    }

    /** Called after any add/delete/import/undo so every tab reflects the new state. */
    public void refreshAll() {
        if (viewItemsPanel != null) viewItemsPanel.refresh();
        if (borrowPanel != null) borrowPanel.refreshUsers();
        if (searchSortPanel != null) searchSortPanel.refreshFromDatabase();
        updateOverdueStatus();
    }

    private void startOverdueTimer() {
        Timer timer = new Timer(20_000, e -> updateOverdueStatus());
        timer.setInitialDelay(2_000);
        timer.start();
    }

    private void updateOverdueStatus() {
        LocalDate today = LocalDate.now();
        List<UserAccount> overdueUsers = manager.usersWithOverdueItems(today);
        int count = overdueUsers.size();
        statusBar.setText(count == 0 ? "Ready. No overdue items." : count + " user(s) currently have overdue items.");

        if (count > 0 && count != lastKnownOverdueCount && isShowing()) {
            JOptionPane.showMessageDialog(this,
                    count + " user(s) currently have overdue items. See Admin > Reports for details.",
                    "Overdue reminder", JOptionPane.WARNING_MESSAGE);
        }
        lastKnownOverdueCount = count;
    }
}
