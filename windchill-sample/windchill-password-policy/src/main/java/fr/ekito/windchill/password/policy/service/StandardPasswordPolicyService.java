package fr.ekito.windchill.password.policy.service;

import fr.ekito.windchill.password.policy.exception.PasswordPolicyException;
import fr.ekito.windchill.password.policy.model.PasswordPolicy;
import fr.ekito.windchill.password.policy.model.ValidationResult;
import fr.ekito.windchill.password.policy.validator.PasswordValidator;
import wt.services.StandardManager;
import wt.util.WTException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Standard implementation of the Password Policy Service.
 * Manages password policies and provides validation functionality.
 */
public class StandardPasswordPolicyService extends StandardManager implements PasswordPolicyService {

    private static final long serialVersionUID = 1L;

    /** Storage for password policies (in production, this would be persisted) */
    private Map<String, PasswordPolicy> policies;

    /** Name of the currently active policy */
    private String activePolicyName;

    /** Password history storage (username -> list of hashed passwords) */
    private Map<String, List<String>> passwordHistory;

    /** Password last change timestamps (username -> timestamp) */
    private Map<String, Long> passwordLastChanged;

    /**
     * Factory method to create a new instance.
     *
     * @return A new StandardPasswordPolicyService instance
     * @throws WTException if initialization fails
     */
    public static StandardPasswordPolicyService newStandardPasswordPolicyService() throws WTException {
        StandardPasswordPolicyService instance = new StandardPasswordPolicyService();
        instance.initialize();
        return instance;
    }

    /**
     * Initializes the service with default values.
     */
    protected void initialize() throws WTException {
        super.initialize();
        this.policies = new ConcurrentHashMap<String, PasswordPolicy>();
        this.passwordHistory = new ConcurrentHashMap<String, List<String>>();
        this.passwordLastChanged = new ConcurrentHashMap<String, Long>();

        // Create default policy
        PasswordPolicy defaultPolicy = new PasswordPolicy();
        defaultPolicy.setPolicyName("Default");
        defaultPolicy.setDescription("Default password policy for Windchill users");
        defaultPolicy.setActive(true);
        this.policies.put(defaultPolicy.getPolicyName(), defaultPolicy);
        this.activePolicyName = defaultPolicy.getPolicyName();

        // Create a strict policy
        PasswordPolicy strictPolicy = createStrictPolicy();
        this.policies.put(strictPolicy.getPolicyName(), strictPolicy);
    }

    /**
     * Creates a strict password policy preset.
     */
    private PasswordPolicy createStrictPolicy() {
        PasswordPolicy policy = new PasswordPolicy();
        policy.setPolicyName("Strict");
        policy.setDescription("Strict password policy for high-security environments");
        policy.setMinLength(12);
        policy.setMaxLength(128);
        policy.setMinUppercase(2);
        policy.setMinLowercase(2);
        policy.setMinDigits(2);
        policy.setMinSpecialChars(2);
        policy.setExpirationDays(30);
        policy.setPasswordHistory(10);
        policy.setMinPasswordAge(1);
        policy.setAllowUsernameInPassword(false);
        policy.setAllowCommonWords(false);
        policy.setMaxConsecutiveChars(2);
        policy.setMaxFailedAttempts(3);
        policy.setLockoutDurationMinutes(60);
        policy.setActive(false);
        return policy;
    }

    @Override
    public ValidationResult validatePassword(String password, String username) throws WTException {
        PasswordPolicy policy = getActivePolicy();
        PasswordValidator validator = new PasswordValidator(policy);
        return validator.validate(password, username);
    }

    @Override
    public ValidationResult validatePassword(String password, String username, String policyName) throws WTException {
        PasswordPolicy policy = getPolicyByName(policyName);
        PasswordValidator validator = new PasswordValidator(policy);
        return validator.validate(password, username);
    }

