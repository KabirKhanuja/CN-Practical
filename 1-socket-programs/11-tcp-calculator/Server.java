import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5011);
        System.out.println("Calculator server waiting on port 5011...");
        Socket s = ss.accept();
        System.out.println("Client connected: " + s.getInetAddress());

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        while (true) {
            String msg = din.readUTF();                    // e.g. "10 + 5" or "sin 30"
            if (msg.equals("exit")) break;
            System.out.println("Client asked: " + msg);

            String[] p = msg.split(" ");
            String reply;
            try {
                double ans;
                if (p.length == 3) {                       // arithmetic: a op b
                    double a = Double.parseDouble(p[0]);
                    double b = Double.parseDouble(p[2]);
                    if (p[1].equals("+")) ans = a + b;
                    else if (p[1].equals("-")) ans = a - b;
                    else if (p[1].equals("*")) ans = a * b;
                    else if (p[1].equals("/")) ans = a / b;
                    else throw new Exception();
                } else {                                   // trigonometry: fn angle
                    double r = Math.toRadians(Double.parseDouble(p[1]));
                    if (p[0].equals("sin")) ans = Math.sin(r);
                    else if (p[0].equals("cos")) ans = Math.cos(r);
                    else if (p[0].equals("tan")) ans = Math.tan(r);
                    else throw new Exception();
                }
                reply = "Result = " + String.format("%.4f", ans);
            } catch (Exception e) {
                reply = "Invalid input. Use: 10 + 5  or  sin 30";
            }
            dout.writeUTF(reply);
            dout.flush();
        }
        System.out.println("Client said exit. Closing.");
        s.close();
        ss.close();
    }
}
