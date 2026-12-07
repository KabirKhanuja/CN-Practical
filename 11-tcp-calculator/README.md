# Experiment 11: TCP Calculator (Arithmetic + Trigonometry)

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
- Calculator (Arithmetic)
- Calculator (Trigonometry)

---

## 2. How to perform the practical

| Files needed | Tools |
|---|---|
| `Server.java` and `Client.java` from this folder (port **5011**). One server does both arithmetic and trigonometry. | Java (JDK), two terminal windows, Wireshark |

The lab PC might be Windows. Everything below works the same there; differences are noted.

### Sample inputs

Type these one by one at the client's `>` prompt. **Put a space on both sides of the operator.**

| You type | Server replies | Shows |
|---|---|---|
| `10 + 5` | `Result = 15.0000` | addition |
| `20 / 4` | `Result = 5.0000` | division |
| `7 * 6` | `Result = 42.0000` | multiplication |
| `9 - 12` | `Result = -3.0000` | subtraction |
| `sin 30` | `Result = 0.5000` | trig (degrees) |
| `cos 60` | `Result = 0.5000` | trig |
| `tan 45` | `Result = 1.0000` | trig |
| `10+5` | `Invalid input. Use: 10 + 5  or  sin 30` | bad input handled, server keeps running |
| `exit` | (nothing, both programs end) | closes the connection |

### Step 1: Make a folder

Same on Mac and Windows (Command Prompt):
```
mkdir tcpcalc
cd tcpcalc
```

### Step 2: Create `Server.java` and `Client.java`

1. Open any editor (VS Code, Notepad, or `nano Server.java` on Mac).
2. Copy the code from this folder's `Server.java` and save it as **`Server.java`**. Same for **`Client.java`**.
3. The file name must match the class name. In Notepad choose "All files" when saving.

### Step 3: Compile both

```
javac Server.java Client.java
```
No output means success.

### Step 4: Open Wireshark and start capturing (BEFORE running the programs)

1. Open **Wireshark**.
2. Double-click the loopback interface:
   - **Mac:** **Loopback: lo0**
   - **Windows:** **Adapter for loopback traffic capture** (or "Npcap Loopback Adapter")
3. Filter bar: `tcp.port == 5011`, press **Enter**.

### Step 5: Start the server (Terminal 1)

```
java Server
```
It prints `Calculator server waiting on port 5011...`

### Step 6: Start the client and calculate (Terminal 2)

```
java Client
```
Type the sample inputs from the table above, one per line, ending with `exit`.

**Terminal 2 (client) shows:**
```
Connected. Type like: 10 + 5   or   sin 30   (exit to quit)
> 10 + 5
Result = 15.0000
> 20 / 4
Result = 5.0000
> 7 * 6
Result = 42.0000
> 9 - 12
Result = -3.0000
> sin 30
Result = 0.5000
> cos 60
Result = 0.5000
> tan 45
Result = 1.0000
> 10+5
Invalid input. Use: 10 + 5  or  sin 30
> exit
```

**Terminal 1 (server) shows:**
```
Calculator server waiting on port 5011...
Client connected: /127.0.0.1
Client asked: 10 + 5
Client asked: 20 / 4
Client asked: 7 * 6
Client asked: 9 - 12
Client asked: sin 30
Client asked: cos 60
Client asked: tan 45
Client asked: 10+5
Client said exit. Closing.
```
**📸 Screenshot both terminals** (arithmetic and trig both visible). To run again, start `java Server` first again.

### Wireshark: what to show

1. Click the red **Stop** square. With filter `tcp.port == 5011` you'll see:
   ```
   SYN / SYN,ACK / ACK                         handshake, only ONCE for all calculations
   PSH,ACK  client -> 5011   Len=8              "10 + 5"            (2 + 6)
   ACK      5011 -> client
   PSH,ACK  5011 -> client   Len=18             "Result = 15.0000"  (2 + 16)
   ACK      client -> 5011
   PSH,ACK  client -> 5011   Len=8              "20 / 4"
   ...      one request + one reply per calculation ...
   PSH,ACK  client -> 5011   Len=8              "sin 30"
   PSH,ACK  5011 -> client   Len=17             "Result = 0.5000"   (2 + 15)
   ...
   PSH,ACK  client -> 5011   Len=6              "exit"
   FIN,ACK ... FIN,ACK ... ACK                 connection closed
   ```
   The client port is random. Extra "TCP Window Update" packets are normal.
