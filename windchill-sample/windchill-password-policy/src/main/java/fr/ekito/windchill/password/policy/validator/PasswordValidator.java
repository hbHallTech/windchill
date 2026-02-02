package fr.ekito.windchill.password.policy.validator;

import fr.ekito.windchill.password.policy.model.PasswordPolicy;
import fr.ekito.windchill.password.policy.model.ValidationResult;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Validates passwords against a password policy.
 * Provides comprehensive validation including length, complexity, and security checks.
 */
public class PasswordValidator {

    /** Common weak passwords that should be rejected */
    private static final Set<String> COMMON_PASSWORDS = new HashSet<String>(Arrays.asList(
        "password", "123456", "12345678", "qwerty", "abc123", "monkey", "1234567",
        "letmein", "trustno1", "dragon", "baseball", "iloveyou", "master", "sunshine",
        "ashley", "bailey", "passw0rd", "shadow", "123123", "654321", "superman",
        "qazwsx", "michael", "football", "password1", "password123", "welcome",
        "welcome1", "admin", "admin123", "root", "toor", "changeme", "default"
    ));

    /** Characters for password generation */
    private static final String UPPERCASE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE_CHARS = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGIT_CHARS = "0123456789";

    private final PasswordPolicy policy;

    /**
     * Creates a validator with the given policy.
     *
     * @param policy The password policy to validate against
     */
    public PasswordValidator(PasswordPolicy policy) {
        this.policy = policy;
    }

    /**
     * Validates a password against the policy.
     *
     * @param password The password to validate
     * @param username The username (optional, for additional checks)
     * @return ValidationResult with status and any error messages
     */
    public ValidationResult validate(String password, String username) {
        ValidationResult result = new ValidationResult();

        if (password == null || password.isEmpty()) {
            result.addError("Password cannot be empty");
            return result;
        }

        // Length validation
        validateLength(password, result);

        // Character type validation
        validateUppercase(password, result);
        validateLowercase(password, result);
        validateDigits(password, result);
        validateSpecialChars(password, result);

        // Advanced validation
        validateConsecutiveChars(password, result);
        validateUsernameInPassword(password, username, result);
        validateCommonWords(password, result);

        // Calculate strength score
        int strengthScore = calculateStrength(password);
        result.setStrengthScore(strengthScore);

        // Add warnings for weak passwords
        if (strengthScore < 60 && result.isValid()) {
            result.addWarning("Password is valid but could be stronger");
        }

        return result;
    }

    /**
     * Validates password length.
     */
    private void validateLength(String password, ValidationResult result) {
        int length = password.length();

        if (length < policy.getMinLength()) {
            result.addError("Password must be at least " + policy.getMinLength() + " characters long");
        }

        if (length > policy.getMaxLength()) {
            result.addError("Password must not exceed " + policy.getMaxLength() + " characters");
        }
    }

    /**
     * Validates minimum uppercase characters.
     */
    private void validateUppercase(String password, ValidationResult result) {
        int count = countUppercase(password);
        if (count < policy.getMinUppercase()) {
            result.addError("Password must contain at least " + policy.getMinUppercase() + " uppercase letter(s)");
        }
    }

    /**
     * Validates minimum lowercase characters.
     */
    private void validateLowercase(String password, ValidationResult result) {
        int count = countLowercase(password);
        if (count < policy.getMinLowercase()) {
            result.addError("Password must contain at least " + policy.getMinLowercase() + " lowercase letter(s)");
        }
    }

    /**
     * Validates minimum digit characters.
     */
    private void validateDigits(String password, ValidationResult result) {
        int count = countDigits(password);
        if (count < policy.getMinDigits()) {
            result.addError("Password must contain at least " + policy.getMinDigits() + " digit(s)");
        }
    }

    /**
     * Validates minimum special characters.
     */
    private void validateSpecialChars(String password, ValidationResult result) {
        int count = countSpecialChars(password);
        if (count < policy.getMinSpecialChars()) {
            result.addError("Password must contain at least " + policy.getMinSpecialChars() +
                " special character(s) from: " + policy.getAllowedSpecialChars());
        }
    }

    /**
     * Validates maximum consecutive identical characters.
     */
    private void validateConsecutiveChars(String password, ValidationResult result) {
        int maxConsecutive = policy.getMaxConsecutiveChars();
        if (maxConsecutive <= 0) {
            return;
        }

        int consecutiveCount = 1;
        char previousChar = 0;

        for (int i = 0; i < password.length(); i++) {
            char currentChar = password.charAt(i);
            if (currentChar == previousChar) {
                consecutiveCount++;
                if (consecutiveCount > maxConsecutive) {
                    result.addError("Password cannot have more than " + maxConsecutive +
                        " consecutive identical characters");
                    return;
                }
            } else {
                consecutiveCount = 1;
            }
            previousChar = currentChar;
        }
    }

    /**
     * Validates that password doesn't contain username.
     */
    private void validateUsernameInPassword(String password, String username, ValidationResult result) {
        if (policy.isAllowUsernameInPassword() || username == null || username.isEmpty()) {
            return;
        }

        String lowerPassword = password.toLowerCase();
        String lowerUsername = username.toLowerCase();

        if (lowerPassword.contains(lowerUsername)) {
            result.addError("Password cannot contain your username");
        }
    }

