package ru.inversion.fxecd.load;

public final class LoadResultSmoke {
    public static void main(String[] args) {
        LoadResult r = new LoadResult();
        require(r.getStatus() == LoadResult.Status.EMPTY && !r.isSingleCommitted(), "empty");
        r.record(outcome(LoadTransaction.State.COMMITTED));
        require(r.getStatus() == LoadResult.Status.SUCCESS && r.isSingleCommitted(), "success");
        r.fail(new IllegalStateException("cleanup"));
        require(r.getStatus() == LoadResult.Status.PARTIAL_SUCCESS && r.isSingleCommitted(), "post-commit failure");
        r = new LoadResult();
        r.record(outcome(LoadTransaction.State.REJECTED));
        require(r.getStatus() == LoadResult.Status.REJECTED && !r.isSingleCommitted(), "rejected");
        r.record(outcome(LoadTransaction.State.COMMITTED));
        require(r.getStatus() == LoadResult.Status.PARTIAL_SUCCESS && !r.isSingleCommitted(), "mixed");
        r.record(outcome(LoadTransaction.State.UNKNOWN));
        require(r.getStatus() == LoadResult.Status.UNKNOWN && !r.isSingleCommitted(), "unknown dominates");
        r = new LoadResult();
        r.fail(new IllegalStateException("before execute"));
        require(r.getStatus() == LoadResult.Status.FAILED && !r.isSingleCommitted(), "failed");
        System.out.println("LoadResultSmoke PASS (7 scenarios)");
    }
    private static LoadTransaction.Outcome outcome(LoadTransaction.State state) {
        return new LoadTransaction.Outcome(state, new LoadTransaction.Reply(0, "test"), null);
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
