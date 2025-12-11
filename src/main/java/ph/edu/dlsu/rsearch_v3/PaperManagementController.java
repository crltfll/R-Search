package ph.edu.dlsu.rsearch_v3;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings({"CallToPrintStackTrace"})
public class PaperManagementController {

    //  FXML INJECTIONS
    @FXML private TableView<Document> papersTable;
    @FXML private TableColumn<Document, Integer> paperIdColumn;
    @FXML private TableColumn<Document, String> titleColumn;
    @FXML private TableColumn<Document, List<String>> authorsColumn;
    @FXML private TableColumn<Document, Integer> yearColumn;
    @FXML private TableColumn<Document, String> typeColumn;
    @FXML private Button viewPaperButton;
    @FXML private Button logoutButton;

    //  CLASS FIELDS
    private AdminDashboardController mainController;
    private final CsvDataManager dataManager = new CsvDataManager();
    private Document paper;

    @FXML
    public void initialize() {
        paperIdColumn.setCellValueFactory(new PropertyValueFactory<>("documentId"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorsColumn.setCellValueFactory(new PropertyValueFactory<>("authors"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("publicationYear"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("documentType"));


        authorsColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(List<String> authors, boolean empty) {
                super.updateItem(authors, empty);
                setText(empty || authors == null ? null : AuthorFormatter.formatListToInitials(authors, ", "));
            }
        });

        loadPapers();
    }

    private void loadPapers() {
        papersTable.setItems(FXCollections.observableArrayList(dataManager.getAllDocuments()));
    }

    @FXML
    private void handleViewPaper() {
        Document selectedDoc = papersTable.getSelectionModel().getSelectedItem();
        if (selectedDoc != null) {
            openDetailsView(selectedDoc);
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a paper to view.");
        }
    }

    @FXML
    private void handleAddPaper() {
        Dialog<Document> dialog = createDynamicPaperDialog(null);
        Optional<Document> result = dialog.showAndWait();
        result.ifPresent(doc -> {
            dataManager.addDocument(doc);
            logActivity("Added Document", "Added: '" + doc.getTitle() + "'");
            loadPapers();
        });
    }

    @FXML
    private void handleEditPaper() {
        Document selectedDoc = papersTable.getSelectionModel().getSelectedItem();
        if (selectedDoc != null) {
            Dialog<Document> dialog = createDynamicPaperDialog(selectedDoc);
            Optional<Document> result = dialog.showAndWait();
            result.ifPresent(doc -> {
                dataManager.updateDocument(doc);
                logActivity("Edited Document", "Edited: '" + doc.getTitle() + "'");
                loadPapers();
            });
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a paper to edit.");
        }
    }

    @FXML
    private void handleDeletePaper() {
        Document selectedDoc = papersTable.getSelectionModel().getSelectedItem();
        if (selectedDoc != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete this document?", ButtonType.YES, ButtonType.NO);
            alert.setTitle("Confirm Deletion");
            alert.setHeaderText("Delete: '" + selectedDoc.getTitle() + "'");
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.YES) {
                dataManager.deleteDocument(selectedDoc.getDocumentId());
                logActivity("Deleted Document", "Deleted: '" + selectedDoc.getTitle() + "' (ID: " + selectedDoc.getDocumentId() + ")");
                loadPapers();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a paper to delete.");
        }
    }

    private Dialog<Document> createDynamicPaperDialog(Document doc) {
        Dialog<Document> dialog = new Dialog<>();
        dialog.setTitle(doc == null ? "Add New Document" : "Edit Document");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(700);
        dialog.getDialogPane().setPrefHeight(600.0);
        dialog.getDialogPane().getStyleClass().add("custom-dialog-pane");
        dialog.getDialogPane().getStylesheets().add(Objects.requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).toExternalForm());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(25));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(140);
        col1.setHalignment(HPos.LEFT);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, col2);

        // --- Form Fields ---
        ComboBox<String> docTypeCombo = new ComboBox<>(FXCollections.observableArrayList("Paper Presentation", "Poster Presentation", "Business Presentation", "Arts and Design Research Presentation"));
        TextField titleField = new TextField();
        TextField yearField = new TextField();
        TextField schoolField = new TextField();
        TextField trackField = new TextField();

        VBox authorsContainer = new VBox(5);
        List<HBox> authorRows = new ArrayList<>();
        Button addAuthorButton = new Button("+");
        addAuthorButton.setOnAction(e -> addAuthorRow(authorsContainer, authorRows, null, null, null));
        HBox authorButtonsBox = new HBox(10, new Label("Add Author:"), addAuthorButton);

