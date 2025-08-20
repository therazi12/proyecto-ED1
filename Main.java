import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Label label = new Label("Hola JavaFX 21 👋");
        Scene scene = new Scene(new StackPane(label), 420, 300);
        stage.setScene(scene);
        stage.setTitle("Prueba JavaFX");
        stage.show();
    }
    public static void main(String[] args) { launch(); }
}
