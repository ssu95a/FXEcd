package ru.inversion.fxecd;

import java.util.NoSuchElementException;

/**
 * Типы справочников кредитного модуля используемые в загрузчике цессий.
 */
public enum EcdCtlgEnum {

    IDENT_DOC, TYPE_CREDIT_OPERATION, GUARANTEE_SUBTYPE, MAK, GUARENTEE_ATTRUBUTE, PURPOSE, INSURER, INSURE_TYPE, CZO_OBJECT_ATTRUBUTE, MSFO_STGLST, MSFO_SEG;//, ICZW2;

    @Override
    public String toString() {
        return ECDBundles.ecdBundle().getString( this.name() );
    }

    public int toInt( ) {

        switch (this) {
            case IDENT_DOC:
                return 1;
            case TYPE_CREDIT_OPERATION:
                return 2;
            case GUARANTEE_SUBTYPE:
                return 3;
            case MAK:
                return 4;
            case GUARENTEE_ATTRUBUTE:
                return 5;
            case PURPOSE:
                return 6;
            case INSURER:
                return 7;
            case INSURE_TYPE:
                return 8;
            case CZO_OBJECT_ATTRUBUTE:
                return 9;
            //Стадия МСФО
            case MSFO_STGLST:
                return 10;
            case MSFO_SEG:
                return 11;

        }
        throw new NoSuchElementException("Bad name '" + this.name() + " for CreditCtlgEnum.enum" );
    }

    public static EcdCtlgEnum of( int value ) {

        switch (value) {
            case 1:
                return IDENT_DOC;
            case 2:
                return TYPE_CREDIT_OPERATION;
            case 3:
                return GUARANTEE_SUBTYPE;
            case 4:
                return MAK;
            case 5:
                return GUARENTEE_ATTRUBUTE;
            case 6:
                return PURPOSE;
            case 7:
                return INSURER;
            case 8:
                return INSURE_TYPE;
            case 9:
                return CZO_OBJECT_ATTRUBUTE;
            //Стадия МСФО
            case 10:
                return MSFO_STGLST;
            case 11:
                return MSFO_SEG;
        }
        throw new NoSuchElementException( "Bad int value " + value + " for " + EcdCtlgEnum.class.getName() );
    }
}
