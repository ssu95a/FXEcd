package ru.inversion.fxecd.provider;

import ru.inversion.fxecd.load.LoadContext;
import ru.inversion.utils.dco.IDco;

import java.util.Collection;

public interface IEcdProvider {

    /** ID поставщика данных */
    String getIdentifier( );

    /** Наименование, показывается в списке выбора */
    String getName( );

    /** Описание */
    String getNote( );

    /** Список биков банков для которых этот загрузчик используется,
     * если возвращается null то может использоваться во всех банках */
    Collection<String> getBICList( );

    /** Версия*/
    String getVersion( );

    //Collection<ICdaActionDescr> getActionList( );

    /** Данные договоров */
    Iterable< IDco > getIterator( LoadContext context, IDco properties );

    /** Выполнить действие */
    //Iterable<CdaActionPack> prepareExecuteAction( ICdaActionDescr action, Object source, Properties properties ) throws CdaProviderException;

    /** Панель с параметрами для действия */
    IParametersPane getParametersPane( String ICdaActionDescr );
}
