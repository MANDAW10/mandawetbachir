package isi.groupe1.chatisi.serveur;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ChatServeur {
    private static List<Socket> listClients = new ArrayList<>();

    public static void main(String[] args) {
        try(ServerSocket serverSocket = new ServerSocket(5000);){
            System.out.println("serveur en ligne");
           while (true){
               Socket client = serverSocket.accept();
               listClients.add(client);
               System.out.println("Client connecté:" +client.getInetAddress());

               new Thread(() -> handleClient(client)).start();
           }
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket client){
        try(BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))){
            String msg ;
            while((msg = in.readLine()) != null){
                broadcast(msg, client);
            }
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    private static void broadcast(String msg, Socket sender){
        for(Socket client : listClients){
            if(client != sender){
                try{
                    PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                    out.println(msg);
                }catch (IOException e){
                    e.printStackTrace();
                }
            }
        }
    }
}
