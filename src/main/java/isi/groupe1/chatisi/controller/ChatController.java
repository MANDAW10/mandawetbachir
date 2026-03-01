package isi.groupe1.chatisi.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ChatController {

    @FXML
    private VBox messagesBox;

    @FXML
    private TextField messageField;

    @FXML
    private void sendMessage() {

        String text = messageField.getText();
        if(text.isEmpty()) return;

        Label messageLabel = new Label(text);
        messageLabel.setStyle(
                "-fx-background-color: #c8e6c9;" +
                        "-fx-background-radius: 15;" +
                        "-fx-padding: 10;"
        );

        HBox container = new HBox(messageLabel);
        container.setAlignment(Pos.CENTER_RIGHT);

        messagesBox.getChildren().add(container);
        messageField.clear();
    }
}