        TextField advisorLastNameField = new TextField();
        advisorLastNameField.setPromptText("Last Name");
        TextField advisorFirstNameField = new TextField();
        advisorFirstNameField.setPromptText("First Name(s)");
        TextField advisorMiddleNameField = new TextField();
        advisorMiddleNameField.setPromptText("Middle Name");
        HBox advisorBox = new HBox(5, advisorLastNameField, advisorFirstNameField, advisorMiddleNameField);
        HBox.setHgrow(advisorLastNameField, Priority.ALWAYS);
        HBox.setHgrow(advisorFirstNameField, Priority.ALWAYS);
        HBox.setHgrow(advisorMiddleNameField, Priority.ALWAYS);

        TextArea keywordsArea = new TextArea();
        keywordsArea.setPromptText("Separated by semicolon (;)");
        keywordsArea.setWrapText(true);
        keywordsArea.setPrefRowCount(2);
        TextArea abstractArea = new TextArea();
        abstractArea.setWrapText(true);
        abstractArea.setPrefRowCount(5);

        //  File Path and Autopopulate
        TextField filePathField = new TextField();
        filePathField.setEditable(false);
        Button browseButton = new Button("Browse...");
        Button autopopulateButton = new Button("Autopopulate");
        Button previewButton = new Button("Preview");
        HBox fileButtonsBox = new HBox(10, browseButton, autopopulateButton, previewButton);
        VBox fileBox = new VBox(5, filePathField, fileButtonsBox);

        browseButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Document File");
            File selectedFile = fileChooser.showOpenDialog(dialog.getOwner());
            if (selectedFile != null) {
                filePathField.setText(selectedFile.getAbsolutePath());
            }
        });

        previewButton.setOnAction(e -> {
            String path = filePathField.getText();
            if (paper != null && paper.getFilePath() != null && !paper.getFilePath().isEmpty()) {
                    File file = new File(paper.getFilePath());
                    if (file.exists() && Desktop.isDesktopSupported()) {
                        try {
                            Desktop.getDesktop().open(file);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                    }
            }
        });

        autopopulateButton.setOnAction(e -> {
            String path = filePathField.getText();
            if (path == null || path.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "No File Selected", "Please browse for a PDF file first.");
                return;
            }
            File pdfFile = new File(path);
            try {
                Map<String, Object> populatedData = PdfAutoPopulator.populateFromPdf(pdfFile);

                titleField.setText((String) populatedData.getOrDefault("title", ""));
                schoolField.setText((String) populatedData.getOrDefault("school", ""));
                abstractArea.setText((String) populatedData.getOrDefault("abstract", ""));
                keywordsArea.setText((String) populatedData.getOrDefault("keywords", ""));

                // Populate advisor
                @SuppressWarnings("unchecked")
                Map<String, String> advisorMap = (Map<String, String>) populatedData.get("advisor");
                if (advisorMap != null) {
                    advisorLastNameField.setText(advisorMap.getOrDefault("lastName", ""));
                    advisorFirstNameField.setText(advisorMap.getOrDefault("firstName", ""));
                    advisorMiddleNameField.setText(advisorMap.getOrDefault("middleName", ""));
                }

                // Populate authors
                @SuppressWarnings("unchecked")
                List<Map<String, String>> authorsList = (List<Map<String, String>>) populatedData.get("authors");
                if (authorsList != null && !authorsList.isEmpty()) {
                    authorsContainer.getChildren().clear();
                    authorRows.clear();
                    for (Map<String, String> authorMap : authorsList) {
                        addAuthorRow(authorsContainer, authorRows,
                                authorMap.get("lastName"),
                                authorMap.get("firstName"),
                                authorMap.get("middleName"));
                    }
                }

                showAlert(Alert.AlertType.INFORMATION, "Success", "Fields autopopulated from PDF.");

            } catch (PdfAutoPopulator.PdfParseException | IOException ex) {
                showAlert(Alert.AlertType.ERROR, "PDF Read Error", ex.getMessage());
                ex.printStackTrace();
            }
        });


        //  Layout Grid
        int rowIndex = 0;
        grid.add(new Label("Document Type:"), 0, rowIndex); grid.add(docTypeCombo, 1, rowIndex++);
        grid.add(new Label("Title:"), 0, rowIndex); grid.add(titleField, 1, rowIndex++);
        grid.add(new Label("Authors:"), 0, rowIndex, 1, 2); grid.add(authorsContainer, 1, rowIndex++);
        grid.add(authorButtonsBox, 1, rowIndex++);
        grid.add(new Label("Year:"), 0, rowIndex); grid.add(yearField, 1, rowIndex++);
        grid.add(new Label("School:"), 0, rowIndex); grid.add(schoolField, 1, rowIndex++);
        grid.add(new Label("Track/Strand:"), 0, rowIndex); grid.add(trackField, 1, rowIndex++);
        grid.add(new Label("Advisor (L, F, M):"), 0, rowIndex); grid.add(advisorBox, 1, rowIndex++);
        grid.add(new Label("Keywords (;):"), 0, rowIndex); grid.add(keywordsArea, 1, rowIndex++);
        grid.add(new Label("File Path:"), 0, rowIndex); grid.add(fileBox, 1, rowIndex++);
        grid.add(new Label("Abstract:"), 0, rowIndex); grid.add(abstractArea, 1, rowIndex++);

        VBox specificFieldsContainer = new VBox(10);
        grid.add(new Separator(), 0, rowIndex++, 2, 1);
        grid.add(specificFieldsContainer, 0, rowIndex, 2, 1);

        //  Dynamic fields based on Document Type
        ComboBox<String> researchThemeCombo = createResearchThemeCombo();
        ComboBox<String> businessTypeCombo = new ComboBox<>(FXCollections.observableArrayList("Business Concept", "Business Plan", "Business Research"));
        ComboBox<String> artCategoryCombo = createArtCategoryCombo();
        TextField artSubCategoryField = new TextField();

        Map<String, Node[]> specificFieldsMap = Map.of(
                "Paper Presentation", new Node[]{new Label("Research Theme:"), researchThemeCombo},
                "Poster Presentation", new Node[]{new Label("Research Theme:"), researchThemeCombo},
                "Business Presentation", new Node[]{new Label("Business Type:"), businessTypeCombo},
                "Arts and Design Research Presentation", new Node[]{new Label("Research Theme:"), researchThemeCombo, new Label("Art Category:"), artCategoryCombo, new Label("Art Sub-Category:"), artSubCategoryField}
        );

        docTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            specificFieldsContainer.getChildren().clear();
            if (specificFieldsMap.containsKey(newVal)) {
                specificFieldsContainer.getChildren().addAll(specificFieldsMap.get(newVal));
            }
        });

        //  Populate fields if editing an existing document
        if (doc != null) {
            docTypeCombo.setValue(doc.getDocumentType());
            titleField.setText(doc.getTitle());
            if (doc.getAuthors() != null) {
                authorsContainer.getChildren().clear();
                authorRows.clear();
                doc.getAuthors().forEach(author -> {
                    // Simple split for populating, assumes "Last, First Middle"
                    String[] parts = author.split(",", 2);
                    String lastName = parts[0].trim();
                    String firstMiddle = (parts.length > 1) ? parts[1].trim() : "";
                    addAuthorRow(authorsContainer, authorRows, lastName, firstMiddle, "");
                });
            }
            yearField.setText(String.valueOf(doc.getPublicationYear()));
            schoolField.setText(doc.getSchoolName());
            trackField.setText(doc.getTrackOrStrand());
            if (doc.getResearchAdvisor() != null && !doc.getResearchAdvisor().isEmpty()) {
                // Simple split for advisor
                String[] parts = doc.getResearchAdvisor().split(",", 2);
                advisorLastNameField.setText(parts[0].trim());
                if(parts.length > 1) advisorFirstNameField.setText(parts[1].trim());
            }
            keywordsArea.setText(String.join("; ", doc.getKeywords()));
            abstractArea.setText(doc.getAbstractText());
            filePathField.setText(doc.getFilePath());

            if (doc instanceof AcademicPaper ap) researchThemeCombo.setValue(ap.getResearchTheme());
            if (doc instanceof BusinessPaper bp) businessTypeCombo.setValue(bp.getBusinessType());
            if (doc instanceof ArtsPaper ap) {
                researchThemeCombo.setValue(ap.getResearchTheme());
                artCategoryCombo.setValue(ap.getArtCategory());
                artSubCategoryField.setText(ap.getArtSubCategory());
            }
        } else {
            addAuthorRow(authorsContainer, authorRows, null, null, null); // Start with one empty author row
        }

        //  Dialog Result Converter
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    String selectedDocType = docTypeCombo.getValue();
                    if (selectedDocType == null || selectedDocType.isEmpty()) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "Document Type cannot be empty.");
                        return null;
                    }
                    List<String> authors = authorRows.stream().map(row -> {
                        TextField ln = (TextField) row.getChildren().get(1);
                        TextField fn = (TextField) row.getChildren().get(2);
                        TextField mn = (TextField) row.getChildren().get(3);
                        if (ln.getText().isBlank()) return null;
                        return (ln.getText().trim() + ", " + fn.getText().trim() + " " + mn.getText().trim()).trim().replaceAll(",\\s*$", "");
                    }).filter(Objects::nonNull).collect(Collectors.toList());

                    if (authors.isEmpty()) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "At least one author is required.");
                        return null;
                    }

                    String advisor = (advisorLastNameField.getText().trim() + ", " + advisorFirstNameField.getText().trim() + " " + advisorMiddleNameField.getText().trim()).trim().replaceAll(",\\s*$", "");
                    int year = Integer.parseInt(yearField.getText());
                    int docId = (doc == null) ? dataManager.getAllDocuments().stream().mapToInt(Document::getDocumentId).max().orElse(0) + 1 : doc.getDocumentId();
                    List<String> keywords = Arrays.stream(keywordsArea.getText().split(";")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());

                    return switch (selectedDocType) {
                        case "Paper Presentation", "Poster Presentation" -> new AcademicPaper(docId, titleField.getText(), authors, year, schoolField.getText(), trackField.getText(), advisor, abstractArea.getText(), keywords, filePathField.getText(), selectedDocType, researchThemeCombo.getValue());
                        case "Business Presentation" -> new BusinessPaper(docId, titleField.getText(), authors, year, schoolField.getText(), trackField.getText(), advisor, abstractArea.getText(), keywords, filePathField.getText(), businessTypeCombo.getValue());
                        case "Arts and Design Research Presentation" -> new ArtsPaper(docId, titleField.getText(), authors, year, schoolField.getText(), trackField.getText(), advisor, abstractArea.getText(), keywords, filePathField.getText(), researchThemeCombo.getValue(), artCategoryCombo.getValue(), artSubCategoryField.getText());
                        default -> null;
                    };
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Year must be a valid number.");
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred. Please check all fields.");
                }
            }
            return null;
        });

        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        dialog.getDialogPane().setContent(scrollPane);

        return dialog;
    }

    private void addAuthorRow(VBox container, List<HBox> rowList, String lastName, String firstName, String middleName) {
        HBox authorRow = new HBox(5);
        Button removeThisRowButton = new Button("-");
        removeThisRowButton.setOnAction(event -> {
            if (rowList.size() > 1) { // Always keep at least one row
                container.getChildren().remove(authorRow);
                rowList.remove(authorRow);
            } else { // Clears fields of the last remaining row
                ((TextField) authorRow.getChildren().get(1)).clear();
                ((TextField) authorRow.getChildren().get(2)).clear();
                ((TextField) authorRow.getChildren().get(3)).clear();
            }
        });

        TextField lastNameField = new TextField(lastName);
        lastNameField.setPromptText("Last Name");
        TextField firstNameField = new TextField(firstName);
        firstNameField.setPromptText("First Name(s)");
        TextField middleNameField = new TextField(middleName);
        middleNameField.setPromptText("Middle Name");

        HBox.setHgrow(lastNameField, Priority.ALWAYS);
        HBox.setHgrow(firstNameField, Priority.ALWAYS);
        HBox.setHgrow(middleNameField, Priority.ALWAYS);

        authorRow.getChildren().addAll(removeThisRowButton, lastNameField, firstNameField, middleNameField);
        rowList.add(authorRow);
        container.getChildren().add(authorRow);
    }

    private ComboBox<String> createResearchThemeCombo() {
        return new ComboBox<>(FXCollections.observableArrayList("21st Century Learning and Innovations (CLI)", "Computer and Software Technology, and Robotics (CSR)", "Entrepreneurship, Business Management and the Organization (EBOV)", "Family, Relations, and Social Structure (FRS)", "Food, Nutrition, and Health (FNH)", "Gender, Human Development, and the Individual (GHI)", "Living Culture and Contemporary Societies (LCS)", "Materials Engineering (MEN)", "Media and Philippine Studies (MPS)", "Socio-Economic and Political Landscape (SPL)", "Sustainability, Environment, and Energy (SEE)", "Theoretical, Philosophical, and Historical Studies (TPH)"));
    }

    private ComboBox<String> createArtCategoryCombo() {
        return new ComboBox<>(FXCollections.observableArrayList("Creative Writing (CW)", "Dance and Movement Art (DNC)", "Design and Applied Arts (DAA)", "Digital Arts (DA)", "Film and Animation (FLM)", "Music and Sonic Art (MUS)", "Theater and Performance Art (TA)", "Visual Arts (VA)"));
    }

    private void openDetailsView(Document paper) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("PaperDetails.fxml"));
            Parent root = loader.load();
            PaperDetailsController controller = loader.getController();
            controller.setPaper(paper);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Document Details");
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open the paper details view.");
        }
    }

    private void logActivity(String action, String details) {
        String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
        dataManager.logActivity(currentUser, action, details);
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }



    public void setMainController(AdminDashboardController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void handleLogout() {
        if (mainController != null) {
            mainController.handleLogout();
        } else {
            // Fallback for standalone operation
            try {
                SessionManager.getInstance().clearSession();
                Stage stage = (Stage) logoutButton.getScene().getWindow();
                Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("LoginView.fxml")));
                Scene scene = new Scene(root);
                scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/ph/edu/dlsu/rsearch_v3/styles.css")).toExternalForm());
                stage.setScene(scene);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}