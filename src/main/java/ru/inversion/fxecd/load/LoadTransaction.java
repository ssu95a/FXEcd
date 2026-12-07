package ru.inversion.fxecd.load;

import java.util.concurrent.Callable;

/** One contract transaction. No GUI, XML or JDBC dependency. */
final class LoadTransaction {
    enum State { COMMITTED, REJECTED, FAILED, UNKNOWN }

    static final class Reply {
        final Integer code;
        final String info;

        Reply(Integer code, String info) {
            this.code = code;
            this.info = info;
        }

        boolean accepted() {
            return code != null && code == 0;
        }
    }

    static final class Outcome {
        final State state;
        final Reply reply;
        final Exception failure;

        Outcome(State state, Reply reply, Exception failure) {
            this.state = state;
            this.reply = reply;
            this.failure = failure;
        }
    }

    private LoadTransaction() {}

    static Outcome run(Callable<Reply> execute, Runnable commit, Runnable rollback) {
        final Reply reply;
        try {
            reply = execute.call();
        } catch (Exception ex) {
            boolean rolledBack = cleanup(ex, rollback);
            return new Outcome(rolledBack ? State.FAILED : State.UNKNOWN, null, ex);
        } catch (Error error) {
            cleanup(error, rollback);
            throw error;
        }

        if (!reply.accepted()) {
            try {
                rollback.run();
                return new Outcome(State.REJECTED, reply, null);
            } catch (RuntimeException ex) {
                // Do not retry a failed rollback.
                return new Outcome(State.UNKNOWN, reply, ex);
            }
        }

        try {
            commit.run();
            return new Outcome(State.COMMITTED, reply, null);
        } catch (RuntimeException ex) {
            // Cleanup may release a pending transaction, but cannot prove commit failed.
            cleanup(ex, rollback);
            return new Outcome(State.UNKNOWN, reply, ex);
        } catch (Error error) {
            cleanup(error, rollback);
            throw error;
        }
    }

    private static boolean cleanup(Throwable primary, Runnable rollback) {
        try {
            rollback.run();
            return true;
        } catch (RuntimeException ex) {
            if (ex != primary)
                primary.addSuppressed(ex);
            return false;
        }
    }
}
