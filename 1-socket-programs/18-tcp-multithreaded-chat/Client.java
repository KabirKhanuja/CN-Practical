import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("127.0.0.1", 5018);
        System.out.println("Connected to chat server. Start typing (bye to quit).");

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        // Thread 2: keeps RECEIVING messages in the background
        Thread receiver = new Thread() {
            public void run() {
                try {
                    while (true) {
                        String msg = din.readUTF();
                        System.out.println("Server: " + msg);
                        if (msg.equals("bye")) break;
                    }
                } catch (Exception e) { }
                System.out.println("Chat ended.");
                System.exit(0);
            }
        };
        receiver.start();

        // Thread 1 (main): keeps SENDING what we type
        Scanner sc = new Scanner(System.in);
        while (true) {
            String msg = sc.nextLine();
            dout.writeUTF(msg);
            dout.flush();
            if (msg.equals("bye")) break;
        }
        s.close();
    }
}
