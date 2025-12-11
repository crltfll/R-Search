package ph.edu.dlsu.rsearch_v3;

/**
 * A utility class to generate BibTeX citation strings from Document objects.
 */
public class BibtexExporter {

    /**
     * Generates a BibTeX string for a given Document.
     *
     * @param doc   The Document to export.
     * @param style The citation style (e.g., "APA", "MLA", "Chicago", "IEEE").
     * @return A formatted BibTeX string.
     */
    public static String generateBibtexString(Document doc, String style) {
        return switch (style.toUpperCase()) {
            case "APA" -> generateApaBibtexString(doc);
            case "MLA" -> generateMlaBibtexString(doc);
            case "CHICAGO" -> generateChicagoBibtexString(doc);
            case "IEEE" -> generateIeeeBibtexString(doc);
            default -> generateDefaultBibtexString(doc);
        };
    }

    private static String generateApaBibtexString(Document doc) {
        String entryType = "@misc";
        if (doc instanceof AcademicPaper) {
            entryType = "@inproceedings";
        } else if (doc instanceof BusinessPaper) {
            entryType = "@techreport";
        }

        StringBuilder sb = new StringBuilder();
        appendCommonFields(sb, doc, entryType);

        // APA specific fields
        if (doc instanceof AcademicPaper) {
            sb.append(String.format("  booktitle = {%s},\n", "Proceedings of the Conference"));
        }
        if (doc.getSchoolName() != null && !doc.getSchoolName().isEmpty()) {
            sb.append(String.format("  institution = {%s},\n", doc.getSchoolName()));
        }

        finalizeBibtexString(sb);
        return sb.toString();
    }

    private static String generateMlaBibtexString(Document doc) {
        String entryType = "@misc";
        if (doc instanceof AcademicPaper) {
            entryType = "@inproceedings";
        } else if (doc instanceof BusinessPaper) {
            entryType = "@techreport";
        }

        StringBuilder sb = new StringBuilder();
        appendCommonFields(sb, doc, entryType);

        // MLA specific fields
        if (doc instanceof AcademicPaper) {
            sb.append(String.format("  booktitle = {%s},\n", "Proceedings of the Conference"));
        }
        if (doc.getSchoolName() != null && !doc.getSchoolName().isEmpty()) {
            sb.append(String.format("  publisher = {%s},\n", doc.getSchoolName()));
        }

        finalizeBibtexString(sb);
        return sb.toString();
    }

    private static String generateChicagoBibtexString(Document doc) {
        String entryType = "@misc";
        if (doc instanceof AcademicPaper) {
            entryType = "@inproceedings";
        } else if (doc instanceof BusinessPaper) {
            entryType = "@techreport";
        }

        StringBuilder sb = new StringBuilder();
        appendCommonFields(sb, doc, entryType);

        // Chicago specific fields
        if (doc instanceof AcademicPaper) {
            sb.append(String.format("  booktitle = {%s},\n", "Proceedings of the Conference"));
        }
        if (doc.getSchoolName() != null && !doc.getSchoolName().isEmpty()) {
            sb.append(String.format("  organization = {%s},\n", doc.getSchoolName()));
        }

        finalizeBibtexString(sb);
        return sb.toString();
    }

    private static String generateIeeeBibtexString(Document doc) {
        String entryType = "@misc";
        if (doc instanceof AcademicPaper) {
            entryType = "@inproceedings";
        } else if (doc instanceof BusinessPaper) {
            entryType = "@techreport";
        }

        StringBuilder sb = new StringBuilder();
        appendCommonFields(sb, doc, entryType);

        // IEEE specific fields
        if (doc instanceof AcademicPaper) {
            sb.append("  booktitle = {Proceedings of the Conference},\n");
        }
        if (doc.getSchoolName() != null && !doc.getSchoolName().isEmpty()) {
            sb.append(String.format("  institution = {%s},\n", doc.getSchoolName()));
        }

        finalizeBibtexString(sb);
        return sb.toString();
    }

    private static String generateDefaultBibtexString(Document doc) {
        String entryType = "@techreport"; // Default generic type
        if (doc instanceof AcademicPaper) {
            entryType = "@inproceedings";
        } else if (doc instanceof BusinessPaper) {
            entryType = "@misc";
        }
        StringBuilder sb = new StringBuilder();
        appendCommonFields(sb, doc, entryType);
        finalizeBibtexString(sb);
        return sb.toString();
    }

    private static void appendCommonFields(StringBuilder sb, Document doc, String entryType) {
        String bibKey = generateKey(doc);
        sb.append(entryType).append("{").append(bibKey).append(",\n");

        if (doc.getAuthors() != null && !doc.getAuthors().isEmpty()) {
            String authorsBibtex = String.join(" and ", doc.getAuthors());
            sb.append(String.format("  author = {%s},\n", authorsBibtex));
        }
        if (doc.getTitle() != null && !doc.getTitle().isEmpty()) {
            sb.append(String.format("  title = {{%s}},\n", doc.getTitle()));
        }
        if (doc.getPublicationYear() > 0) {
            sb.append(String.format("  year = {%d},\n", doc.getPublicationYear()));
        }
        if (doc.getResearchAdvisor() != null && !doc.getResearchAdvisor().isEmpty()) {
            sb.append(String.format("  editor = {%s},\n", doc.getResearchAdvisor()));
        }
        if (doc.getSchoolName() != null && !doc.getSchoolName().isEmpty()) {
            sb.append(String.format("  institution = {%s},\n", doc.getSchoolName()));
        }
        if (doc.getAbstractText() != null && !doc.getAbstractText().isEmpty()) {
            sb.append(String.format("  abstract = {%s},\n", doc.getAbstractText()));
        }
        if (doc.getKeywords() != null && !doc.getKeywords().isEmpty()) {
            String keywords = String.join(", ", doc.getKeywords());
            sb.append(String.format("  keywords = {%s},\n", keywords));
        }
    }

    private static void finalizeBibtexString(StringBuilder sb) {
        if (sb.toString().endsWith(",\n")) {
            sb.setLength(sb.length() - 2);
            sb.append("\n");
        }
        sb.append("}");
    }

    /**
     * Generates a unique citation key for the BibTeX entry.
     * Made public to be used for default filenames.
     *
     * @param doc The document to generate a key for.
     * @return A string key (e.g., "Biscocho2024Correlation").
     */
    public static String generateKey(Document doc) {
        String authorLastName = "Unknown";
        if (doc.getAuthors() != null && !doc.getAuthors().isEmpty()) {
            String firstAuthor = doc.getAuthors().getFirst();
            authorLastName = firstAuthor.split(",")[0].trim().replaceAll("\\s+", "");
        }

        String titleWord = "Paper";
        if (doc.getTitle() != null && !doc.getTitle().isEmpty()) {
            titleWord = doc.getTitle().split("\\s+")[0].replaceAll("[^a-zA-Z0-9]", "");
        }

        return String.format("%s%d%s", authorLastName, doc.getPublicationYear(), titleWord);
    }
}