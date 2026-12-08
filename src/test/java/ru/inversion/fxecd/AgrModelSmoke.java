package ru.inversion.fxecd;

import javafx.beans.property.Property;
import ru.inversion.fx.form.FXEntity;
import ru.inversion.fxecd.provider.agr.AgrProvider;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Standalone regression probe. Run main with the normal FXEcd test classpath.
 * No database, Stage or additional test dependencies are required.
 */
public final class AgrModelSmoke {

    public static void main( String[] args ) throws Exception {
        checkParts();
        checkXml();
        checkHeaderBuffer();
        checkMappedFields();
        checkAmbiguousXml();
        checkPreparedProvider();
        System.out.println( "AgrModelSmoke PASS" );
    }

    private static void checkParts() {
        final AgrModel model = new AgrModel();
        final AgrPart first = model.addPart();
        final AgrPart third = model.part( 3 );
        final AgrPart fifth = model.part( 5 );

        require( !model.removePart( new AgrPart( 3 ) ), "foreign part must not remove actual part" );
        require( model.removePart( third ), "remove selected part" );
        require( model.part( 1 ) == first && model.part( 5 ) == fifth, "surviving identities" );
        require( numbers(model).equals( Arrays.asList( 1, 5 ) ), "do not renumber" );
        final AgrPart sixth = model.addPart();
        require( sixth.partNum() == 6, "max + 1" );

        final AgrPartSheetItem<?> item = new AgrPartMoneySheetItem( AgrModel.SumTypeEnum.debt, first );
        item.setValue( new BigDecimal( "123.45" ) );
        require( Objects.equals( first.getSum( AgrModel.SumTypeEnum.debt ), new BigDecimal( "123.45" ) ),
                 "sheet item writes selected POJO" );
        require( fifth.getSum( AgrModel.SumTypeEnum.debt ) == null, "other part unchanged" );
        require( !item.getObservableValue().isPresent(), "no model observable" );

        require( model.removePart( fifth ) && model.removePart( sixth ), "remove remaining extra parts" );
        require( !model.removePart( first ), "cannot remove last part" );
    }

    private static void checkXml() throws Exception {
        final AgrModel source = new AgrModel();
        source.setAgrId( new BigDecimal( "42" ) );
        source.setJurNum( "TEST-42" );
        source.setCurrency( "RUB" );
        source.setNote( "Проверка\nXML" );
        source.setPeriodY( 2 );
        source.setDiscount( new BigDecimal( "0.125" ) );

        source.part( 5 ).setSum( AgrModel.SumTypeEnum.debt, new BigDecimal( "500.01" ) );
        source.part( 1 ).setDate( AgrModel.DateTypeEnum.end, LocalDate.of( 2027, 1, 15 ) );
        final AgrPart removed = source.part( 3 );
        require( source.removePart( removed ), "delete before export" );

        final AgrModel loaded = roundTrip( source );
        require( numbers( loaded ).equals( Arrays.asList( 1, 5 ) ), "XML part numbers" );
        require( loaded.part(1) != source.part(1), "fresh independent model" );
        require( new BigDecimal( "500.01" ).compareTo( loaded.part(5).getSum(AgrModel.SumTypeEnum.debt) ) == 0,
                 "XML amount" );
        require( LocalDate.of(2027,1,15).equals(loaded.part(1).getDate(AgrModel.DateTypeEnum.end)), "XML date" );
        require( source.getNote().equals(loaded.getNote()), "XML note" );
        require( loaded.getPeriodY() == 2, "years-only period" );
        require( loaded.getDiscount().compareTo(source.getDiscount()) == 0, "XML discount" );

        final AgrModel smaller = new AgrModel();
        smaller.part( 2 );
        final AgrModel reloaded = roundTrip( smaller );
        require( numbers(reloaded).equals( Arrays.asList( 2 ) ), "replacement, not merge" );
        require( reloaded.getAgrId() == null && reloaded.getNote() == null && reloaded.getDiscount() == null,
                 "missing values are not copied from previous model" );
        require( numbers(loaded).equals( Arrays.asList( 1, 5 ) ), "previous model unchanged" );

        final IDco duplicate = new Dco( "XXI_DATA_PARK" );
        final IDco parts = duplicate.e("CDA").e("CDA_PART");
        parts.append("item").a("part").set(1);
        parts.append("item").a("part").set(1);
        try {
            AgrModel.loadXml( duplicate );
            throw new AssertionError( "duplicate part accepted" );
        } catch( IllegalStateException expected ) {
            // Expected: the new model is rejected.
        }
    }

