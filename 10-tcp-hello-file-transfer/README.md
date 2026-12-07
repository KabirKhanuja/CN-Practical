# Experiment 10: TCP Say Hello to each other + File transfer

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions for this practical
4. The idea in plain English
5. Theory you need
6. Solution (the code)
7. How to run (real test output)
8. Wireshark demo in detail
9. Viva questions

---

## 1. Aim

Write a program using TCP Berkeley socket primitives for wired/wireless network for the following.
Demonstrate the packets captured traces using Wireshark/Fiddler for traffic analysis tool in peer
to peer mode.
- Say Hello to each other
- File transfer

---

## 2. How to perform the practical

| Files needed | Tools |
|---|---|
| `Server.java` and `Client.java` from this folder (port **5010**), plus a small text file `test.txt` | Java 11 or newer (JDK), two terminal windows, Wireshark |

The lab PC might be Windows. Everything below works the same there; differences are noted.

### Sample inputs

| When | Where | Type this |
|---|---|---|
| Before running | Terminal 2 | `echo Hello from Kabir > test.txt` (makes the test file, same on Mac and Windows) |
| At `Enter file path:` | Terminal 2 (client) | `test.txt` |

The hello messages ("Hello from Client!" / "Hello from Server!") are sent automatically. You type only the file name.

### Step 1: Make a folder

Same on Mac and Windows (Command Prompt):
```
mkdir tcpfile
cd tcpfile
```
Use a new folder for each experiment, because every experiment has its own `Server.java` and `Client.java`.

### Step 2: Create `Server.java` and `Client.java`

1. Open any editor (VS Code, Notepad, or `nano Server.java` on Mac).
2. Copy the code from this folder's `Server.java` and save it as **`Server.java`**. Do the same for **`Client.java`**.
3. The file name must match the class name (`public class Server`, `public class Client`). In Notepad, choose "All files" when saving, or it becomes `Server.java.txt`.

### Step 3: Make the test file

Run this inside the same folder:
```
echo Hello from Kabir > test.txt
```
Check it: Mac `cat test.txt`, Windows `type test.txt`. It prints `Hello from Kabir`.

### Step 4: Compile both

```
javac Server.java Client.java
```
No output means success. You now have `Server.class` and `Client.class`.

### Step 5: Open Wireshark and start capturing (BEFORE running the programs)

1. Open **Wireshark**.
2. Double-click the loopback interface (both programs talk to `127.0.0.1`, which only goes through loopback):
   - **Mac:** **Loopback: lo0**
   - **Windows:** **Adapter for loopback traffic capture** (or "Npcap Loopback Adapter")
3. In the filter bar type `tcp.port == 5010` and press **Enter**.

### Step 6: Start the server (Terminal 1)

```
java Server
```
It prints `Server waiting on port 5010...` and waits.

### Step 7: Start the client (Terminal 2, same folder)

```
java Client
```
The hello exchange happens by itself. At `Enter file path:` type `test.txt` and press Enter.

**Terminal 2 (client) shows:**
```
Connected to server
Server says: Hello from Server!
Enter file path: test.txt
Server says: File test.txt received
```

**Terminal 1 (server) shows:**
```
Server waiting on port 5010...
Client connected: /127.0.0.1
Client says: Hello from Client!
Saved file as received_test.txt
```
**📸 Screenshot both terminals.** Both programs end after one file. To run again, start `java Server` first again.

### Step 8: Prove the file arrived correctly

The server saved the copy as `received_test.txt` in the same folder.

**Mac:**
```
cat received_test.txt
shasum test.txt received_test.txt
```
Both hash lines must be the same.

**Windows:**
```
type received_test.txt
fc /b test.txt received_test.txt
```
It must say `FC: no differences encountered`. (Or run `certutil -hashfile test.txt SHA256` and `certutil -hashfile received_test.txt SHA256` and compare.)

**📸 Screenshot this.**

