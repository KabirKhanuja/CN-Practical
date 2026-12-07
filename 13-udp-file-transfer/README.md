# Experiment 13: UDP File transfer (Script, Text, Audio, Video)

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

Write a program using UDP Berkeley Sockets for wired/wireless network to enable file transfer
(Script, Text, Audio and Video one file each) between two machines. Demonstrate the packets
captured traces using Wireshark/Fiddler for traffic analysis tool in peer to peer mode.

---

## 2. How to perform the practical

| Files needed | Tools |
|---|---|
| `Server.java` (receiver) and `Client.java` (sender) from this folder (port **5013**), plus 4 test files: a script, a text file, an audio file, a video file | Java (JDK), two terminal windows, Wireshark |

The lab PC might be Windows. Everything below works the same there; differences are noted.

### Sample inputs

| When | Where | Type this |
|---|---|---|
| Before running | Terminal 2 | make the 4 test files (Step 3) |
| 1st `Enter file path (or exit):` | Terminal 2 (client) | `hello.sh` (Mac) or `hello.bat` (Windows) |
| 2nd | Terminal 2 | `test.txt` |
| 3rd | Terminal 2 | `song.wav` |
| 4th | Terminal 2 | `clip.mp4` |
| 5th | Terminal 2 | `exit` |

### Step 1: Make a folder

Same on Mac and Windows (Command Prompt):
```
mkdir udpfile
cd udpfile
```

### Step 2: Create `Server.java` and `Client.java`

1. Open any editor (VS Code, Notepad, or `nano Server.java` on Mac).
2. Copy the code from this folder's `Server.java` and save it as **`Server.java`**. Same for **`Client.java`**.
3. The file name must match the class name. In Notepad choose "All files" when saving.

### Step 3: Make the 4 test files

**Script:**
- Mac: `echo 'echo Hello from script' > hello.sh`
- Windows: `echo echo Hello from script > hello.bat`

**Text** (same on both):
```
echo hello > test.txt
```

**Audio:**
- Mac:
  ```
  say -o voice.aiff "Hello from Kabir"
  afconvert -f WAVE -d LEI16 voice.aiff song.wav
  ```
- Windows: `copy C:\Windows\Media\tada.wav song.wav`

**Video:** copy any short video (a few MB) into the folder and rename it `clip.mp4` (phone video, Downloads, or a screen recording; a Mac recording is `.mov`, so call it `clip.mov`).

Check with `ls -l` (Mac) or `dir` (Windows). No spaces in the names.

### Step 4: Compile both

```
javac Server.java Client.java
```
No output means success.

### Step 5: Open Wireshark and start capturing (BEFORE running the programs)

1. Open **Wireshark**.
2. Double-click the loopback interface:
   - **Mac:** **Loopback: lo0**
   - **Windows:** **Adapter for loopback traffic capture** (or "Npcap Loopback Adapter")
3. Filter bar: `udp.port == 5013`, press **Enter**. (Note: **udp**, not tcp.)

### Step 6: Start the server FIRST (Terminal 1)

```
java Server
```
It prints `UDP server waiting on port 5013...`

With UDP, if the server isn't running the client gets **no error**; the packets just disappear. So always start the server first.

### Step 7: Start the client and send the 4 files (Terminal 2, same folder)

```
java Client
```
Type the 4 file names one by one, then `exit`.

**Terminal 2 (client) shows** (Mac run; sizes and counts depend on your files):
```
Enter file path (or exit): hello.sh
Sent hello.sh in 1 packets
Enter file path (or exit): test.txt
Sent test.txt in 1 packets
Enter file path (or exit): song.wav
Sent song.wav in 45 packets
Enter file path (or exit): clip.mp4
Sent clip.mp4 in 15 packets
Enter file path (or exit): exit
```

