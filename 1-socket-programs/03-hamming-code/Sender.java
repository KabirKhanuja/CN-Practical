import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

    static final String RECEIVER_IP = "127.0.0.1";   // other laptop's IP for peer-to-peer
    static final int PORT = 5050;   // not 5000: macOS AirPlay Receiver uses 5000

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a character: ");
        char ch = sc.next().charAt(0);
        int ascii = ch;

        // h[1..11] holds the codeword. Position 1 is the RIGHTMOST bit.
        int[] h = new int[12];

        // 1) Put the 7 data bits in the non-parity positions (3,5,6,7,9,10,11), LSB first
        for (int pos = 1; pos <= 11; pos++) {
            if (pos == 1 || pos == 2 || pos == 4 || pos == 8) continue;   // parity places
            h[pos] = ascii % 2;
            ascii = ascii / 2;
        }

        // 2) Parity bit p (1,2,4,8) checks every position whose binary has p's bit set. Even parity.
        for (int p = 1; p <= 8; p = p * 2) {
            int count = 0;
            for (int pos = 1; pos <= 11; pos++) {
                if ((pos & p) != 0 && pos != p) count += h[pos];
            }
            h[p] = count % 2;
        }

        String code = "";
        for (int pos = 11; pos >= 1; pos--) code += h[pos];       // print position 11 ... 1
        System.out.println("7-bit ASCII of '" + ch + "' : " + Integer.toBinaryString(ch));
        System.out.println("Hamming code (pos 11..1): " + code);

        // 3) Simulate a channel error
        System.out.print("Enter bit position to flip (1-11, 0 = no error): ");
        int e = sc.nextInt();
        if (e >= 1 && e <= 11) {
            h[e] = 1 - h[e];
            code = "";
            for (int pos = 11; pos >= 1; pos--) code += h[pos];
        }
        System.out.println("Sending : " + code);

        // 4) Send over TCP
        Socket socket = new Socket(RECEIVER_IP, PORT);
        DataOutputStream dout = new DataOutputStream(socket.getOutputStream());
        dout.writeUTF(code);
        dout.flush();
        socket.close();
    }
}
