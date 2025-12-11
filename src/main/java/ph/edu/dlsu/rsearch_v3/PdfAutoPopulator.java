package ph.edu.dlsu.rsearch_v3;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * A utility class to automatically populate document fields by parsing a PDF file.
 */
public class PdfAutoPopulator {

    /**
     * Custom exception for errors during PDF parsing.
     */
    public static class PdfParseException extends Exception {
        public PdfParseException(String message) {
            super(message);
        }
    }

    /**
     * Parses the given PDF file and extracts metadata into a Map.
     *
     * @param pdfFile The PDF file to parse.
     * @return A map where keys are field names (e.g., "title", "authors") and
     *         values are the extracted data.
     * @throws IOException       If an I/O error occurs.
     * @throws PdfParseException If the PDF is encrypted or cannot be parsed correctly.
     */
    public static Map<String, Object> populateFromPdf(File pdfFile) throws IOException, PdfParseException {
        if (!pdfFile.exists()) {
            throw new PdfParseException("The file at the specified path does not exist.");
        }

        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            if (document.isEncrypted()) {
                throw new PdfParseException("The PDF is password-protected and cannot be read.");
            }

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            String lowerCaseText = text.toLowerCase();

            Map<String, Object> results = new HashMap<>();

            int abstractIndex = lowerCaseText.indexOf("abstract");
            int keywordsIndex = lowerCaseText.indexOf("keywords");


            String title = extractTitleFromText(text, abstractIndex);
            results.put("title", title);


            int titleEndIndex = lowerCaseText.indexOf(title.toLowerCase()) + title.length();
            String metadataBlock = (abstractIndex > titleEndIndex) ? text.substring(titleEndIndex, abstractIndex) : "";

            List<String> authorLines = new ArrayList<>();
            String adviserName = "";
            String schoolName = "";

            for (String line : metadataBlock.split("\\r?\\n")) {
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.toLowerCase().contains("corresponding author") || trimmedLine.contains("@")) {
                    continue;
                }
                if (trimmedLine.toLowerCase().contains("university") || trimmedLine.toLowerCase().contains("school")) {
                    schoolName = trimmedLine.replaceAll("^[1234567890-9]", "").trim();
                } else if (trimmedLine.toLowerCase().contains("adviser") || trimmedLine.toLowerCase().contains("advisor")) {
                    adviserName = trimmedLine.replaceAll("(?i)research\\s+advis(e|o)r", "").replace(",", "").trim();
                } else if (trimmedLine.length() > 5) { // Likely an author line
                    authorLines.add(trimmedLine);
                }
            }
            results.put("school", schoolName);
            if (!adviserName.isEmpty()) {
                results.put("advisor", parseFullName(adviserName));
            }
            if (!authorLines.isEmpty()) {
                results.put("authors", parseAuthorLines(authorLines));
            }



            if (abstractIndex != -1) {
                int endOfAbstract = (keywordsIndex > abstractIndex) ? keywordsIndex : lowerCaseText.indexOf("introduction", abstractIndex);
                if (endOfAbstract == -1) endOfAbstract = text.length();
                String abstractText = text.substring(abstractIndex + "abstract".length(), endOfAbstract)
                        .replaceAll("^[\\s:.]+", "").replaceAll("\\s+", " ").trim();
                results.put("abstract", abstractText);
            }


            if (keywordsIndex != -1) {
                int endOfKeywords = text.indexOf("\n", keywordsIndex);
                if (endOfKeywords == -1) endOfKeywords = text.length();
                String keywordsText = text.substring(keywordsIndex + "keywords".length(), endOfKeywords)
                        .replaceAll("^[\\s:.]+", "").replaceAll("\\.$", "").trim();
                String cleanedKeywords = Arrays.stream(keywordsText.split("[;,.]"))
                        .map(String::trim).filter(k -> !k.isEmpty())
                        .collect(Collectors.joining("; "));
                results.put("keywords", cleanedKeywords);
            }

            return results;
        }
    }

    /**
     * Parses a block of text containing author names.
     */
    private static List<Map<String, String>> parseAuthorLines(List<String> authorLines) {
        String allAuthorsText = String.join(" ", authorLines)
                .replaceAll("\\s+and\\s+", "|")
                .replaceAll(",", "|")
                .replaceAll("[1234567890-9]", "|");

        return Arrays.stream(allAuthorsText.split("\\|"))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .map(PdfAutoPopulator::parseFullName)
                .collect(Collectors.toList());
    }

    /**
     * Parses a single full name into a map of its components (last, first, middle).
     * Assumes a "First Middle Last" or "Last, First Middle" structure.
     */
    private static Map<String, String> parseFullName(String fullName) {
        Map<String, String> nameMap = new HashMap<>();
        fullName = fullName.replaceAll("[123456789]|\\d+$", "").replace(",", "").trim();
        if (fullName.isEmpty()) return nameMap;

        List<String> parts = new ArrayList<>(Arrays.asList(fullName.split("\\s+")));
        if (parts.isEmpty()) return nameMap;

        String lastName = parts.remove(parts.size() - 1);
        List<String> firstNameParts = new ArrayList<>();
        List<String> middleNameParts = new ArrayList<>();

        for (String part : parts) {
            if (part.matches("^[A-Z]\\.?$")) { // Middle initial (e.g., A. or B)
                middleNameParts.add(part);
            } else {
                firstNameParts.add(part);
            }
        }

        nameMap.put("lastName", lastName);
        nameMap.put("firstName", String.join(" ", firstNameParts));
        nameMap.put("middleName", String.join(" ", middleNameParts));
        return nameMap;
    }

    /**
     * Heuristically extracts the document title from the raw text.
     * It assumes the title is the text between the start of the document and the
     * beginning of the author/metadata section.
     */
    private static String extractTitleFromText(String text, int abstractIndex) {
        if (abstractIndex == -1) abstractIndex = text.length();
        String relevantText = text.substring(0, abstractIndex);
        String[] lines = relevantText.split("\\r?\\n");
        StringBuilder titleBuilder = new StringBuilder();
        boolean potentialAuthorSection = false;

        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty()) {
                if (!titleBuilder.toString().isEmpty()) break;
                else continue;
            }

            String lowerTrimmedLine = trimmedLine.toLowerCase();
            // Heuristic to detect the start of metadata/authors
            if (lowerTrimmedLine.matches(".*(university|school|adviser|advisor|abstract|keywords|gmail\\.com|\\.edu).*") ||
                    (trimmedLine.contains(",") && trimmedLine.length() < 100 && !trimmedLine.contains(":")) ||
                    (trimmedLine.split("\\s+").length < 4 && trimmedLine.length() < 30)) {
                potentialAuthorSection = true;
            }

            if (potentialAuthorSection && !titleBuilder.toString().isEmpty()) {
                break;
            }

            if (!potentialAuthorSection && trimmedLine.length() > 5) {
                titleBuilder.append(trimmedLine).append(" ");
            }
        }
        return titleBuilder.toString().trim();
    }
}