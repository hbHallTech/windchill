package fr.ekito.windchill.password.policy.service;

import fr.ekito.windchill.password.policy.model.PasswordPolicy;
import fr.ekito.windchill.password.policy.model.ValidationResult;
import wt.method.RemoteAccess;
import wt.services.ServiceFactory;
import wt.util.WTException;

import java.util.List;

/**
 * Helper class for accessing the Password Policy Service remotely.
 * Implements RemoteAccess for Windchill RMI support.
 */
public final class PasswordPolicyHelper implements RemoteAccess {

    /** The service instance */
    public static final PasswordPolicyService service;

    static {
        service = (PasswordPolicyService) ServiceFactory.getService(PasswordPolicyService.class);
    }

    /**
     * Validates a password against the active policy.
     *
     * @param password The password to validate
     * @param username The username
     * @return ValidationResult containing validation status
     * @throws WTException if an error occurs
     */
    public static ValidationResult validatePassword(String password, String username) throws WTException {
        return service.validatePassword(password, username);
    }

    /**
     * Validates a password against a specific policy.
     *
     * @param password The password to validate
     * @param username The username
     * @param policyName The policy name
     * @return ValidationResult containing validation status
     * @throws WTException if an error occurs
     */
    public static ValidationResult validatePassword(String password, String username, String policyName) throws WTException {
        return service.validatePassword(password, username, policyName);
    }

    /**
     * Gets the currently active password policy.
     *
     * @return The active PasswordPolicy
     * @throws WTException if an error occurs
     */
    public static PasswordPolicy getActivePolicy() throws WTException {
        return service.getActivePolicy();
    }

    /**
     * Gets a password policy by name.
     *
     * @param policyName The policy name
     * @return The PasswordPolicy
     * @throws WTException if an error occurs
     */
    public static PasswordPolicy getPolicyByName(String policyName) throws WTException {
        return service.getPolicyByName(policyName);
    }

    /**
     * Gets all available password policies.
     *
     * @return List of all policies
     * @throws WTException if an error occurs
     */
    public static List<PasswordPolicy> getAllPolicies() throws WTException {
        return service.getAllPolicies();
    }

    /**
     * Creates a new password policy.
     *
     * @param policy The policy to create
     * @return The created policy
     * @throws WTException if an error occurs
     */
    public static PasswordPolicy createPolicy(PasswordPolicy policy) throws WTException {
        return service.createPolicy(policy);
    }

    /**
     * Updates an existing password policy.
     *
     * @param policy The policy to update
     * @return The updated policy
     * @throws WTException if an error occurs
     */
    public static PasswordPolicy updatePolicy(PasswordPolicy policy) throws WTException {
        return service.updatePolicy(policy);
    }

    /**
     * Deletes a password policy.
     *
     * @param policyName The name of the policy to delete
     * @throws WTException if an error occurs
     */
    public static void deletePolicy(String policyName) throws WTException {
        service.deletePolicy(policyName);
    }

    /**
     * Sets a policy as the active policy.
     *
     * @param policyName The policy name to activate
     * @throws WTException if an error occurs
     */
    public static void setActivePolicy(String policyName) throws WTException {
        service.setActivePolicy(policyName);
    }

    /**
     * Checks if a user's password has expired.
     *
     * @param username The username to check
     * @return true if expired
     * @throws WTException if an error occurs
     */
    public static boolean isPasswordExpired(String username) throws WTException {
        return service.isPasswordExpired(username);
    }

    /**
     * Gets days until password expiration.
     *
     * @param username The username to check
     * @return Days until expiration
     * @throws WTException if an error occurs
     */
    public static int getDaysUntilExpiration(String username) throws WTException {
        return service.getDaysUntilExpiration(username);
    }

    /**
     * Checks if password is in user's history.
     *
     * @param password The password to check
     * @param username The username
     * @return true if in history
     * @throws WTException if an error occurs
     */
    public static boolean isPasswordInHistory(String password, String username) throws WTException {
        return service.isPasswordInHistory(password, username);
    }

    /**
     * Calculates password strength.
     *
     * @param password The password to evaluate
     * @return Strength score (0-100)
     * @throws WTException if an error occurs
     */
    public static int calculatePasswordStrength(String password) throws WTException {
        return service.calculatePasswordStrength(password);
    }

    /**
     * Generates a compliant password.
     *
     * @return Generated password
     * @throws WTException if an error occurs
     */
    public static String generateCompliantPassword() throws WTException {
        return service.generateCompliantPassword();
    }

    /**
     * Generates a compliant password for a specific policy.
     *
     * @param policyName The policy name
     * @return Generated password
     * @throws WTException if an error occurs
     */
    public static String generateCompliantPassword(String policyName) throws WTException {
        return service.generateCompliantPassword(policyName);
    }
}
