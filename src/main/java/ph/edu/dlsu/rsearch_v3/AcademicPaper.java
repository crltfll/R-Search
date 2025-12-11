package ph.edu.dlsu.rsearch_v3;

import java.util.List;

public class AcademicPaper extends Document {
    private final String documentType; // "Paper Presentation" or "Poster Presentation"
    private final String researchTheme;

    public AcademicPaper(int documentId, String title, List<String> authors, int publicationYear, String schoolName,
                         String trackOrStrand, String researchAdvisor, String abstractText, List<String> keywords,
                         String filePath, String documentType, String researchTheme) {
        super(documentId, title, authors, publicationYear, schoolName, trackOrStrand, researchAdvisor, abstractText, keywords, filePath);
        this.documentType = documentType;
        this.researchTheme = researchTheme;
    }

    public String getResearchTheme() { return researchTheme; }

    @Override
    public String getDocumentType() { return documentType; }
}