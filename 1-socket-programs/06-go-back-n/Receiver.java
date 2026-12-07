import java.io.*;
import java.net.*;

public class Receiver {

    static final int PORT = 5002;

    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket s = ss.accept();
        System.out.println("Sender connected.");
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        int expected = 0;                  // receiver window size = 1

        while (true) {
            String msg = din.readUTF();    // e.g. "FRAME 3"
            if (msg.equals("END")) break;

            int frame = Integer.parseInt(msg.split(" ")[1]);

            if (frame == expected) {
                System.out.println("Received frame " + frame + " -> accepted, sent ACK " + frame);
                dout.writeUTF("ACK " + frame);
                expected++;
            } else {
                System.out.println("Received frame " + frame + " -> out of order (expected "
                        + expected + "), discarded");
            }
        }

        System.out.println("Transfer complete.");
        s.close();
        ss.close();
    }
}
