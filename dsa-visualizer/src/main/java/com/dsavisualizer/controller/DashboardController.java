package com.dsavisualizer.controller;

import com.dsavisualizer.util.ThemeManager.Theme;
import com.dsavisualizer.util.ThemeManager;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Builds the main window: sidebar navigation, top bar with theme switcher,
 * and the dashboard / help pages. Module pages are added in later phases.
 */
public class DashboardController {

    /** Every page reachable from the sidebar. phase = development phase that builds it (0 = available now). */
    public enum Page {
        DASHBOARD("Dashboard", "Overview of every module in the visualizer.", 0),
        ARRAY("Array", "Create, insert, delete, update and search elements in an array.", 0),
        STACK("Stack", "Push, pop and peek with a highlighted TOP and overflow / underflow messages.", 0),
        QUEUE("Queue", "Linear and circular queue with FRONT and REAR pointers.", 0),
        LINKED_LIST("Linked List", "Singly linked list with insert, delete, search and traversal.", 0),
        BST("Binary Search Tree", "Insert, search, delete and four traversals on a tree.", 0),
        SORTING("Sorting Algorithms", "Bubble, Selection, Insertion, Merge and Quick sort, step by step.", 0),
        SEARCHING("Searching Algorithms", "Linear and Binary search with comparison counts.", 0),
        HELP("Learning / Help", "How to use the visualizer.", 0);

        private final String title;
        private final String description;
        private final int phase;

        Page(String title, String description, int phase) {
            this.title = title;
            this.description = description;
            this.phase = phase;
        }

        public boolean isAvailable() {
            return phase == 0;
        }
    }

    private static final List<Page> DATA_STRUCTURE_PAGES =
            List.of(Page.ARRAY, Page.STACK, Page.QUEUE, Page.LINKED_LIST, Page.BST);
    private static final List<Page> ALGORITHM_PAGES = List.of(Page.SORTING, Page.SEARCHING);

    private final ThemeManager themeManager;
    private final BorderPane root = new BorderPane();
    private final StackPane contentHost = new StackPane();
    private final Label pageTitle = new Label();
    private final Label pageSubtitle = new Label();
    private final Map<Page, Button> navButtons = new EnumMap<>(Page.class);
    private final Map<Page, Node> pageCache = new EnumMap<>(Page.class);
    private Page currentPage;

    public DashboardController(ThemeManager themeManager) {
        this.themeManager = Objects.requireNonNull(themeManager);
        root.getStyleClass().add("app-root");
        root.setLeft(buildSidebar());
        root.setCenter(buildMainArea());
        navigateTo(Page.DASHBOARD);
    }

    public BorderPane getRoot() {
        return root;
    }

    // ---------- Sidebar ----------

    private Node buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(220);

        Label brand = new Label("DSA Visualizer");
        brand.getStyleClass().add("brand-title");
        Label tagline = new Label("Learn by watching it run");
        tagline.getStyleClass().add("brand-subtitle");
        VBox brandBox = new VBox(2, brand, tagline);
        brandBox.setPadding(new Insets(0, 0, 10, 10));

