package ph.edu.dlsu.rsearch_v3;

import java.util.List;

public class ArtsPaper extends AcademicPaper {
    private final String artCategory;
    private final String artSubCategory;

    public ArtsPaper(int documentId, String title, List<String> authors, int publicationYear, String schoolName,
                     String trackOrStrand, String researchAdvisor, String abstractText, List<String> keywords,
                     String filePath, String researchTheme, String artCategory, String artSubCategory) {

        super(documentId, title, authors, publicationYear, schoolName, trackOrStrand, researchAdvisor, abstractText, keywords, filePath,
                "Arts and Design Research Presentation", researchTheme);
        this.artCategory = artCategory;
        this.artSubCategory = artSubCategory;
    }

    public String getArtCategory() { return artCategory; }
    public String getArtSubCategory() { return artSubCategory; }
}