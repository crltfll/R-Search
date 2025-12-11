package ph.edu.dlsu.rsearch_v3;

import org.apache.commons.csv.*;
import org.mindrot.jbcrypt.BCrypt;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Comparator;

@SuppressWarnings("CallToPrintStackTrace")
public class CsvDataManager implements SearchProvider {

    private static final String PAPERS_FILE = "papers.csv";
    private static final String USERS_FILE = "users.csv";
    private static final String ACTIVITY_LOG_FILE = "activity_log.csv";

    private static final String[] PAPER_HEADERS = {
            "documentId", "title", "authors", "publicationYear", "schoolName", "trackOrStrand",
            "researchAdvisor", "abstractText", "keywords", "filePath", "documentType",
            "researchTheme", "businessType", "artCategory", "artSubCategory"
    };
    private static final String[] USER_HEADERS = {"user_id", "username", "hashed_password", "user_type"};
    private static final String[] LOG_HEADERS = {"timestamp", "username", "action", "details"};

    public CsvDataManager() {
        createFileWithHeaders(PAPERS_FILE, PAPER_HEADERS);
        createFileWithHeaders(USERS_FILE, USER_HEADERS);
        createFileWithHeaders(ACTIVITY_LOG_FILE, LOG_HEADERS);

        if (readAllUsers().isEmpty()) {
            addUser(new AdminUser(1, "admin", BCrypt.hashpw("admin", BCrypt.gensalt()), "admin"));
            logActivity("System", "Initialized", "Default admin user created.");
        }
    }

    // SearchProvider Document Methods
    @Override
    public List<Document> filterDocuments(Map<String, Object> criteria) {
        Stream<Document> docStream = getAllDocuments().stream();

        // Keyword (searches title, abstract, keywords, authors)
        if (criteria.containsKey("keyword")) {
            String keyword = ((String) criteria.get("keyword")).toLowerCase();
            if (!keyword.isEmpty()) {
                docStream = docStream.filter(doc ->
                        doc.getTitle().toLowerCase().contains(keyword) ||
                                doc.getAbstractText().toLowerCase().contains(keyword) ||
                                doc.getKeywords().stream().anyMatch(k -> k.toLowerCase().contains(keyword)) ||
                                doc.getAuthors().stream().anyMatch(a -> a.toLowerCase().contains(keyword))
                );
            }
        }

        // Year
        if (criteria.containsKey("years")) {
            List<Integer> years = (List<Integer>) criteria.get("years");
            if (!years.isEmpty()) {
                docStream = docStream.filter(doc -> years.contains(doc.getPublicationYear()));
            }
        }

        // Document Type
        if (criteria.containsKey("documentType")) {
            String docType = (String) criteria.get("documentType");
            docStream = docStream.filter(doc -> doc.getDocumentType().equals(docType));
        }

        // Advanced Filters
        if (criteria.containsKey("includeTitle")) {
            String text = (String) criteria.get("includeTitle");
            docStream = docStream.filter(doc -> doc.getTitle().toLowerCase().contains(text));
        }
        if (criteria.containsKey("excludeTitle")) {
            String text = (String) criteria.get("excludeTitle");
            docStream = docStream.filter(doc -> !doc.getTitle().toLowerCase().contains(text));
        }
        if (criteria.containsKey("includeAuthors")) {
            String text = (String) criteria.get("includeAuthors");
            docStream = docStream.filter(doc -> doc.getAuthors().stream().anyMatch(a -> a.toLowerCase().contains(text)));
        }
        if (criteria.containsKey("excludeAuthors")) {
            String text = (String) criteria.get("excludeAuthors");
            docStream = docStream.filter(doc -> doc.getAuthors().stream().noneMatch(a -> a.toLowerCase().contains(text)));
        }
        if (criteria.containsKey("includeKeywords")) {
            String text = (String) criteria.get("includeKeywords");
            docStream = docStream.filter(doc -> doc.getKeywords().stream().anyMatch(k -> k.toLowerCase().contains(text)));
        }
        if (criteria.containsKey("excludeKeywords")) {
            String text = (String) criteria.get("excludeKeywords");
            docStream = docStream.filter(doc -> doc.getKeywords().stream().noneMatch(k -> k.toLowerCase().contains(text)));
        }
        if (criteria.containsKey("trackOrStrand")) {
            String text = (String) criteria.get("trackOrStrand");
            docStream = docStream.filter(doc -> doc.getTrackOrStrand().equalsIgnoreCase(text));
        }
        if (criteria.containsKey("researchAdvisor")) {
            String text = (String) criteria.get("researchAdvisor");
            docStream = docStream.filter(doc -> doc.getResearchAdvisor().toLowerCase().contains(text.toLowerCase()));
        }
        if (criteria.containsKey("researchTheme")) {
            String text = (String) criteria.get("researchTheme");
            docStream = docStream.filter(doc -> doc instanceof AcademicPaper && ((AcademicPaper) doc).getResearchTheme().equalsIgnoreCase(text));
        }
        if (criteria.containsKey("businessType")) {
            String text = (String) criteria.get("businessType");
            docStream = docStream.filter(doc -> doc instanceof BusinessPaper && ((BusinessPaper) doc).getBusinessType().equalsIgnoreCase(text));
        }
        if (criteria.containsKey("artCategory")) {
            String text = (String) criteria.get("artCategory");
            docStream = docStream.filter(doc -> doc instanceof ArtsPaper && ((ArtsPaper) doc).getArtCategory().equalsIgnoreCase(text));
        }
        if (criteria.containsKey("artSubCategory")) {
            String text = (String) criteria.get("artSubCategory");
            docStream = docStream.filter(doc -> doc instanceof ArtsPaper && ((ArtsPaper) doc).getArtSubCategory().toLowerCase().contains(text.toLowerCase()));
        }

        // Sorting
        String sortOrder = (String) criteria.getOrDefault("sortOrder", "Ascending");
        Comparator<Document> comparator = Comparator.comparing(Document::getTitle, String.CASE_INSENSITIVE_ORDER);
        if ("Descending".equals(sortOrder)) {
            comparator = comparator.reversed();
        }

        return docStream.sorted(comparator).collect(Collectors.toList());
    }

