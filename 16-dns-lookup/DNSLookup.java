import java.net.*;
import java.util.Scanner;

public class DNSLookup {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println();
            System.out.println("--- DNS LOOKUP MENU ---");
            System.out.println("1. Host name -> IP address");
            System.out.println("2. IP address -> Host name");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();

            try {

                // 1. Forward lookup (A / AAAA records)

                if (choice.equals("1")) {

                    System.out.print("Enter host name: ");
                    String host = sc.nextLine().trim();

                    // one name can have many IPs, so get all of them
                    InetAddress[] all = InetAddress.getAllByName(host);

                    for (InetAddress a : all) {
                        System.out.println(host + " -> " + a.getHostAddress());
                    }
                }

                // 2. Reverse lookup (PTR record)

                else if (choice.equals("2")) {

                    System.out.print("Enter IP address: ");
                    String ip = sc.nextLine().trim();

                    // with an IP literal, getByName does NOT query DNS
                    InetAddress a = InetAddress.getByName(ip);

                    // this line does the reverse (PTR) query
                    String name = a.getCanonicalHostName();

                    if (name.equals(ip)) {
                        System.out.println("No PTR record found for " + ip);
                    }
                    else {
                        System.out.println(ip + " -> " + name);
                    }
                }

                // 3. Exit

                else if (choice.equals("3")) {
                    System.out.println("Bye.");
                    break;
                }

                else {
                    System.out.println("Invalid choice.");
                }
            }
            catch (UnknownHostException e) {
                System.out.println("Could not resolve: " + e.getMessage());
            }
        }

        sc.close();
    }
}
