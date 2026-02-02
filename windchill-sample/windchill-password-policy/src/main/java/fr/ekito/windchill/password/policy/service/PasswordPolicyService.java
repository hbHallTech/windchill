package fr.ekito.windchill.password.policy.service;

import fr.ekito.windchill.password.policy.model.PasswordPolicy;
import fr.ekito.windchill.password.policy.model.ValidationResult;
import wt.method.RemoteInterface;
import wt.util.WTException;

import java.util.List;

/**
 * Remote interface for Password Policy Management Service.
 * Provides operations to manage password policies and validate user passwords.
 */
@RemoteInterface
public interface PasswordPolicyService {

    /**
     * Validates a password against the active policy.
     *
     * @param password The password to validate
     * @param username The username (for checking username in password)
     * @return ValidationResult containing validation status and any errors
     * @throws WTException if an error occurs during validation
     */
    ValidationResult validatePassword(String password, String username) throws WTException;

    /**
     * Validates a password against a specific policy.
     *
     * @param password The password to validate
     * @param username The username
     * @param policyName The name of the policy to validate against
     * @return ValidationResult containing validation status and any errors
     * @throws WTException if an error occurs during validation
     */
    ValidationResult validatePassword(String password, String username, String policyName) throws WTException;

    /**
     * Gets the currently active password policy.
     *
     * @return The active PasswordPolicy
     * @throws WTException if no active policy exists or an error occurs
     */
    PasswordPolicy getActivePolicy() throws WTException;

    /**
     * Gets a password policy by name.
     *
     * @param policyName The name of the policy
     * @return The PasswordPolicy with the given name
     * @throws WTException if the policy doesn't exist or an error occurs
     */
    PasswordPolicy getPolicyByName(String policyName) throws WTException;

    /**
     * Gets all available password policies.
     *
     * @return List of all PasswordPolicy objects
     * @throws WTException if an error occurs
     */
    List<PasswordPolicy> getAllPolicies() throws WTException;

    /**
     * Creates a new password policy.
     *
     * @param policy The policy to create
     * @return The created PasswordPolicy
     * @throws WTException if the policy already exists or an error occurs
     */
    PasswordPolicy createPolicy(PasswordPolicy policy) throws WTException;

    /**
     * Updates an existing password policy.
     *
     * @param policy The policy with updated values
     * @return The updated PasswordPolicy
     * @throws WTException if the policy doesn't exist or an error occurs
     */
    PasswordPolicy updatePolicy(PasswordPolicy policy) throws WTException;

    /**
     * Deletes a password policy by name.
     *
     * @param policyName The name of the policy to delete
     * @throws WTException if the policy doesn't exist, is active, or an error occurs
     */
    void deletePolicy(String policyName) throws WTException;

    /**
     * Sets a policy as the active policy.
     *
     * @param policyName The name of the policy to activate
     * @throws WTException if the policy doesn't exist or an error occurs
     */
    void setActivePolicy(String policyName) throws WTException;

    /**
     * Checks if a user's password has expired.
     *
     * @param username The username to check
     * @return true if the password has expired, false otherwise
     * @throws WTException if the user doesn't exist or an error occurs
     */
    boolean isPasswordExpired(String username) throws WTException;

    /**
     * Gets the number of days until a user's password expires.
     *
     * @param username The username to check
     * @return Number of days until expiration, or -1 if password never expires
     * @throws WTException if the user doesn't exist or an error occurs
     */
    int getDaysUntilExpiration(String username) throws WTException;

    /**
     * Checks if a password has been used before by the user.
     *
     * @param password The password to check
     * @param username The username
     * @return true if the password was previously used, false otherwise
     * @throws WTException if an error occurs
     */
    boolean isPasswordInHistory(String password, String username) throws WTException;

    /**
     * Calculates the strength score of a password.
     *
     * @param password The password to evaluate
     * @return Strength score from 0 to 100
     * @throws WTException if an error occurs
     */
    int calculatePasswordStrength(String password) throws WTException;

    /**
     * Generates a password that complies with the active policy.
     *
     * @return A randomly generated compliant password
     * @throws WTException if an error occurs
     */
    String generateCompliantPassword() throws WTException;

    /**
     * Generates a password that complies with a specific policy.
     *
     * @param policyName The name of the policy
     * @return A randomly generated compliant password
     * @throws WTException if an error occurs
     */
    String generateCompliantPassword(String policyName) throws WTException;
}
