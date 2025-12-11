package ph.edu.dlsu.rsearch_v3;

import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

@SuppressWarnings("CallToPrintStackTrace")
public class PaperDetailsController {
    @FXML private Text titleHeaderText;
    @FXML private ImageView previewImageView;
    @FXML private ProgressIndicator loadingIndicator;
    @FXML private ScrollPane detailsScrollPane;
    @FXML private VBox detailsContainer;
    @FXML private Button closeButton;
    @FXML private Button downloadButton;
    @FXML private Button exportButton;

    private Document paper;
    private ToggleGroup citationStyleGroup;

    public void setPaper(Document paper) {
        this.paper = paper;
        buildDetailsView();
        loadPdfPreview();
    }

    private void buildDetailsView() {
        if (paper == null) return;

        titleHeaderText.setText(paper.getTitle());
        detailsContainer.getChildren().clear();

        GridPane grid = new GridPane();
        grid.setVgap(15);
        grid.setHgap(10);


        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(120);
        col1.setPrefWidth(120);
        col1.setHalignment(HPos.LEFT);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, col2);

        int rowIndex = 0;
        rowIndex = addGridDetail(grid, "Year", String.valueOf(paper.getPublicationYear()), rowIndex);
        rowIndex = addGridDetail(grid, "Authors", AuthorFormatter.formatListToInitials(paper.getAuthors(), "; "), rowIndex);
        rowIndex = addGridDetail(grid, "School", paper.getSchoolName(), rowIndex);
        rowIndex = addGridDetail(grid, "Advisor", AuthorFormatter.formatToInitials(paper.getResearchAdvisor()), rowIndex);
        rowIndex = addGridDetail(grid, "Track/Strand", paper.getTrackOrStrand(), rowIndex);

        if (paper instanceof AcademicPaper ap) {
            rowIndex = addGridDetail(grid, "Research Theme", ap.getResearchTheme(), rowIndex);
        }
        if (paper instanceof BusinessPaper bp) {
            rowIndex = addGridDetail(grid, "Business Type", bp.getBusinessType(), rowIndex);
        }
        if (paper instanceof ArtsPaper ap) {
            rowIndex = addGridDetail(grid, "Research Theme", ap.getResearchTheme(), rowIndex);
            rowIndex = addGridDetail(grid, "Art Category", ap.getArtCategory(), rowIndex);
            rowIndex = addGridDetail(grid, "Art Sub-Category", ap.getArtSubCategory(), rowIndex);
        }

        if (paper.getKeywords() != null && !paper.getKeywords().isEmpty()) {
            rowIndex = addGridDetail(grid, "Keywords", String.join("; ", paper.getKeywords()), rowIndex);
        }

        rowIndex = addGridDetail(grid, "Abstract", paper.getAbstractText(), rowIndex, true);
        addGridNode(grid, createCitationExportBox(), rowIndex);


        detailsContainer.getChildren().add(grid);
    }

    /**
     * Checks if a value is present and adds a row to the grid if it is.
     * Returns the next row index.
     */
    private int addGridDetail(GridPane grid, String labelText, String valueText, int currentRowIndex, boolean isAbstract) {
        if (valueText == null || valueText.isBlank() || "null".equalsIgnoreCase(valueText)) {
            return currentRowIndex; // Skip this row and return the same index
        }

        Label label = new Label(labelText + ":");
        label.getStyleClass().add("details-label");

        Text valueNode = new Text(valueText);
        valueNode.getStyleClass().add(isAbstract ? "details-value-abstract" : "details-value");
        valueNode.wrappingWidthProperty().bind(detailsScrollPane.widthProperty().subtract(180));

        grid.add(label, 0, currentRowIndex);
        grid.add(valueNode, 1, currentRowIndex);

        return currentRowIndex + 1;
    }

    // Overloaded method for convenience (defaults isAbstract to false)
    private int addGridDetail(GridPane grid, String labelText, String valueText, int currentRowIndex) {
        return addGridDetail(grid, labelText, valueText, currentRowIndex, false);
    }

    /**
     * Helper to add any Node (like an HBox) to the grid.
     */
    private void addGridNode(GridPane grid, Node valueNode, int rowIndex) {
        if (valueNode == null) return;
        Label label = new Label("Export Citation" + ":");
        label.getStyleClass().add("details-label");
        grid.add(label, 0, rowIndex);
        grid.add(valueNode, 1, rowIndex);
    }

    private HBox createCitationExportBox() {
        citationStyleGroup = new ToggleGroup();
        ToggleButton apa = new ToggleButton("APA");
        ToggleButton mla = new ToggleButton("MLA");
        ToggleButton chicago = new ToggleButton("Chicago");
        ToggleButton ieee = new ToggleButton("IEEE");

        apa.setToggleGroup(citationStyleGroup);
        mla.setToggleGroup(citationStyleGroup);
        chicago.setToggleGroup(citationStyleGroup);
        ieee.setToggleGroup(citationStyleGroup);

        return new HBox(10, apa, mla, chicago, ieee);
    }

    @FXML
    private void handleExportBibtex() {
        if (paper == null) {
            showAlert("Export Error", "No document data to export.");
            return;
        }
        if (citationStyleGroup == null || citationStyleGroup.getSelectedToggle() == null) {
            showAlert("Selection Required", "Please select a citation style first.");
            return;
        }

        ToggleButton selectedStyleToggle = (ToggleButton) citationStyleGroup.getSelectedToggle();
        String style = selectedStyleToggle.getText();
        String bibtexContent = BibtexExporter.generateBibtexString(paper, style);

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save BibTeX File");
        fileChooser.setInitialFileName(BibtexExporter.generateKey(paper) + ".bib");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("BibTeX files (*.bib)", "*.bib"));

        File file = fileChooser.showSaveDialog(detailsContainer.getScene().getWindow());

        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.print(bibtexContent);
            } catch (IOException e) {
                showAlert("File Error", "Could not save the BibTeX file.");
                e.printStackTrace();
            }
        }
    }

    private void loadPdfPreview() {
        if (paper == null || paper.getFilePath() == null || paper.getFilePath().isEmpty()) return;
        loadingIndicator.setVisible(true);
        previewImageView.setImage(null);
        Task<Image> loadPdfTask = new Task<>() {
            @Override
            protected Image call() throws Exception {
                File file = new File(paper.getFilePath());
                if (!file.exists() || !file.getName().toLowerCase().endsWith(".pdf")) return null;
                try (PDDocument document = Loader.loadPDF(file)) {
                    PDFRenderer renderer = new PDFRenderer(document);
                    return SwingFXUtils.toFXImage(renderer.renderImageWithDPI(0, 150), null);
                }
            }
        };
        loadPdfTask.setOnSucceeded(event -> {
            previewImageView.setImage(loadPdfTask.getValue());
            loadingIndicator.setVisible(false);
        });
        loadPdfTask.setOnFailed(event -> {
            loadingIndicator.setVisible(false);
            event.getSource().getException().printStackTrace();
        });
        new Thread(loadPdfTask).start();
    }

    @FXML
    private void handleDownload() {
        if (paper != null && paper.getFilePath() != null && !paper.getFilePath().isEmpty()) {
            try {
                File file = new File(paper.getFilePath());
                if (file.exists() && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                } else {
                    showAlert("File Error", "File not found or desktop operations are not supported.");
                }
            } catch (IOException e) {
                showAlert("Error", "Could not open the file due to an I/O error.");
                e.printStackTrace();
            }
        } else {
            showAlert("File Error", "No file path is associated with this document.");
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}