### Wireshark: what to show

1. Click the red **Stop** square. With filter `tcp.port == 5010` you'll see about 15 packets:
   ```
   SYN / SYN,ACK / ACK                          3-way handshake
   PSH,ACK  client -> 5010   Len=20              "Hello from Client!"   (2 + 18)
   ACK      5010 -> client
   PSH,ACK  5010 -> client   Len=20              "Hello from Server!"
   ACK      client -> 5010
   PSH,ACK  client -> 5010   Len=10              file name "test.txt"   (2 + 8)
   PSH,ACK  client -> 5010   Len=19              file content "Hello from Kabir" + newline (2 + 17)
   PSH,ACK  5010 -> client   Len=24              "File test.txt received"
   FIN,ACK ... FIN,ACK ... ACK                  connection closed
   ```
   The client port (e.g. 51234) is random. The name and content may come in one combined packet (Len=29), and on Windows the content is 2 bytes longer (`echo` adds a space and `\r\n`). Extra "TCP Window Update" ACKs are normal.
2. Click the first **PSH,ACK** packet. In the bottom pane you see `00 12` then the text `Hello from Client!`. `00 12` is the 2-byte length (18) that `writeUTF` puts before the string. **📸 Screenshot.**
3. Click the packet with the file content. The text `Hello from Kabir` is visible in the bottom pane. For a text file the "magic bytes" are just the text itself. This proves the file travels as plain, unencrypted bytes. **📸 Screenshot.**
4. Right-click any packet → **Follow → TCP Stream**. The whole conversation shows as text: client side in one colour, server side in another, including the file content. **📸 Screenshot.**
5. Optional: expand **Transmission Control Protocol** in the middle pane to show source/destination port, Seq, Ack, flags.

### What to say to the examiner

> "The server opens port 5010 with ServerSocket and waits in accept(). The client connects with new Socket, which does the 3-way handshake you can see as SYN, SYN-ACK, ACK. First both sides exchange hello messages with writeUTF and readUTF. Then the client reads test.txt, sends the file name and then the content, and the server saves it as received_test.txt. The hashes are identical, so the copy is perfect. In Wireshark each message is a PSH,ACK packet; the 2 extra bytes in front are writeUTF's length, and the file content is readable in plain text because nothing is encrypted. At the end both sides send FIN to close."

### If something goes wrong

| Problem | Fix |
|---|---|
| `Connection refused` | Server isn't running. Start `java Server` first. |
| `Address already in use` / `BindException` | An old server is still running. Close it (Ctrl+C), or change `5010` in **both** files, recompile, and change the Wireshark filter. |
| `Could not find or load main class` | Run `javac` first, from inside the folder. Type `java Client`, not `java Client.java`. |
| `NoSuchFileException: test.txt` | The file isn't in the folder you ran `java Client` from, or the name is wrong. Check with `ls` (Mac) / `dir` (Windows). Notepad may have saved it as `test.txt.txt`. |
| `cannot find symbol ... readString` | Java is older than 11. Check `java -version`. |
| Both programs hang | Read/write order doesn't match (both sides reading first), or a missing `flush()`. Use the given code as is. |
| Wireshark shows nothing | Wrong interface (must be loopback), filter typo, or capture started after the programs ran. |
| Wireshark "no permission" (Mac) | Install/enable ChmodBPF (it comes with Wireshark), then reopen Wireshark. |

### Two laptops (only if the examiner asks for real peer-to-peer)

1. On the server laptop find its IP: `ifconfig en0` (Mac) or `ipconfig` (Windows). Note the IPv4 address, e.g. `192.168.1.23`.
2. In `Client.java` change `"127.0.0.1"` to that IP. Compile again.
3. Start the server first. Allow Java if a firewall popup appears.
4. In Wireshark capture on **Wi-Fi** (not loopback). Same filter.

---

## 3. Important points / likely questions for this practical