    /**
     * Validates that password doesn't contain common words.
     */
    private void validateCommonWords(String password, ValidationResult result) {
        if (policy.isAllowCommonWords()) {
            return;
        }

        String lowerPassword = password.toLowerCase();
        for (String commonPassword : COMMON_PASSWORDS) {
            if (lowerPassword.contains(commonPassword)) {
                result.addError("Password contains a common word or pattern that is not allowed");
                return;
            }
        }
    }

    /**
     * Counts uppercase characters in a string.
     */
    private int countUppercase(String str) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (Character.isUpperCase(str.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts lowercase characters in a string.
     */
    private int countLowercase(String str) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (Character.isLowerCase(str.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts digit characters in a string.
     */
    private int countDigits(String str) {
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (Character.isDigit(str.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts special characters in a string.
     */
    private int countSpecialChars(String str) {
        int count = 0;
        String allowedSpecial = policy.getAllowedSpecialChars();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (allowedSpecial.indexOf(c) >= 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * Calculates password strength score (0-100).
     *
     * @param password The password to evaluate
     * @return Strength score
     */
    public int calculateStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }

        int score = 0;

        // Length contribution (up to 30 points)
        int lengthScore = Math.min(password.length() * 2, 30);
        score += lengthScore;

        // Character variety (up to 40 points)
        boolean hasUpper = countUppercase(password) > 0;
        boolean hasLower = countLowercase(password) > 0;
        boolean hasDigit = countDigits(password) > 0;
        boolean hasSpecial = countSpecialChars(password) > 0;

        int varietyCount = 0;
        if (hasUpper) varietyCount++;
        if (hasLower) varietyCount++;
        if (hasDigit) varietyCount++;
        if (hasSpecial) varietyCount++;

        score += varietyCount * 10;

        // Bonus for exceeding minimum requirements (up to 20 points)
        if (password.length() > policy.getMinLength() + 4) score += 5;
        if (countUppercase(password) > policy.getMinUppercase()) score += 5;
        if (countDigits(password) > policy.getMinDigits()) score += 5;
        if (countSpecialChars(password) > policy.getMinSpecialChars()) score += 5;

        // Penalty for common patterns (up to -20 points)
        String lowerPassword = password.toLowerCase();
        if (COMMON_PASSWORDS.contains(lowerPassword)) {
            score -= 20;
        }

        // Penalty for sequential characters
        if (hasSequentialChars(password)) {
            score -= 10;
        }

        return Math.max(0, Math.min(100, score));
    }

    /**
     * Checks for sequential characters (abc, 123, etc.).
     */
    private boolean hasSequentialChars(String password) {
        String sequences = "abcdefghijklmnopqrstuvwxyz0123456789";
        String lowerPassword = password.toLowerCase();

        for (int i = 0; i < lowerPassword.length() - 2; i++) {
            String substring = lowerPassword.substring(i, i + 3);
            if (sequences.contains(substring)) {
                return true;
            }
        }

        // Check reverse sequences
        String reverseSequences = "zyxwvutsrqponmlkjihgfedcba9876543210";
        for (int i = 0; i < lowerPassword.length() - 2; i++) {
            String substring = lowerPassword.substring(i, i + 3);
            if (reverseSequences.contains(substring)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Generates a random password that complies with the policy.
     *
     * @return A compliant random password
     */
    public String generateCompliantPassword() {
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        String specialChars = policy.getAllowedSpecialChars();

        // Ensure minimum requirements are met
        for (int i = 0; i < policy.getMinUppercase(); i++) {
            password.append(UPPERCASE_CHARS.charAt(random.nextInt(UPPERCASE_CHARS.length())));
        }
        for (int i = 0; i < policy.getMinLowercase(); i++) {
            password.append(LOWERCASE_CHARS.charAt(random.nextInt(LOWERCASE_CHARS.length())));
        }
        for (int i = 0; i < policy.getMinDigits(); i++) {
            password.append(DIGIT_CHARS.charAt(random.nextInt(DIGIT_CHARS.length())));
        }
        for (int i = 0; i < policy.getMinSpecialChars(); i++) {
            password.append(specialChars.charAt(random.nextInt(specialChars.length())));
        }

        // Fill remaining length with random characters
        String allChars = UPPERCASE_CHARS + LOWERCASE_CHARS + DIGIT_CHARS + specialChars;
        int remainingLength = policy.getMinLength() - password.length();
        if (remainingLength < 0) remainingLength = 0;

        // Add extra characters for stronger password
        int extraChars = Math.max(remainingLength, 4);
        for (int i = 0; i < extraChars; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Shuffle the password characters
        char[] passwordArray = password.toString().toCharArray();
        for (int i = passwordArray.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = passwordArray[i];
            passwordArray[i] = passwordArray[j];
            passwordArray[j] = temp;
        }

        return new String(passwordArray);
    }
}
