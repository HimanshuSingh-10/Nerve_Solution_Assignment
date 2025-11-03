package TcpClientServer;

import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Server {
    private static final int PORT = 5000;
    private static final Map<String, Map<String, Integer>> data = Map.of(
        "SetA", Map.of("One", 1, "Two", 2),
        "SetB", Map.of("Three", 3, "Four", 4),
        "SetC", Map.of("Five", 5, "Six", 6),
        "SetD", Map.of("Seven", 7, "Eight", 8),
        "SetE", Map.of("Nine", 9, "Ten", 10)
    );

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started. Listening on port " + PORT + "...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected!");
                new Thread(new ClientHandler(clientSocket)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                String encryptedRequest = in.readLine();
                if (encryptedRequest == null) return;

                String request = CryptoUtils.decrypt(encryptedRequest);
                System.out.println("Received from client (decrypted): " + request);

                String[] parts = request.split("-");
                String response;

                if (parts.length == 2 && data.containsKey(parts[0])) {
                    Map<String, Integer> subset = data.get(parts[0]);
                    Integer value = subset.get(parts[1]);
                    if (value != null) {
                        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
                        for (int i = 0; i < value; i++) {
                            String time = formatter.format(new Date());
                            String encryptedTime = CryptoUtils.encrypt(time);
                            out.println(encryptedTime);
                            Thread.sleep(1000);
                        }
                        return;
                    }
                }

                response = "EMPTY";
                out.println(CryptoUtils.encrypt(response));

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}