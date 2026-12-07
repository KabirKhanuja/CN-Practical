import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

    static final int PORT = 5003;

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();
        System.out.print("Enter window size: ");
        int w = sc.nextInt();
        System.out.print("Which frame should be lost? (-1 for none): ");
        int lost = sc.nextInt();

        Socket s = new Socket("127.0.0.1", PORT);
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        s.setSoTimeout(2000);              // the timer

        boolean[] acked = new boolean[n];  // which frames are ACKed
        int base = 0;                      // oldest frame not yet ACKed
        int next = 0;                      // next new frame to send

        while (base < n) {

            // 1. send every frame the window allows
            while (next < base + w && next < n) {
                if (next == lost) {
                    System.out.println("Frame " + next + " LOST");
                    lost = -1;
                } else {
                    dout.writeUTF("FRAME " + next);
                    System.out.println("Sent frame " + next);
                }
                next++;
            }

            // 2. wait for an ACK or NAK
            try {
                String[] p = din.readUTF().split(" ");
                int k = Integer.parseInt(p[1]);
                if (p[0].equals("ACK")) {
                    acked[k] = true;
                    System.out.println("Received ACK " + k);
                } else {
                    System.out.println("Received NAK " + k + " -> resending ONLY frame " + k);
                    dout.writeUTF("FRAME " + k);
                }
            } catch (SocketTimeoutException e) {
                for (int i = base; i < next; i++) {
                    if (!acked[i]) {
                        System.out.println("TIMEOUT for frame " + i + " -> resending ONLY frame " + i);
                        dout.writeUTF("FRAME " + i);
                    }
                }
            }

            // 3. slide window past every ACKed frame
            while (base < n && acked[base]) base++;
        }

        dout.writeUTF("END");
        System.out.println("All frames sent.");
        s.close();
    }
}
