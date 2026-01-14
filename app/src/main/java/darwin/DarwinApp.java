package darwin;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class DarwinApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            String fxmlFile = "menu.fxml";
            URL resource = getClass().getClassLoader().getResource(fxmlFile);

            // sprawdzenie czy plik w ogóle istnieje
            if (resource == null) {
                throw new IOException("Nie znaleziono pliku: " + fxmlFile);
            }

            FXMLLoader loader = new FXMLLoader(resource);
            VBox view = loader.load();

            Scene scene = new Scene(view);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Darwin World - Konfiguracja");
            primaryStage.show();

        } catch (IOException e) {
            // Obsługa błędu (nie udało się uruchomić MENU)
            System.err.println("Błąd podczas startu: " + e.getMessage());
            e.printStackTrace();

            showErrorAndExit("Nie udało się uruchomić aplikacji.", e.getMessage());
        } catch (Exception e) {
            System.err.println("Nieoczekiwany błąd: " + e.getMessage());
            e.printStackTrace();
            showErrorAndExit("Wystąpił nieoczekiwany błąd.", e.getMessage());
        }
    }

    private void showErrorAndExit(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(header);

        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);

        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();

        Platform.exit();
        System.exit(1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}