**Terminal 1 (server) shows:**
```
UDP server waiting on port 5013...
Received hello.sh: 23 of 23 bytes (complete)
Received test.txt: 6 of 6 bytes (complete)
Received song.wav: 45782 of 45782 bytes (complete)
Received clip.mp4: 15063 of 15063 bytes (complete)
```
`(complete)` means bytes received = file size. If any packet were lost it would say `(SOME PACKETS LOST)`.

**📸 Screenshot both terminals.** To run again, start `java Server` first again.

### Step 8: Prove the files arrived correctly

**Mac:**
```
shasum hello.sh received_hello.sh test.txt received_test.txt song.wav received_song.wav clip.mp4 received_clip.mp4
bash received_hello.sh
```
Each pair must have the same hash, and the script prints `Hello from script`.

**Windows:**
```
fc /b song.wav received_song.wav
fc /b clip.mp4 received_clip.mp4
received_hello.bat
```
Each `fc` must say `FC: no differences encountered`. (Or compare `certutil -hashfile <file> SHA256` for both copies.)

Play the media: Mac `open received_clip.mp4`, Windows `start received_clip.mp4`.

**📸 Screenshot the hashes / fc output.**

### Wireshark: what to show

1. Click the red **Stop** square. With filter `udp.port == 5013`, for each file you see:
   ```
   client -> 5013   Len=8      "hello.sh"      file name (first packet is already data, no handshake)
   client -> 5013   Len=2      "23"            file size, as text
   client -> 5013   Len=23     the script      (readable: echo Hello from script)
   client -> 5013   Len=3      "END"           end of this file
   ...
   client -> 5013   Len=8      "song.wav"
   client -> 5013   Len=5      "45782"
   client -> 5013   Len=1024   audio chunk     <- many of these, all Len=1024
   client -> 5013   Len=726    last chunk      (smaller)
   client -> 5013   Len=3      "END"
   ... same for clip.mp4 ...
   client -> 5013   Len=4      "exit"
   ```
   The exact numbers depend on your files. The client port is random.
2. Point out: **no SYN, no ACK, no FIN.** Every packet goes one way, client → server. Nothing comes back. That is connectionless UDP.
3. Click a `Len=1024` packet and expand **User Datagram Protocol** in the middle pane: only Source Port, Destination Port, Length (1032 = 8 header + 1024 data), Checksum. **📸 Screenshot.**
4. **Magic bytes:** click the first data packet of each file:
   - script / text: the text itself (`echo Hello from script`, `hello`)
   - WAV: `RIFF....WAVE`
   - MP4/MOV: `ftyp`
   Quick jump: filter `udp.port == 5013 && frame contains "RIFF"`. **📸 Screenshot.**
5. Click an `END` packet: payload is just `END`. That's our own end-of-file marker, because UDP has no FIN.
6. **Statistics → Conversations → UDP** tab: one conversation, all packets client → server, 0 packets back. **📸 Screenshot.**
7. Optional loss demo: comment out `Thread.sleep(1);` in Client.java, recompile, send a big file (Mac `dd if=/dev/urandom of=big.bin bs=1m count=30`; Windows `fsutil file createnew big.bin 31457280`, may need an admin Command Prompt). The server may print `(SOME PACKETS LOST)`. Without the sleep, big files lose data and nobody gets an error.

### What to say to the examiner

> "UDP has no connection, so there's no handshake. The client sends the file as datagrams: first the name, then the size as text, then the file in 1024-byte packets, and finally an END packet so the server knows the file is finished. The server counts the bytes and compares with the size; here every file says complete and the hashes match. The same code sends a script, text, audio and video, because all files are just bytes. In Wireshark there is no SYN, no ACK and no FIN, all packets go one way, each data packet is Len 1024, and the UDP header is only 8 bytes. Thread.sleep(1) slows the sender so the receiver's buffer doesn't overflow; without it big files lose packets, because UDP has no flow control or retransmission."

### If something goes wrong

