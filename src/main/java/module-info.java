module com.example.movieapplication {
    requires transitive javafx.controls;
    requires transitive javafx.fxml;

    opens com.example.movieapplication to javafx.fxml;
    opens com.example.movieapplication.Model to javafx.fxml;

    exports com.example.movieapplication;
    exports com.example.movieapplication.Model;
}