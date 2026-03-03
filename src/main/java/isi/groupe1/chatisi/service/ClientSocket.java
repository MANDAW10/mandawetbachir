package isi.groupe1.chatisi.service;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClientSocket {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private BlockingQueue<String> messageQueue = new LinkedBlockingQueue<>();
    private Runnable onDisconnect;

    public void setOnDisconnect(Runnable onDisconnect) {
        this.onDisconnect = onDisconnect;
    }

    public void start(String host, int port, String username) {
        new Thread(() -> {
            try {
                socket = new Socket(host, port);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Envoyer le pseudo
                out.println(username);

                String msg;
                while ((msg = in.readLine()) != null) {
                    messageQueue.put(msg);
                }

                // Si on sort de la boucle, le serveur s'est dÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â©connectÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â© proprement.
                if (onDisconnect != null) {
                    javafx.application.Platform.runLater(onDisconnect);
                }

            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
                if (e instanceof java.net.ConnectException || e.getMessage().contains("Connection refused")) {
                    javafx.application.Platform.runLater(() -> {
                        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                        alert.setTitle("Erreur de Connexion au Serveur");
                        alert.setHeaderText("Le Serveur de Chat est Inactif");
                        alert.setContentText("Impossible de se connecter !\n\nVeuillez vous assurer que vous avez bien lancÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â© 'ChatServeur.java' en arriÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¨re-plan avant d'utiliser la messagerie.");
                        alert.showAndWait();
                        
                        if (onDisconnect != null) {
                            onDisconnect.run();
                        }
                    });
                } else {
                    // C'est une dÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â©connexion brutale (Server closed)
                    if (onDisconnect != null) {
                        javafx.application.Platform.runLater(onDisconnect);
                    }
                }
            }
        }).start();
    }

    public void sendMessage(String msg) {
        if (out != null) out.println(msg);
    }

    public String getMessage() {
        return messageQueue.poll();
    }

    public void stop() {
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
