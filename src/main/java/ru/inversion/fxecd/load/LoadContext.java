package ru.inversion.fxecd.load;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import ru.inversion.fx.form.Alerts;
import ru.inversion.fxecd.ECDBundles;
import ru.inversion.fxecd.provider.IEcdProvider;
import ru.inversion.tc.TaskContext;
import ru.inversion.utils.S;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/** */
public class LoadContext implements AutoCloseable {

    final private TaskContext taskContext;
    final private boolean ownsTc;
    /** */
    final private LoadParameters parameters;

    /** */
    final private IEcdProvider provider;

    /** Протокол для вывода процесса загрузки */
    private PrintWriter log;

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

        this.taskContext = tc == null ? new TaskContext() : tc;
        this.ownsTc      = tc == null;

        this.parameters  = parameters;

        this.provider    = provider;

        initLogProtocol( );
    }

    /** */
    private void initLogProtocol( ) {

        if( parameters.getLogFile() != null )
        {
            try {
                log = new PrintWriter(parameters.getLogFile().toFile());
            } catch( FileNotFoundException e ) {
                e.printStackTrace();
                log = new PrintWriter(System.out);
            }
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
        saveXml( agrNum, xml, parameters.getLogFile().getParent(), badXmlCount + okXmlCount );
    }

    /** */
    final private DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /** */
    private void saveXml( String agrNum, String xml, Path pathTo, int counter ) {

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
            agrNum = sb.append(".xml").toString();

            final Path fileTo = pathTo.resolve( agrNum );

            try( Writer w = Files.newBufferedWriter( fileTo, StandardCharsets.UTF_8 ) ) {
                 w.write( "<?xml version='1.0' encoding='utf-8'?>\n" );
                 w.write( "<XXI_DATA_PACK>\n" );

                if( xml != null )
                    w.write(xml);

                w.write( "\n</XXI_DATA_PACK>" );
            }
        }
        catch( Throwable th ) {
            log.println( "Ошибка при записи xml для договора " + agrNum );
            th.printStackTrace(log);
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
        if( ownsTc )
            taskContext.close();
        log.close();
    }

    /** */
    public String makeSummarizeInfo()
    {
        StringBuilder sb =
        new StringBuilder("Загрузка завершена.\nВсего было обработано: ")
            .append(okXmlCount+badXmlCount).append(" договоров.\n")
                .append("успешно  : ").append(okXmlCount ).append('\n')
                .append("с ошибкой: ").append(badXmlCount).append('\n');

        if( parameters.getLogFile() != null )
            sb.append("\nДетали загрузки выведены в лог файл: \n").append(parameters.getLogFile());
        else
            sb.append("\nЛог загрузки отключен\n");

        return sb.toString();
    }
}
