package com.example.movieapplication;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

public class EditViewController {
    @FXML
    private TextArea subtitleTextArea;

    @FXML
    private TextField titleTextField;

    @FXML
    private ListView showTimeListView;

    @FXML
    private ImageView posterImageView;


    public void onAddShowTimeButtonClick(ActionEvent actionEvent) {
    }

    public void onRemoveShowTimeButtonClick(ActionEvent actionEvent) {
    }

    public void onSaveButtonClick(ActionEvent actionEvent) {
        String subtitleString = subtitleTextArea.getText();
        String titleString = titleTextField.getText();
    }

    public void onCancelButtonClick(ActionEvent actionEvent) {
    }

    public void onEditPosterButtonClick(ActionEvent actionEvent) {

    }
}
