import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        DatagramSocket ds = new DatagramSocket(5013);      // socket + bind (no listen/accept in UDP)
        System.out.println("UDP server waiting on port 5013...");
        byte[] buf = new byte[1024];

        while (true) {
            DatagramPacket p = new DatagramPacket(buf, buf.length);
            ds.receive(p);                                 // packet 1: file name
            String name = new String(p.getData(), 0, p.getLength());
            if (name.equals("exit")) break;

            p = new DatagramPacket(buf, buf.length);
            ds.receive(p);                                 // packet 2: file size
            long size = Long.parseLong(new String(p.getData(), 0, p.getLength()));

            FileOutputStream fos = new FileOutputStream("received_" + name);
            long got = 0;
            while (true) {                                 // packets 3..n: data, until "END"
                p = new DatagramPacket(buf, buf.length);
                ds.receive(p);
                String text = new String(p.getData(), 0, p.getLength());
                if (text.equals("END")) break;
                fos.write(p.getData(), 0, p.getLength());
                got += p.getLength();
            }
            fos.close();
            System.out.println("Received " + name + ": " + got + " of " + size + " bytes"
                    + (got == size ? " (complete)" : " (SOME PACKETS LOST)"));
        }
        ds.close();
    }
}