- **Which side starts first?** The server, because it must be waiting in `accept()` before the client connects.
- **Where is the 3-way handshake in the code?** Inside `new Socket("127.0.0.1", 5010)` on the client. `accept()` returns after it finishes.
- **Why is the hello packet Len=20 for an 18-character message?** `writeUTF` adds a 2-byte length in front, so the receiver knows where the string ends.
- **Why send the file name first?** TCP only carries bytes. The server needs the name to create the file.
- **Why save it as `received_test.txt`?** So on one laptop the copy doesn't overwrite the original.
- **How do you prove the file is correct?** Same hash (`shasum` / `certutil`) or `fc /b` says no differences.
- **Can you see the file in Wireshark?** Yes. The data is not encrypted, so the text is visible in the packet and in Follow TCP Stream.
- **Why TCP for file transfer?** TCP guarantees no loss, no duplicates and the right order, using sequence numbers, ACKs and retransmission.
- **Limit of this program?** One `writeUTF` can carry at most 65535 bytes, so it's for small text files. Big or binary files use a byte buffer (experiment 12).
- **Why Wireshark and not Fiddler?** Fiddler only sees HTTP/HTTPS. Our program uses raw TCP on port 5010.

---

## 4. The idea in plain English

Files: `Server.java`, `Client.java` (port **5010**). Read `../00-socket-basics/README.md` first;
this experiment is that skeleton plus about 10 lines.

Two laptops, A (server) and B (client), are on the same Wi-Fi.

Laptop A starts the server. It grabs port 5010 and sits there waiting, like a shopkeeper who has
opened the shutter but has no customer yet. Laptop B runs the client, which "dials" A's IP address
on port 5010. Under the hood TCP does its three-way handshake (SYN, SYN-ACK, ACK) and now there is
a reliable pipe between the two programs.

Through that pipe the conversation goes like this:

```
   Client (B)                                         Server (A)
       |                                                  |
       |-------- connect to 127.0.0.1:5010 -------------->|  accept() returns
       |                                                  |
       |-------- "Hello from Client!" ------------------->|  prints it
       |<------- "Hello from Server!" --------------------|  (hello done both ways)
       |                                                  |
   user types "notes.txt"                                 |
   reads the file into a String                           |
       |-------- "notes.txt"            (file name) ----->|
       |-------- "Hello Kabir,\n..."    (file content) -->|  writes received_notes.txt
       |<------- "File notes.txt received" ---------------|
       |                                                  |
       |-------- FIN (close) ---------------------------->|  close
```

Why send the name separately? The server needs to know what to call the file it creates. We send
two separate `writeUTF` calls, and the server does two `readUTF` calls in the same order. The
server saves it as `received_notes.txt` so it never overwrites the original if you test on one
laptop.

## 5. Theory you need

**Berkeley primitives used here** (full table in 00-socket-basics):

| Primitive | Where in our code |
|---|---|
| socket + bind + listen | `new ServerSocket(5010)` (server) |
| accept | `ss.accept()` (server) |
| socket + connect | `new Socket("127.0.0.1", 5010)` (client) |
| send | `dout.writeUTF(...)` |
| recv | `din.readUTF()` |
| close | `s.close()` |

**Why TCP for this?** The file must arrive complete and in the right order. TCP guarantees that
with sequence numbers, ACKs and retransmission. If a segment is lost on Wi-Fi, TCP resends it and
our program never even notices.

**writeUTF format.** `writeUTF("Hello from Client!")` sends 2 bytes of length (`00 12` = 18)
followed by the 18 characters. `readUTF()` reads the 2 length bytes, then exactly that many bytes.
This is how the receiver knows where one string ends and the next starts, which matters because
TCP is a byte stream with no message boundaries. Limit: one writeUTF can carry at most 65535
bytes, which is fine for a text file. For big or binary files (audio, video) see experiment 12.

