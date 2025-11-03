package TcpClientServer;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String SERVER_IP = "127.0.0.1"; // localhost
    private static final int PORT = 5000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_IP, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter string (e.g. SetA-One): ");
            String input = scanner.nextLine();

            String encryptedMessage = CryptoUtils.encrypt(input);
            out.println(encryptedMessage);

            String line;
            while ((line = in.readLine()) != null) {
                String decryptedMessage = CryptoUtils.decrypt(line);
                System.out.println("Received: " + decryptedMessage);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
