package fr.ekito.windchill.password.policy.exception;

import wt.util.WTException;

/**
 * Exception thrown when a password policy operation fails.
 */
public class PasswordPolicyException extends WTException {

    private static final long serialVersionUID = 1L;

    /** Error code for categorizing the exception */
    private String errorCode;

    /**
     * Error codes for password policy exceptions.
     */
    public static final String ERROR_POLICY_NOT_FOUND = "POLICY_NOT_FOUND";
    public static final String ERROR_POLICY_ALREADY_EXISTS = "POLICY_ALREADY_EXISTS";
    public static final String ERROR_CANNOT_DELETE_ACTIVE_POLICY = "CANNOT_DELETE_ACTIVE_POLICY";
    public static final String ERROR_VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String ERROR_USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String ERROR_PASSWORD_IN_HISTORY = "PASSWORD_IN_HISTORY";
    public static final String ERROR_PASSWORD_TOO_RECENT = "PASSWORD_TOO_RECENT";
    public static final String ERROR_ACCOUNT_LOCKED = "ACCOUNT_LOCKED";

    /**
     * Creates a new PasswordPolicyException with a message.
     *
     * @param message The error message
     */
    public PasswordPolicyException(String message) {
        super(message);
    }

    /**
     * Creates a new PasswordPolicyException with a message and error code.
     *
     * @param message The error message
     * @param errorCode The error code
     */
    public PasswordPolicyException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Creates a new PasswordPolicyException with a message and cause.
     *
     * @param message The error message
     * @param cause The cause of the exception
     */
    public PasswordPolicyException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new PasswordPolicyException with a message, error code, and cause.
     *
     * @param message The error message
     * @param errorCode The error code
     * @param cause The cause of the exception
     */
    public PasswordPolicyException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Gets the error code.
     *
     * @return The error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Sets the error code.
     *
     * @param errorCode The error code
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Creates a "policy not found" exception.
     *
     * @param policyName The name of the policy
     * @return PasswordPolicyException
     */
    public static PasswordPolicyException policyNotFound(String policyName) {
        return new PasswordPolicyException(
            "Password policy not found: " + policyName,
            ERROR_POLICY_NOT_FOUND
        );
    }

    /**
     * Creates a "policy already exists" exception.
     *
     * @param policyName The name of the policy
     * @return PasswordPolicyException
     */
    public static PasswordPolicyException policyAlreadyExists(String policyName) {
        return new PasswordPolicyException(
            "Password policy already exists: " + policyName,
            ERROR_POLICY_ALREADY_EXISTS
        );
    }

    /**
     * Creates a "cannot delete active policy" exception.
     *
     * @param policyName The name of the policy
     * @return PasswordPolicyException
     */
    public static PasswordPolicyException cannotDeleteActivePolicy(String policyName) {
        return new PasswordPolicyException(
            "Cannot delete active password policy: " + policyName,
            ERROR_CANNOT_DELETE_ACTIVE_POLICY
        );
    }

    /**
     * Creates a "user not found" exception.
     *
     * @param username The username
     * @return PasswordPolicyException
     */
    public static PasswordPolicyException userNotFound(String username) {
        return new PasswordPolicyException(
            "User not found: " + username,
            ERROR_USER_NOT_FOUND
        );
    }

    /**
     * Creates a "password in history" exception.
     *
     * @return PasswordPolicyException
     */
    public static PasswordPolicyException passwordInHistory() {
        return new PasswordPolicyException(
            "Password has been used previously",
            ERROR_PASSWORD_IN_HISTORY
        );
    }

    /**
     * Creates a "password too recent" exception.
     *
     * @param minDays The minimum days before password can be changed
     * @return PasswordPolicyException
     */
    public static PasswordPolicyException passwordTooRecent(int minDays) {
        return new PasswordPolicyException(
            "Password cannot be changed. Minimum age is " + minDays + " day(s)",
            ERROR_PASSWORD_TOO_RECENT
        );
    }

    /**
     * Creates an "account locked" exception.
     *
     * @param username The username
     * @param minutes The lockout duration in minutes
     * @return PasswordPolicyException
     */
    public static PasswordPolicyException accountLocked(String username, int minutes) {
        return new PasswordPolicyException(
            "Account " + username + " is locked for " + minutes + " minutes",
            ERROR_ACCOUNT_LOCKED
        );
    }
}