        sidebar.getChildren().addAll(brandBox, navButton(Page.DASHBOARD));
        sidebar.getChildren().add(sectionLabel("DATA STRUCTURES"));
        DATA_STRUCTURE_PAGES.forEach(p -> sidebar.getChildren().add(navButton(p)));
        sidebar.getChildren().add(sectionLabel("ALGORITHMS"));
        ALGORITHM_PAGES.forEach(p -> sidebar.getChildren().add(navButton(p)));
        sidebar.getChildren().add(sectionLabel("LEARNING"));
        sidebar.getChildren().add(navButton(Page.HELP));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label version = new Label("v0.4.0  -  Phases 6-7");
        version.getStyleClass().add("brand-subtitle");
        version.setPadding(new Insets(0, 0, 0, 10));
        sidebar.getChildren().addAll(spacer, version);
        return sidebar;
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("nav-section");
        return label;
    }

    private Button navButton(Page page) {
        Button button = new Button(page.title);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> navigateTo(page));
        navButtons.put(page, button);
        return button;
    }

    // ---------- Main area ----------

    private Node buildMainArea() {
        pageTitle.getStyleClass().add("page-title");
        pageSubtitle.getStyleClass().add("page-subtitle");
        VBox titles = new VBox(2, pageTitle, pageSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(12, titles, spacer, buildThemeToggle());
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(contentHost, Priority.ALWAYS);
        return new VBox(topBar, contentHost);
    }

    private Button buildThemeToggle() {
        Button toggle = new Button();
        toggle.getStyleClass().add("theme-toggle");
        toggle.setTooltip(new Tooltip("Switch between light and dark theme"));
        Runnable updateText = () ->
                toggle.setText(themeManager.getTheme() == Theme.DARK ? "Switch to Light" : "Switch to Dark");
        updateText.run();
        themeManager.themeProperty().addListener((obs, oldTheme, newTheme) -> updateText.run());
        toggle.setOnAction(e -> themeManager.toggle());
        return toggle;
    }

    // ---------- Navigation ----------

    private void navigateTo(Page page) {
        if (page == currentPage) {
            return;
        }
        currentPage = page;
        navButtons.forEach((p, button) -> {
            button.getStyleClass().remove("nav-button-active");
            if (p == page) {
                button.getStyleClass().add("nav-button-active");
            }
        });
        pageTitle.setText(page.title);
        pageSubtitle.setText(page.description);

        Node content = pageCache.computeIfAbsent(page, this::createPage);
        contentHost.getChildren().setAll(content);

        FadeTransition fade = new FadeTransition(Duration.millis(250), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    // ---------- Pages ----------

    /** Builds a page once; the result is cached so a page keeps its data when you navigate away and back. */
    private Node createPage(Page page) {
        return switch (page) {
            case DASHBOARD -> buildDashboard();
            case HELP -> buildHelp();
            case STACK -> new StackController().getView();
            case QUEUE -> new QueueController().getView();
            case ARRAY -> new ArrayController().getView();
            case BST -> new BSTController().getView();
            case LINKED_LIST -> new LinkedListController().getView();
            case SORTING -> new SortingController().getView();
            case SEARCHING -> new SearchingController().getView();
            default -> buildNotBuiltYet(page);
        };
    }

    private Node buildDashboard() {
        Label heroTitle = new Label("Advanced DSA Visualizer");
        heroTitle.getStyleClass().add("hero-title");
        Label heroSubtitle = new Label("Visual learning tool for core Data Structures & Algorithms");
        heroSubtitle.getStyleClass().add("hero-text");
        Label heroIntro = new Label("Pick a data structure or an algorithm from the cards below or from the "
                + "sidebar. Each module shows what happens inside, one step at a time.");
        heroIntro.getStyleClass().add("hero-text");
        heroIntro.setWrapText(true);
        VBox hero = new VBox(6, heroTitle, heroSubtitle, heroIntro);
        hero.getStyleClass().add("hero");

        VBox content = new VBox(24, hero,
                cardSection("Data Structures", DATA_STRUCTURE_PAGES),
                cardSection("Algorithms", ALGORITHM_PAGES),
                cardSection("Learning / Help", List.of(Page.HELP)));
        content.setPadding(new Insets(24));
        return scrollable(content);
    }

    private Node cardSection(String heading, List<Page> pages) {
        Label title = new Label(heading);
        title.getStyleClass().add("section-title");
        FlowPane cards = new FlowPane(16, 16);
        pages.forEach(p -> cards.getChildren().add(moduleCard(p)));
        return new VBox(12, title, cards);
    }

    private Node moduleCard(Page page) {
        Label title = new Label(page.title);
        title.getStyleClass().add("card-title");
        Label text = new Label(page.description);
        text.getStyleClass().add("card-text");
        text.setWrapText(true);
        Label badge = new Label(page.isAvailable() ? "Available" : "Built in Phase " + page.phase);
        badge.getStyleClass().add("badge");

        VBox card = new VBox(10, title, text, badge);
        card.getStyleClass().add("card");
        card.setPrefWidth(260);
        card.setMinHeight(150);
        card.setCursor(Cursor.HAND);
        card.setOnMouseClicked(e -> navigateTo(page));
        card.setOnMouseEntered(e -> animateScale(card, 1.03));
        card.setOnMouseExited(e -> animateScale(card, 1.0));
        return card;
    }

    private void animateScale(Node node, double target) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(150), node);
        scale.setToX(target);
        scale.setToY(target);
        scale.play();
    }

    private Node buildHelp() {
        VBox content = new VBox(16,
                helpCard("Navigation",
                        "Use the sidebar on the left, or click a card on the Dashboard, to open a module."),
                helpCard("Themes",
                        "Use the button at the top right to switch between the Light and Dark themes. "
                                + "The whole window changes instantly."),
                helpCard("Stack, Queue and Linked List",
                        "Type a whole number from -999 to 999, then press an operation button (or Enter). "
                                + "Overflow, underflow and invalid input show a red message and the picture shakes."),
                helpCard("Sorting and Searching",
                        "Pick an algorithm, enter your own numbers or make a random array, then use Play, Pause, Resume, "
                                + "Previous, Next step, Reset and the speed slider. The highlighted pseudocode line shows what the "
                                + "algorithm is doing now."),
                helpCard("Array and Binary Search Tree",
                        "On the Array page enter a value and an index, then insert, delete, update or search. "
                                + "On the Tree page insert values, search, delete, and run the four traversals "
                                + "(visited nodes stay highlighted and the output is written below the picture)."));
        content.setPadding(new Insets(24));
        content.setMaxWidth(760);
        return scrollable(content);
    }

    private Node helpCard(String heading, String body) {
        Label title = new Label(heading);
        title.getStyleClass().add("card-title");
        Label text = new Label(body);
        text.getStyleClass().add("card-text");
        text.setWrapText(true);
        VBox card = new VBox(8, title, text);
        card.getStyleClass().add("card");
        return card;
    }

    private Node buildNotBuiltYet(Page page) {
        Label title = new Label(page.title + " is not built yet");
        title.getStyleClass().add("empty-title");
        Label text = new Label("This page is part of Phase " + page.phase + " of the development plan. "
                + "The models and algorithms behind it are written and unit-tested first, then this page is added.");
        text.getStyleClass().add("empty-text");
        text.setWrapText(true);
        text.setMaxWidth(460);
        VBox box = new VBox(10, title, text);
        box.setAlignment(Pos.CENTER);
        return new StackPane(box);
    }

    private ScrollPane scrollable(Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }
}
