package com.example;

// Windchill API imports (placeholders)
import wt.doc.WTDocument;
import wt.fc.Persistable;
import wt.iba.value.IBAValueUtility; // For handling IBA values
import wt.rule.init.StandardInitRuleAlgorithm;
import wt.util.WTException;
import wt.vc.Mastered; // For getCreateTimestamp which is on Mastered

// Java utilities
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * SetPremierDateOIR is a Windchill Object Initialization Rule (OIR)
 * designed to set a 'premierDate' attribute on an object when it is created.
 * This rule would typically be configured in Windchill's type and attribute management
 * to trigger automatically.
 */
public class SetPremierDateOIR implements StandardInitRuleAlgorithm {

    private static final String PREMIER_DATE_IBA_NAME = "PREMIER_DATE";
    private static final String DATE_FORMAT = "dd/MM/yyyy";

    /**
     * Executes the OIR logic. This method is called by the Windchill framework
     * when a new object associated with this rule is being initialized.
     *
     * @param persistable The object being initialized. This is the object
     *                    on which the 'premierDate' attribute will be set.
     * @param initRule    The initialization rule that triggered this execution. (Unused in this impl)
     * @param event       The event that caused the rule to be triggered. (Unused in this impl)
     * @return The (potentially modified) persistable object.
     * @throws WTException if any Windchill-specific error occurs during execution.
     */
    @Override
    public Persistable execute(Persistable persistable, Persistable initRule, Object event) throws WTException {
        // 1. Log the start of the execution
        System.out.println("SetPremierDateOIR: Starting execution for object: " + persistable.getDisplayIdentifier().toString());

        try {
            // 2. Check if the input Persistable object is an instance of WTDocument
            if (!(persistable instanceof WTDocument)) {
                System.err.println("SetPremierDateOIR: Object is not an instance of WTDocument. Skipping. Object type: " + persistable.getClass().getName());
                return persistable; // Return original object
            }

            // 3. Cast the Persistable object to WTDocument
            WTDocument doc = (WTDocument) persistable;
            System.out.println("SetPremierDateOIR: Object is a WTDocument: " + doc.getName());

            // 4. Retrieve the "Created On" attribute.
            // WTDocument itself doesn't have getCreateTimestamp(), its Master does.
            // This assumes the persistable is a versioned object that has a master.
            Timestamp createTimestamp = null;
            if (doc instanceof wt.vc.Versioned) { // Check if it's a versioned object
                 Mastered master = doc.getMaster();
                 if (master != null) {
                    createTimestamp = master.getCreateTimestamp();
                 }
            }
            
            if (createTimestamp == null) {
                // Fallback or if not a versioned object with a master, use current time or document's own timestamp if available
                // For WTDocument, getIterationInfo().getCreateTimestamp() might be an option for iteration creation time
                // For simplicity, if master's create timestamp isn't available, we'll log and use current time as a fallback.
                System.out.println("SetPremierDateOIR: Could not retrieve master's create timestamp. Using current time as fallback.");
                createTimestamp = new Timestamp(new Date().getTime());
            }
             System.out.println("SetPremierDateOIR: Retrieved create timestamp: " + createTimestamp);


            // 5. Format the Timestamp to a String in "dd/MM/yyyy" format.
            String formattedDate;
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
                formattedDate = sdf.format(createTimestamp);
                System.out.println("SetPremierDateOIR: Formatted date: " + formattedDate);
            } catch (Exception e) {
                System.err.println("SetPremierDateOIR: Error formatting date: " + e.getMessage());
                throw new WTException("Failed to format creation date for PREMIER_DATE attribute.", e);
            }

            // 6. Get the IBA holder for the CAD document.
            // The 'doc' (WTDocument) is itself the IBAHolder.

            // 7. Set the value of the "PREMIER_DATE" IBA using the formatted date string.
            // This is a conceptual step. Actual IBA setting requires a live Windchill environment.
            try {
                // Conceptual: IBAValueUtility.setIBAValue(doc, PREMIER_DATE_IBA_NAME, formattedDate);
                // In a real scenario, you would ensure the IBA definition allows String type and update it.
                // For this conceptual implementation, we just log what would happen.
                System.out.println("SetPremierDateOIR: Conceptually setting IBA '" + PREMIER_DATE_IBA_NAME + "' to value: \"" + formattedDate + "\" on " + doc.getDisplayIdentifier().toString());
                
                // To make this OIR actually do something testable without full Windchill,
                // we could try to set a standard attribute if available, e.g., description.
                // doc.getDescription() / doc.setDescription() - but this is not the task.
                // The task is to *conceptually* set an IBA.

            } catch (Exception e) { // Catching generic Exception for placeholder IBA utilities
                System.err.println("SetPremierDateOIR: Error conceptually setting IBA '" + PREMIER_DATE_IBA_NAME + "': " + e.getMessage());
                // Depending on policy, you might want to re-throw or not.
                // If setting the IBA is critical, re-throwing as WTException is appropriate.
                throw new WTException("Failed to set PREMIER_DATE IBA: " + e.getMessage(), e);
            }

            // 8. Log the successful completion
            System.out.println("SetPremierDateOIR: Successfully processed object: " + doc.getDisplayIdentifier().toString());

        } catch (WTException wte) {
            // Log Windchill specific exceptions
            System.err.println("SetPremierDateOIR: A Windchill error occurred: " + wte.getMessage());
            wte.printStackTrace(System.err); // It's good to have a stack trace for WTExceptions
            throw wte; // Re-throw the exception as per OIR best practices if the operation is critical
        } catch (Exception e) {
            // Log any other unexpected exceptions
            System.err.println("SetPremierDateOIR: An unexpected error occurred: " + e.getMessage());
            e.printStackTrace(System.err);
            // Wrap in WTException so the Windchill framework can handle it appropriately
            throw new WTException("An unexpected error occurred in SetPremierDateOIR: " + e.getMessage(), e);
        }

