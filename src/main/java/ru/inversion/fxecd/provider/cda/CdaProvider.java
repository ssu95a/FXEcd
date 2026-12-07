package ru.inversion.fxecd.provider.cda;

import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import ru.inversion.fxecd.ECDBundles;
import ru.inversion.fxecd.load.LoadContext;
import ru.inversion.fxecd.provider.IEcdProvider;
import ru.inversion.fxecd.provider.IParametersPane;
import ru.inversion.fx.form.controls.JInvCheckBox;
import ru.inversion.utils.U;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import javax.xml.XMLConstants;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.BiConsumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.inversion.utils.io.RawCAW;

public class CdaProvider implements IEcdProvider {

    /** */
    public static final Logger logger = LoggerFactory.getLogger(CdaProvider.class);

    public static final String name = "Inversion CDA XML Format";
    public static final String PROVIDER_ID = "CDA";

    public CdaProvider() {
    }

    /** */
    @Override
    public String getIdentifier() {
        return PROVIDER_ID ;
    }

    /** */
    @Override
    public String getName() {
        return name;
    }

    /** */
    @Override
    public String getNote() {
        return "";
    }

    @Override
    public Collection<String> getBICList() {
        return Collections.emptyList();
    }

    @Override
    public String getVersion() {
        return "2.0.0";
    }

    /** */
    @Override
    public Iterable<IDco> getIterator( LoadContext context, IDco properties ) {
        final Path file = context.parameters().getAgrFile();
        try {
            return new CDAProviderHelper(newXmlInputFactory(), Files.newInputStream(file));
        } catch (IOException | RuntimeException ex) {
            throw new IllegalStateException("Ошибка при открытии файла " + file, ex);
        }
    }

    /** Preserve internal XML syntax, but never resolve external resources. */
    static XMLInputFactory newXmlInputFactory() {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        if (factory.isPropertySupported(XMLConstants.ACCESS_EXTERNAL_DTD))
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setXMLResolver((publicId, systemId, baseUri, namespace) -> {
            throw new XMLStreamException("External XML resources are not allowed");
        });
        return factory;
    }

    /** */
    private static class CdaPP extends VBox implements IParametersPane {


        public CdaPP() {
            super( 5.0f,
                new JInvCheckBox( ECDBundles.ecdBundle().getString( "LABEL_CDA_PROVIDER_SETTINGS_CORRECT_SHEDULE_PERCENT") ),
                new JInvCheckBox( ECDBundles.ecdBundle().getString( "CH_RECALC") ),
                new JInvCheckBox( ECDBundles.ecdBundle().getString( "USE_EXT_ID_AS_NEW_ID") )
            );
            U.forEachWithIndex( getChildren(), new BiConsumer< Node, Integer >() {
                @Override
                public void accept( Node n, Integer i ) {
                    n.setId (
                      U.decode (
                         i,
                         0, "correct_schedule_percent",
                         1, "recalc_turnover_sheet",
                         2, "use_ext_id"
                      )
                    );
                }
            });
        }

        @Override
        public void getParameters( IDco dco ) {
            IDco root = dco.e("XXI_DATAPACK");
            IDco cdaParameters = root.e("CDA_PARAMETERS");

            U.forEachWithIndex( getChildren(), new BiConsumer< Node, Integer >() {
                @Override
                public void accept( Node n, Integer i ) {
                    if( i == 2)
                    {
                        dco.e("use_ext_id").set( ( ((CheckBox)n).isSelected()) ? 1 : 0);
                    }
                    else
                    {
                        IDco item = cdaParameters.append("parameter");
                        item.a("name").set(n.getId());
                        item.set( ( ((CheckBox)n).isSelected()) ? 1 : 0);
                    }
                }
            });

        }
        /** */
        @Override
        public < T extends Pane > T toPane() {
            return (T)this;
        }
    }


    @Override
    public IParametersPane getParametersPane( String actionFor ) {
        return new CdaPP();
    }

    /** */
    static final class CDAProviderHelper implements Iterator<IDco>, Iterable<IDco>, AutoCloseable {

        final private InputStream inputStream;
        final private XMLEventReader xmlReader;

        private IDco current;

        private boolean eof = false;

