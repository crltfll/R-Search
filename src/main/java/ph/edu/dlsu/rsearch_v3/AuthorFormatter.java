package ph.edu.dlsu.rsearch_v3;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A utility class to handle formatting of author names.
 */
public class AuthorFormatter {

    /**
     * Converts a full name string (e.g., "Doe, John Michael") into an abbreviated format
     * (e.g., "Doe, J. M.").
     *
     * @param fullName The full name in "Last, First Middle" format.
     * @return The formatted string with initials.
     */
    public static String formatToInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        String[] parts = fullName.split(",", 2);
        String lastName = parts[0].trim();
        if (parts.length == 1) {
            return lastName; // Only last name is present
        }
        String[] givenNames = parts[1].trim().split("\\s+");
        String initials = Arrays.stream(givenNames)
                .filter(name -> !name.isEmpty())
                .map(name -> name.substring(0, 1).toUpperCase() + ".")
                .collect(Collectors.joining(" "));
        return lastName + ", " + initials;
    }

    /**
     * Formats a list of full names into a single string for display, with each name abbreviated.
     *
     * @param fullNames List of full names.
     * @param separator The separator to use between names (e.g., "; ").
     * @return A single formatted string.
     */
    public static String formatListToInitials(List<String> fullNames, String separator) {
        if (fullNames == null || fullNames.isEmpty()) {
            return "";
        }
        return fullNames.stream()
                .map(AuthorFormatter::formatToInitials)
                .collect(Collectors.joining(separator));
    }
}