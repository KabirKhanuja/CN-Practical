import java.net.*;
import java.util.Scanner;

public class Server {
    public static void main(String[] args) throws Exception {
        DatagramSocket ds = new DatagramSocket(5019);
        System.out.println("UDP chat server on port 5019, waiting for client...");

        // First packet tells us WHO the client is (its IP and port)
        byte[] buf = new byte[1024];
        DatagramPacket first = new DatagramPacket(buf, buf.length);
        ds.receive(first);
        InetAddress ip = first.getAddress();
        int port = first.getPort();
        System.out.println("Client: " + new String(first.getData(), 0, first.getLength()));

        // Thread 2: keeps RECEIVING datagrams in the background
        Thread receiver = new Thread() {
            public void run() {
                try {
                    while (true) {
                        DatagramPacket p = new DatagramPacket(new byte[1024], 1024);
                        ds.receive(p);
                        String msg = new String(p.getData(), 0, p.getLength());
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
            byte[] b = msg.getBytes();
            ds.send(new DatagramPacket(b, b.length, ip, port));
            if (msg.equals("bye")) break;
        }
        ds.close();
    }
}
