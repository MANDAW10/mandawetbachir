package isi.groupe1.chatisi.serveur;

import isi.groupe1.chatisi.model.User;
import isi.groupe1.chatisi.service.MessageService;
import isi.groupe1.chatisi.service.UserService;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ChatServeur {

    private static final Logger logger = Logger.getLogger(ChatServeur.class.getName());



    private static final Map<String, Socket> clients = new HashMap<>();
    private static final UserService userService = new UserService();
    private static final MessageService messageService = new MessageService();

    public static void main(String[] args) throws IOException {
        userService.createAdminIfNone();

        ServerSocket serverSocket = new ServerSocket(5000);
        logger.info("Serveur en ligne sur le port 5000...");

        while (true) {
            Socket client = serverSocket.accept();
            logger.info("Nouvelle connexion réseau : " + client.getInetAddress());

            new Thread(() -> handleClient(client)).start();
        }
    }

    private static void handleClient(Socket client) {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            PrintWriter out = new PrintWriter(client.getOutputStream(), true);

            String username = in.readLine();

            List<User> validatedUsers = userService.getAllValidatedUsers();
            boolean valid = validatedUsers.stream().anyMatch(u -> u.getNomUtilisateur().equals(username));
            if (!valid) {
                out.println("ERROR: Votre compte n'est pas validé par l'admin.");
                client.close();
                return;
            }

            userService.setUserOnline(username, true);
            clients.put(username, client);
            logger.info("Utilisateur identifié et connecté : " + username);
            broadcastUserList();

            String msg;
            while ((msg = in.readLine()) != null) {
                if (msg.startsWith("MSG:")) {
                    String[] parts = msg.split(":", 3);
                    if (parts.length == 3) {
                        String destinataire = parts[1];
                        String contenu = parts[2];

                        User expUser = userService.getUserByUsername(username);
                        User destUser = userService.getUserByUsername(destinataire);

                        if (expUser != null && destUser != null) {
                            messageService.saveMessage(expUser, destUser, contenu);

                            Socket destSocket = clients.get(destinataire);
                            if (destSocket != null) {
                                sendMessageTo(username + ":" + contenu, destSocket);
                            }
                            logger.info("Message envoye de [" + username + "] vers [" + destinataire + "]");
                        }
                    }
                }
            }

        } catch (IOException e) {
            logger.warning("Connexion interrompue par le client.");
        } finally {
            String disconnectedUser = null;
            for (Map.Entry<String, Socket> entry : clients.entrySet()) {
                if (entry.getValue().equals(client)) {
                    disconnectedUser = entry.getKey();
                    break;
                }
            }

            try {
                if (disconnectedUser != null) {
                    clients.remove(disconnectedUser);
                    userService.setUserOnline(disconnectedUser, false);
                    logger.info("Utilisateur déconnecté : " + disconnectedUser);
                    broadcastUserList();
                }
                client.close();
            } catch (IOException ignored) {}
        }
    }

    private static void sendMessageTo(String msg, Socket destSocket) {
        try {
            PrintWriter out = new PrintWriter(destSocket.getOutputStream(), true);
            out.println(msg);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void broadcastUserList() {
        List<User> validatedUsers = userService.getAllValidatedUsers();
        StringBuilder usersOnline = new StringBuilder("USERS:");
        for (User u : validatedUsers) {
            if (u.getRole() != isi.groupe1.chatisi.enumeration.RoleStatus.ADMIN) {
                usersOnline.append(u.getNomUtilisateur())
                        .append(u.estEnLigne() ? "(online)" : "(offline)").append(",");
            }
        }

        for (Socket clientSocket : clients.values()) {
            try {
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                out.println(usersOnline.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
