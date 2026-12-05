package ru.inversion.fxecd.provider;

import javafx.scene.layout.Pane;
import ru.inversion.utils.dco.IDco;

public interface IParametersPane {
    /** */
    void getParameters( IDco dco );
    /** */
    <T extends Pane > T toPane();
}
