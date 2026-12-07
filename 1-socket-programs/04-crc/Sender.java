import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

    static final String RECEIVER_IP = "127.0.0.1";   // other laptop's IP for peer-to-peer
    static final int PORT = 5050;                     // not 5000: macOS AirPlay Receiver uses 5000

    // Mod-2 (XOR) long division. Returns the remainder (last gen.length()-1 bits).
    static String divide(String dividend, String gen) {
        char[] r = dividend.toCharArray();
        for (int i = 0; i <= r.length - gen.length(); i++) {
            if (r[i] == '1') {                            // leading bit 1 -> XOR with generator
                for (int j = 0; j < gen.length(); j++) {
                    r[i + j] = (r[i + j] == gen.charAt(j)) ? '0' : '1';
                }
            }                                             // leading bit 0 -> skip (XOR with 000..)
        }
        return new String(r).substring(r.length - (gen.length() - 1));
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter data bits: ");
        String data = sc.next();
        System.out.print("Enter generator (divisor): ");
        String gen = sc.next();

        // 1) Append (n-1) zeros, divide, append remainder
        String padded = data;
        for (int i = 1; i < gen.length(); i++) padded += "0";   // append (n-1) zeros
        String crc = divide(padded, gen);
        String codeword = data + crc;
        System.out.println("Data + zeros : " + padded);
        System.out.println("CRC remainder: " + crc);
        System.out.println("Codeword     : " + codeword);

        // 2) Simulate a channel error
        System.out.print("Enter bit position to flip (1 = leftmost, 0 = no error): ");
        int e = sc.nextInt();
        char[] c = codeword.toCharArray();
        if (e >= 1 && e <= c.length) c[e - 1] = (c[e - 1] == '0') ? '1' : '0';
        String sent = new String(c);

        // 3) Send generator + codeword over TCP, then wait for ACK / NAK
        Socket socket = new Socket(RECEIVER_IP, PORT);
        DataInputStream din = new DataInputStream(socket.getInputStream());
        DataOutputStream dout = new DataOutputStream(socket.getOutputStream());
        dout.writeUTF(gen);
        dout.writeUTF(sent);
        System.out.println("Sent         : " + sent);

        String reply = din.readUTF();
        System.out.println("Receiver says: " + reply);
        if (reply.equals("NAK")) {                        // "correction" = retransmit the good copy
            dout.writeUTF(codeword);
            System.out.println("Resent       : " + codeword);
            System.out.println("Receiver says: " + din.readUTF());
        }
        socket.close();
    }
}
