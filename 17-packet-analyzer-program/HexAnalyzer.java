import java.util.Scanner;

public class HexAnalyzer {

    // read 1, 2 or 4 bytes as an unsigned number (network order = big-endian)
    static int u8(byte[] b, int i) {
        return b[i] & 0xFF;
    }

    static int u16(byte[] b, int i) {
        return (u8(b, i) << 8) | u8(b, i + 1);
    }

    static long u32(byte[] b, int i) {
        return ((long) u16(b, i) << 16) | u16(b, i + 2);
    }

    // 6 bytes -> aa:bb:cc:dd:ee:ff
    static String mac(byte[] b, int i) {
        String s = "";
        for (int k = 0; k < 6; k++) {
            s += String.format("%02x", u8(b, i + k));
            if (k < 5) s += ":";
        }
        return s;
    }

    // 4 bytes -> 192.168.0.1
    static String ip(byte[] b, int i) {
        return u8(b, i) + "." + u8(b, i + 1) + "." + u8(b, i + 2) + "." + u8(b, i + 3);
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        System.out.println("Paste the hex stream of one Ethernet frame:");
        String hex = sc.nextLine().replaceAll("[^0-9a-fA-F]", "");  // drop spaces/colons

        // hex text -> bytes (2 hex chars = 1 byte)
        byte[] b = new byte[hex.length() / 2];
        for (int i = 0; i < b.length; i++) {
            b[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }

        // 1. Ethernet header: 14 bytes
        System.out.println("\n--- Ethernet ---");
        System.out.println("Destination MAC : " + mac(b, 0));
        System.out.println("Source MAC      : " + mac(b, 6));
        int type = u16(b, 12);
        System.out.println("EtherType       : 0x" + String.format("%04x", type));

        if (type != 0x0800) {
            System.out.println("Not IPv4, stopping here.");
            return;
        }

        // 2. IPv4 header: starts at byte 14
        int p = 14;
        int ihl = (u8(b, p) & 0x0F) * 4;          // header length in bytes
        int proto = u8(b, p + 9);
        System.out.println("\n--- IPv4 ---");
        System.out.println("Version         : " + (u8(b, p) >> 4));
        System.out.println("Header length   : " + ihl + " bytes");
        System.out.println("Total length    : " + u16(b, p + 2));
        System.out.println("TTL             : " + u8(b, p + 8));
        System.out.println("Protocol        : " + proto + (proto == 6 ? " (TCP)" : proto == 17 ? " (UDP)" : ""));
        System.out.println("Source IP       : " + ip(b, p + 12));
        System.out.println("Destination IP  : " + ip(b, p + 16));

        // 3. Transport header: starts right after the IP header
        int t = p + ihl;

        if (proto == 6) {
            int flags = u8(b, t + 13);
            String f = "";
            if ((flags & 0x20) != 0) f += "URG ";
            if ((flags & 0x10) != 0) f += "ACK ";
            if ((flags & 0x08) != 0) f += "PSH ";
            if ((flags & 0x04) != 0) f += "RST ";
            if ((flags & 0x02) != 0) f += "SYN ";
            if ((flags & 0x01) != 0) f += "FIN ";

            System.out.println("\n--- TCP ---");
            System.out.println("Source port     : " + u16(b, t));
            System.out.println("Destination port: " + u16(b, t + 2));
            System.out.println("Sequence no.    : " + u32(b, t + 4));
            System.out.println("Ack no.         : " + u32(b, t + 8));
            System.out.println("Header length   : " + (u8(b, t + 12) >> 4) * 4 + " bytes");
            System.out.println("Flags           : " + f);
            System.out.println("Window size     : " + u16(b, t + 14));
        }
        else if (proto == 17) {
            System.out.println("\n--- UDP ---");
            System.out.println("Source port     : " + u16(b, t));
            System.out.println("Destination port: " + u16(b, t + 2));
            System.out.println("Length          : " + u16(b, t + 4));
            System.out.println("Checksum        : 0x" + String.format("%04x", u16(b, t + 6)));
        }
        else {
            System.out.println("Not TCP/UDP.");
        }

        sc.close();
    }
}