2. Click the **PSH,ACK** with Len=8 (the first question). The bottom pane shows `00 06` then `10 + 5`. `00 06` is the 2-byte length that `writeUTF` adds. **📸 Screenshot.**
3. Click the reply packet from port 5011. The bottom pane shows `Result = 15.0000`. **📸 Screenshot.**
4. Click the `sin 30` packet and its reply to show the trig part. **📸 Screenshot.**
5. Right-click any packet → **Follow → TCP Stream**. The whole session reads like a transcript: questions in one colour, answers in another. **📸 Screenshot.**

### What to say to the examiner

> "The client only sends the expression as text; the server does the work and sends back the answer, like a remote service. The server splits the message by spaces: 3 parts means arithmetic like 10 + 5, 2 parts means trig like sin 30. For trig it first converts degrees to radians, because Math.sin works in radians. Bad input goes to the catch block and the server replies Invalid input instead of crashing. In Wireshark there is only one handshake at the start, because one connection is reused for every calculation. Each calculation is a request PSH,ACK and a reply PSH,ACK, and the text is readable. Typing exit ends the loop and both sides send FIN."

### If something goes wrong

| Problem | Fix |
|---|---|
| `Connection refused` | Server isn't running. Start `java Server` first. |
| `Address already in use` | Old server still running. Ctrl+C it, or change `5011` in **both** files, recompile, change the filter. |
| `Could not find or load main class` | Run `javac` first, from inside the folder. Type `java Client`, not `java Client.java`. |
| `Invalid input` for a correct sum | You typed `10+5` without spaces. Type `10 + 5`. |
| `sin 30` gives -0.988 | `Math.toRadians` is missing. The given code has it. |
| Server crashes with `EOFException` | Client closed without sending `exit`. Always end with `exit`. |
| Wireshark shows nothing | Wrong interface (must be loopback), filter typo, or capture started too late. |
| Wireshark "no permission" (Mac) | Install/enable ChmodBPF, then reopen Wireshark. |

### Two laptops (only if the examiner asks for real peer-to-peer)

1. On the server laptop: `ifconfig en0` (Mac) or `ipconfig` (Windows), note the IPv4 address.
2. In `Client.java` change `"127.0.0.1"` to that IP. Compile again.
3. Start the server first. Allow Java if a firewall popup appears.
4. In Wireshark capture on **Wi-Fi**. Same filter.

---

## 3. Important points / likely questions for this practical

- **Who calculates, client or server?** The server. The client only sends text and prints the reply.
- **How does the server tell arithmetic from trig?** `split(" ")`: 3 parts = `a op b`, 2 parts = `fn angle`.
- **Why `Math.toRadians`?** Java's sin/cos/tan take radians. Without it, `sin 30` gives -0.988.
- **sin 30, cos 60, tan 45?** 0.5, 0.5, 1.
- **What is `5 / 0`?** `Infinity`, because we use double. With int it would throw ArithmeticException.
- **Why only one handshake in Wireshark?** The connection is opened once and reused for every calculation.
- **How many packets per calculation?** Usually 4: request, its ACK, reply, its ACK.
- **Why 2 extra bytes in each payload?** `writeUTF` adds a 2-byte length, because TCP has no message boundaries.
- **How does the server know to stop?** The client sends the word `exit` before closing.
- **Why `.equals()` for strings?** `==` compares references, `.equals()` compares the text.

---

## 4. The idea in plain English

Files: `Server.java`, `Client.java` (port **5011**). One server handles both arithmetic and
trigonometry. Skeleton is in `../00-socket-basics/README.md`.

The client laptop is a "dumb terminal": it cannot calculate anything itself. The server laptop is
the calculator. The client types a question, sends it as one line of text over TCP, and the server
sends back the answer. This is exactly how a real remote service works: the request goes over the
network, the work is done on the other machine, the reply comes back.

We keep the "protocol" (the agreed message format) dead simple. Tokens are separated by spaces:

