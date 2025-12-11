package ph.edu.dlsu.rsearch_v3;

import java.util.List;

// Abstract base class for all document types
public abstract class Document {
    private final int documentId;
    private final String title;
    private final List<String> authors;
    private final int publicationYear;
    private final String schoolName;
    private final String trackOrStrand;
    private final String researchAdvisor;
    private final String abstractText;
    private final List<String> keywords;
    private final String filePath; // Added for download functionality

    public Document(int documentId, String title, List<String> authors, int publicationYear, String schoolName,
                    String trackOrStrand, String researchAdvisor, String abstractText, List<String> keywords, String filePath) {
        this.documentId = documentId;
        this.title = title;
        this.authors = authors;
        this.publicationYear = publicationYear;
        this.schoolName = schoolName;
        this.trackOrStrand = trackOrStrand;
        this.researchAdvisor = researchAdvisor;
        this.abstractText = abstractText;
        this.keywords = keywords;
        this.filePath = filePath;
    }

    // Getters for all common fields
    public int getDocumentId() { return documentId; }
    public String getTitle() { return title; }
    public List<String> getAuthors() { return authors; }
    public int getPublicationYear() { return publicationYear; }
    public String getSchoolName() { return schoolName; }
    public String getTrackOrStrand() { return trackOrStrand; }
    public String getResearchAdvisor() { return researchAdvisor; }
    public String getAbstractText() { return abstractText; }
    public List<String> getKeywords() { return keywords; }
    public String getFilePath() { return filePath; }


    // Abstract method to be implemented by subclasses to identify their type
    public abstract String getDocumentType();
}