    private static AgrModel roundTrip( AgrModel model ) throws Exception {
        final Path file = Files.createTempFile( "fxecd-agr-", ".xml" );
        try {
            final IDco dc = new Dco( "XXI_DATA_PARK" );
            model.saveXml( dc );
            dc.saveXml( file.toFile() );
            return AgrModel.loadXml( Dco.parseXml( file.toFile() ) );
        } finally {
            Files.deleteIfExists( file );
        }
    }

    private static void checkHeaderBuffer() {
        final AgrModel original = new AgrModel();
        final FXEntity<AgrModel> form = new FXEntity<>( original );
        final Property<String> note = form.getProperty( "note" );
        final Property<BigDecimal> discount = form.getProperty( "discount" );

        note.setValue( "first" );
        discount.setValue( new BigDecimal( "0.5" ) );
        form.commit();
        require( "first".equals(original.getNote()), "commit note" );
        require( original.getDiscount().compareTo(new BigDecimal("0.5")) == 0, "single discount source" );

        final AgrModel loaded = new AgrModel();
        loaded.setNote( "second" );
        form.resetBaseEntity( loaded );
        require( note == form.<String>getProperty("note"), "stable form property" );
        require( "second".equals(note.getValue()) && discount.getValue() == null, "reset imported values" );
        note.setValue( "edited" );
        form.commit();
        require( "edited".equals(loaded.getNote()) && "first".equals(original.getNote()), "edit new POJO only" );
    }

    private static void checkMappedFields() throws Exception {
        AgrModel m = new AgrModel();
        m.setAgrId(new BigDecimal("123.45"));
        m.setInitialId(new BigDecimal("678"));
        m.setCusId(101L);
        m.setMdaId(102L);
        m.setGoalId(103L);
        m.setSaleId(104L);
        m.setCurrency("RUB");
        m.setJurNum("AGR-123");
        m.setUuid("00000000-0000-0000-0000-000000000001");
        m.setNote("XML & <note>\nПроверка");
        m.setPeriodY(1);
        m.setPeriodM(2);
        m.setPeriodD(3);
        m.setOwd(Boolean.TRUE);
        m.setPurchaseType(AgrModel.PurchaseTypeEnum.DISCOUNT);
        AgrPart part = m.part(7);
        for (AgrModel.DateTypeEnum e : AgrModel.DateTypeEnum.values()) {
            m.setDate(e, LocalDate.of(2026, 1, 1).plusDays(e.ordinal()));
            part.setDate(e, LocalDate.of(2027, 1, 1).plusDays(e.ordinal()));
        }
        for (AgrModel.SumTypeEnum e : AgrModel.SumTypeEnum.values()) {
            m.setSum(e, BigDecimal.valueOf(e.ordinal() + 1L, 2));
            part.setSum(e, BigDecimal.valueOf(e.ordinal() + 101L, 2));
        }
        for (AgrModel.CoefficientTypeEnum e : AgrModel.CoefficientTypeEnum.values())
            m.setCoefficient(e, BigDecimal.valueOf(e.ordinal() + 1L, 3));
        for (AgrModel.PenaltyTypeEnum e : AgrModel.PenaltyTypeEnum.values())
            part.setPenalty(e, BigDecimal.valueOf(e.ordinal() + 1L, 3));
        for (AgrModel.RateTypeEnum e : AgrModel.RateTypeEnum.values())
            part.setRate(e, BigDecimal.valueOf(e.ordinal() + 1L, 3));
        for (AgrModel.OverdueTypeEnum e : AgrModel.OverdueTypeEnum.values())
            part.setOverdue(e, e.ordinal() + 1);
        AgrModel n = roundTrip(m);
        require(m.getInitialId().compareTo(n.getInitialId()) == 0, "initial id");
        require(Objects.equals(m.getCusId(), n.getCusId()), "customer id");
        require(Objects.equals(m.getMdaId(), n.getMdaId()), "product id");
        require(Objects.equals(m.getGoalId(), n.getGoalId()), "purpose id");
        require(Objects.equals(m.getSaleId(), n.getSaleId()), "portfolio id");
        require(Objects.equals(m.getUuid(), n.getUuid()), "uuid");
        require(Objects.equals(m.getCurrency(), n.getCurrency()), "currency");
        require(Objects.equals(m.getJurNum(), n.getJurNum()), "identifier");
        require(Objects.equals(m.getNote(), n.getNote()), "note");
        require(m.getPurchaseType() == n.getPurchaseType(), "purchase type");
        require(Boolean.TRUE.equals(n.isOwd()), "owd");
        require(n.getPeriodY() == 1 && n.getPeriodM() == 2 && n.getPeriodD() == 3, "period");
        require(numbers(n).equals(Arrays.asList(7)), "part identity");
        require(m.getAgrId().compareTo(n.getAgrId()) == 0, "agreement id");
        AgrPart q = n.part(7);
        for (AgrModel.DateTypeEnum e : AgrModel.DateTypeEnum.values()) {
            require(Objects.equals(m.getDate(e), n.getDate(e)), "header date " + e.name());
            require(Objects.equals(part.getDate(e), q.getDate(e)), "part date " + e.name());
        }
        for (AgrModel.SumTypeEnum e : AgrModel.SumTypeEnum.values()) {
            require(m.getSum(e).compareTo(n.getSum(e)) == 0, "header sum " + e.name());
            require(part.getSum(e).compareTo(q.getSum(e)) == 0, "part sum " + e.name());
        }
        for (AgrModel.CoefficientTypeEnum e : AgrModel.CoefficientTypeEnum.values())
            require(m.getCoefficient(e).compareTo(n.getCoefficient(e)) == 0, "coefficient " + e.name());
        for (AgrModel.PenaltyTypeEnum e : AgrModel.PenaltyTypeEnum.values())
            require(part.getPenalty(e).compareTo(q.getPenalty(e)) == 0, "penalty " + e.name());
        for (AgrModel.RateTypeEnum e : AgrModel.RateTypeEnum.values())
            require(part.getRate(e).compareTo(q.getRate(e)) == 0, "rate " + e.name());
        for (AgrModel.OverdueTypeEnum e : AgrModel.OverdueTypeEnum.values())
            require(Objects.equals(part.getOverdue(e), q.getOverdue(e)), "overdue " + e.name());
        n.setOwd(null);
        require(Boolean.FALSE.equals(n.isOwd()), "two-state owd");
    }

