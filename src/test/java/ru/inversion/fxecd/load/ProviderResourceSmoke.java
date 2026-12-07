package ru.inversion.fxecd.load;

import ru.inversion.utils.dco.IDco;
import java.io.IOException;
import java.util.*;

/** Standalone regression: no database, provider JAR or JavaFX Stage required. */
public final class ProviderResourceSmoke {
    public static void main(String[] args) throws Exception {
        LoadHandler.withIterator(Collections.<IDco>emptyList(), it -> require(!it.hasNext(), "empty list"));
        Cursor same = new Cursor();
        LoadHandler.withIterator(same, it -> require(it == same, "cursor identity"));
        require(same.closes == 1, "same source and cursor closed once");
        Cursor only = new Cursor();
        LoadHandler.withIterator(() -> only, it -> {});
        require(only.closes == 1, "iterator-only resource");
        List<String> order = new ArrayList<>();
        Cursor cursor = new Cursor() { @Override public void close() throws IOException { order.add("cursor"); super.close(); } };
        Source source = new Source(cursor) { @Override public void close() throws IOException { order.add("source"); super.close(); } };
        LoadHandler.withIterator(source, it -> {});
        require(order.equals(Arrays.asList("cursor", "source")), "reverse close order");
        Source broken = new Source(new Cursor()) { @Override public Iterator<IDco> iterator() { throw new IllegalStateException("iterator failure"); } };
        try { LoadHandler.withIterator(broken, it -> {}); throw new AssertionError("iterator error swallowed"); }
        catch (IllegalStateException expected) { require(broken.closes == 1, "source closed after iterator failure"); }
        IOException primary = new IOException("body failure");
        Cursor failCursor = new Cursor() { @Override public void close() throws IOException { super.close(); throw new IOException("cursor close"); } };
        Source failSource = new Source(failCursor) { @Override public void close() throws IOException { super.close(); throw new IOException("source close"); } };
        try { LoadHandler.withIterator(failSource, it -> { throw primary; }); throw new AssertionError("body error swallowed"); }
        catch (IOException ex) {
            require(ex == primary && ex.getSuppressed().length == 2, "preserve primary and both close errors");
            require(failCursor.closes == 1 && failSource.closes == 1, "both attempted");
        }
        System.out.println("ProviderResourceSmoke PASS (6 scenarios)");
    }
    private static class Cursor implements Iterable<IDco>, Iterator<IDco>, AutoCloseable {
        int closes;
        public Iterator<IDco> iterator() { return this; }
        public boolean hasNext() { return false; }
        public IDco next() { throw new NoSuchElementException(); }
        public void close() throws IOException { closes++; }
    }
    private static class Source implements Iterable<IDco>, AutoCloseable {
        final Cursor cursor;
        int closes;
        Source(Cursor cursor) { this.cursor = cursor; }
        public Iterator<IDco> iterator() { return cursor; }
        public void close() throws IOException { closes++; }
    }
    private static void require(boolean value, String message) { if (!value) throw new AssertionError(message); }
}
