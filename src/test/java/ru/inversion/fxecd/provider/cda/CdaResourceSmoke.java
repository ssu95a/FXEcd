package ru.inversion.fxecd.provider.cda;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.xml.stream.XMLInputFactory;
import ru.inversion.fxecd.provider.cda.CdaProvider.CDAProviderHelper;

/** Standalone StAX lifecycle probe; no database or JavaFX Stage required. */
public final class CdaResourceSmoke {
    private static final String VALID = "<XXI_DATA_PACK><CDA><identifier>1</identifier></CDA><CDA><identifier>2</identifier></CDA></XXI_DATA_PACK>";
    public static void main(String[] args) throws Exception {
        TrackedInput normal = new TrackedInput(VALID);
        try (CDAProviderHelper h = open(normal)) {
            require(h.hasNext() && h.hasNext(), "first item");
            require(h.next() != null && h.next() != null, "two items");
            require(!h.hasNext() && h.isEOF(), "EOF");
            require(normal.closes > 0, "EOF closes stream");
            int closes = normal.closes;
            h.close();
            require(normal.closes == closes, "EOF close idempotent");
        }
        TrackedInput early = new TrackedInput(VALID);
        CDAProviderHelper h = open(early);
        require(h.hasNext(), "prefetched contract");
        h.close();
        int closes = early.closes;
        h.close();
        require(closes > 0 && early.closes == closes && !h.hasNext(), "early close discards pending contract");

        TrackedInput wrong = new TrackedInput("<OTHER/>");
        try { open(wrong); throw new AssertionError("bad header accepted"); }
        catch (IllegalStateException expected) { require(wrong.closes > 0, "bad header closes stream"); }

        TrackedInput malformed = new TrackedInput("<XXI_DATA_PACK><CDA><identifier>1</identifier></CDA><CDA><broken></CDA></XXI_DATA_PACK>");
        try (CDAProviderHelper bad = open(malformed)) {
            require(bad.next() != null, "valid first contract");
            try { bad.hasNext(); throw new AssertionError("malformed item accepted"); }
            catch (IllegalStateException expected) { require(malformed.closes > 0 && bad.isEOF(), "parse error closes stream"); }
        }
        FailingInput input = new FailingInput();
        try { new CDAProviderHelper(XMLInputFactory.newInstance(), input); throw new AssertionError("failed read accepted"); }
        catch (IllegalStateException expected) { require(input.closes > 0, "failed initialization closes stream"); }
        TrackedInput failingClose = new TrackedInput(VALID) { @Override public void close() throws IOException { super.close(); throw new IOException("close failure"); } };
        CDAProviderHelper badClose = open(failingClose);
        try { badClose.close(); throw new AssertionError("close failure swallowed"); }
        catch (IllegalStateException expected) { require(failingClose.closes > 0 && badClose.isEOF(), "close failure terminal"); }
        int attempts = failingClose.closes;
        badClose.close();
        require(failingClose.closes == attempts, "no second close attempt");
        checkExternalEntity();
        System.out.println("CdaResourceSmoke PASS (7 scenarios)");
    }
    private static void checkExternalEntity() throws Exception {
        Path file = Files.createTempFile("fxecd-external-", ".txt");
        try {
            Files.write(file, "synthetic marker".getBytes(StandardCharsets.UTF_8));
            String xml = "<!DOCTYPE XXI_DATA_PACK [<!ENTITY ext SYSTEM '" + file.toUri()
                    + "'>]><XXI_DATA_PACK><CDA><identifier>&ext;</identifier></CDA></XXI_DATA_PACK>";
            TrackedInput input = new TrackedInput(xml);
            try (CDAProviderHelper helper = open(input)) {
                helper.next();
                throw new AssertionError("external entity accepted");
            } catch (IllegalStateException expected) {
                require(input.closes > 0, "external entity rejection closes input");
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static CDAProviderHelper open(InputStream input) { return new CDAProviderHelper(CdaProvider.newXmlInputFactory(), input); }
    private static class TrackedInput extends ByteArrayInputStream {
        int closes;
        TrackedInput(String xml) { super(xml.getBytes(StandardCharsets.UTF_8)); }
        @Override public void close() throws IOException { closes++; super.close(); }
    }
    private static final class FailingInput extends InputStream {
        int closes;
        @Override public int read() throws IOException { throw new IOException("read failure"); }
        @Override public void close() { closes++; }
    }
    private static void require(boolean value, String message) { if (!value) throw new AssertionError(message); }
}
