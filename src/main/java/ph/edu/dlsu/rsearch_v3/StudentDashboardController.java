package ph.edu.dlsu.rsearch_v3;

import javafx.animation.TranslateTransition;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import ph.edu.dlsu.rsearch_v3.AuthorFormatter;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@SuppressWarnings({"CallToPrintStackTrace"})
public class StudentDashboardController {

    // FXML INJECTIONS
    @FXML private StackPane rootPane;
    @FXML private TextField searchField;
    @FXML private VBox resultsContainer;
    @FXML private HBox yearToggleContainer;
    @FXML private Button sortButton;
    @FXML private ToggleButton allButton;
    @FXML private ToggleGroup categoryToggleGroup;
    @FXML private VBox sortSettingsPane;
    @FXML private ToggleButton ascToggle, descToggle;
    @FXML private ToggleButton titleIncludeToggle, titleExcludeToggle;
    @FXML private TextField titleFilterField;
    @FXML private ToggleButton authorIncludeToggle, authorExcludeToggle;
    @FXML private TextField authorFilterField;
    @FXML private TextField trackFilterField;
    @FXML private TextField advisorFilterField;
    @FXML private ToggleButton keywordIncludeToggle, keywordExcludeToggle;
    @FXML private TextField keywordFilterField;
    @FXML private ComboBox<String> researchThemeComboBox;
    @FXML private VBox adaptiveFilterContainer;

    // CLASS FIELDS
    private List<ToggleButton> yearButtons;
    private final CsvDataManager dataManager = new CsvDataManager();
    private boolean isSortPaneVisible = false;

    // Fields for adaptive filters, recreated on demand
    private ComboBox<String> businessTypeComboBox;
    private ComboBox<String> artCategoryComboBox;
    private TextField artSubCategoryField;

    @FXML
    private void initialize() {
        setupYearFilters();
        setupCategoryFilters();
        setupSortSettings();
        performSearch();
    }

