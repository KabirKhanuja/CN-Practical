import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        DatagramSocket ds = new DatagramSocket();
        InetAddress ip = InetAddress.getByName("127.0.0.1");
        int port = 5019;

        // Say hello first, so the server learns our IP and port
        byte[] hi = "joined the chat".getBytes();
        ds.send(new DatagramPacket(hi, hi.length, ip, port));
        System.out.println("Joined. Start typing (bye to quit).");

        // Thread 2: keeps RECEIVING datagrams in the background
        Thread receiver = new Thread() {
            public void run() {
                try {
                    while (true) {
                        DatagramPacket p = new DatagramPacket(new byte[1024], 1024);
                        ds.receive(p);
                        String msg = new String(p.getData(), 0, p.getLength());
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
            byte[] b = msg.getBytes();
            ds.send(new DatagramPacket(b, b.length, ip, port));
            if (msg.equals("bye")) break;
        }
        ds.close();
    }
}
