module com.ucentral.desarrollos.administracionderecursosroundrobin {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens com.ucentral.desarrollos.administracionderecursosroundrobin.ui to javafx.fxml;
    exports com.ucentral.desarrollos.administracionderecursosroundrobin.app;
}