| Problem | Fix |
|---|---|
| Client says "Sent" but server shows nothing | Server wasn't running (UDP gives no error), or ports differ. Start `java Server` first, then run the client again. |
| `Address already in use` / `BindException` | Old server still running. Ctrl+C it, or change `5013` in **both** files, recompile, change the filter. |
| `Could not find or load main class` | Run `javac` first, from inside the folder. Type `java Client`, not `java Client.java`. |
| `FileNotFoundException` | File not in the folder or wrong name. Check `ls` / `dir`. No spaces or quotes in the path. |
| `(SOME PACKETS LOST)` | Buffer overflow. Keep `Thread.sleep(1)`, use a smaller file. (Good talking point: this is UDP being unreliable.) |
| Server hangs after a file | The `END` packet was lost or `new String(buf)` was used instead of `new String(p.getData(), 0, p.getLength())`. Use the given code, restart both. |
| Extra bytes at the end of the received file | Sending `buf.length` instead of `n`. Use the given code. |
| Wireshark shows nothing | Filter must be `udp.port == 5013` (not tcp), loopback interface, capture started before running. |

### Two laptops (only if the examiner asks for real peer-to-peer)

1. On the receiver (server) laptop: `ifconfig en0` (Mac) or `ipconfig` (Windows), note the IPv4 address.
2. In `Client.java` change `"127.0.0.1"` to that IP. Compile again.
3. Start the server first. Allow Java if a firewall popup appears.
4. In Wireshark capture on **Wi-Fi**. Same filter. Loss is more likely on Wi-Fi.

---

## 3. Important points / likely questions for this practical

- **Why no handshake in Wireshark?** UDP is connectionless; the first packet already carries data.
- **How does the server know the file is finished?** Our own `END` packet. The size is used to check if anything was lost.
- **What if a packet is lost?** Nobody is told and nothing is resent. The file has a hole and the server prints `SOME PACKETS LOST`.
- **Why `Thread.sleep(1)`?** Simple flow control. It stops the sender from overflowing the receiver's buffer. TCP does this with its window.
- **Why 1024 bytes per packet?** It fits in one Ethernet/Wi-Fi frame (MTU 1500), so there's no IP fragmentation.
- **UDP header?** 8 bytes: source port, destination port, length, checksum. UDP Length = 8 + data, so 1032 for a full chunk.
- **Why does the same code work for script, text, audio and video?** All files are just bytes.
- **Java classes for UDP?** `DatagramSocket` (the endpoint) and `DatagramPacket` (one datagram with data, length, IP, port).
- **No listen/accept/connect?** Right. UDP primitives are socket, bind, sendto, recvfrom, close.
- **How would you make it reliable?** Add sequence numbers, ACKs from the receiver and resend on timeout (like Stop-and-Wait or TFTP).

---

## 4. The idea in plain English

Files: `Server.java` (receiver), `Client.java` (sender), port **5013**. UDP skeleton is in
`../00-socket-basics/README.md`.

In experiment 12 (TCP) we had a phone call: a connection, a stream of bytes, and TCP silently
fixing every loss. UDP is the postal service. There is no connection. Each `send()` is one
envelope (a **datagram**) with the receiver's address written on it. Nobody confirms delivery, and
if the post office is overloaded it simply throws envelopes away.

So to send a file by post, we need our own little plan:

1. Envelope 1: the file name ("clip.mp4").
2. Envelope 2: the file size as text ("708426").
3. Envelopes 3, 4, 5, ...: the file, 1024 bytes per envelope.
4. Last envelope: the word "END", so the receiver knows this file is finished.

The receiver opens envelopes one by one and appends the contents to `received_clip.mp4` until it
sees "END". Then it compares how many bytes it got with the size from envelope 2. If they match,
nothing was lost. If not, it prints "SOME PACKETS LOST". That message is the whole point of the
experiment: **UDP does not guarantee delivery.**

