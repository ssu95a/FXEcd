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

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;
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
        return new CDAProviderHelper( context.parameters().getAgrFile() );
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
    private static class CDAProviderHelper implements Iterator<IDco>, Iterable<IDco>, AutoCloseable {

        final private InputStream inputStream;
        final private XMLEventReader xmlReader;

        private IDco current;

        private boolean eof = false;

        public CDAProviderHelper( Path file)  {

            final XMLInputFactory factory = XMLInputFactory.newInstance();

            try {

                inputStream = Files.newInputStream( file );
                //xmlReader = factory.createXMLEventReader( new InputStreamReader(inputStream, "utf-8"));
                xmlReader   = factory.createXMLEventReader( inputStream );

                moveXmlReaderToBegin();

            } catch (Throwable ex) {
                throw new RuntimeException("Ошибка при открытии файла " + file, ex);
            }
        }

        /** Переводит reader на начало чтение данных о договоре */
        private void moveXmlReaderToBegin() throws Exception {

            try {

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

            } catch (Throwable ex) {
                eofOn();
                throw ex;
            }
        }

        /** */
        public boolean isEOF() {
            return eof;
        }

        /** */
        private void eofOn() {
            eof = true;
            close();
        }

        /** */
        public void close() {
            try {
                  xmlReader.close();
                inputStream.close();
            } catch (Throwable ex) {
                logger.error("error on close CDAProviderHelper", ex);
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

            while( current == null && !isEOF() )
                   current = getNextAgrXMLString();

            return current != null;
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
