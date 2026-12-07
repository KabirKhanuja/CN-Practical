import java.io.*;
import java.net.*;

public class Receiver {

    static final int PORT = 5003;

    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket s = ss.accept();
        System.out.println("Sender connected.");
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        boolean[] buffer = new boolean[100];   // buffer[k] = frame k is here (max 100 frames)
        int expected = 0;                      // next frame to deliver in order
        boolean nakSent = false;

        while (true) {
            String msg = din.readUTF();        // e.g. "FRAME 3"
            if (msg.equals("END")) break;

            int k = Integer.parseInt(msg.split(" ")[1]);
            buffer[k] = true;
            dout.writeUTF("ACK " + k);         // individual ACK

            if (k == expected) {
                System.out.println("Received frame " + k + ", sent ACK " + k);
                while (buffer[expected]) {     // deliver this + any buffered ones
                    System.out.println("  Delivered frame " + expected);
                    expected++;
                }
                nakSent = false;
            } else {
                System.out.println("Received frame " + k + " out of order -> BUFFERED, sent ACK " + k);
                if (!nakSent) {
                    dout.writeUTF("NAK " + expected);
                    System.out.println("  Frame " + expected + " missing -> sent NAK " + expected);
                    nakSent = true;
                }
            }
        }

        System.out.println("Transfer complete.");
        s.close();
        ss.close();
    }
}
