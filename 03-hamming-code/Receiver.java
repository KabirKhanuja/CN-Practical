import java.io.*;
import java.net.*;

public class Receiver {

    static final int PORT = 5050;   // not 5000: macOS AirPlay Receiver uses 5000

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket socket = server.accept();
        DataInputStream din = new DataInputStream(socket.getInputStream());

        String code = din.readUTF();
        System.out.println("Received (pos 11..1): " + code);

        // Leftmost char is position 11, rightmost is position 1
        int[] h = new int[12];
        for (int pos = 1; pos <= 11; pos++) h[pos] = code.charAt(11 - pos) - '0';

        // 1) Recheck each parity group. Odd count = that check failed -> add p to syndrome
        int syndrome = 0;
        for (int p = 1; p <= 8; p = p * 2) {
            int count = 0;
            for (int pos = 1; pos <= 11; pos++) {
                if ((pos & p) != 0) count += h[pos];
            }
            if (count % 2 != 0) syndrome += p;
        }

        // 2) Syndrome = position of the wrong bit (0 means no error)
        if (syndrome == 0) {
            System.out.println("Syndrome = 0 -> no error");
        } else {
            System.out.println("Syndrome = " + syndrome + " -> error at position " + syndrome);
            h[syndrome] = 1 - h[syndrome];
            String fixed = "";
            for (int pos = 11; pos >= 1; pos--) fixed += h[pos];
            System.out.println("Corrected code      : " + fixed);
        }

        // 3) Take the data bits back out (position 11 is the MSB)
        int ascii = 0;
        for (int pos = 11; pos >= 1; pos--) {
            if (pos == 1 || pos == 2 || pos == 4 || pos == 8) continue;
            ascii = ascii * 2 + h[pos];
        }
        System.out.println("Data bits = " + Integer.toBinaryString(ascii) + " -> character '" + (char) ascii + "'");

        socket.close();
        server.close();
    }
}