    @Override
    public PasswordPolicy getActivePolicy() throws WTException {
        if (activePolicyName == null || !policies.containsKey(activePolicyName)) {
            throw new PasswordPolicyException("No active password policy found");
        }
        return policies.get(activePolicyName);
    }

    @Override
    public PasswordPolicy getPolicyByName(String policyName) throws WTException {
        if (policyName == null || policyName.isEmpty()) {
            throw new PasswordPolicyException("Policy name cannot be null or empty");
        }

        PasswordPolicy policy = policies.get(policyName);
        if (policy == null) {
            throw PasswordPolicyException.policyNotFound(policyName);
        }
        return policy;
    }

    @Override
    public List<PasswordPolicy> getAllPolicies() throws WTException {
        return new ArrayList<PasswordPolicy>(policies.values());
    }

    @Override
    public PasswordPolicy createPolicy(PasswordPolicy policy) throws WTException {
        if (policy == null) {
            throw new PasswordPolicyException("Policy cannot be null");
        }

        String policyName = policy.getPolicyName();
        if (policyName == null || policyName.isEmpty()) {
            throw new PasswordPolicyException("Policy name cannot be null or empty");
        }

        if (policies.containsKey(policyName)) {
            throw PasswordPolicyException.policyAlreadyExists(policyName);
        }

        validatePolicyConfiguration(policy);
        policies.put(policyName, policy);

        return policy;
    }

    @Override
    public PasswordPolicy updatePolicy(PasswordPolicy policy) throws WTException {
        if (policy == null) {
            throw new PasswordPolicyException("Policy cannot be null");
        }

        String policyName = policy.getPolicyName();
        if (!policies.containsKey(policyName)) {
            throw PasswordPolicyException.policyNotFound(policyName);
        }

        validatePolicyConfiguration(policy);
        policies.put(policyName, policy);

        return policy;
    }

    @Override
    public void deletePolicy(String policyName) throws WTException {
        if (policyName == null || policyName.isEmpty()) {
            throw new PasswordPolicyException("Policy name cannot be null or empty");
        }

        if (!policies.containsKey(policyName)) {
            throw PasswordPolicyException.policyNotFound(policyName);
        }

        if (policyName.equals(activePolicyName)) {
            throw PasswordPolicyException.cannotDeleteActivePolicy(policyName);
        }

        policies.remove(policyName);
    }

    @Override
    public void setActivePolicy(String policyName) throws WTException {
        if (policyName == null || policyName.isEmpty()) {
            throw new PasswordPolicyException("Policy name cannot be null or empty");
        }

        if (!policies.containsKey(policyName)) {
            throw PasswordPolicyException.policyNotFound(policyName);
        }

        // Deactivate current policy
        if (activePolicyName != null && policies.containsKey(activePolicyName)) {
            policies.get(activePolicyName).setActive(false);
        }

        // Activate new policy
        activePolicyName = policyName;
        policies.get(policyName).setActive(true);
    }

    @Override
    public boolean isPasswordExpired(String username) throws WTException {
        PasswordPolicy policy = getActivePolicy();

        if (policy.getExpirationDays() == 0) {
            return false; // Password never expires
        }

        Long lastChanged = passwordLastChanged.get(username);
        if (lastChanged == null) {
            return false; // No record, assume not expired
        }

        long now = System.currentTimeMillis();
        long expirationMs = policy.getExpirationDays() * 24L * 60L * 60L * 1000L;

        return (now - lastChanged) > expirationMs;
    }

    @Override
    public int getDaysUntilExpiration(String username) throws WTException {
        PasswordPolicy policy = getActivePolicy();

        if (policy.getExpirationDays() == 0) {
            return -1; // Password never expires
        }

        Long lastChanged = passwordLastChanged.get(username);
        if (lastChanged == null) {
            return policy.getExpirationDays(); // Assume full period remaining
        }

        long now = System.currentTimeMillis();
        long expirationMs = policy.getExpirationDays() * 24L * 60L * 60L * 1000L;
        long remainingMs = expirationMs - (now - lastChanged);

        if (remainingMs < 0) {
            return 0; // Already expired
        }

        return (int) (remainingMs / (24L * 60L * 60L * 1000L));
    }

