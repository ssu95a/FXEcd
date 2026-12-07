package ru.inversion.fxecd.load;

import ru.inversion.fxecd.provider.IEcdProvider;
import ru.inversion.tc.TaskContext;
import ru.inversion.utils.S;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** */
public class LoadContext implements AutoCloseable {

    final private TaskContext taskContext;
    final private boolean ownsTc;
    /** */
    final private LoadParameters parameters;

    /** */
    final private IEcdProvider provider;

    /** Протокол для вывода процесса загрузки */
    private final PrintWriter log;
    private final Path logFile;
    private boolean fileLog;
    private boolean closed;
    private int diagnosticErrorCount;

    /** Кол-во плохих договоров */
    private int badXmlCount = 0;

    /** Кол-во успешных договоров */
    private volatile int okXmlCount = 0;

    /** Остановить процедуру после стольких ошибочных подряд??? */
    private volatile int badXmlStop = 0;

    /** Кол-во ошибок*/
    private int errorCount;

    /** */
    final static public char[] badChars = { File.pathSeparatorChar,  File.separatorChar, '/', '\\', ':' };

    /** */
    public LoadContext( TaskContext tc, LoadParameters parameters, IEcdProvider provider ) {

        this.parameters = Objects.requireNonNull(parameters, "parameters");
        this.provider   = provider;
        this.logFile    = parameters.getLogFile();
        validateLogTarget(parameters.getAgrFile(), logFile);
        this.taskContext = tc == null ? new TaskContext() : tc;
        this.ownsTc      = tc == null;

        try {
            log = initLogProtocol();
        } catch (RuntimeException | Error ex) {
            if (ownsTc) {
                try {
                    taskContext.close();
                } catch (RuntimeException | Error closeEx) {
                    if (closeEx != ex)
                        ex.addSuppressed(closeEx);
                }
            }
            throw ex;
        }
    }

    /** Reject a log target that aliases the input before opening a truncating writer. */
    static void validateLogTarget(Path agrFile, Path logFile) {
        if (agrFile == null || logFile == null)
            return;

        try {
            if (agrFile.toAbsolutePath().normalize().equals(logFile.toAbsolutePath().normalize())
                    || (!Files.notExists(logFile) && Files.isSameFile(agrFile, logFile)))
                throw new IllegalStateException("Файл протокола совпадает с исходным XML: " + logFile);
        } catch (IOException ex) {
            throw new IllegalStateException("Не удалось проверить путь файла протокола: " + logFile, ex);
        }
    }

    /** */
    private PrintWriter initLogProtocol() {
        if (logFile == null) {
            // No protocol requested: each context owns its own discard writer.
            return new PrintWriter(new Writer() {
                @Override public void write(char[] cbuf, int off, int len) { }
                @Override public void flush() { }
                @Override public void close() { }
            });
        }

        try {
            PrintWriter writer = new PrintWriter(logFile.toFile());
            fileLog = true;
            return writer;
        } catch (FileNotFoundException ex) {
            ex.printStackTrace();
            // Close the wrapper, but never close the process-wide console.
            return new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out) {
                @Override public void close() throws IOException {
                    flush();
                }
            }));
        }
    }

    /** */
    public TaskContext taskContext() {
        return taskContext;
    }

    /** */
    public LoadParameters parameters() {
        return parameters;
    }

    /** */
    public IEcdProvider provider() {
        return provider;
    }

    /** */
    void okIncrement()
    {
        okXmlCount++;
    }

    /** */
    void saveBadXml( String agrNum, String xml ) {
        badXmlCount++;
        saveXml( agrNum, xml, parameters.getBadXmlDirectory(), badXmlCount + okXmlCount );
    }

    /** */
    void saveXml( String agrNum, String xml ) {
        saveXml( agrNum, xml, logFile == null ? null : logFile.toAbsolutePath().getParent(),
                 badXmlCount + okXmlCount );
    }

    /** */
    final private DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /** */
    private void saveXml( String agrNum, String xml, Path pathTo, int counter ) {

        if (pathTo == null) {
            log.println("Сохранение XML отключено: каталог не задан");
            return;
        }

        try {

            if(!Files.exists(pathTo) )
                Files.createDirectories(pathTo);

            if( S.isNullOrEmpty(agrNum) )
                agrNum = LocalDateTime.now().format( df ) + Integer.toString(counter);

            //agrNum = agrNum.replaceAll( badChars, "-" ) + ".xml";

            StringBuilder sb = new StringBuilder( agrNum.length() );
            char chf;

            for( int i = 0; i < agrNum.length(); i++)
            {
                chf = agrNum.charAt(i);

                for ( char ch : badChars )
                {
                    if( chf == ch ) {
                        chf = '-';
                    }
                }

                sb.append(chf);
            }
            agrNum = sb.toString();

            try( Writer w = openUniqueXml(pathTo, agrNum) ) {
                 w.write( "<?xml version='1.0' encoding='utf-8'?>\n" );
                 w.write( "<XXI_DATA_PACK>\n" );

                if( xml != null )
                    w.write(xml);

                w.write( "\n</XXI_DATA_PACK>" );
            }
        }
        catch( IOException | RuntimeException th ) {
            diagnosticErrorCount++;
            log.println( "Ошибка при записи xml для договора " + agrNum );
            th.printStackTrace(log);
        }
    }

    /** Atomically reserve a new diagnostic filename, never truncate an existing entry. */
    static Writer openUniqueXml(Path directory, String stem) throws IOException {
        for (long n = 1; ; n++) {
            Path target = directory.resolve(stem + (n == 1 ? "" : "_" + n) + ".xml");
            try {
                return Files.newBufferedWriter(target, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            } catch (FileAlreadyExistsException ex) {
                // A concurrent writer or a previous import already owns this name.
            }
        }
    }

    /** */
    public PrintWriter log()
    {
        return log;
    }

    /** */
    @Override
    public void close() {
        if (closed)
            return;
        closed = true;

        // The writer is closed even when closing the owned context fails.
        try (PrintWriter ignored = log) {
            if (ownsTc)
                taskContext.close();
        } finally {
            if (fileLog && log.checkError())
                System.err.println("Ошибка записи протокола загрузки: " + logFile);
        }
    }

    /** */
    public String makeSummarizeInfo()
    {
        StringBuilder sb =
        new StringBuilder("Загрузка завершена.\nВсего было обработано: ")
            .append(okXmlCount+badXmlCount).append(" договоров.\n")
                .append("успешно  : ").append(okXmlCount ).append('\n')
                .append("с ошибкой: ").append(badXmlCount).append('\n');

        if (diagnosticErrorCount != 0)
            sb.append("\nНе удалось сохранить диагностические XML: ").append(diagnosticErrorCount).append('\n');

        if (fileLog) {
            if (log.checkError())
                sb.append("\nОшибка записи протокола загрузки: \n").append(logFile);
            else
                sb.append("\nДетали загрузки выведены в лог файл: \n").append(logFile);
        } else if (logFile != null) {
            sb.append("\nНе удалось открыть лог файл: \n").append(logFile)
              .append("\nПротокол загрузки направлен в System.out\n");
        } else {
            sb.append("\nЛог загрузки отключен\n");
        }

        return sb.toString();
    }
}