```
  Client (sender, random port)                         Server (receiver, port 5013)
    |                                                        |
    |  (no handshake! the first packet is already data)      |
    |---- [ "clip.mp4" ] --------------------------------->  |  name
    |---- [ "708426" ] ----------------------------------->  |  size
    |---- [ bytes 0..1023 ] ------------------------------>  |  append to file
    |---- [ bytes 1024..2047 ] --------------------------->  |  append
    |---- [ bytes 2048..3071 ] -------X  (lost!)             |  nobody notices
    |---- ...  692 data packets in total ...  ------------>  |
    |---- [ "END" ] -------------------------------------->  |  stop, compare got vs size
    |                                                        |
    |  next file: "hello.sh", "64", [64 bytes], "END"  ---->  |
    |---- [ "exit" ] ------------------------------------->  |  server stops
```

**Why `Thread.sleep(1)` between packets?** A sender can blast packets much faster than the
receiver reads them. The receiver's OS has a small buffer; when it is full, new datagrams are
dropped. Sleeping 1 ms after each 1 KB packet slows the sender to about 1 MB/s, which the receiver
can keep up with. TCP has flow control built in (the window); UDP does not, so we do a crude
version ourselves.

## 5. Theory you need

**UDP primitives:**

| Primitive | Where in our code |
|---|---|
| socket + bind | `new DatagramSocket(5013)` (server). Client: `new DatagramSocket()` with a random port |
| listen / accept / connect | **not used**: UDP has no connections |
| sendto | `ds.send(new DatagramPacket(bytes, length, ip, port))` |
| recvfrom | `ds.receive(p)` (also fills `p.getAddress()`, `p.getPort()`) |
| close | `ds.close()` |

**UDP header (8 bytes only):**

```
 0               16              31
+---------------+---------------+
|  Source Port  |  Dest Port    |
+---------------+---------------+
|  Length       |  Checksum     |
+---------------+---------------+
|  data ...                     |
```

Length = 8 + data length. For a 1024-byte chunk, UDP length = 1032. Compare TCP's 20+ byte header
with sequence numbers, ACKs, window, flags: UDP has none of those, which is why it has no
ordering, no retransmission and no flow control.

**TCP vs UDP for this task:**

| | Exp 12 (TCP) | Exp 13 (UDP) |
|---|---|---|
| Setup | handshake | none, first packet is data |
| Unit | byte stream, we write 4 KB chunks, TCP re-cuts them | each send = exactly one datagram of 1 KB |
| Lost data | retransmitted automatically | gone; file has holes |
| End of file | count bytes using size | our own "END" packet |
| Speed control | TCP window | our `Thread.sleep(1)` |

**Why 1024 bytes per packet?** It fits in one Ethernet/Wi-Fi frame (MTU 1500 = 20 IP + 8 UDP +
up to 1472 data). Bigger datagrams (up to about 64 KB) are allowed but get split into IP fragments,
and losing any one fragment loses the whole datagram.

## 6. Solution

### Server.java (receiver)

```java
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
```

### Client.java (sender)

```java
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
```

### Walkthrough, block by block

1. **Sockets.** Server: `new DatagramSocket(5013)` binds to the fixed port. Client:
   `new DatagramSocket()` with no port, the OS picks one. `InetAddress.getByName("127.0.0.1")`
   turns the IP text into an address object.
2. **Sending text packets.** `"END".getBytes()` turns a String into bytes; a `DatagramPacket`
   with (bytes, length, ip, port) is one envelope; `ds.send` posts it.
3. **Sending the file.** Read 1024 bytes at a time with `FileInputStream`; send exactly `n`
   bytes as one packet; sleep 1 ms; repeat. Then post "END".
4. **Receiving.** For each receive we make a fresh `DatagramPacket(buf, buf.length)` (an empty
   envelope that can hold 1024 bytes). After `ds.receive(p)`, `p.getLength()` tells how many bytes
   actually came. **Always use getLength()**, never `buf.length`, or you'd write old bytes from
   the previous packet.
5. **Detecting END.** Each data packet is turned into a String and compared with "END". When it
   matches we stop.