    @Override
    public boolean isPasswordInHistory(String password, String username) throws WTException {
        List<String> history = passwordHistory.get(username);
        if (history == null || history.isEmpty()) {
            return false;
        }

        String hashedPassword = hashPassword(password);
        return history.contains(hashedPassword);
    }

    @Override
    public int calculatePasswordStrength(String password) throws WTException {
        PasswordPolicy policy = getActivePolicy();
        PasswordValidator validator = new PasswordValidator(policy);
        return validator.calculateStrength(password);
    }

    @Override
    public String generateCompliantPassword() throws WTException {
        PasswordPolicy policy = getActivePolicy();
        PasswordValidator validator = new PasswordValidator(policy);
        return validator.generateCompliantPassword();
    }

    @Override
    public String generateCompliantPassword(String policyName) throws WTException {
        PasswordPolicy policy = getPolicyByName(policyName);
        PasswordValidator validator = new PasswordValidator(policy);
        return validator.generateCompliantPassword();
    }

    /**
     * Validates the policy configuration for consistency.
     *
     * @param policy The policy to validate
     * @throws PasswordPolicyException if the configuration is invalid
     */
    private void validatePolicyConfiguration(PasswordPolicy policy) throws PasswordPolicyException {
        if (policy.getMinLength() <= 0) {
            throw new PasswordPolicyException("Minimum length must be positive");
        }

        if (policy.getMaxLength() < policy.getMinLength()) {
            throw new PasswordPolicyException("Maximum length cannot be less than minimum length");
        }

        int minRequiredChars = policy.getMinUppercase() + policy.getMinLowercase() +
                              policy.getMinDigits() + policy.getMinSpecialChars();

        if (minRequiredChars > policy.getMinLength()) {
            throw new PasswordPolicyException(
                "Minimum length (" + policy.getMinLength() + ") cannot accommodate all required character types (" +
                minRequiredChars + ")"
            );
        }

        if (policy.getExpirationDays() < 0) {
            throw new PasswordPolicyException("Expiration days cannot be negative");
        }

        if (policy.getPasswordHistory() < 0) {
            throw new PasswordPolicyException("Password history cannot be negative");
        }

        if (policy.getMaxFailedAttempts() < 0) {
            throw new PasswordPolicyException("Max failed attempts cannot be negative");
        }

        if (policy.getLockoutDurationMinutes() < 0) {
            throw new PasswordPolicyException("Lockout duration cannot be negative");
        }
    }

    /**
     * Hashes a password for history comparison.
     * In production, use a proper password hashing algorithm like bcrypt.
     *
     * @param password The password to hash
     * @return Hashed password string
     */
    private String hashPassword(String password) {
        // Simple hash for demonstration - in production use bcrypt or similar
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toString(password.hashCode());
        }
    }

    /**
     * Records a password change for a user.
     * Updates the password history and last changed timestamp.
     *
     * @param username The username
     * @param newPassword The new password
     * @throws WTException if an error occurs
     */
    public void recordPasswordChange(String username, String newPassword) throws WTException {
        PasswordPolicy policy = getActivePolicy();

        // Update password history
        List<String> history = passwordHistory.get(username);
        if (history == null) {
            history = new ArrayList<String>();
            passwordHistory.put(username, history);
        }

        String hashedPassword = hashPassword(newPassword);
        history.add(0, hashedPassword);

        // Trim history to policy limit
        while (history.size() > policy.getPasswordHistory()) {
            history.remove(history.size() - 1);
        }

        // Update last changed timestamp
        passwordLastChanged.put(username, System.currentTimeMillis());
    }
}