    private void setupSortSettings() {
        sortSettingsPane.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.5));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> {
            if (!isSortPaneVisible) {
                sortSettingsPane.setTranslateX(-newVal.doubleValue() / 2);
            }
        });

        new ToggleGroup().getToggles().addAll(ascToggle, descToggle);
        ascToggle.setSelected(true);
        new ToggleGroup().getToggles().addAll(titleIncludeToggle, titleExcludeToggle);
        new ToggleGroup().getToggles().addAll(authorIncludeToggle, authorExcludeToggle);
        new ToggleGroup().getToggles().addAll(keywordIncludeToggle, keywordExcludeToggle);

        List<String> themes = Arrays.asList(
                "21st Century Learning and Innovations (CLI)", "Computer and Software Technology, and Robotics (CSR)",
                "Entrepreneurship, Business Management and the Organization (EBOV)", "Family, Relations, and Social Structure (FRS)",
                "Food, Nutrition, and Health (FNH)", "Gender, Human Development, and the Individual (GHI)",
                "Living Culture and Contemporary Societies (LCS)", "Materials Engineering (MEN)",
                "Media and Philippine Studies (MPS)", "Socio-Economic and Political Landscape (SPL)",
                "Sustainability, Environment, and Energy (SEE)", "Theoretical, Philosophical, and Historical Studies (TPH)"
        );
        researchThemeComboBox.getItems().add("Any");
        researchThemeComboBox.getItems().addAll(themes);
        researchThemeComboBox.getSelectionModel().select("Any");
    }

    private void setupYearFilters() {
        yearButtons = yearToggleContainer.getChildren().stream()
                .filter(node -> node instanceof ToggleButton)
                .map(node -> (ToggleButton) node)
                .collect(Collectors.toList());
        for (ToggleButton button : yearButtons) {
            button.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> performSearch());
        }
    }

    private void setupCategoryFilters() {
        allButton.setSelected(true); // Set the default selection
        categoryToggleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                allButton.setSelected(true);
                return;
            }
            updateAdaptiveFilters();
            performSearch();
        });
    }

    @FXML
    private void handleToggleSortSettings() {
        TranslateTransition transition = new TranslateTransition(Duration.millis(350), sortSettingsPane);
        if (isSortPaneVisible) {
            transition.setToX(-sortSettingsPane.getWidth());
            transition.setOnFinished(e -> {
                sortSettingsPane.setVisible(false);
                sortSettingsPane.setManaged(false);
            });
            isSortPaneVisible = false;
        } else {
            sortSettingsPane.setManaged(true);
            sortSettingsPane.setVisible(true);
            transition.setToX(0);
            transition.setOnFinished(null);
            isSortPaneVisible = true;
        }
        transition.play();
    }

    @FXML
    private void handleAdvancedSearch() {
        performSearch();
        if (isSortPaneVisible) {
            handleToggleSortSettings();
        }
    }

    private void updateAdaptiveFilters() {
        adaptiveFilterContainer.getChildren().clear();
        ToggleButton selected = (ToggleButton) categoryToggleGroup.getSelectedToggle();
        if (selected == null) return;

        String category = selected.getText();

        if ("Business".equals(category) || "All".equals(category)) {
            Label businessLabel = new Label("Business Type:");
            businessLabel.getStyleClass().add("sort-label");
            businessTypeComboBox = new ComboBox<>();
            businessTypeComboBox.getItems().addAll("Any", "Business Concept", "Business Plan", "Business Research");
            businessTypeComboBox.getSelectionModel().select("Any");
            HBox.setHgrow(businessTypeComboBox, Priority.ALWAYS);
            adaptiveFilterContainer.getChildren().add(new HBox(10, businessLabel, businessTypeComboBox));
        }

        if ("Arts".equals(category) || "All".equals(category)) {
            Label artCatLabel = new Label("Art Category:");
            artCatLabel.getStyleClass().add("sort-label");
            artCategoryComboBox = new ComboBox<>();
            artCategoryComboBox.getItems().addAll("Any", "Creative Writing (CW)", "Dance and Movement Art (DNC)",
                    "Design and Applied Arts (DAA)", "Digital Arts (DA)", "Film and Animation (FLM)",
                    "Music and Sonic Art (MUS)", "Theater and Performance Art (TA)", "Visual Arts (VA)");
            artCategoryComboBox.getSelectionModel().select("Any");
            HBox.setHgrow(artCategoryComboBox, Priority.ALWAYS);
            adaptiveFilterContainer.getChildren().add(new HBox(10, artCatLabel, artCategoryComboBox));

            Label artSubCatLabel = new Label("Art Sub-Category:");
            artSubCatLabel.getStyleClass().add("sort-label");
            artSubCategoryField = new TextField();
            artSubCategoryField.setPromptText("Sub-category name");
            HBox.setHgrow(artSubCategoryField, Priority.ALWAYS);
            adaptiveFilterContainer.getChildren().add(new HBox(10, artSubCatLabel, artSubCategoryField));
        }
    }

    @FXML
    private void performSearch() {
        Map<String, Object> criteria = new HashMap<>();
        ToggleButton selectedCategory = (ToggleButton) categoryToggleGroup.getSelectedToggle();

        String keyword = searchField.getText();
        if (keyword != null && !keyword.trim().isEmpty()) {
            criteria.put("keyword", keyword.trim().toLowerCase());
        }

        if (selectedCategory != null && !selectedCategory.getText().equals("All")) {
            String docType = switch (selectedCategory.getText()) {
                case "Papers" -> "Paper Presentation";
                case "Posters" -> "Poster Presentation";
                case "Business" -> "Business Presentation";
                case "Arts" -> "Arts and Design Research Presentation";
                default -> "";
            };
            criteria.put("documentType", docType);
        }

        List<Integer> selectedYears = yearButtons.stream()
                .filter(ToggleButton::isSelected)
                .map(tb -> Integer.parseInt(tb.getText()))
                .collect(Collectors.toList());
        if (!selectedYears.isEmpty()) {
            criteria.put("years", selectedYears);
        }

        criteria.put("sortOrder", ascToggle.isSelected() ? "Ascending" : "Descending");

        if (titleIncludeToggle.isSelected() && !titleFilterField.getText().isBlank()) criteria.put("includeTitle", titleFilterField.getText().trim().toLowerCase());
        if (titleExcludeToggle.isSelected() && !titleFilterField.getText().isBlank()) criteria.put("excludeTitle", titleFilterField.getText().trim().toLowerCase());
        if (authorIncludeToggle.isSelected() && !authorFilterField.getText().isBlank()) criteria.put("includeAuthors", authorFilterField.getText().trim().toLowerCase());
        if (authorExcludeToggle.isSelected() && !authorFilterField.getText().isBlank()) criteria.put("excludeAuthors", authorFilterField.getText().trim().toLowerCase());
        if (keywordIncludeToggle.isSelected() && !keywordFilterField.getText().isBlank()) criteria.put("includeKeywords", keywordFilterField.getText().trim().toLowerCase());
        if (keywordExcludeToggle.isSelected() && !keywordFilterField.getText().isBlank()) criteria.put("excludeKeywords", keywordFilterField.getText().trim().toLowerCase());
        if (!trackFilterField.getText().isBlank()) criteria.put("trackOrStrand", trackFilterField.getText().trim());
        if (!advisorFilterField.getText().isBlank()) criteria.put("researchAdvisor", advisorFilterField.getText().trim().toLowerCase());

        String selectedTheme = researchThemeComboBox.getValue();
        if (selectedTheme != null && !"Any".equals(selectedTheme)) criteria.put("researchTheme", selectedTheme);

        if (businessTypeComboBox != null && !"Any".equals(businessTypeComboBox.getValue())) criteria.put("businessType", businessTypeComboBox.getValue());
        if (artCategoryComboBox != null && !"Any".equals(artCategoryComboBox.getValue())) criteria.put("artCategory", artCategoryComboBox.getValue());
        if (artSubCategoryField != null && !artSubCategoryField.getText().isBlank()) criteria.put("artSubCategory", artSubCategoryField.getText().trim().toLowerCase());

        Task<List<Document>> searchTask = getListTask(criteria);
        new Thread(searchTask).start();
    }

    private Node createResultCard(Document doc) {
        VBox card = new VBox(5);
        card.getStyleClass().add("result-card");
        card.setPadding(new Insets(15));

        Label titleLabel = new Label(doc.getTitle());
        titleLabel.getStyleClass().add("result-title");
        titleLabel.setWrapText(true);

        String researchTheme = "";
        if (doc instanceof AcademicPaper ap) {
            researchTheme = ap.getResearchTheme();
        }
        Label metaLabel = new Label(doc.getPublicationYear() + (researchTheme.isEmpty() ? "" : " | " + researchTheme));
        metaLabel.getStyleClass().add("result-meta");

        String formattedAuthors = AuthorFormatter.formatListToInitials(doc.getAuthors(), "; ");
        Label authorsLabel = new Label("By: " + formattedAuthors);
        authorsLabel.getStyleClass().add("result-meta");
        authorsLabel.setWrapText(true);

        Separator separator = new Separator();
        separator.setPadding(new Insets(5, 0, 5, 0));

        Button viewAbstractButton = new Button("View Abstract");
        viewAbstractButton.getStyleClass().add("button-primary");
        viewAbstractButton.setOnAction(e -> openDetailsView(doc));

        HBox buttonContainer = new HBox(viewAbstractButton);
        buttonContainer.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(titleLabel, metaLabel, authorsLabel, separator, buttonContainer);
        return card;
    }

    // Unchanged methods: getListTask, displayResults, openDetailsView, handleLogout
    private Task<List<Document>> getListTask(Map<String, Object> criteria) {
        Task<List<Document>> searchTask = new Task<>() {
            @Override
            protected List<Document> call() {
                return dataManager.filterDocuments(criteria);
            }
        };
        searchTask.setOnSucceeded(e -> displayResults(searchTask.getValue()));
        searchTask.setOnFailed(e -> {
            resultsContainer.getChildren().clear();
            resultsContainer.getChildren().add(new Label("An error occurred during search."));
            e.getSource().getException().printStackTrace();
        });
        return searchTask;
    }

    private void displayResults(List<Document> documents) {
        resultsContainer.getChildren().clear();
        if (documents == null || documents.isEmpty()) {
            Label placeholder = new Label("No results found. Try adjusting your search or filters.");
            placeholder.getStyleClass().add("placeholder-label");
            resultsContainer.getChildren().add(placeholder);
            return;
        }
        for (Document doc : documents) {
            resultsContainer.getChildren().add(createResultCard(doc));
        }
    }

    private void openDetailsView(Document doc) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("PaperDetails.fxml"));
            Parent root = loader.load();
            PaperDetailsController controller = loader.getController();
            controller.setPaper(doc);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Document Details");
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            SessionManager.getInstance().clearSession();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("LoginView.fxml")));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}