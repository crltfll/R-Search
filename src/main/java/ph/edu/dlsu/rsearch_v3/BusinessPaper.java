package ph.edu.dlsu.rsearch_v3;

import java.util.List;

public class BusinessPaper extends Document {
    private final String businessType;

    public BusinessPaper(int documentId, String title, List<String> authors, int publicationYear, String schoolName,
                         String trackOrStrand, String researchAdvisor, String abstractText, List<String> keywords,
                         String filePath, String businessType) { // Added filePath here
        super(documentId, title, authors, publicationYear, schoolName, trackOrStrand, researchAdvisor, abstractText, keywords, filePath);
        this.businessType = businessType;
    }

    public String getBusinessType() { return businessType; }

    @Override
    public String getDocumentType() { return "Business Presentation"; }
}