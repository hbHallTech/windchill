package fr.ekito.windchill.password.policy;

import fr.ekito.windchill.password.policy.model.PasswordPolicy;
import fr.ekito.windchill.password.policy.model.ValidationResult;
import fr.ekito.windchill.password.policy.service.PasswordPolicyHelper;
import org.junit.BeforeClass;
import org.junit.Test;
import wt.method.RemoteMethodServer;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Integration tests for the Password Policy Service.
 * These tests run against a live Windchill instance.
 */
public class PasswordPolicyServiceIT {

    @BeforeClass
    public static void beforeClass() throws Exception {
        RemoteMethodServer ms = RemoteMethodServer.getDefault();
        ms.setUserName("wcadmin");
        ms.setPassword("wcadmin");
    }

    @Test
    public void testValidatePasswordSuccess() throws Exception {
        String validPassword = "SecureP@ssw0rd!";
        String username = "testuser";

        ValidationResult result = PasswordPolicyHelper.validatePassword(validPassword, username);

        assertTrue("Password should be valid", result.isValid());
        assertFalse("Should have no errors", result.hasErrors());
    }

    @Test
    public void testValidatePasswordTooShort() throws Exception {
        String shortPassword = "Abc1!";
        String username = "testuser";

        ValidationResult result = PasswordPolicyHelper.validatePassword(shortPassword, username);

        assertFalse("Short password should be invalid", result.isValid());
        assertTrue("Should have errors", result.hasErrors());
        assertTrue("Error should mention length",
            result.getFormattedErrors().toLowerCase().contains("length") ||
            result.getFormattedErrors().toLowerCase().contains("character"));
    }

    @Test
    public void testValidatePasswordNoUppercase() throws Exception {
        String noUpperPassword = "securepassword1!";
        String username = "testuser";

        ValidationResult result = PasswordPolicyHelper.validatePassword(noUpperPassword, username);

        assertFalse("Password without uppercase should be invalid", result.isValid());
        assertTrue("Should have errors", result.hasErrors());
        assertTrue("Error should mention uppercase",
            result.getFormattedErrors().toLowerCase().contains("uppercase"));
    }

    @Test
    public void testValidatePasswordNoDigits() throws Exception {
        String noDigitPassword = "SecurePassword!@";
        String username = "testuser";

        ValidationResult result = PasswordPolicyHelper.validatePassword(noDigitPassword, username);

        assertFalse("Password without digits should be invalid", result.isValid());
        assertTrue("Should have errors", result.hasErrors());
        assertTrue("Error should mention digit",
            result.getFormattedErrors().toLowerCase().contains("digit"));
    }

    @Test
    public void testValidatePasswordNoSpecialChars() throws Exception {
        String noSpecialPassword = "SecurePassword123";
        String username = "testuser";

        ValidationResult result = PasswordPolicyHelper.validatePassword(noSpecialPassword, username);

        assertFalse("Password without special chars should be invalid", result.isValid());
        assertTrue("Should have errors", result.hasErrors());
        assertTrue("Error should mention special character",
            result.getFormattedErrors().toLowerCase().contains("special"));
    }

    @Test
    public void testValidatePasswordWithUsernameInPassword() throws Exception {
        String username = "johndoe";
        String passwordWithUsername = "JohnDoe@1234";

        ValidationResult result = PasswordPolicyHelper.validatePassword(passwordWithUsername, username);

        assertFalse("Password containing username should be invalid", result.isValid());
        assertTrue("Should have errors", result.hasErrors());
        assertTrue("Error should mention username",
            result.getFormattedErrors().toLowerCase().contains("username"));
    }

    @Test
    public void testGetActivePolicy() throws Exception {
        PasswordPolicy policy = PasswordPolicyHelper.getActivePolicy();

        assertNotNull("Active policy should not be null", policy);
        assertNotNull("Policy name should not be null", policy.getPolicyName());
        assertTrue("Policy should be active", policy.isActive());
        assertTrue("Minimum length should be positive", policy.getMinLength() > 0);
    }

    @Test
    public void testGetAllPolicies() throws Exception {
        List<PasswordPolicy> policies = PasswordPolicyHelper.getAllPolicies();

        assertNotNull("Policies list should not be null", policies);
        assertFalse("Policies list should not be empty", policies.isEmpty());
    }

    @Test
    public void testCalculatePasswordStrength() throws Exception {
        String weakPassword = "abc123";
        String strongPassword = "C0mpl3x!P@ssw0rd#2024";

        int weakStrength = PasswordPolicyHelper.calculatePasswordStrength(weakPassword);
        int strongStrength = PasswordPolicyHelper.calculatePasswordStrength(strongPassword);

        assertTrue("Weak password should have low strength", weakStrength < 50);
        assertTrue("Strong password should have high strength", strongStrength > 50);
        assertTrue("Strong password should be stronger than weak",
            strongStrength > weakStrength);
    }