        CDAProviderHelper(XMLInputFactory factory, InputStream inputStream) {
            this.inputStream = inputStream;
            try {
                xmlReader = factory.createXMLEventReader(inputStream);
            } catch (XMLStreamException | RuntimeException | Error ex) {
                try {
                    inputStream.close();
                } catch (IOException | RuntimeException | Error closeEx) {
                    if (closeEx != ex)
                        ex.addSuppressed(closeEx);
                }
                if (ex instanceof Error)
                    throw (Error) ex;
                throw new IllegalStateException("Ошибка создания XML reader", ex);
            }

            try {
                moveXmlReaderToBegin();
            } catch (XMLStreamException | RuntimeException | Error ex) {
                closeOnFailure(ex);
                if (ex instanceof Error)
                    throw (Error) ex;
                throw new IllegalStateException("Ошибка поиска начала XML договора", ex);
            }
        }

        /** Переводит reader на начало чтение данных о договоре */
        private void moveXmlReaderToBegin() throws XMLStreamException {

            XMLEvent event = null;

            while( xmlReader.hasNext() ) {
                event = xmlReader.nextEvent();
                if (event.isStartElement() && event.asStartElement().getName().getLocalPart().equals("XXI_DATA_PACK")) {
                    break;
                }
            }

            if( !xmlReader.hasNext() )
                throw new IllegalStateException("Файл не является файлом с XML данными кредитного договора.(В файле отсутствует секция <XXI_DATA_PACK>...)");

            while( xmlReader.hasNext() )
            {
                event = xmlReader.peek();

                if (event.isStartElement() && event.asStartElement().getName().getLocalPart().equals("CDA")) {
                    return;
                }

                xmlReader.nextEvent();
            }

            throw new IllegalStateException("Файл не является файлом с XML данными кредитного договора.(В файле отсутствует секция <CDA>...)");

        }

        /** */
        public boolean isEOF() {
            return eof;
        }

        /** */
        private void eofOn() {
            close();
        }

        private void closeOnFailure(Throwable failure) {
            try {
                close();
            } catch (RuntimeException | Error closeEx) {
                if (closeEx != failure)
                    failure.addSuppressed(closeEx);
            }
        }

        /** */
        @Override
        public void close() {
            if (eof)
                return;
            eof = true;
            current = null;

            // Close the reader first, then the stream, even if reader.close() fails.
            try (InputStream stream = inputStream;
                 AutoCloseable reader = xmlReader::close) {
                // Both resources are released by try-with-resources.
            } catch (Exception ex) {
                throw new IllegalStateException("Ошибка закрытия XML договора", ex);
            }
        }

        /** */
        @Override
        public Iterator<IDco> iterator() {
            return this;
        }

        /** */
        @Override
        public boolean hasNext() {

            if( isEOF() )
                return false;

            try {
                while( current == null && !isEOF() )
                    current = getNextAgrXMLString();

                return current != null;
            } catch (RuntimeException | Error ex) {
                closeOnFailure(ex);
                throw ex;
            }
        }

        /** */
        @Override
        public IDco next() {

            if( hasNext() )
            {
                IDco ret = current;
                current = null;
                return ret;
            }

            throw new NoSuchElementException();
        }

        /** */
        @Override
        public void remove() {
        }

        /** */
        private IDco getNextAgrXMLString( ) {

            XMLEvent event = null;
            RawCAW  writer = null;

            boolean isEndCda = false;

            while( xmlReader.hasNext() ) {

                try {

                    event = xmlReader.nextEvent();

                    if( event.isEndElement() )
                    {

                        if( event.asEndElement().getName().getLocalPart().equals("XXI_DATA_PACK") ) {
                            eofOn();
                            break;
                        }

                        if( event.asEndElement().getName().getLocalPart().equals("CDA")) {
                            event.writeAsEncodedUnicode(writer);
                            isEndCda = true;
                            break;
                        }
                    }

                    if (event.isStartElement())
                    {
                        if( event.asStartElement().getName().getLocalPart().equals("CDA") ) {
                            writer = new RawCAW();
                        }
                    }

                    if( writer != null )
                        event.writeAsEncodedUnicode(writer);

                } catch (XMLStreamException ex) {
                    throw new IllegalStateException("Ошибка при разборе договора. Неправильный формат файла или неверная кодировка", ex );
                }
            }

            if( !isEndCda && !isEOF() )
                throw new IllegalStateException("Ошибка при разборе договора. Возможно файл с данными поврежден (!isEndCda && !isEOF())");

            if( writer != null )
                return Dco.parseXml( writer.reader(), null );

            return null;
        }

    }//end internal class CdaProviderHelper
}
