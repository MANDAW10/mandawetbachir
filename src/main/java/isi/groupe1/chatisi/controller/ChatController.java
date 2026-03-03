package isi.groupe1.chatisi.controller;

import isi.groupe1.chatisi.model.Message;
import isi.groupe1.chatisi.model.User;
import isi.groupe1.chatisi.service.ClientSocket;
import isi.groupe1.chatisi.service.MessageService;
import isi.groupe1.chatisi.service.UserService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import javafx.event.ActionEvent;
import isi.groupe1.chatisi.utils.ThemeManager;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ChatController {

    @FXML private BorderPane noeudPrincipal;
    @FXML private ListView<String> listeContacts;
    @FXML private VBox boiteMessages;
    @FXML private TextField champMessage;
    @FXML private Label labelUtilisateurCourant;
    @FXML private Label enteteChat;
    @FXML private Button boutonEnvoyer;

    private ClientSocket clientSocket;
    private User currentUser;
    private User chosenContact = null;
    
    private final MessageService messageService = new MessageService();
    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            if (noeudPrincipal != null && noeudPrincipal.getScene() != null) {
                ThemeManager.applyTheme(noeudPrincipal.getScene());
            }
        });
    }

    @FXML
    public void toggleTheme(ActionEvent event) {
        if (noeudPrincipal != null && noeudPrincipal.getScene() != null) {
            ThemeManager.toggleTheme(noeudPrincipal.getScene());
        }
    }

    public void startClient(String host, int port, User user, List<User> validatedUsers) {

        this.currentUser = user;

        labelUtilisateurCourant.setText("Connecté : " + currentUser.getNomUtilisateur());
        enteteChat.setText("Sélectionnez un contact pour discuter");

        clientSocket = new ClientSocket();
        clientSocket.setOnDisconnect(() -> {
            // Mettre hors ligne
            userService.setUserOnline(currentUser.getNomUtilisateur(), false);

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Connexion perdue");
            alert.setHeaderText("Déconnexion du serveur");
            alert.setContentText("Le serveur de messagerie est devenu injoignable. Vous allez ètre redirigé vers l'écran de connexion.");
            alert.showAndWait();

            try {
                if (noeudPrincipal != null && noeudPrincipal.getScene() != null && noeudPrincipal.getScene().getWindow() != null) {
                    Stage stage = (Stage) noeudPrincipal.getScene().getWindow();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
                    Parent root = loader.load();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Login");
                    stage.setMaximized(true);
                } else if (!javafx.stage.Window.getWindows().isEmpty()) {
                    Stage stage = (Stage) javafx.stage.Window.getWindows().get(0);
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
                    Parent root = loader.load();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Login");
                    stage.setMaximized(true);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        clientSocket.start(host, port, user.getNomUtilisateur());

        loadValidatedUsers(validatedUsers);

        listeContacts.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                String selectedUsername = newValue.split(" \\(")[0];
                selectContact(selectedUsername);
            }
        });

        new Thread(() -> {
            String msg;
            try {
                while ((msg = clientSocket.getMessage()) != null) {

                    String finalMsg = msg;

                    Platform.runLater(() -> {
                        if (!finalMsg.startsWith("STATUS:") && !finalMsg.startsWith("USERS:")) {

                            String[] parts = finalMsg.split(":", 2);
                            if (parts.length == 2) {
                                String sender = parts[0];
                                String content = parts[1];

                                if (chosenContact != null && sender.equals(chosenContact.getNomUtilisateur())) {
                                    HBox bubble = createMessageBubble(content, false);
                                    boiteMessages.getChildren().add(bubble);
                                    boiteMessages.layout(); // Scroll
                                }
                            }
                        }
                        else if (finalMsg.startsWith("USERS:")) {
                            updateStatus(finalMsg.replace("USERS:", ""));
                        }
                        else if (finalMsg.startsWith("STATUS:")) {
                            updateStatus(finalMsg.replace("STATUS:", ""));
                        }
                    });

                    Thread.sleep(50);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void selectContact(String username) {
        User contact = userService.getUserByUsername(username);
        if (contact != null) {
            this.chosenContact = contact;
            enteteChat.setText("Discussion avec : " + contact.getNomUtilisateur());
            champMessage.setDisable(false);
            boutonEnvoyer.setDisable(false);
            champMessage.setPromptText("Tapez un message pour " + contact.getNomUtilisateur());

            boiteMessages.getChildren().clear();
            List<Message> history = messageService.getConversation(currentUser, contact);
            
            for (Message m : history) {
                boolean isMe = m.getExpediteur().getId() == currentUser.getId();
                HBox bubble = createMessageBubble(m.getContenu(), isMe);
                boiteMessages.getChildren().add(bubble);
            }
        }
    }

    @FXML
    public void sendMessage() {

        String msg = champMessage.getText().trim();

        if (msg.length() > 1000) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Message trop long");
            alert.setHeaderText(null);
            alert.setContentText("Le message ne doit pas dépasser 1000 caractères.");
            alert.showAndWait();
            return;
        }

        if (!msg.isEmpty() && clientSocket != null && chosenContact != null) {

            String formattedMsg = "MSG:" + chosenContact.getNomUtilisateur() + ":" + msg;
            clientSocket.sendMessage(formattedMsg);

            HBox bubble = createMessageBubble(msg, true);
            boiteMessages.getChildren().add(bubble);

            champMessage.clear();
            boiteMessages.layout();
        }
    }

    private HBox createMessageBubble(String message, boolean isMe) {

        Label text = new Label(message);
        text.setWrapText(true);
        text.setMaxWidth(300);
        text.getStyleClass().add("chat-message-text");

        Label time = new Label(
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        );
        time.setStyle("-fx-font-size: 10; -fx-text-fill: -text-muted;");

        VBox bubble = new VBox(text, time);
        bubble.setSpacing(3);

        HBox container = new HBox();
        container.setPadding(new Insets(5));

        if (isMe) {
            bubble.getStyleClass().add("chat-bubble-sent");
            container.setAlignment(Pos.CENTER_RIGHT);
        } else {
            bubble.getStyleClass().add("chat-bubble-received");
            container.setAlignment(Pos.CENTER_LEFT);
        }

        container.getChildren().add(bubble);

        return container;
    }

    // Charger contacts
    public void loadValidatedUsers(List<User> validatedUsers) {

        Platform.runLater(() -> {

            listeContacts.getItems().clear();

            for (User u : validatedUsers) {

                if (!u.getNomUtilisateur().equals(currentUser.getNomUtilisateur()) && u.getRole() != isi.groupe1.chatisi.enumeration.RoleStatus.ADMIN) {

                    listeContacts.getItems().add(
                            u.getNomUtilisateur() + " (" + (u.estEnLigne() ? "online" : "offline") + ")"
                    );
                }
            }
        });
    }

    // Mise ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â  jour status
    private void updateStatus(String statusMsg) {

        String[] users = statusMsg.split(",");

        listeContacts.getItems().clear();

        for (String u : users) {

            if (!u.isEmpty()) {

                boolean online = u.contains("(online)");
                String name = u.replace("(online)", "").replace("(offline)", "").trim();

                if (!name.equals(currentUser.getNomUtilisateur())) {
                    listeContacts.getItems().add(
                            name + " (" + (online ? "online" : "offline") + ")"
                    );
                }
            }
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        if (currentUser != null) {
            userService.setUserOnline(currentUser.getNomUtilisateur(), false);
        }
        if (clientSocket != null) {
            clientSocket.stop();
        }

        try {
            Stage stage = (Stage) noeudPrincipal.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