    @Override
    public void addDocument(Document doc) {
        List<Document> allDocs = getAllDocuments();
        allDocs.add(doc);
        writeAllDocuments(allDocs);
    }

    @Override
    public void updateDocument(Document doc) {
        List<Document> allDocs = getAllDocuments().stream()
                .map(d -> d.getDocumentId() == doc.getDocumentId() ? doc : d)
                .collect(Collectors.toList());
        writeAllDocuments(allDocs);
    }

    @Override
    public void deleteDocument(int documentId) {
        List<Document> allDocs = getAllDocuments().stream()
                .filter(d -> d.getDocumentId() != documentId)
                .collect(Collectors.toList());
        writeAllDocuments(allDocs);
    }

    // Public Helper Methods for Controllers
    @SuppressWarnings("CallToPrintStackTrace")
    public List<Document> getAllDocuments() {
        List<Document> documents = new ArrayList<>();
        if (!Files.exists(Paths.get(PAPERS_FILE))) return documents;
        try (Reader in = new FileReader(PAPERS_FILE)) {
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader(PAPER_HEADERS).setSkipHeaderRecord(true).build().parse(in);
            for (CSVRecord record : parser) {
                if (record.isConsistent() && !record.get("documentId").isEmpty()) {
                    documents.add(mapRecordToDocument(record));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return documents;
    }

    // SearchProvider User Method
    @Override
    public User authenticateUser(String username, String password) {
        return readAllUsers().stream().filter(user -> user.getUsername().equals(username) && BCrypt.checkpw(password, user.getHashedPassword())).findFirst().orElse(null);
    }

    // Public User Management Methods
    public List<User> readAllUsers() {
        List<User> users = new ArrayList<>();
        if (!Files.exists(Paths.get(USERS_FILE))) return users;
        try (Reader in = new FileReader(USERS_FILE)) {
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader(USER_HEADERS).setSkipHeaderRecord(true).build().parse(in);
            for (CSVRecord record : parser) {
                if (record.isConsistent()) users.add(mapRecordToUser(record));
            }
        } catch (IOException e) { /* Ignored */ }
        return users;
    }

    public void addUser(User user) {
        List<User> users = readAllUsers();
        users.add(user);
        writeAllUsers(users);
    }

    public void updateUser(User user) {
        List<User> users = readAllUsers().stream()
                .map(u -> u.getUserId() == user.getUserId() ? user : u)
                .collect(Collectors.toList());
        writeAllUsers(users);
    }

    public void deleteUser(int userId) {
        List<User> users = readAllUsers().stream()
                .filter(u -> u.getUserId() != userId)
                .collect(Collectors.toList());
        writeAllUsers(users);
    }

    public boolean userExists(String username) {
        return readAllUsers().stream().anyMatch(user -> user.getUsername().equalsIgnoreCase(username));
    }


    public void logActivity(String user, String action, String details) {
        try (CSVPrinter printer = new CSVPrinter(new FileWriter(ACTIVITY_LOG_FILE, true), CSVFormat.DEFAULT)) {
            printer.printRecord(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), user, action, details);
        } catch (IOException e) { //noinspection CallToPrintStackTrace
            e.printStackTrace(); }
    }

    public List<ActivityLog> readAllActivityLogs() {
        List<ActivityLog> logs = new ArrayList<>();
        if (!Files.exists(Paths.get(ACTIVITY_LOG_FILE))) return logs;
        try (Reader in = new FileReader(ACTIVITY_LOG_FILE)) {
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader(LOG_HEADERS).setSkipHeaderRecord(true).build().parse(in);
            for (CSVRecord record : parser) {
                if(record.isConsistent()) {
                    logs.add(new ActivityLog(record.get("timestamp"), record.get("username"), record.get("action"), record.get("details")));
                }
            }
        } catch (IOException e) { /* Ignored */ }
        Collections.reverse(logs); // Show newest logs first
        return logs;
    }

    public void clearActivityLog() {
        try (Writer writer = new FileWriter(ACTIVITY_LOG_FILE, false)) {
            CSVFormat.DEFAULT.builder().setHeader(LOG_HEADERS).build().print(writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Private Write and Map Helpers
    @SuppressWarnings("CallToPrintStackTrace")
    private void writeAllDocuments(List<Document> documents) {
        try (CSVPrinter printer = new CSVPrinter(new FileWriter(PAPERS_FILE, false), CSVFormat.DEFAULT.builder().setHeader(PAPER_HEADERS).build())) {
            for (Document doc : documents) {
                printer.printRecord(documentToCsvRecord(doc));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void writeAllUsers(List<User> users) {
        try (CSVPrinter printer = new CSVPrinter(new FileWriter(USERS_FILE, false), CSVFormat.DEFAULT.builder().setHeader(USER_HEADERS).build())) {
            for (User u : users) {
                printer.printRecord(u.getUserId(), u.getUsername(), u.getHashedPassword(), u instanceof AdminUser ? "admin" : "student");
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void createFileWithHeaders(String fileName, String... headers) {
        File file = new File(fileName);
        if (!file.exists()) {
            try (CSVPrinter printer = new CSVPrinter(new FileWriter(fileName, false), CSVFormat.DEFAULT.builder().setHeader(headers).build())) {
                printer.flush();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }
    private List<String> documentToCsvRecord(Document doc) {
        Map<String, String> recordMap = new LinkedHashMap<>();
        for (String header : PAPER_HEADERS) { recordMap.put(header, ""); }
        recordMap.put("documentId", String.valueOf(doc.getDocumentId()));
        recordMap.put("title", doc.getTitle());
        recordMap.put("authors", String.join("; ", doc.getAuthors()));
        recordMap.put("publicationYear", String.valueOf(doc.getPublicationYear()));
        recordMap.put("schoolName", doc.getSchoolName());
        recordMap.put("trackOrStrand", doc.getTrackOrStrand());
        recordMap.put("researchAdvisor", doc.getResearchAdvisor());
        recordMap.put("abstractText", doc.getAbstractText());
        recordMap.put("keywords", String.join("; ", doc.getKeywords()));
        recordMap.put("filePath", doc.getFilePath());
        recordMap.put("documentType", doc.getDocumentType());
        switch (doc) {
            case ArtsPaper paper -> {
                recordMap.put("researchTheme", paper.getResearchTheme());
                recordMap.put("artCategory", paper.getArtCategory());
                recordMap.put("artSubCategory", paper.getArtSubCategory());
            }
            case AcademicPaper academicPaper -> recordMap.put("researchTheme", academicPaper.getResearchTheme());
            case BusinessPaper businessPaper -> recordMap.put("businessType", businessPaper.getBusinessType());
            default -> {
            }
        }
        return new ArrayList<>(recordMap.values());
    }
    private Document mapRecordToDocument(CSVRecord record) {
        String docType = record.get("documentType");
        int id = Integer.parseInt(record.get("documentId"));
        String title = record.get("title");
        List<String> authors = Arrays.asList(record.get("authors").split(";\\s*"));
        int year = Integer.parseInt(record.get("publicationYear"));
        String school = record.get("schoolName");
        String track = record.get("trackOrStrand");
        String advisor = record.get("researchAdvisor");
        String abstractTxt = record.get("abstractText");
        List<String> keywords = Arrays.asList(record.get("keywords").split(";\\s*"));
        String filePath = record.get("filePath");
        return switch (docType) {
            case "Paper Presentation", "Poster Presentation" ->
                    new AcademicPaper(id, title, authors, year, school, track, advisor, abstractTxt, keywords, filePath, docType, record.get("researchTheme"));
            case "Business Presentation" ->
                    new BusinessPaper(id, title, authors, year, school, track, advisor, abstractTxt, keywords, filePath, record.get("businessType"));
            case "Arts and Design Research Presentation" ->
                    new ArtsPaper(id, title, authors, year, school, track, advisor, abstractTxt, keywords, filePath, record.get("researchTheme"), record.get("artCategory"), record.get("artSubCategory"));
            default ->
                    new AcademicPaper(id, title, authors, year, school, track, advisor, abstractTxt, keywords, filePath, "Unknown", "");
        };
    }
    private User mapRecordToUser(CSVRecord record) {
        String userType = record.get("user_type");
        int id = Integer.parseInt(record.get("user_id"));
        String username = record.get("username");
        String pass = record.get("hashed_password");
        if ("admin".equalsIgnoreCase(userType)) {
            return new AdminUser(id, username, pass, userType);
        } else {
            return new StudentUser(id, username, pass, userType);
        }
    }


}