import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class PacketAnalyzer {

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

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter pcap file name: ");
        String fileName = sc.nextLine().trim();

        byte[] b = Files.readAllBytes(Paths.get(fileName));
        ByteBuffer buf = ByteBuffer.wrap(b);

        // 1. pcap global header (24 bytes). The magic number tells the byte order.
        int magic = buf.getInt();
        if (magic == 0xd4c3b2a1) {
            buf.order(ByteOrder.LITTLE_ENDIAN);     // written by an Intel/ARM PC (usual case)
        }
        else if (magic != 0xa1b2c3d4) {
            System.out.println("Not a pcap file. Save it as 'Wireshark/tcpdump - pcap', not pcapng.");
            return;
        }

        int linkType = buf.getInt(20);
        if (linkType != 1) {
            System.out.println("Link type " + linkType + " is not Ethernet. Capture on Wi-Fi/Ethernet, not loopback.");
            return;
        }

        // 2. Packets: each one = 16-byte record header + the frame bytes
        int pos = 24;
        int count = 0;

        while (pos + 16 <= b.length) {

            int capLen = buf.getInt(pos + 8);       // bytes of this frame saved in file
            int p = pos + 16;                       // frame starts here
            count++;

            System.out.println("\n========== Packet " + count + " (" + capLen + " bytes) ==========");
            analyze(b, p);

            pos = p + capLen;                       // jump to next packet
        }

        System.out.println("\nTotal packets: " + count);
        sc.close();
    }

    static void analyze(byte[] b, int p) {

        // Ethernet header: 14 bytes
        int type = u16(b, p + 12);
        System.out.println("Ethernet : dst " + mac(b, p) + "  src " + mac(b, p + 6)
                + "  type 0x" + String.format("%04x", type));

        if (type != 0x0800) {
            System.out.println("Not IPv4, skipped.");
            return;
        }

        // IPv4 header: starts after the 14-byte Ethernet header
        int ipStart = p + 14;
        int ihl = (u8(b, ipStart) & 0x0F) * 4;
        int proto = u8(b, ipStart + 9);
        System.out.println("IPv4     : version " + (u8(b, ipStart) >> 4)
                + "  header " + ihl + " bytes"
                + "  total length " + u16(b, ipStart + 2)
                + "  TTL " + u8(b, ipStart + 8)
                + "  protocol " + proto);
        System.out.println("           " + ip(b, ipStart + 12) + " -> " + ip(b, ipStart + 16));

        // Transport header: starts after the IP header
        int t = ipStart + ihl;

        if (proto == 6) {
            int flags = u8(b, t + 13);
            String f = "";
            if ((flags & 0x20) != 0) f += "URG ";
            if ((flags & 0x10) != 0) f += "ACK ";
            if ((flags & 0x08) != 0) f += "PSH ";
            if ((flags & 0x04) != 0) f += "RST ";
            if ((flags & 0x02) != 0) f += "SYN ";
            if ((flags & 0x01) != 0) f += "FIN ";

            System.out.println("TCP      : port " + u16(b, t) + " -> " + u16(b, t + 2)
                    + "  seq " + u32(b, t + 4)
                    + "  ack " + u32(b, t + 8));
            System.out.println("           flags [" + f.trim() + "]  window " + u16(b, t + 14)
                    + "  header " + (u8(b, t + 12) >> 4) * 4 + " bytes");
        }
        else if (proto == 17) {
            System.out.println("UDP      : port " + u16(b, t) + " -> " + u16(b, t + 2)
                    + "  length " + u16(b, t + 4)
                    + "  checksum 0x" + String.format("%04x", u16(b, t + 6)));
        }
        else {
            System.out.println("Not TCP/UDP, skipped.");
        }
    }
}
