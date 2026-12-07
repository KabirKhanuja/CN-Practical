import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5012);
        System.out.println("Server waiting on port 5012...");
        Socket s = ss.accept();
        System.out.println("Client connected: " + s.getInetAddress());

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        while (true) {
            String name = din.readUTF();                   // 1. file name
            if (name.equals("exit")) break;
            long size = din.readLong();                    // 2. file size

            FileOutputStream fos = new FileOutputStream("received_" + name);
            byte[] buf = new byte[4096];
            long left = size;
            while (left > 0) {                             // 3. read exactly 'size' bytes
                int n = din.read(buf, 0, (int) Math.min(buf.length, left));
                fos.write(buf, 0, n);
                left -= n;
            }
            fos.close();

            System.out.println("Received " + name + " (" + size + " bytes) -> received_" + name);
            dout.writeUTF("OK, got " + size + " bytes");
            dout.flush();
        }
        s.close();
        ss.close();
    }
}
