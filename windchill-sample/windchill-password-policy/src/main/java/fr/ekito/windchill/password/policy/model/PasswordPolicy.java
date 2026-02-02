package fr.ekito.windchill.password.policy.model;

import java.io.Serializable;

/**
 * Represents a password policy configuration for Windchill users.
 * This class defines the rules and constraints that passwords must meet.
 */
public class PasswordPolicy implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Minimum password length */
    private int minLength;

    /** Maximum password length */
    private int maxLength;

    /** Minimum number of uppercase characters required */
    private int minUppercase;

    /** Minimum number of lowercase characters required */
    private int minLowercase;

    /** Minimum number of numeric characters required */
    private int minDigits;

    /** Minimum number of special characters required */
    private int minSpecialChars;

    /** Allowed special characters */
    private String allowedSpecialChars;

    /** Password expiration period in days (0 = never expires) */
    private int expirationDays;

    /** Number of previous passwords to remember (prevent reuse) */
    private int passwordHistory;

    /** Minimum age of password in days before it can be changed */
    private int minPasswordAge;

    /** Whether the password can contain the username */
    private boolean allowUsernameInPassword;

    /** Whether the password can contain common words */
    private boolean allowCommonWords;

    /** Maximum number of consecutive identical characters */
    private int maxConsecutiveChars;

    /** Maximum number of failed login attempts before lockout */
    private int maxFailedAttempts;

    /** Account lockout duration in minutes */
    private int lockoutDurationMinutes;

    /** Policy name identifier */
    private String policyName;

    /** Policy description */
    private String description;

    /** Whether this policy is active */
    private boolean active;

    /**
     * Default constructor with reasonable default values.
     */
    public PasswordPolicy() {
        this.minLength = 8;
        this.maxLength = 128;
        this.minUppercase = 1;
        this.minLowercase = 1;
        this.minDigits = 1;
        this.minSpecialChars = 1;
        this.allowedSpecialChars = "!@#$%^&*()_+-=[]{}|;:',.<>?/~`";
        this.expirationDays = 90;
        this.passwordHistory = 5;
        this.minPasswordAge = 1;
        this.allowUsernameInPassword = false;
        this.allowCommonWords = false;
        this.maxConsecutiveChars = 3;
        this.maxFailedAttempts = 5;
        this.lockoutDurationMinutes = 30;
        this.policyName = "Default";
        this.description = "Default password policy";
        this.active = true;
    }

    // Getters and Setters

    public int getMinLength() {
        return minLength;
    }

    public void setMinLength(int minLength) {
        this.minLength = minLength;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    public int getMinUppercase() {
        return minUppercase;
    }

    public void setMinUppercase(int minUppercase) {
        this.minUppercase = minUppercase;
    }

    public int getMinLowercase() {
        return minLowercase;
    }

    public void setMinLowercase(int minLowercase) {
        this.minLowercase = minLowercase;
    }

    public int getMinDigits() {
        return minDigits;
    }

    public void setMinDigits(int minDigits) {
        this.minDigits = minDigits;
    }

    public int getMinSpecialChars() {
        return minSpecialChars;
    }

    public void setMinSpecialChars(int minSpecialChars) {
        this.minSpecialChars = minSpecialChars;
    }

    public String getAllowedSpecialChars() {
        return allowedSpecialChars;
    }

    public void setAllowedSpecialChars(String allowedSpecialChars) {
        this.allowedSpecialChars = allowedSpecialChars;
    }

    public int getExpirationDays() {
        return expirationDays;
    }

    public void setExpirationDays(int expirationDays) {
        this.expirationDays = expirationDays;
    }

    public int getPasswordHistory() {
        return passwordHistory;
    }

    public void setPasswordHistory(int passwordHistory) {
        this.passwordHistory = passwordHistory;
    }

    public int getMinPasswordAge() {
        return minPasswordAge;
    }

    public void setMinPasswordAge(int minPasswordAge) {
        this.minPasswordAge = minPasswordAge;
    }

    public boolean isAllowUsernameInPassword() {
        return allowUsernameInPassword;
    }

    public void setAllowUsernameInPassword(boolean allowUsernameInPassword) {
        this.allowUsernameInPassword = allowUsernameInPassword;
    }

    public boolean isAllowCommonWords() {
        return allowCommonWords;
    }

    public void setAllowCommonWords(boolean allowCommonWords) {
        this.allowCommonWords = allowCommonWords;
    }

    public int getMaxConsecutiveChars() {
        return maxConsecutiveChars;
    }

    public void setMaxConsecutiveChars(int maxConsecutiveChars) {
        this.maxConsecutiveChars = maxConsecutiveChars;
    }

    public int getMaxFailedAttempts() {
        return maxFailedAttempts;
    }

    public void setMaxFailedAttempts(int maxFailedAttempts) {
        this.maxFailedAttempts = maxFailedAttempts;
    }

    public int getLockoutDurationMinutes() {
        return lockoutDurationMinutes;
    }

    public void setLockoutDurationMinutes(int lockoutDurationMinutes) {
        this.lockoutDurationMinutes = lockoutDurationMinutes;
    }

    public String getPolicyName() {
        return policyName;
    }

    public void setPolicyName(String policyName) {
        this.policyName = policyName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "PasswordPolicy{" +
                "policyName='" + policyName + '\'' +
                ", minLength=" + minLength +
                ", maxLength=" + maxLength +
                ", minUppercase=" + minUppercase +
                ", minLowercase=" + minLowercase +
                ", minDigits=" + minDigits +
                ", minSpecialChars=" + minSpecialChars +
                ", expirationDays=" + expirationDays +
                ", active=" + active +
                '}';
    }
}