6. **Loss check.** `got` adds up the bytes received; if it equals `size`, the file is complete.
7. **exit.** Client sends "exit" as a file name; server breaks out and closes.

Known simplifications (say these if asked, they show understanding):
- If the "END" packet itself is lost, the server keeps waiting and will treat the next file's
  packets as part of this file. A real protocol would add sequence numbers and a timeout
  (`ds.setSoTimeout(...)`).
- Lost packets leave holes but the file is still written, so an mp4 may play with glitches or not
  at all.
- Out-of-order packets would scramble the file; on a LAN this is rare.

## 7. How to run

Terminal 1:
```
cd 13-udp-file-transfer
javac Server.java Client.java
java Server
```

Terminal 2:
```
java Client
```
Then type the four paths, one at a time, then `exit`.

Test files used (made on macOS): `hello.sh` (a 3-line bash script), `notes.txt`, `song.wav`
(`say -o v.aiff "..."` then `afconvert -f WAVE -d LEI16 v.aiff song.wav`), `clip.mp4`
(any short video, e.g. a screen recording).

Real output (typed paths not echoed because input was piped during testing):

Client terminal:
```
Enter file path (or exit): Sent hello.sh in 1 packets
Enter file path (or exit): Sent notes.txt in 1 packets
Enter file path (or exit): Sent song.wav in 158 packets
Enter file path (or exit): Sent clip.mp4 in 692 packets
Enter file path (or exit): 
```

Server terminal:
```
UDP server waiting on port 5013...
Received hello.sh: 64 of 64 bytes (complete)
Received notes.txt: 60 of 60 bytes (complete)
Received song.wav: 160778 of 160778 bytes (complete)
Received clip.mp4: 708426 of 708426 bytes (complete)
```

Hash check (identical = perfect copy):
```
$ shasum hello.sh notes.txt song.wav clip.mp4 received_*
3a1926be975a35d7194883cd107cda5bc2398d15  hello.sh
a0be2955ee2bb3a06a0e2c25d132902af892eb72  notes.txt
93483f9015c50d871c44938cd078530a414b0f37  song.wav
cea397ab28274941ee37386087b2393fbf3cc6f5  clip.mp4
cea397ab28274941ee37386087b2393fbf3cc6f5  received_clip.mp4
3a1926be975a35d7194883cd107cda5bc2398d15  received_hello.sh
a0be2955ee2bb3a06a0e2c25d132902af892eb72  received_notes.txt
93483f9015c50d871c44938cd078530a414b0f37  received_song.wav
```

You can even run the received script: `bash received_hello.sh`.

### Showing UDP loss (great viva demo)

We also tested a 30 MB file (`dd if=/dev/urandom of=big.bin bs=1m count=30`):

- **With** `Thread.sleep(1)`: `Received big.bin: 31457280 of 31457280 bytes (complete)`
  (took about 42 s, since 30,720 packets x about 1.3 ms each).
- **Without** the sleep (line commented out): the sender blasted all packets at full speed and
  the receiver's buffer overflowed:
  `Received big.bin: 14663680 of 31457280 bytes (SOME PACKETS LOST)`. More than half was lost,
  and nobody got an error. TCP would never do this.

Small files (the 4 above) arrived complete even without the sleep on loopback. On real Wi-Fi
between two laptops you are more likely to see loss.

### Peer to peer across two laptops

Same Wi-Fi/hotspot. Receiver laptop: `ifconfig en0 | grep "inet "`. In Client.java replace
`"127.0.0.1"` with that IP, recompile. Start Server first (UDP gives **no error** if the server is
not running; packets just vanish). Click Allow on the macOS firewall prompt. Compare `shasum` on
both laptops.

## 8. Wireshark demo

1. Interface **Loopback: lo0** (one laptop) or **Wi-Fi: en0** (two laptops). Start capture.
2. Send the four files. Stop capture.
3. Filter: `udp.port == 5013`

