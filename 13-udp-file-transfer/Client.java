import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        DatagramSocket ds = new DatagramSocket();          // any free port is fine for the client
        InetAddress ip = InetAddress.getByName("127.0.0.1");
        int port = 5013;
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Enter file path (or exit): ");
            String path = sc.nextLine();
            if (path.equals("exit")) {
                byte[] b = "exit".getBytes();
                ds.send(new DatagramPacket(b, b.length, ip, port));
                break;
            }
            File f = new File(path);

            byte[] b = f.getName().getBytes();             // packet 1: name
            ds.send(new DatagramPacket(b, b.length, ip, port));
            b = String.valueOf(f.length()).getBytes();     // packet 2: size
            ds.send(new DatagramPacket(b, b.length, ip, port));

            FileInputStream fis = new FileInputStream(f);
            byte[] buf = new byte[1024];
            int n, count = 0;
            while ((n = fis.read(buf)) != -1) {            // packets 3..n: 1 KB chunks
                ds.send(new DatagramPacket(buf, n, ip, port));
                count++;
                Thread.sleep(1);                           // slow down so receiver keeps up
            }
            fis.close();

            b = "END".getBytes();                          // last packet: END marker
            ds.send(new DatagramPacket(b, b.length, ip, port));
            System.out.println("Sent " + f.getName() + " in " + count + " packets");
        }
        ds.close();
    }
}
