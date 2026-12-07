import java.io.*;
import java.net.*;
import java.nio.file.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5010);          // socket + bind + listen
        System.out.println("Server waiting on port 5010...");
        Socket s = ss.accept();                            // accept (blocks)
        System.out.println("Client connected: " + s.getInetAddress());

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        // Part 1: say hello to each other
        System.out.println("Client says: " + din.readUTF());
        dout.writeUTF("Hello from Server!");
        dout.flush();

        // Part 2: receive a text file (name, then content)
        String name = din.readUTF();
        String content = din.readUTF();
        Files.write(Paths.get("received_" + name), content.getBytes());
        System.out.println("Saved file as received_" + name);
        dout.writeUTF("File " + name + " received");
        dout.flush();

        s.close();                                         // close
        ss.close();
    }
}
