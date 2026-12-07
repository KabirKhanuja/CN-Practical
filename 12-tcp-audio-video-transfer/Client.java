import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("127.0.0.1", 5012);
        System.out.println("Connected to server");

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Enter file path (or exit): ");
            String path = sc.nextLine();
            if (path.equals("exit")) {
                dout.writeUTF("exit");
                break;
            }
            File f = new File(path);
            dout.writeUTF(f.getName());                    // 1. file name
            dout.writeLong(f.length());                    // 2. file size

            FileInputStream fis = new FileInputStream(f);
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) {            // 3. the bytes, 4 KB at a time
                dout.write(buf, 0, n);
            }
            fis.close();
            dout.flush();

            System.out.println("Sent " + f.getName() + " (" + f.length() + " bytes)");
            System.out.println("Server: " + din.readUTF());
        }
        s.close();
    }
}
