import java.io.*;
import java.net.*;

public class Receiver {

    static final int PORT = 5050;

    // Same mod-2 division as the sender
    static String divide(String dividend, String gen) {
        char[] r = dividend.toCharArray();
        for (int i = 0; i <= r.length - gen.length(); i++) {
            if (r[i] == '1') {
                for (int j = 0; j < gen.length(); j++) {
                    r[i + j] = (r[i + j] == gen.charAt(j)) ? '0' : '1';
                }
            }
        }
        return new String(r).substring(r.length - (gen.length() - 1));
    }

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket socket = server.accept();
        DataInputStream din = new DataInputStream(socket.getInputStream());
        DataOutputStream dout = new DataOutputStream(socket.getOutputStream());

        String gen = din.readUTF();
        while (true) {
            String code = din.readUTF();
            String rem = divide(code, gen);
            System.out.println("Received " + code + "  remainder = " + rem);

            if (rem.contains("1")) {                       // non-zero remainder
                System.out.println("Error detected -> sending NAK (please resend)");
                dout.writeUTF("NAK");
            } else {
                String data = code.substring(0, code.length() - (gen.length() - 1));
                System.out.println("No error. Data = " + data + " -> sending ACK");
                dout.writeUTF("ACK");
                break;
            }
        }
        socket.close();
        server.close();
    }
}
