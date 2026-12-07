# 00 - Socket basics: learn once, reuse everywhere

**Contents**
1. How to use this (run both skeletons once)
2. The story: what a socket actually is
3. Berkeley socket primitives and their Java equivalents
4. The flow diagrams
5. TCP skeleton
6. UDP skeleton
7. Every socket experiment = skeleton + a small middle part
8. TCP vs UDP
9. Ports in one paragraph
10. Running across two laptops
11. Wireshark in 30 seconds
12. Common viva questions on sockets

Experiments 03, 04, 05, 06, 07, 10, 11, 12, 13, 18 and 19 are all the **same two skeletons**
(one TCP, one UDP) with a different "middle part". If you can write the skeleton from memory in
2 minutes, every one of those experiments becomes "skeleton + 10 to 30 lines of logic".

---

## 1. How to use this

This is not an experiment, so there is nothing to submit. Run the two skeletons once so you know what "working" looks like in the terminal and in Wireshark. Every socket experiment behaves the same way.

Files needed: the TCP `Server.java` + `Client.java` (section 5) and the UDP `Server.java` + `Client.java` (section 6).
Tools: Java, two terminal windows, Wireshark. Commands are the same on Mac and Windows (Command Prompt) unless noted.

### Which experiment uses which skeleton

| Skeleton | Experiments (port) | Server file / Client file |
|---|---|---|
| TCP | 03 Hamming (5050), 04 CRC (5050), 05 Stop-and-Wait (5001), 06 Go-Back-N (5002), 07 Selective Repeat (5003) | `Receiver.java` / `Sender.java` |
| TCP | 10 Hello + file (5010), 11 Calculator (5011), 12 Audio/Video (5012), 18 TCP chat (5018) | `Server.java` / `Client.java` |
| UDP | 13 UDP file (5013), 19 UDP chat (5019) | `Server.java` / `Client.java` |

In every case: **start the server (Receiver) first**, then the client (Sender).

### Step 1: Make two folders

Both skeletons use the class names `Server` and `Client`, so keep them in separate folders.
```
mkdir tcp
mkdir udp
```

### Step 2: Create the files

- In `tcp`: save the TCP code from section 5 as **`Server.java`** and **`Client.java`**.
- In `udp`: save the UDP code from section 6 as **`Server.java`** and **`Client.java`**.

### Step 3: Start Wireshark on loopback

1. Open **Wireshark**.
2. **Mac:** double-click **Loopback: lo0**. **Windows:** double-click **Adapter for loopback traffic capture** (or "Npcap Loopback Adapter").
3. Filter: `tcp.port == 5010 || udp.port == 5013` and press **Enter**. This shows both runs.

### Step 4: Run the TCP skeleton

```
cd tcp
javac Server.java Client.java
```
**Terminal 1:** `java Server`
```
Waiting on port 5010...
```
**Terminal 2:** `java Client`
```
Server: Got it: Hello
```
Terminal 1 then prints `Client: Hello` and both programs end. **📸 Screenshot.**

### Step 5: Run the UDP skeleton

```
cd ../udp            (Windows: cd ..\udp)
javac Server.java Client.java
```
**Terminal 1:** `java Server` (it prints nothing yet; it is waiting in `receive()`)
**Terminal 2:** `java Client`
```
Server: Got it: Hello
```
Terminal 1 prints `Client: Hello`. **📸 Screenshot.**

### Step 6: Compare the two in Wireshark

Stop the capture. You should see:

```
TCP run (port 5010)                              UDP run (port 5013)
SYN                  -> handshake                UDP  Len=5    "Hello"           -> client to server
SYN, ACK                                         UDP  Len=13   "Got it: Hello"   -> server to client
ACK
PSH, ACK  Len=7   "..Hello"                      Nothing else: no handshake,
ACK                                              no ACKs, no FIN.
PSH, ACK  Len=15  "..Got it: Hello"
ACK
FIN, ACK ... ACK  -> teardown
```

