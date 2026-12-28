package healthcentre.service;

/** One object per branch, so two branches never share or clash on token numbers. */
public class TokenCounter {
    private final String branchCode;
    private int last = 0;

    public TokenCounter(String branchCode) { this.branchCode = branchCode; }

    synchronized int next() { return ++last; }

    public String getBranchCode() { return branchCode; }
}