```
"10 + 5"    -> 3 words -> arithmetic: number, operator, number
"sin 30"    -> 2 words -> trigonometry: function, angle in degrees
"exit"      -> stop
```

One round trip looks like this:

```
  Client                                           Server
    |  user types: sin 30                            |
    |------- writeUTF("sin 30") -------------------->|  split(" ") -> ["sin", "30"]
    |                                                |  2 words, so trig
    |                                                |  30 degrees -> 0.5236 rad
    |                                                |  Math.sin(0.5236) = 0.5
    |<------ writeUTF("Result = 0.5000") ------------|
    |  prints Result = 0.5000                        |
    |                                                |
    |  user types: exit                              |
    |------- writeUTF("exit") ---------------------->|  break out of loop, close
```

The loop keeps going on both sides until the client types `exit`, so one TCP connection carries
many questions and answers.

## 5. Theory you need

| Primitive | Where in our code |
|---|---|
| socket + bind + listen | `new ServerSocket(5011)` |
| accept | `ss.accept()` |
| socket + connect | `new Socket("127.0.0.1", 5011)` |
| send / recv | `dout.writeUTF(...)` / `din.readUTF()` |
| close | `s.close()` |

**Request-response over one connection.** TCP connection setup (handshake) costs a round trip,
so we open it once and reuse it for every calculation. Each calculation = one request segment and
one response segment.

**Degrees vs radians.** Java's `Math.sin/cos/tan` take **radians**. Humans type degrees, so the
server does `Math.toRadians(angle)` first (radians = degrees x pi / 180). Without it, `sin 30`
would give sin of 30 radians = -0.988, a classic mistake.

**Edge cases you may be asked about:**
- `5 / 0` with doubles gives `Infinity` (no exception, because it is floating point).
- `tan 90` gives a huge number (about 1.6 x 10^16) instead of infinity, because pi/2 cannot be
  represented exactly in binary.
- Anything that does not match the format goes to `catch` and the server replies
  "Invalid input" instead of crashing.

## 6. Solution

### Server.java

```java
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
```

### Client.java

```java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("127.0.0.1", 5011);
        System.out.println("Connected. Type like: 10 + 5   or   sin 30   (exit to quit)");

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("> ");
            String msg = sc.nextLine();
            dout.writeUTF(msg);
            dout.flush();
            if (msg.equals("exit")) break;
            System.out.println(din.readUTF());
        }
        s.close();
    }
}
```

### Walkthrough, block by block

1. **Connection** (both files): the standard skeleton, port 5011.
2. **Client loop:** read a line from the keyboard, send it, and if it was `exit` stop (after
   sending, so the server also knows to stop). Otherwise wait for and print the reply.
3. **Server loop:** `readUTF` blocks until a question arrives. `exit` breaks the loop.
4. **Parsing:** `msg.split(" ")` turns `"10 + 5"` into `["10", "+", "5"]`. Three parts means
   arithmetic, otherwise we treat it as trig (`["sin", "30"]`).
5. **Arithmetic:** parse both numbers with `Double.parseDouble`, pick the operator with an
   if/else chain. An unknown operator throws, which jumps to catch.
6. **Trig:** convert degrees to radians, then call `Math.sin/cos/tan`.
7. **try/catch:** wrong number of words (`p[1]` does not exist), letters instead of numbers, or
   an unknown operator all land here, and the server replies "Invalid input" and keeps running.
8. **Reply:** formatted to 4 decimal places, sent with `writeUTF` + `flush`.

Note: tokens must be separated by single spaces. `10+5` (no spaces) is one word and is rejected.

## 7. How to run

Terminal 1:
```
cd 11-tcp-calculator
javac Server.java Client.java
java Server
```

Terminal 2:
```
java Client
```

Real output from a test run. Inputs sent: `10 + 5`, `7 * 6`, `22 / 7`, `9 - 12`, `sin 30`,
`cos 60`, `tan 45`, `5 % 2`, `hello`, `exit` (in a real terminal your typed text appears after
each `>`).

