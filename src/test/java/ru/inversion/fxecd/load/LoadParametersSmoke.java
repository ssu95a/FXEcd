package ru.inversion.fxecd.load;

import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;
import java.time.LocalDate;
import java.nio.file.Paths;

/** Uses the real legacy Dco and JavaFX properties; no Stage or database. */
public final class LoadParametersSmoke {
    public static void main(String[] args) {
        LoadParameters p = new LoadParameters();
        p.setAgrFile(Paths.get("input.xml"));
        p.setLogFile(Paths.get("output.log"));
        p.setPflId(42L);
        javafx.beans.property.Property<Long> portfolio = p.pflIdProperty();
        p.setPflId(null);
        require(p.pflIdProperty() == portfolio && portfolio.getValue() == null, "stable portfolio property");
        p.setPflId(42L);
        require(Long.valueOf(42L).equals(portfolio.getValue()), "existing portfolio binding");
        p.setDateBuy(LocalDate.of(2026, 12, 7));
        p.setFinResultParameters("101010101");
        p.makeWorkProperty().set(true);
        p.providerIdProperty().set("CDA");
        LoadParameters snapshot = p.snapshot();
        p.setPflId(99L);
        p.setFinResultParameters("000000000");
        p.makeWorkProperty().set(false);
        require(snapshot.getPflId().equals(42L) && snapshot.isMakeWork(), "detached values");
        require(snapshot.getFinResultParameters().equals("101010101"), "detached financial options");

        IDco envelope = new Dco("X");
        snapshot.initValues(envelope);
        IDco payload = envelope.e("XXI_DATAPACK");
        envelope.e("use_ext_id").set(1);
        require(LoadHandler.clientOption(envelope, payload, "sale_id").get().value(Long.class).equals(42L), "client portfolio option");
        require(LoadHandler.clientOption(envelope, payload, "use_ext_id").isPresent(), "client provider option");
        require(!payload.single("sale_id").isPresent() && !payload.single("use_ext_id").isPresent(), "client options outside server payload");
        require(payload.single("CDA_PARAMETERS/parameter[@name='fin_res_sum']").isPresent(), "financial parameter");
        require(payload.single("CDA_PARAMETERS/parameter[@name='make_working']").isPresent(), "working parameter");
        require(!LoadHandler.clientOption(payload, payload, "missing").isPresent(), "legacy missing option");
        payload.e("create_ecd_xml").set(1);
        require(LoadHandler.clientOption(envelope, payload, "create_ecd_xml").isPresent(), "legacy option fallback");
        System.out.println("LoadParametersSmoke PASS");
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