- In TCP, click the `Len=7` packet: the bottom pane shows `..Hello`. The two dots are `00 05`, the length that `writeUTF` adds.
- In UDP, click the first packet: the payload is just `Hello` (no length prefix, we sent raw bytes). The UDP header is only 8 bytes: source port, destination port, length, checksum.
- **📸 Screenshot** both. This picture is the whole "TCP vs UDP" answer: connection, ACKs and teardown vs just datagrams.

### What to say if asked

> "TCP is connection-oriented: `new Socket(ip, port)` triggers the 3-way handshake, `accept()` returns once it is done, data goes in PSH,ACK segments, and `close()` sends FIN. UDP is connectionless: `DatagramSocket.send()` just sends one datagram to an address, there is no handshake, no ACK and no teardown. In Java, `new ServerSocket(port)` does socket, bind and listen in one line."

### If something goes wrong

| Problem | Fix |
|---|---|
| `Connection refused` (TCP) | Server isn't running. Start `java Server` first. |
| UDP client hangs forever | Server wasn't running, so the datagram was silently lost (UDP gives no error). Ctrl+C, start the server, run the client again. |
| `Address already in use` / `BindException` | Old server still running. Mac: `lsof -i :5010` then `kill <pid>`. Windows: `netstat -ano \| findstr 5010` then `taskkill /PID <pid> /F`. Or change the port in both files. |
| `Could not find or load main class` | Compile first, run from inside the folder, type `java Server` (not `java Server.java`). |
| Wrong program runs (TCP instead of UDP) | Both sets of files have the same names. Keep TCP and UDP in separate folders. |
| Garbage after the text in UDP | Use `new String(p.getData(), 0, p.getLength())`. |
| TCP program hangs | Both sides are reading at the same time. Every `writeUTF` on one side needs a matching `readUTF` on the other, in the same order. |
| Wireshark shows nothing | Must capture on loopback for `127.0.0.1`. On Windows, Npcap must be installed with loopback support. On Mac, enable ChmodBPF. |

Two laptops: see section 10. Capture on **Wi-Fi** instead of loopback; on Windows find the IP with `ipconfig`, on Mac with `ifconfig en0`.

---

## 2. The story: what a socket actually is

Think of two programs as two people in two different buildings who want to talk.

- The **IP address** is the building's street address (which machine).
- The **port** is the flat number inside the building (which program on that machine).
- A **socket** is the telephone that a program holds. It is the program's end of the conversation.

With **TCP** it is a phone call. The server first plugs its phone into a fixed number and waits
(bind + listen). The client dials (connect). The server picks up (accept). Now there is a private
line, and whatever one side says arrives at the other side complete and in order. At the end both
hang up (close).

With **UDP** it is posting letters. There is no call and no "hello, are you there?". You write the
receiver's address on each envelope (each datagram) and drop it in the post box. Letters can get
lost or arrive in a different order and nobody tells you.

```
TCP (phone call)                         UDP (letters)

 Client                Server             Client                Server
   |                     |                  |                     |
   |----- SYN ---------->|  "can we talk?"  |--- datagram 1 ----->|
   |<---- SYN, ACK ------|  "yes"           |--- datagram 2 ----->|
   |----- ACK ---------->|  "ok, talking"   |--- datagram 3 --X   |  (lost, nobody knows)
   |===== data ========> |                  |                     |
   |<==== data ========= |                  |   no handshake,     |
   |----- FIN ---------->|  "bye"           |   no ACKs,          |
   |<---- FIN, ACK ------|                  |   no teardown       |
```

---

## 3. Berkeley socket primitives and their Java equivalents

"Berkeley sockets" is just the name of the original C socket API from BSD Unix (1983). Every
language copied it. The exam question says "Berkeley socket primitives", so the examiner wants you
to name these calls and point to where they happen in your Java code.

