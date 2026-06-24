package com.bfhl.service;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link BfhlService}.
 *
 * <p>Processing rules:
 * <ul>
 *   <li>A token is numeric if it parses as a long (handles multi-digit strings like "334").</li>
 *   <li>A token is alphabetic if every character in it is a letter.</li>
 *   <li>Everything else is a special character token.</li>
 *   <li>Alphabets are upper-cased in the response array.</li>
 *   <li>Numbers are kept as strings; sum is the arithmetic total.</li>
 *   <li>concat_string: extract every letter from every token (preserving order),
 *       reverse the full letter sequence, then apply alternating-caps
 *       (index 0 → lowercase, index 1 → uppercase, …).</li>
 * </ul>
 */
@Service
public class BfhlServiceImpl implements BfhlService {

    @Value("${app.user.full-name}")
    private String fullName;          // e.g. "john_doe"

    @Value("${app.user.dob}")
    private String dob;               // e.g. "17091999"

    @Value("${app.user.email}")
    private String email;

    @Value("${app.user.roll-number}")
    private String rollNumber;

    @Override
    public BfhlResponse process(BfhlRequest request) {

        List<String> evenNumbers      = new ArrayList<>();
        List<String> oddNumbers       = new ArrayList<>();
        List<String> alphabets        = new ArrayList<>();
        List<String> specialChars     = new ArrayList<>();
        long         numericSum       = 0;
        StringBuilder allLetters      = new StringBuilder(); // every letter, in order

        for (String token : request.getData()) {

            if (isNumeric(token)) {
                long value = Long.parseLong(token);
                numericSum += value;
                if (value % 2 == 0) {
                    evenNumbers.add(token);
                } else {
                    oddNumbers.add(token);
                }

            } else if (isAlphabetic(token)) {
                alphabets.add(token.toUpperCase());
                allLetters.append(token);   // keep original case; reverse + alt-caps later

            } else {
                specialChars.add(token);
            }
        }

        String concatString = buildConcatString(allLetters.toString());

        return new BfhlResponse(
                true,
                fullName.toLowerCase() + "_" + dob,
                email,
                rollNumber,
                oddNumbers,
                evenNumbers,
                alphabets,
                specialChars,
                String.valueOf(numericSum),
                concatString
        );
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    /**
     * Returns true if the whole token represents an integer (positive or negative).
     */
    private boolean isNumeric(String token) {
        if (token == null || token.isEmpty()) return false;
        try {
            Long.parseLong(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Returns true if every character in the token is a Unicode letter.
     * Handles multi-character tokens like "ABCD" or "DOE".
     */
    private boolean isAlphabetic(String token) {
        if (token == null || token.isEmpty()) return false;
        for (char c : token.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Builds the concat_string:
     * 1. Collect all individual letters from the raw (pre-upper-case) alphabetic tokens.
     * 2. Reverse the entire letter sequence.
     * 3. Apply alternating-caps: index 0 → lowercase, index 1 → uppercase, etc.
     *
     * <p>Example (Example C): tokens A, ABCD, DOE
     *   letters = A A B C D D O E  → reversed = E O D D C B A A
     *   alt-caps → e O d D c B a A  → "EoDdCbAa" (index 0 lower = 'e'? – but expected is 'E').
     *
     * <p>Looking at the provided examples more carefully:
     *   Example A: alphabets in input are "a","R" → letters = "aR" → reversed = "Ra"
     *              alt-caps from index 0: R→uppercase='R', a→lowercase='a' → "Ra" ✓
     *   Example B: "a","y","b" → "ayb" → reversed "bya" → B(upper) y(lower) A(upper) → "ByA" ✓
     *   Example C: "A","ABCD","DOE" → "AABCDDOE" → reversed "EODDCBAA"
     *              index 0 upper, 1 lower, 2 upper … → E o D d C b A a → "EoDdCbAa" ✓
     *
     * Rule: index 0 → UPPERCASE, index 1 → lowercase, alternating.
     */
    private String buildConcatString(String allLetters) {
        // allLetters already holds every letter in input order
        String reversed = new StringBuilder(allLetters).reverse().toString();

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < reversed.length(); i++) {
            char c = reversed.charAt(i);
            if (i % 2 == 0) {
                result.append(Character.toUpperCase(c));
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }
}
