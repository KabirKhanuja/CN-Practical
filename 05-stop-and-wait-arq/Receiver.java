import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Receiver {

    static final int PORT = 5001;

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        System.out.print("Which frame's ACK should be lost? (-1 for none): ");
        int lostAck = sc.nextInt();

        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket s = ss.accept();
        System.out.println("Sender connected.");
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        int expected = 0;                  // seq number we expect next (0 or 1)

        while (true) {
            String msg = din.readUTF();    // e.g. "FRAME 3 SEQ 1"
            if (msg.equals("END")) break;

            String[] p = msg.split(" ");
            int frame = Integer.parseInt(p[1]);
            int seq = Integer.parseInt(p[3]);

            if (seq == expected) {
                System.out.println("Received frame " + frame + " (seq " + seq + ") -> accepted");
                expected = 1 - expected;   // flip 0 <-> 1
            } else {
                System.out.println("Duplicate frame " + frame + " (seq " + seq + ") -> discarded");
            }

            if (frame == lostAck) {
                System.out.println("ACK " + seq + " LOST");
                lostAck = -1;              // lose it only once
            } else {
                dout.writeUTF("ACK " + seq);
                System.out.println("Sent ACK " + seq);
            }
        }

        System.out.println("Transfer complete.");
        s.close();
        ss.close();
    }
}
