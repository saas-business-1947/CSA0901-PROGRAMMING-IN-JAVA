package healthcentre.test;

/** Prints expected and actual results side by side and counts the failures. */
class Check {
    private int passed = 0;
    private int failed = 0;

    void equal(String id, String what, Object expected, Object actual) {
        boolean ok = String.valueOf(expected).equals(String.valueOf(actual));
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.printf("%-4s | %-52s | %-38s | %-38s | %s%n", id, what, expected, actual, ok ? "PASS" : "FAIL");
    }

    /** The action must throw, and the message must contain the given words. */
    void rejected(String id, String what, String words, Runnable action) {
        String actual = "accepted";
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            actual = e.getMessage().contains(words) ? "rejected: " + words : "rejected: " + e.getMessage();
        }
        equal(id, what, "rejected: " + words, actual);
    }

    void finish(String suite) {
        System.out.println(suite + ": " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