**Ports.** Server port is fixed (5010) so the client knows where to connect. The client gets a
random ephemeral port from the OS (you will see something like 51234 in Wireshark).

## 6. Solution

### Server.java

```java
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
        Files.writeString(Path.of("received_" + name), content);
        System.out.println("Saved file as received_" + name);
        dout.writeUTF("File " + name + " received");
        dout.flush();

        s.close();                                         // close
        ss.close();
    }
}
```

### Client.java

```java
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
        String content = Files.readString(Path.of(path));
        dout.writeUTF(new File(path).getName());
        dout.writeUTF(content);
        dout.flush();
        System.out.println("Server says: " + din.readUTF());

        s.close();
    }
}
```

### Walkthrough, block by block

1. **Imports.** `java.net` for sockets, `java.io` for the data streams, `java.nio.file` for the
   one-line file read/write (`Files.readString` / `Files.writeString`, Java 11+).
2. **Opening the connection.** Server: `new ServerSocket(5010)` then `accept()`, which blocks
   until the client connects. Client: `new Socket("127.0.0.1", 5010)`; the TCP handshake happens
   inside this line.
3. **Wrapping the streams.** A socket gives raw byte streams. Wrapping them in
   `DataInputStream`/`DataOutputStream` gives us `readUTF`/`writeUTF` for strings.
4. **Hello part.** Client writes first, server reads first. Then the server writes and the client
   reads. If both sides tried to read first, both would wait forever (deadlock), so the order is
   important.
5. **File part.** Client reads the whole file into a String, sends the file name (`getName()`
   strips the folder part of the path), then the content. Server reads name, reads content,
   writes `received_<name>` in the folder where the server was started, and sends a confirmation.
6. **Close.** `s.close()` sends a TCP FIN. The server also closes its listening socket.

`throws Exception` on main keeps the code short: any error (file not found, connection refused)
just prints a stack trace and stops, which is fine for a lab.

## 7. How to run

Terminal 1 (server first):

```
cd 10-tcp-hello-file-transfer
javac Server.java Client.java
java Server
```

Terminal 2 (same folder, with a `notes.txt` present):

```
java Client
```

Real output from a test run (the typed file path is not echoed because input was piped during
testing; in a real terminal you see `Enter file path: notes.txt`):

Server terminal:
```
Server waiting on port 5010...
Client connected: /127.0.0.1
Client says: Hello from Client!
Saved file as received_notes.txt
```

Client terminal:
```
Connected to server
Server says: Hello from Server!
Enter file path: Server says: File notes.txt received
```

Check the copy is identical:
```
$ cmp notes.txt received_notes.txt && echo IDENTICAL
IDENTICAL
```

Clean up after: `rm *.class received_*`

### Peer to peer across two laptops

1. Both on the same Wi-Fi or mobile hotspot.
2. Server laptop: `ifconfig en0 | grep "inet "` gives e.g. `inet 192.168.1.7`.
3. Client laptop: in Client.java change `"127.0.0.1"` to `"192.168.1.7"`, recompile.
4. Start `java Server` on the server laptop. If macOS asks "accept incoming network
   connections?", click Allow.
5. Run `java Client` on the other laptop. `Client connected:` on the server will now show the
   client laptop's IP.

## 8. Wireshark demo

1. Open Wireshark. Interface: **Loopback: lo0** (one laptop) or **Wi-Fi: en0** (two laptops).
2. Start capture, then run Server and Client.
3. Display filter: `tcp.port == 5010`
4. Stop capture. What to point at, in order:

```
No.  Src port -> Dst port   Flags       Len   What to say
1    51234 -> 5010          [SYN]       0     client asks to connect (handshake 1)
2    5010  -> 51234         [SYN, ACK]  0     server agrees (handshake 2)
3    51234 -> 5010          [ACK]       0     connection established (handshake 3)
4    51234 -> 5010          [PSH, ACK]  20    "Hello from Client!" (2 length bytes + 18 chars)
5    5010  -> 51234         [ACK]       0     server's TCP acknowledges it
6    5010  -> 51234         [PSH, ACK]  20    "Hello from Server!"
...  51234 -> 5010          [PSH, ACK]  ...   file name, then file content
...  5010  -> 51234         [PSH, ACK]  ...   "File notes.txt received"
...  [FIN, ACK] both ways, then final [ACK]   connection teardown
```

