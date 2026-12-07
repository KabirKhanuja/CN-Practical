import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("127.0.0.1", 5010);          // socket + connect
        System.out.println("Connected to server");

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        Scanner sc = new Scanner(System.in);

        // Part 1: say hello to each other
        dout.writeUTF("Hello from Client!");
        dout.flush();
        System.out.println("Server says: " + din.readUTF());

        // Part 2: send a text file (name, then content)
        System.out.print("Enter file path: ");
        String path = sc.nextLine();
        String content = new String(Files.readAllBytes(Paths.get(path)));
        dout.writeUTF(new File(path).getName());
        dout.writeUTF(content);
        dout.flush();
        System.out.println("Server says: " + din.readUTF());

        s.close();
    }
}