| Primitive | Meaning | Java TCP | Java UDP |
|---|---|---|---|
| `socket()` | create an endpoint | `new ServerSocket(port)` / `new Socket(ip, port)` | `new DatagramSocket()` |
| `bind()` | attach the socket to a local port | inside `new ServerSocket(5010)` | inside `new DatagramSocket(5013)` |
| `listen()` | mark it as passive, ready for connections, with a waiting queue | inside `new ServerSocket(5010)` | not used (no connections) |
| `accept()` | block until a client connects, return a NEW socket for it | `ss.accept()` | not used |
| `connect()` | client actively opens a connection (TCP handshake happens here) | inside `new Socket("127.0.0.1", 5010)` | not needed |
| `send()` / `write()` | send bytes on a connected socket | `dout.writeUTF(...)`, `dout.write(buf,0,n)` | - |
| `recv()` / `read()` | receive bytes | `din.readUTF()`, `din.read(buf)` | - |
| `sendto()` | send one datagram to a given address | - | `ds.send(new DatagramPacket(b, len, ip, port))` |
| `recvfrom()` | receive one datagram and learn who sent it | - | `ds.receive(p)` then `p.getAddress()`, `p.getPort()` |
| `close()` | release the socket (TCP sends FIN) | `s.close()`, `ss.close()` | `ds.close()` |

Key point for viva: in Java, **one constructor does several primitives**.
`new ServerSocket(5010)` = socket() + bind() + listen().
`new Socket(ip, 5010)` = socket() + connect().

---

## 4. The flow diagrams (draw these in the viva)

### TCP

```
        SERVER                                   CLIENT
   socket()                                  socket()
      |                                         |
   bind(5010)                                   |
      |                                         |
   listen()                                     |
      |                                         |
   accept()  <------ 3-way handshake ------  connect(serverIP, 5010)
   (blocks until a client arrives)              |
      |                                         |
   recv()   <------------ data -------------  send()
      |                                         |
   send()   ------------- data ------------>  recv()
      |                                         |
   close()  <-------- FIN / ACK ----------->  close()
```

### UDP

```
        SERVER                                   CLIENT
   socket()                                  socket()
      |                                         |
   bind(5013)                                   |   (OS picks a random port)
      |                                         |
   recvfrom()  <--------- datagram --------  sendto(serverIP, 5013)
   (now we know the client's IP + port)         |
      |                                         |
   sendto(clientIP, clientPort) -- datagram -> recvfrom()
      |                                         |
   close()                                   close()
```

---

## 5. TCP skeleton (memorise this)

Server.java

```java
import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5010);      // socket + bind + listen
        System.out.println("Waiting on port 5010...");
        Socket s = ss.accept();                        // accept
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        String msg = din.readUTF();                    // recv     <-- MIDDLE PART
        System.out.println("Client: " + msg);
        dout.writeUTF("Got it: " + msg);               // send
        dout.flush();

        s.close(); ss.close();                         // close
    }
}
```

Client.java

```java
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("127.0.0.1", 5010);      // socket + connect
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        dout.writeUTF("Hello");                        // send     <-- MIDDLE PART
        dout.flush();
        System.out.println("Server: " + din.readUTF()); // recv

        s.close();                                     // close
    }
}
```

Memory trick: **"SS-A-DD"** on the server: `ServerSocket`, `accept`, `DataInputStream`,
`DataOutputStream`. The client is the same without `ServerSocket` and `accept`.

The rule that makes TCP programs work: **every `writeXxx` on one side must be matched by the
same `readXxx` on the other side, in the same order.** writeUTF ↔ readUTF, writeLong ↔ readLong.

## 6. UDP skeleton (memorise this)

Server.java

```java
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        DatagramSocket ds = new DatagramSocket(5013);  // socket + bind
        byte[] buf = new byte[1024];
        DatagramPacket p = new DatagramPacket(buf, buf.length);
        ds.receive(p);                                 // recvfrom
        String msg = new String(p.getData(), 0, p.getLength());
        System.out.println("Client: " + msg);

        byte[] r = ("Got it: " + msg).getBytes();      // sendto (reply to whoever sent)
        ds.send(new DatagramPacket(r, r.length, p.getAddress(), p.getPort()));
        ds.close();
    }
}
```