    private static void checkAmbiguousXml() {
        IDco multiple = new Dco("XXI_DATA_PARK");
        multiple.append("CDA");
        multiple.append("CDA");
        expectRejected(multiple, "multiple CDA");

        IDco header = new Dco("XXI_DATA_PARK");
        IDco sums = header.e("CDA").e("CDA_SUM");
        for (int i = 0; i < 2; i++) {
            IDco item = sums.append("item");
            item.a("id").set("agr");
            item.set(i);
        }
        expectRejected(header, "duplicate header amount");

        IDco body = new Dco("XXI_DATA_PARK");
        IDco part = body.e("CDA").e("CDA_PART").append("item");
        part.a("part").set(1);
        IDco partSums = part.e("CDA_SUM");
        for (int i = 0; i < 2; i++) {
            IDco item = partSums.append("item");
            item.a("id").set("debt");
            item.set(i);
        }
        expectRejected(body, "duplicate part amount");
    }

    private static void checkPreparedProvider() {
        AgrModel model = new AgrModel();
        model.setJurNum("before");
        model.part(1).setSum(AgrModel.SumTypeEnum.debt, new BigDecimal("123.45"));
        IDco expected = new Dco("XXI_DATA_PARK");
        model.saveXml(expected);

        AgrProvider provider = new AgrProvider(model);
        model.setJurNum("after");
        model.part(1).setSum(AgrModel.SumTypeEnum.debt, new BigDecimal("999"));

        IDco actual = provider.getIterator(null, null).iterator().next();
        require(expected.asXml().equals(actual.asXml()), "prepared provider XML snapshot");
    }

    private static void expectRejected(IDco document, String label) {
        try {
            AgrModel.loadXml(document);
            throw new AssertionError(label + " accepted");
        } catch (IllegalStateException expected) {
            // Expected: ambiguous input must not silently overwrite values.
        }
    }

    private static List<Integer> numbers( AgrModel model ) {
        return model.getParts().stream().map( AgrPart::partNum ).collect( Collectors.toList() );
    }

    private static void require( boolean condition, String message ) {
        if( !condition )
            throw new AssertionError( message );
    }
}