        // 9. Ensure the method signature matches and return the persistable
        return persistable;
    }

    /**
     * A simple main method for testing the OIR logic conceptually outside Windchill.
     * This is NOT how OIRs are typically run; they are invoked by the Windchill framework.
     */
    public static void main(String[] args) {
        System.out.println("Conceptual test for SetPremierDateOIR (not a Windchill environment)");
        System.out.println("Main method is for conceptual local testing only and most logic is commented out " +
                           "as it requires a running Windchill environment or more complex mocking.");
        // To actually test this locally without Windchill, you'd need to:
        // 1. Create mock objects for Persistable, WTDocument, Mastered, etc.
        // 2. Implement the methods that are called (e.g., getDisplayIdentifier, getName, getMaster, getCreateTimestamp).
        // Example (very simplified, would need a mocking framework like Mockito for proper testing):
        /*
        class MockWTDocument extends WTDocument { // This won't compile directly without WT.jar
            private Timestamp ts = new Timestamp(new Date().getTime() - 100000000); // Simulate created in past
            private MockMaster master = new MockMaster(ts);

            public MockWTDocument() throws WTException { super(); } // Needs to handle WTException from super()
            @Override public String getName() { return "TestDoc001"; }
            @Override public wt.fc.Identified.DisplayIdentifier getDisplayIdentifier() { return new wt.fc.Identified.DisplayIdentifier("TestDoc001"); }
            @Override public Mastered getMaster() { return master;}
        }
        class MockMaster extends wt.vc.Mastered { // This won't compile
            private Timestamp createTs;
            public MockMaster(Timestamp ts) throws WTException { super(); this.createTs = ts; } // Needs to handle WTException
            @Override public Timestamp getCreateTimestamp() { return createTs; }
        }

        SetPremierDateOIR oir = new SetPremierDateOIR();
        try {
            // Persistable testDoc = new MockWTDocument(); // This is where mocks would be used
            // System.out.println("Simulating OIR execution...");
            // oir.execute(testDoc, null, null);
            // System.out.println("Conceptual OIR execution finished.");
            // Then, you'd inspect the mock object if you were actually setting a field/IBA.
        } catch (Exception e) { // Catch WTException or others
            e.printStackTrace();
        }
        */
    }
}