Client.java

```java
import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        DatagramSocket ds = new DatagramSocket();      // socket (random local port)
        InetAddress ip = InetAddress.getByName("127.0.0.1");
        byte[] b = "Hello".getBytes();
        ds.send(new DatagramPacket(b, b.length, ip, 5013));   // sendto

        DatagramPacket p = new DatagramPacket(new byte[1024], 1024);
        ds.receive(p);                                 // recvfrom
        System.out.println("Server: " + new String(p.getData(), 0, p.getLength()));
        ds.close();
    }
}
```

Memory trick: in UDP **everything is a `DatagramPacket`**. To send: packet with (bytes, length,
ip, port). To receive: packet with (empty buffer, size). Always use `p.getLength()` when turning
the received bytes into a String, otherwise you get garbage from the rest of the buffer.

---

## 7. Every socket experiment = skeleton + a small middle part

```
+----------------------------------------------------------+
|  SKELETON (same every time)                              |
|    server: ServerSocket -> accept -> din/dout            |
|    client: Socket(ip, port) -> din/dout                  |
+----------------------------------------------------------+
|  MIDDLE PART (this is the only thing that changes)       |
+----------------------------------------------------------+
|  close()                                                 |
+----------------------------------------------------------+
```

| Exp | Transport | Middle part (what the sender does / what the receiver does) |
|---|---|---|
| 03 Hamming | TCP | sender: encode data bits into a Hamming codeword, writeUTF it. receiver: readUTF, compute parity checks, find and fix the error bit |
| 04 CRC | TCP | sender: append CRC remainder (mod-2 division), send. receiver: divide again, remainder 0 means no error |
| 05 Stop-and-Wait (one bit ARQ) | TCP | sender: send frame 0/1, wait for ACK, resend on loss. receiver: send ACK for each frame |
| 06 Go-Back-N | TCP | sender: send a window of N frames, on a lost ACK resend from that frame onwards. receiver: accept only in-order frames |
| 07 Selective Repeat | TCP | same window, but only the missing frame is resent; receiver buffers out-of-order frames |
| 10 Hello + file | TCP | writeUTF hello both ways, then writeUTF(name) + writeUTF(content) |
| 11 Calculator | TCP | loop: client writeUTF("10 + 5"), server splits, computes, writeUTF(result) |
| 12 Audio/Video | TCP | writeUTF(name), writeLong(size), then byte[4096] loop |
| 13 UDP file | UDP | send name packet, size packet, 1 KB chunk packets, "END" packet |
| 18 TCP chat | TCP | one extra Thread that keeps reading; main thread keeps writing |
| 19 UDP chat | UDP | same as 18 with DatagramPacket |

In 03 to 07 the files are called `Receiver.java` and `Sender.java`: the Receiver is the TCP
server (`ServerSocket` + `accept`, start it first) and the Sender is the TCP client
(`new Socket(ip, port)`). Same skeleton, different names.

In 03 to 07 the "network" part is honestly the least important. The examiner mostly wants the
coding/ARQ logic; the sockets are there so you can show real packets in Wireshark.

---

## 8. TCP vs UDP (the table every examiner asks for)

| | TCP | UDP |
|---|---|---|
| Connection | connection-oriented (3-way handshake) | connectionless |
| Reliability | ACKs + retransmission, nothing lost | no ACKs, packets may be lost |
| Order | delivered in order (sequence numbers) | may arrive out of order |
| Data unit | byte stream (no message boundaries) | datagrams (each send = one packet, boundaries kept) |
| Header size | 20 bytes minimum | 8 bytes (src port, dst port, length, checksum) |
| Flow / congestion control | yes (window) | no |
| Speed | slower, more overhead | faster, lightweight |
| Java classes | `ServerSocket`, `Socket` | `DatagramSocket`, `DatagramPacket` |
| Used by | HTTP/HTTPS, FTP, SMTP, SSH | DNS, DHCP, VoIP, video calls, online games |

## 9. Ports in one paragraph

