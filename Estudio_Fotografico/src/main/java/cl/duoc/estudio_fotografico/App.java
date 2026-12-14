package cl.duoc.estudio_fotografico;

import cl.duoc.estudio_fotografico.Controller.MainController;
import cl.duoc.estudio_fotografico.Dao.ClienteBD;
import cl.duoc.estudio_fotografico.Dao.ClienteDAO;
import cl.duoc.estudio_fotografico.Dao.SesionBD;
import cl.duoc.estudio_fotografico.Repository.SesionRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        ClienteBD cliente = new ClienteBD();
        SesionBD sesion = new SesionBD(cliente);
        SesionRepository repository = new SesionRepository(sesion, cliente);
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/cl/duoc/estudio_fotografico/main-view.fxml")
        );
        Parent root = loader.load();
        MainController controller = loader.getController();
        controller.setRepository(repository);
        Scene scene = new Scene(root);
        primaryStage.setTitle("Sistema de Gestión - Estudio Fotográfico");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(620);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