(Port 51234 is an example; yours will be a different random number.)

- Click a **PSH, ACK** packet, look at the bottom hex pane: you will see `00 12` then
  `48 65 6c 6c 6f ...` = "Hello...". Point out that the data is sent as **plain text**, anyone on
  the network can read it (no encryption).
- In the middle pane expand **Transmission Control Protocol**: show Source Port, Destination
  Port, Sequence number, Acknowledgment number, Flags, Window.
- Show that the ACK number of the reply = sequence number + payload length of what was received.
- Right-click any packet > **Follow > TCP Stream**: the whole conversation appears, client text in
  one colour, server text in another. The file content is visible here.
- On loopback there may be extra "TCP Window Update" packets; that's normal.

PSH flag means "push this data up to the application now, don't wait to buffer more".

**Why not Fiddler?** Fiddler is an HTTP/HTTPS proxy; it only sees web traffic that goes through it.
Our program speaks raw TCP on port 5010, not HTTP, so Fiddler shows nothing. Wireshark captures
every packet on the interface, so it is the right tool.

## 9. Viva questions

1. **What are TCP Berkeley socket primitives?** socket, bind, listen, accept, connect, send, recv, close. Here `new ServerSocket` = socket+bind+listen, `accept()`, `new Socket(ip,port)` = socket+connect, writeUTF/readUTF = send/recv, `close()`.
2. **Which side is the server here?** The one that binds to a fixed port and waits (`ServerSocket` + `accept`).
3. **Where does the 3-way handshake happen in the code?** In `new Socket("127.0.0.1", 5010)` on the client; `accept()` returns after it completes.
4. **Explain the 3-way handshake.** Client sends SYN with its initial sequence number, server replies SYN-ACK with its own sequence number and ACK = client seq + 1, client replies ACK. Both sides now agree on starting sequence numbers.
5. **How is the connection closed?** Each side sends FIN and the other ACKs it (4 segments, sometimes 3 when FIN and ACK are combined).
6. **What does the PSH flag mean?** Deliver this data to the application immediately.
7. **Why is the hello payload 20 bytes for an 18 character message?** writeUTF adds a 2-byte length prefix.
8. **Why send the file name first?** So the receiver knows what to name the file; TCP only carries bytes, not file names.
9. **What if the file is larger than 64 KB?** writeUTF fails (`UTFDataFormatException`). For large files send the size and the bytes in a loop with a byte buffer (experiment 12).
10. **What is 127.0.0.1?** Loopback: traffic stays inside the same machine via the lo0 interface.
11. **How do you run it on two machines?** Replace 127.0.0.1 with the server laptop's IP from `ifconfig en0`, same Wi-Fi, allow through the firewall.
12. **Why does the client not specify its own port?** The OS assigns a free ephemeral port automatically.
13. **Why TCP and not UDP for file transfer?** TCP guarantees no loss, no duplication and correct order; UDP doesn't.
14. **What is `flush()`?** Pushes buffered output onto the network immediately.
15. **Can you see the file contents in Wireshark?** Yes, in the hex pane or Follow TCP Stream, because the data is not encrypted.
16. **What is the role of `accept()` returning a new Socket?** The ServerSocket stays free to listen for more clients; the new Socket is used only for this client.
17. **Why is it called peer to peer if there is a server?** Both machines are equal peers that send and receive; "server" only means the side that waits first.
18. **Why Wireshark and not Fiddler?** Fiddler captures only HTTP/HTTPS; our traffic is raw TCP.