A port is a 16-bit number (0 to 65535) that tells the OS which program should get the data.
0 to 1023 are well-known ports (HTTP 80, HTTPS 443, SSH 22, DNS 53) and need admin rights to bind.
1024 to 49151 are registered ports; we use 5010 to 5019 from this range so we never clash with
anything. The client's port is usually picked randomly by the OS (an ephemeral port, e.g. 54321).
A TCP connection is identified by the 4-tuple (client IP, client port, server IP, server port).

## 10. Running across two laptops (same for every experiment)

1. Both laptops on the same Wi-Fi (a mobile hotspot works best; college Wi-Fi often blocks
   laptop-to-laptop traffic, called "client isolation").
2. On the server laptop run `ifconfig en0 | grep "inet "` and note the IP, e.g. `192.168.1.7`.
3. In Client.java replace `"127.0.0.1"` with that IP. Recompile.
4. Start the server first. macOS may pop up "Do you want the application java to accept incoming
   network connections?" Click **Allow**.
5. Run the client. Test first with `ping 192.168.1.7` if it does not connect.

## 11. Wireshark in 30 seconds (same for every experiment)

- One laptop: capture on **Loopback: lo0**. Two laptops: capture on **Wi-Fi: en0**.
- Filter: `tcp.port == 5010` or `udp.port == 5013`.
- Right-click any packet > Follow > TCP Stream (or UDP Stream) to see the whole conversation as text.
- Fiddler only captures HTTP/HTTPS (it is a web proxy). Our programs speak raw TCP/UDP, so
  Fiddler sees nothing. That is why we use Wireshark.

---

## 12. Common viva questions on sockets

1. **What is a socket?** One endpoint of a two-way communication link, identified by IP address + port.
2. **What are Berkeley sockets?** The socket API from BSD Unix: socket, bind, listen, accept, connect, send, recv, sendto, recvfrom, close. All OSes and languages copy it.
3. **Difference between `ServerSocket` and `Socket`?** `ServerSocket` only waits for and accepts connections. `Socket` is the actual connection used to send and receive. `accept()` returns a new `Socket`.
4. **Why does the server need `bind` but the client usually doesn't?** Clients must know where to find the server, so the server needs a fixed port. The client's port can be anything, so the OS picks one.
5. **What does `accept()` do?** Blocks until a client finishes the 3-way handshake, then returns a new socket just for that client. The listening socket keeps listening.
6. **What does `listen()` do?** Converts the socket to passive mode and sets the backlog (queue of connections waiting to be accepted).
7. **Where is the 3-way handshake in my code?** It happens inside `new Socket(ip, port)` on the client and completes before `accept()` returns on the server.
8. **Why does UDP have no `listen`/`accept`?** There are no connections in UDP. Any datagram arriving at the bound port is simply handed to `receive()`.
9. **What happens if the client starts before the server?** TCP: `java.net.ConnectException: Connection refused` (the OS replies with RST). UDP: no error, the datagrams are silently lost.
10. **What is `flush()` for?** Forces any buffered bytes to be sent now instead of waiting.
11. **Why `DataInputStream`/`DataOutputStream`?** They send typed values (String with writeUTF, long with writeLong) so we don't have to convert to bytes ourselves. writeUTF puts a 2-byte length before the text, so the reader knows where the string ends.
12. **What is `127.0.0.1`?** The loopback address. Packets never leave the machine; they go through the virtual `lo0` interface.
13. **"Address already in use" error?** The old server is still running or the port is in TIME_WAIT. Kill the old process (`lsof -i :5010`, then `kill <pid>`) or change the port.
14. **TCP is a byte stream. What does that mean?** TCP doesn't keep message boundaries. Two writes may arrive as one read, or one write may arrive in pieces. That's why we send lengths (writeUTF, writeLong(size)).
15. **Is it peer-to-peer if one program is called Server?** Yes, in the sense that both machines are equal peers that both send and receive. "Server" only means "the one that waits first". Once connected, both sides use the same send/receive calls.
