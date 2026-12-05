module com.example.movieapplication {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.movieapplication to javafx.fxml;
    opens com.example.movieapplication.model to javafx.fxml;

    exports com.example.movieapplication;
    exports com.example.movieapplication.model;
}