Client terminal:
```
Connected. Type like: 10 + 5   or   sin 30   (exit to quit)
> Result = 15.0000
> Result = 42.0000
> Result = 3.1429
> Result = -3.0000
> Result = 0.5000
> Result = 0.5000
> Result = 1.0000
> Invalid input. Use: 10 + 5  or  sin 30
> Invalid input. Use: 10 + 5  or  sin 30
> 
```

Server terminal:
```
Calculator server waiting on port 5011...
Client connected: /127.0.0.1
Client asked: 10 + 5
Client asked: 7 * 6
Client asked: 22 / 7
Client asked: 9 - 12
Client asked: sin 30
Client asked: cos 60
Client asked: tan 45
Client asked: 5 % 2
Client asked: hello
Client said exit. Closing.
```

(Also tested: `5 / 0` gives `Result = Infinity`.)

### Peer to peer across two laptops

Same Wi-Fi. On the server laptop `ifconfig en0 | grep "inet "` (e.g. `192.168.1.7`). In
Client.java replace `"127.0.0.1"` with that IP, recompile, start the server first, click Allow
on the macOS firewall prompt, then run the client.

## 8. Wireshark demo

1. Interface **Loopback: lo0** (one laptop) or **Wi-Fi: en0** (two laptops). Start capture.
2. Run server and client, do 2 or 3 calculations, type exit.
3. Filter: `tcp.port == 5011`

What to point at:

```
[SYN] [SYN,ACK] [ACK]              handshake, once at the start
[PSH,ACK]  client -> 5011  Len=8   "10 + 5"  (2 length bytes + 6 chars)
[ACK]      5011 -> client          TCP acknowledgement
[PSH,ACK]  5011 -> client  Len=18  "Result = 15.0000" (2 + 16)
[ACK]      client -> 5011
... one request/response pair per calculation ...
[PSH,ACK]  client -> 5011  Len=6   "exit"
[FIN,ACK] ... [ACK]                teardown
```

- Click a client PSH,ACK packet, show the hex pane: `00 06 31 30 20 2b 20 35` = length 6, then
  "10 + 5" in ASCII. The question and answer are plain text.
- Show how the sequence number grows by exactly the payload length each time, and the ACK number
  on the other side equals that new value.
- Right-click > **Follow > TCP Stream** shows the entire calculator session as a chat-like
  transcript.
- Point out: only ONE handshake for many calculations, since the connection is reused.

Fiddler only works for HTTP/HTTPS traffic; this is raw TCP, so we use Wireshark.

## 9. Viva questions

1. **What does the server do and what does the client do?** The client only sends the expression and prints the reply; the server parses and computes. It is a simple remote procedure call.
2. **What is the application-layer protocol here?** Plain text strings: "a op b", "fn angle", "exit". Replies are "Result = x".
3. **Why convert to radians?** `Math.sin` etc. expect radians; radians = degrees x pi/180.
4. **What is sin 30, cos 60, tan 45?** 0.5, 0.5, 1.
5. **What happens on division by zero?** With doubles you get Infinity; with ints you would get ArithmeticException.
6. **What about tan 90?** Theoretically undefined; the program prints a huge number because pi/2 isn't exact in floating point.
7. **How does the server know when to stop?** The client sends the word "exit" before closing.
8. **Why use one connection for all calculations?** Avoids a 3-way handshake for every request; this is like HTTP keep-alive.
9. **How many TCP segments per calculation?** Usually 4: request (PSH,ACK), its ACK, reply (PSH,ACK), its ACK.
10. **Why use writeUTF and not just write bytes?** writeUTF adds a length prefix so readUTF knows exactly where the message ends. TCP has no message boundaries.
11. **Why `.equals()` and not `==` for strings?** `==` compares object references, `.equals` compares content.
12. **What if the client sends garbage?** parseDouble or array indexing throws, catch sends "Invalid input", server keeps running.
13. **Can multiple clients use this server?** Not at the same time. It accepts one client. For many, call accept in a loop and give each client its own thread (like experiment 18).
14. **What is a blocking call?** A call that waits until something happens: `accept()`, `readUTF()`, `nextLine()`.
15. **Which layer is the calculator logic in?** Application layer. TCP (transport) only delivers the bytes.
16. **Could you do this over UDP?** Yes, each question fits in one datagram, but a lost datagram would leave the client waiting forever unless you add a timeout and retry.
