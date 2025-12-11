package ph.edu.dlsu.rsearch_v3;

import java.util.List;
import java.util.Map;

public interface SearchProvider {

    /**
     * Filters documents based on a map of criteria.
     * Keys can include "keyword", "year", "documentType", etc.
     */
    List<Document> filterDocuments(Map<String, Object> criteria);

    /**
     * Adds a new document to the data source.
     */
    void addDocument(Document doc);

    /**
     * Updates an existing document in the data source.
     */
    void updateDocument(Document doc);

    /**
     * Deletes a document from the data source by its ID.
     */
    void deleteDocument(int documentId);

    /**
     * Authenticates a user based on username and password.
     */
    User authenticateUser(String username, String password);
}