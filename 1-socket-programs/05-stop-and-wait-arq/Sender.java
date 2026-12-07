import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

    static final int PORT = 5001;

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();
        System.out.print("Which frame should be lost? (-1 for none): ");
        int lost = sc.nextInt();

        Socket s = new Socket("127.0.0.1", PORT);
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        s.setSoTimeout(2000);              // the timer: wait 2 s for an ACK

        int i = 0;
        while (i < n) {
            int seq = i % 2;               // one bit: 0, 1, 0, 1 ...

            if (i == lost) {
                System.out.println("Frame " + i + " (seq " + seq + ") LOST");
                lost = -1;                 // lose it only once
            } else {
                dout.writeUTF("FRAME " + i + " SEQ " + seq);
                System.out.println("Sent frame " + i + " (seq " + seq + ")");
            }

            try {
                String ack = din.readUTF();
                System.out.println("Received " + ack);
                i++;                       // ACK came, go to next frame
            } catch (SocketTimeoutException e) {
                System.out.println("TIMEOUT! Resending frame " + i);
            }
        }

        dout.writeUTF("END");
        System.out.println("All frames sent.");
        s.close();
    }
}