What to point at:

```
Src port -> Dst port   Length  Info / what to say
54012 -> 5013          8       "hello.sh"   first packet is DATA, no handshake at all
54012 -> 5013          2       "64"         the size, as text
54012 -> 5013          64      the script itself (readable in hex pane: #!/bin/bash ...)
54012 -> 5013          3       "END"
54012 -> 5013          9       "notes.txt"
...
54012 -> 5013          1024    audio/video chunk  (hundreds of these)
...
54012 -> 5013          4       "exit"
```

(Wireshark's Info column shows `Len=` for the payload. Port 54012 is an example.)

- **No SYN/SYN-ACK/ACK at the start** and **no FIN at the end**. Compare with a capture of
  experiment 12: that's the visible difference between connection-oriented and connectionless.
- **No ACK packets at all.** Every packet goes one way: client to server. Nothing comes back.
- Expand **User Datagram Protocol** in the middle pane: only 4 fields: Source Port, Destination
  Port, Length (1032 for a 1024-byte chunk = 8 header + 1024 data), Checksum. Contrast with the
  long TCP header (sequence, ack, flags, window).
- Click the hello.sh data packet: the hex/ASCII pane shows the script text. For the WAV you'll see
  "RIFF....WAVE" in the first data packet; for the MP4 you'll see "ftyp".
- **Statistics > Conversations > UDP:** packet count matches what the client printed
  (e.g. 692 + 3 for the mp4), all in one direction.
- Right-click > **Follow > UDP Stream** shows all the payloads stitched together.
- On Wi-Fi with the sleep removed, you can show that the packet count in Wireshark on the
  sender is higher than what the receiver got.

Fiddler only handles HTTP/HTTPS, so it can't see this UDP traffic; Wireshark can.

## 9. Viva questions

1. **What are the UDP Berkeley primitives?** socket, bind, sendto, recvfrom, close. No listen, accept or connect.
2. **Java classes for UDP?** `DatagramSocket` (the endpoint) and `DatagramPacket` (one datagram: data + length + address + port).
3. **Why no handshake in Wireshark?** UDP is connectionless; the first packet already carries data.
4. **How does the receiver know where the file ends?** Our own "END" marker packet (plus the size for checking).
5. **What happens if a packet is lost?** Nothing tells us; the file has a hole. We only detect it because received bytes are less than the size.
6. **Why `Thread.sleep(1)`?** Crude flow control: stops the sender from overflowing the receiver's socket buffer. TCP does this properly with its window.
7. **UDP header fields?** Source port, destination port, length, checksum: 8 bytes total.
8. **What does the UDP checksum do?** Detects corruption; a corrupted datagram is discarded, not repaired or resent.
9. **Why 1024-byte packets?** Fits in one Wi-Fi/Ethernet frame (MTU 1500) so there's no IP fragmentation.
10. **What is the maximum UDP datagram size?** 65,535 bytes total, so 65,507 bytes of data over IPv4 (65,535 - 20 IP - 8 UDP).
11. **Why does a script, text, audio and video all use the same code?** All files are bytes; the network doesn't care about the format.
12. **If UDP is unreliable, why use it?** Low overhead, no connection delay, good for DNS, DHCP, live video/voice, games, where speed matters more than perfection, or the application adds its own reliability (e.g. QUIC, TFTP).
13. **How would you make this reliable?** Add a sequence number to each packet, have the receiver send ACKs, resend on timeout. That is basically Stop-and-Wait or sliding window (experiments 05 to 07), and TFTP does exactly this.
14. **Could packets arrive out of order?** Yes in UDP. On one LAN it's rare, but our simple receiver would then write a scrambled file.
15. **What happens if the server isn't running?** UDP: the packets are just dropped (no error on the sender). TCP would give "Connection refused".
16. **Why does the client not bind a port?** The OS gives it an ephemeral port; the server learns it from each packet (`p.getPort()`) if it needs to reply.
