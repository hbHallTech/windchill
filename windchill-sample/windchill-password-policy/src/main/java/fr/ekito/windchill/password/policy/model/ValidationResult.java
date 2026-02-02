package fr.ekito.windchill.password.policy.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the result of a password validation against a policy.
 * Contains validation status and detailed error messages.
 */
public class ValidationResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Whether the password is valid */
    private boolean valid;

    /** List of validation error messages */
    private List<String> errors;

    /** List of validation warning messages */
    private List<String> warnings;

    /** Password strength score (0-100) */
    private int strengthScore;

    /** Password strength level */
    private PasswordStrength strengthLevel;

    /**
     * Enum representing password strength levels.
     */
    public enum PasswordStrength {
        VERY_WEAK(0, 20, "Very Weak"),
        WEAK(21, 40, "Weak"),
        FAIR(41, 60, "Fair"),
        STRONG(61, 80, "Strong"),
        VERY_STRONG(81, 100, "Very Strong");

        private final int minScore;
        private final int maxScore;
        private final String label;

        PasswordStrength(int minScore, int maxScore, String label) {
            this.minScore = minScore;
            this.maxScore = maxScore;
            this.label = label;
        }

        public int getMinScore() {
            return minScore;
        }

        public int getMaxScore() {
            return maxScore;
        }

        public String getLabel() {
            return label;
        }

        public static PasswordStrength fromScore(int score) {
            for (PasswordStrength strength : values()) {
                if (score >= strength.minScore && score <= strength.maxScore) {
                    return strength;
                }
            }
            return VERY_WEAK;
        }
    }

    /**
     * Default constructor.
     */
    public ValidationResult() {
        this.valid = true;
        this.errors = new ArrayList<String>();
        this.warnings = new ArrayList<String>();
        this.strengthScore = 0;
        this.strengthLevel = PasswordStrength.VERY_WEAK;
    }

    /**
     * Creates a successful validation result.
     * @return A valid ValidationResult
     */
    public static ValidationResult success() {
        ValidationResult result = new ValidationResult();
        result.valid = true;
        return result;
    }

    /**
     * Creates a failed validation result with a single error.
     * @param errorMessage The error message
     * @return An invalid ValidationResult
     */
    public static ValidationResult failure(String errorMessage) {
        ValidationResult result = new ValidationResult();
        result.valid = false;
        result.addError(errorMessage);
        return result;
    }

    /**
     * Adds an error message and marks the result as invalid.
     * @param error The error message
     */
    public void addError(String error) {
        this.errors.add(error);
        this.valid = false;
    }

    /**
     * Adds a warning message.
     * @param warning The warning message
     */
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }

    /**
     * Checks if the validation passed.
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Sets the valid status.
     * @param valid The validity status
     */
    public void setValid(boolean valid) {
        this.valid = valid;
    }

    /**
     * Gets the list of error messages.
     * @return Unmodifiable list of errors
     */
    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /**
     * Gets the list of warning messages.
     * @return Unmodifiable list of warnings
     */
    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    /**
     * Checks if there are any errors.
     * @return true if there are errors
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * Checks if there are any warnings.
     * @return true if there are warnings
     */
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    /**
     * Gets the password strength score.
     * @return Strength score (0-100)
     */
    public int getStrengthScore() {
        return strengthScore;
    }

    /**
     * Sets the password strength score.
     * @param strengthScore Score from 0 to 100
     */
    public void setStrengthScore(int strengthScore) {
        this.strengthScore = Math.max(0, Math.min(100, strengthScore));
        this.strengthLevel = PasswordStrength.fromScore(this.strengthScore);
    }

    /**
     * Gets the password strength level.
     * @return The strength level
     */
    public PasswordStrength getStrengthLevel() {
        return strengthLevel;
    }

    /**
     * Gets a formatted error message string.
     * @return All errors joined by newlines
     */
    public String getFormattedErrors() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < errors.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append("- ").append(errors.get(i));
        }
        return sb.toString();
    }

    /**
     * Merges another validation result into this one.
     * @param other The other validation result
     */
    public void merge(ValidationResult other) {
        if (!other.isValid()) {
            this.valid = false;
        }
        for (String error : other.errors) {
            this.errors.add(error);
        }
        for (String warning : other.warnings) {
            this.warnings.add(warning);
        }
    }

    @Override
    public String toString() {
        return "ValidationResult{" +
                "valid=" + valid +
                ", errors=" + errors.size() +
                ", warnings=" + warnings.size() +
                ", strengthLevel=" + strengthLevel +
                '}';
    }
}
