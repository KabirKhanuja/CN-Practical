import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5018);
        System.out.println("Chat server waiting on port 5018...");
        Socket s = ss.accept();
        System.out.println("Client connected. Start typing (bye to quit).");

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        // Thread 2: keeps RECEIVING messages in the background
        Thread receiver = new Thread() {
            public void run() {
                try {
                    while (true) {
                        String msg = din.readUTF();
                        System.out.println("Client: " + msg);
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
        ss.close();
    }
}
