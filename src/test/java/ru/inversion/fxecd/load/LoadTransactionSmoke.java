package ru.inversion.fxecd.load;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class LoadTransactionSmoke {
    public static void main(String[] args) {
        List<String> calls = new ArrayList<>();
        Runnable commit = () -> calls.add("commit");
        Runnable rollback = () -> calls.add("rollback");
        check(LoadTransaction.run(() -> new LoadTransaction.Reply(0, "OK"), commit, rollback),
                LoadTransaction.State.COMMITTED, calls, "commit");
        check(LoadTransaction.run(() -> new LoadTransaction.Reply(-1, "reject"), commit, rollback),
                LoadTransaction.State.REJECTED, calls, "rollback");
        check(LoadTransaction.run(() -> new LoadTransaction.Reply(null, "missing"), commit, rollback),
                LoadTransaction.State.REJECTED, calls, "rollback");
        IOException execution = new IOException("execute");
        LoadTransaction.Outcome failure = LoadTransaction.run(() -> { throw execution; }, commit, rollback);
        check(failure, LoadTransaction.State.FAILED, calls, "rollback");
        require(failure.failure == execution, "execution failure identity");
        RuntimeException commitFailure = new IllegalStateException("commit");
        Runnable brokenCommit = () -> { calls.add("commit"); throw commitFailure; };
        LoadTransaction.Outcome unknown = LoadTransaction.run(() -> new LoadTransaction.Reply(0, "OK"), brokenCommit, rollback);
        check(unknown, LoadTransaction.State.UNKNOWN, calls, "commit", "rollback");
        require(unknown.failure == commitFailure, "commit failure identity");
        RuntimeException rollbackFailure = new IllegalStateException("rollback");
        Runnable brokenRollback = () -> { calls.add("rollback"); throw rollbackFailure; };
        check(LoadTransaction.run(() -> new LoadTransaction.Reply(-1, "reject"), commit, brokenRollback),
                LoadTransaction.State.UNKNOWN, calls, "rollback");
        failure = LoadTransaction.run(() -> { throw execution; }, commit, brokenRollback);
        check(failure, LoadTransaction.State.UNKNOWN, calls, "rollback");
        require(failure.failure == execution && execution.getSuppressed()[0] == rollbackFailure, "suppressed cleanup");
        System.out.println("LoadTransactionSmoke PASS (7 scenarios)");
    }
    private static void check(LoadTransaction.Outcome outcome, LoadTransaction.State state,
                              List<String> calls, String... expected) {
        require(outcome.state == state, "state " + outcome.state);
        require(calls.equals(Arrays.asList(expected)), "calls " + calls);
        calls.clear();
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
