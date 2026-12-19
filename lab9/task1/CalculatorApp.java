package calculator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CalculatorApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                CalculatorApp.class.getResource("/calculator/calculator.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 340, 480);

        stage.setMinWidth(300);
        stage.setMinHeight(420);

        stage.setTitle("Калькулятор");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}