    @Test
    public void testGenerateCompliantPassword() throws Exception {
        String generatedPassword = PasswordPolicyHelper.generateCompliantPassword();

        assertNotNull("Generated password should not be null", generatedPassword);
        assertTrue("Generated password should meet minimum length",
            generatedPassword.length() >= 8);

        // Validate the generated password
        ValidationResult result = PasswordPolicyHelper.validatePassword(generatedPassword, "testuser");
        assertTrue("Generated password should be valid: " + result.getFormattedErrors(),
            result.isValid());
    }

    @Test
    public void testCreateAndDeletePolicy() throws Exception {
        PasswordPolicy newPolicy = new PasswordPolicy();
        newPolicy.setPolicyName("TestPolicy_" + System.currentTimeMillis());
        newPolicy.setDescription("Test policy for integration testing");
        newPolicy.setMinLength(10);
        newPolicy.setMinUppercase(2);
        newPolicy.setMinLowercase(2);
        newPolicy.setMinDigits(2);
        newPolicy.setMinSpecialChars(1);
        newPolicy.setActive(false);

        // Create policy
        PasswordPolicy created = PasswordPolicyHelper.createPolicy(newPolicy);
        assertNotNull("Created policy should not be null", created);
        assertEquals("Policy name should match", newPolicy.getPolicyName(), created.getPolicyName());

        // Get policy by name
        PasswordPolicy retrieved = PasswordPolicyHelper.getPolicyByName(newPolicy.getPolicyName());
        assertNotNull("Retrieved policy should not be null", retrieved);
        assertEquals("Policy settings should match", newPolicy.getMinLength(), retrieved.getMinLength());

        // Delete policy
        PasswordPolicyHelper.deletePolicy(newPolicy.getPolicyName());

        // Verify deletion
        try {
            PasswordPolicyHelper.getPolicyByName(newPolicy.getPolicyName());
            fail("Should have thrown exception for deleted policy");
        } catch (Exception e) {
            // Expected
        }
    }

    @Test
    public void testUpdatePolicy() throws Exception {
        // Create a test policy
        PasswordPolicy policy = new PasswordPolicy();
        policy.setPolicyName("UpdateTest_" + System.currentTimeMillis());
        policy.setDescription("Policy for update testing");
        policy.setMinLength(8);
        policy.setActive(false);

        PasswordPolicyHelper.createPolicy(policy);

        // Update the policy
        policy.setMinLength(12);
        policy.setDescription("Updated description");

        PasswordPolicy updated = PasswordPolicyHelper.updatePolicy(policy);
        assertEquals("Updated min length should be 12", 12, updated.getMinLength());
        assertEquals("Description should be updated", "Updated description", updated.getDescription());

        // Clean up
        PasswordPolicyHelper.deletePolicy(policy.getPolicyName());
    }

    @Test
    public void testValidateAgainstSpecificPolicy() throws Exception {
        // Create a strict policy
        PasswordPolicy strictPolicy = new PasswordPolicy();
        strictPolicy.setPolicyName("StrictTest_" + System.currentTimeMillis());
        strictPolicy.setMinLength(14);
        strictPolicy.setMinUppercase(3);
        strictPolicy.setMinLowercase(3);
        strictPolicy.setMinDigits(3);
        strictPolicy.setMinSpecialChars(2);
        strictPolicy.setActive(false);

        PasswordPolicyHelper.createPolicy(strictPolicy);

        try {
            // Password that passes default but fails strict
            String password = "SecureP@ss1";

            ValidationResult defaultResult = PasswordPolicyHelper.validatePassword(password, "testuser");
            ValidationResult strictResult = PasswordPolicyHelper.validatePassword(
                password, "testuser", strictPolicy.getPolicyName());

            // The password might pass default policy but should fail strict policy
            assertFalse("Password should fail strict policy", strictResult.isValid());
        } finally {
            // Clean up
            PasswordPolicyHelper.deletePolicy(strictPolicy.getPolicyName());
        }
    }

    @Test
    public void testPasswordStrengthLevels() throws Exception {
        String[] passwords = {
            "abc",                        // Very weak
            "password",                   // Weak
            "Password1",                  // Fair
            "Password1!",                 // Strong
            "C0mpl3x!P@ssw0rd#2024XYZ"   // Very strong
        };

        int previousStrength = -1;
        for (String password : passwords) {
            int strength = PasswordPolicyHelper.calculatePasswordStrength(password);
            assertTrue("Each subsequent password should be at least as strong as previous",
                strength >= previousStrength);
            previousStrength = strength;
        }
    }
}
