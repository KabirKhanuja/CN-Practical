# Experiment 6: Go-Back-N Sliding Window

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions for this practical
4. The idea in plain English
5. Theory you need
6. Solution
7. How to run
8. Wireshark demo
9. Writing it from scratch in the exam
10. Viva questions

---

## 1. Aim

Write a program to simulate Go back N of Sliding Window Protocol in peer to peer mode and demonstrate the packets captured traces using Wireshark Packet Analyzer Tool for peer to peer mode.

---

## 2. How to perform the practical

Files needed: `Receiver.java`, `Sender.java` (both in this folder, also printed in section 6). Port: **5002**.
Tools: Java, two terminal windows, Wireshark.
The lab PC might be Windows. Everything below works the same there; differences are noted.

### Sample inputs

| Program | It asks | You type | Meaning |
|---|---|---|---|
| Receiver | (nothing) | | just start it |
| Sender | `Enter number of frames:` | `6` | frames 0 to 5 |
| Sender | `Enter window size:` | `4` | up to 4 frames in flight |
| Sender | `Which frame should be lost? (-1 for none):` | `2` | frame 2 will be "lost" once |

Expected result: frames 3, 4, 5 are discarded by the receiver, and after the timeout the sender goes back and resends **2, 3, 4, 5**.

### Step 1: Make a folder

Same on Mac and Windows (Command Prompt):
```
mkdir gbn
cd gbn
```

### Step 2: Create the two files

1. Open any editor (VS Code, Notepad, or `nano Receiver.java` on Mac).
2. Copy the code of `Receiver.java` and save it as **`Receiver.java`**.
3. Copy the code of `Sender.java` and save it as **`Sender.java`**.

### Step 3: Compile both

```
javac Receiver.java Sender.java
```

No output means success.

### Step 4: Open Wireshark and start capturing (BEFORE running the programs)

1. Open **Wireshark**.
2. Pick the loopback interface (both programs talk to `127.0.0.1`):
   - **Mac:** double-click **Loopback: lo0**
   - **Windows:** double-click **Adapter for loopback traffic capture** (or "Npcap Loopback Adapter")
3. In the filter bar type `tcp.port == 5002` and press **Enter**.

### Step 5: Start the Receiver

**Terminal 1:**
```
java Receiver
```
```
Waiting for sender on port 5002...
```

### Step 6: Start the Sender

**Terminal 2:**
```
java Sender
```
Type `6`, `4`, `2`. There is one pause of about 2 seconds (the timeout).

Terminal 2 (Sender):
```
Sent frame 0
Sent frame 1
Frame 2 LOST
Sent frame 3
Received ACK 0 -> window slides, base = 1
Sent frame 4
Received ACK 1 -> window slides, base = 2
Sent frame 5
TIMEOUT for frame 2 -> go back, resend from frame 2
Sent frame 2
Sent frame 3
Sent frame 4
Sent frame 5
Received ACK 2 -> window slides, base = 3
Received ACK 3 -> window slides, base = 4
Received ACK 4 -> window slides, base = 5
Received ACK 5 -> window slides, base = 6
All frames sent.
```
Terminal 1 (Receiver):
```
Sender connected.
Received frame 0 -> accepted, sent ACK 0
Received frame 1 -> accepted, sent ACK 1
Received frame 3 -> out of order (expected 2), discarded
Received frame 4 -> out of order (expected 2), discarded
Received frame 5 -> out of order (expected 2), discarded
Received frame 2 -> accepted, sent ACK 2
Received frame 3 -> accepted, sent ACK 3
Received frame 4 -> accepted, sent ACK 4
Received frame 5 -> accepted, sent ACK 5
Transfer complete.
```
**📸 Screenshot both terminals.** Point at: the three `discarded` lines and the `go back, resend from frame 2` line.

### Wireshark: what to point at

1. Click the red **Stop** square.
2. Change the filter to `tcp.port == 5002 && tcp.len > 0` so only our messages are left.
3. Optional: **View → Time Display Format → Seconds Since Previous Displayed Packet** makes the timeout gap easy to read.
4. You should see roughly this (the exact mix of frames and ACKs in the first burst can differ a little):
   ```
   SYN / SYN, ACK / ACK                  -> 3-way handshake (visible with the plain filter)
   ..FRAME 0, ..FRAME 1, ..FRAME 3       -> burst, no waiting between frames (FRAME 2 never sent)
   ..ACK 0, ..FRAME 4, ..ACK 1, ..FRAME 5
   ..FRAME 2   ⭐ Time ~2.0              -> after the timeout the sender goes back
   ..FRAME 3, ..FRAME 4, ..FRAME 5      -> ⭐ sent AGAIN (they were discarded)
   ..ACK 2, ..ACK 3, ..ACK 4, ..ACK 5
   ..END
   FIN, ACK ... ACK                      -> connection closed
   ```
5. Click the resent `FRAME 3` packet: the bottom pane shows `..FRAME 3` (`00 07` is the length `writeUTF` adds). **📸 Screenshot** with the ~2 s gap before `FRAME 2` visible.
6. To prove frames were sent twice: filter `tcp.port == 5002 && frame contains "FRAME 3"`. Two packets. **📸 Screenshot.** (Do the same for 4 and 5 if asked.)
7. Nice extra: right-click → **Follow → TCP Stream** to see the whole exchange as text. **📸 Screenshot.**

Say clearly: the `ACK n` here are **our program's messages**, not TCP's own ACK flags. Because the sender writes frames back to back, TCP may merge two of them into one packet (e.g. `..FRAME 4..FRAME 5`). That is normal TCP behaviour, not a bug.

### What to say to the examiner

> "In Go-Back-N the sender can send up to N frames, here 4, without waiting. The receiver window is 1: it accepts only the frame it expects and discards anything out of order. I lost frame 2. Frames 3, 4, 5 arrived out of order, so the receiver discarded them and did not ACK them. ACKs are cumulative, so ACK 1 was the last one. The sender's timer for the oldest unACKed frame, frame 2, expired, so it went back and resent 2, 3, 4 and 5. In Wireshark you can see the burst of frames, the 2-second gap, and frames 3, 4, 5 appearing twice. That wasted resend is the weakness Selective Repeat fixes."

### If something goes wrong

| Problem | Fix |
|---|---|
| `Connection refused` | Receiver isn't running. Start `java Receiver` first. |
| `Address already in use` | Old Receiver still running. Close it (Ctrl+C) or change `5002` in **both** files, compile again, change the Wireshark filter. |
| `Could not find or load main class` | Compile first, run from inside the folder, `java Sender` (not `java Sender.java`). |
| Window never slides | Loop must be `next < base + w`, not `next < w`. |
| Sends frames that don't exist | Missing `next < n` in the send loop. |
| Only frame 2 is resent | In the catch block GBN must set `next = base` (go back), not resend one frame. |
| Frame 2 lost forever (endless timeouts) | `lost = -1` is missing. |
| Wireshark shows nothing | Wrong interface (must be loopback), filter typo, or capture started after the run. |
| Wireshark "no permission" (Mac) / no loopback adapter (Windows) | Mac: enable ChmodBPF. Windows: Npcap must be installed with loopback support. |

### Two laptops (only if the examiner asks for real peer-to-peer)

1. On the receiver laptop find its IP: `ifconfig en0` (Mac) or `ipconfig` (Windows). Note the IPv4 address, e.g. `192.168.1.23`.
2. In `Sender.java`, change `"127.0.0.1"` to that IP. Compile again.
3. In Wireshark capture on **Wi-Fi** (not loopback). Same filter.
4. If a firewall popup asks to allow Java, click Allow.

---

## 3. Important points / likely questions for this practical

- **Sender and receiver window sizes?** Sender: N (at most 2^m − 1 for m-bit sequence numbers). Receiver: 1.
- **Why max 2^m − 1, not 2^m?** If all ACKs are lost, the receiver could not tell a new frame 0 from the old frame 0.
- **What is a cumulative ACK?** `ACK k` means "everything up to k arrived". So the sender sets `base = k + 1`.
- **What does the receiver do with out-of-order frames?** Discards them and sends no ACK for them.
- **What happens on timeout?** `next = base`: resend the oldest unACKed frame and every frame after it.
- **How many timers?** One, for the oldest unACKed frame (base).
- **Disadvantage?** Wastes bandwidth: correct frames (3, 4, 5) are resent just because one frame before them was lost.
- **Efficiency?** N / (1 + 2a), up to 100% if N is large enough.
- **Is the loss real?** No. TCP is reliable, so we simulate loss by not sending frame 2. Wireshark shows no "TCP Retransmission"; our resent frames are normal new packets.
- **What did Wireshark show?** Handshake, a burst of frames without waiting, ~2 s gap, frames 2 to 5 sent again, our ACKs, END, FIN.

---

## 4. The idea in plain English

Stop-and-Wait wastes time: after every frame the sender sits idle until the ACK comes back. Go-Back-N fixes that. The sender is allowed to have up to **N** frames "in flight" without waiting. Think of the window as N slots. Every time an ACK comes back, the oldest slot frees up, the window slides one step to the right, and one more new frame can go out.

The receiver in Go-Back-N is deliberately simple and strict. It has a window of size 1: it only accepts the exact frame it is expecting next. If frame 2 is missing and frame 3 turns up, the receiver does not keep frame 3. It throws it away and keeps waiting for frame 2. It does not send ACKs for frames it throws away.

So what does the sender do? It keeps one timer for the oldest unacknowledged frame (the "base"). If no ACK arrives in time, the sender says "something went wrong from the base onward" and **goes back** to the base and resends that frame and every frame after it that it had already sent. That is the "go back N".

Our demo sends 6 frames (0 to 5) with window size 4 and loses frame 2. The story:

1. Window is [0 1 2 3]. Sender fires off 0, 1, 2, 3 back-to-back. Frame 2 gets lost on the way.
2. Receiver gets 0: accepts, ACK 0. Window slides to [1 2 3 4], sender sends 4.
3. Receiver gets 1: accepts, ACK 1. Window slides to [2 3 4 5], sender sends 5.
4. Receiver gets 3, then 4, then 5. It was expecting 2 each time, so it discards all three. No ACKs.
5. Sender hears nothing for 2 seconds. Timer for frame 2 (the base) expires.
6. Sender goes back to 2 and resends 2, 3, 4, 5. Receiver accepts them all in order and ACKs each one.

```
   SENDER  window(base..base+3)            RECEIVER (expects)
     |                                        |
     |--- FRAME 0 --------------------------->|  0 ok, ACK 0  (expect 1)
     |--- FRAME 1 --------------------------->|  1 ok, ACK 1  (expect 2)
     |--- FRAME 2 ---X (lost)                 |
     |--- FRAME 3 --------------------------->|  expected 2: DISCARD
     |<---------------------------- ACK 0 ----|
   [0 done, window 1..4]                      |
     |--- FRAME 4 --------------------------->|  expected 2: DISCARD
     |<---------------------------- ACK 1 ----|
   [1 done, window 2..5]                      |
     |--- FRAME 5 --------------------------->|  expected 2: DISCARD
     |                                        |
   [timer for frame 2 runs out]               |
   GO BACK to 2                               |
     |--- FRAME 2 --------------------------->|  2 ok, ACK 2
     |--- FRAME 3 --------------------------->|  3 ok, ACK 3
     |--- FRAME 4 --------------------------->|  4 ok, ACK 4
     |--- FRAME 5 --------------------------->|  5 ok, ACK 5
     |<----------------- ACK 2, 3, 4, 5 ------|
```

Frames 3, 4 and 5 travelled **twice** even though only frame 2 was lost. That waste is the price Go-Back-N pays for its simple receiver. Selective Repeat (experiment 7) removes it.

**Cumulative ACK.** In Go-Back-N an ACK means "I have everything up to and including this number". So if the sender gets ACK 4, it knows 0 to 4 are all safe, even if the ACKs for 2 and 3 got lost. In the code this is the single line `base = ack + 1`.

## 5. Theory you need

**Window sizes.** With m-bit sequence numbers there are 2^m numbers (0 to 2^m − 1), reused cyclically.

- Stop-and-Wait: send window 1, receive window 1, seq numbers 0/1.
- **Go-Back-N: send window ≤ 2^m − 1, receive window = 1, cumulative ACK.**
- Selective Repeat: send window ≤ 2^(m−1), receive window same, receiver buffers out-of-order, individual ACK and NAK.

**Why ≤ 2^m − 1 for GBN?** Take m = 2 (numbers 0 to 3). If the window were 4, the sender sends 0, 1, 2, 3 and all four ACKs are lost. It times out and resends 0. But the receiver, having taken 0 to 3, now expects 0 (the next cycle). It would accept the old frame 0 as new data. With window 3 (0, 1, 2) the receiver would be expecting 3, so a resent 0 is correctly rejected.

**Note on our code.** To keep output readable we use plain frame numbers 0, 1, 2, 3, ... instead of wrapping them modulo 2^m. A real protocol would send `next % (int)Math.pow(2, m)`. Say this if asked.

**Efficiency.**

```
                         Tt              1
  Efficiency (S&W) = ------------- = ---------          a = Tp / Tt
                      Tt + 2·Tp       1 + 2a

                                   N
  Efficiency (GBN, window N) =  ---------    (capped at 1 = 100%)
                                 1 + 2a
```

Example: Tt = 1 ms, Tp = 10 ms, a = 10. Stop-and-Wait gives 1/21, about 4.8%. GBN with N = 7 gives 7/21, about 33%. With N ≥ 21 the link is fully busy. The window needed to fill the pipe is 1 + 2a, which is the **bandwidth-delay product** expressed in frames.

**Comparison of the three.**

| Feature | Stop-and-Wait | Go-Back-N | Selective Repeat |
|---|---|---|---|
| Sender window | 1 | ≤ 2^m − 1 | ≤ 2^(m−1) |
| Receiver window | 1 | 1 | same as sender |
| Seq numbers needed | 1 bit (0/1) | m bits | m bits |
| Out-of-order frames | n/a | discarded | buffered |
| ACK type | one per frame | cumulative | individual (+ NAK) |
| On loss resend | that 1 frame | lost frame and all after it | only the lost frame |
| Timers | 1 | 1 (oldest frame) | 1 per frame |
| Efficiency | 1/(1+2a) | N/(1+2a) | N/(1+2a) |
| Bandwidth waste on error | low (but idle a lot) | high | lowest |
| Complexity | simplest | medium | highest (buffering, sorting) |

## 6. Solution

### Sender.java

```java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

    static final int PORT = 5002;

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();
        System.out.print("Enter window size: ");
        int w = sc.nextInt();
        System.out.print("Which frame should be lost? (-1 for none): ");
        int lost = sc.nextInt();

        Socket s = new Socket("127.0.0.1", PORT);
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        s.setSoTimeout(2000);              // the timer for the oldest frame

        int base = 0;                      // oldest frame not yet ACKed
        int next = 0;                      // next new frame to send

        while (base < n) {

            // 1. send every frame the window allows
            while (next < base + w && next < n) {
                if (next == lost) {
                    System.out.println("Frame " + next + " LOST");
                    lost = -1;
                } else {
                    dout.writeUTF("FRAME " + next);
                    System.out.println("Sent frame " + next);
                }
                next++;
            }

            // 2. wait for an ACK
            try {
                String[] p = din.readUTF().split(" ");
                int ack = Integer.parseInt(p[1]);
                base = ack + 1;            // cumulative: everything up to ack is done
                System.out.println("Received ACK " + ack + " -> window slides, base = " + base);
            } catch (SocketTimeoutException e) {
                System.out.println("TIMEOUT for frame " + base + " -> go back, resend from frame " + base);
                next = base;               // GO BACK N
            }
        }

        dout.writeUTF("END");
        System.out.println("All frames sent.");
        s.close();
    }
}
```

### Receiver.java

```java
import java.io.*;
import java.net.*;

public class Receiver {

    static final int PORT = 5002;

    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket s = ss.accept();
        System.out.println("Sender connected.");
        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());

        int expected = 0;                  // receiver window size = 1

        while (true) {
            String msg = din.readUTF();    // e.g. "FRAME 3"
            if (msg.equals("END")) break;

            int frame = Integer.parseInt(msg.split(" ")[1]);

            if (frame == expected) {
                System.out.println("Received frame " + frame + " -> accepted, sent ACK " + frame);
                dout.writeUTF("ACK " + frame);
                expected++;
            } else {
                System.out.println("Received frame " + frame + " -> out of order (expected "
                        + expected + "), discarded");
            }
        }

        System.out.println("Transfer complete.");
        s.close();
        ss.close();
    }
}
```

### Walkthrough, block by block

**Inputs.** Number of frames `n`, window size `w`, and which frame to lose. Loss is chosen by you, not random, so the demo is repeatable. Setting `lost = -1` after losing it once means the retransmission gets through.

**Socket setup.** Identical to experiment 5 and to your `ServerTCP`/`ClientTCP`: Receiver is the server on 5002, Sender connects to 127.0.0.1:5002, both use `DataInputStream`/`DataOutputStream` with `writeUTF`/`readUTF`.

**Two pointers: `base` and `next`.** These *are* the sliding window. `base` is the oldest frame still waiting for an ACK (left edge). `next` is the next frame that has never been sent. The window covers `base` to `base + w − 1`. The outer loop runs until `base` reaches `n`, meaning every frame is ACKed.

**Step 1, fill the window.** The inner `while` sends frames as long as `next` is still inside the window and there are frames left. The "lost" frame is simply not written to the socket, but `next` still moves past it, exactly like a real sender that transmitted it and the line dropped it.

**Step 2, wait for an ACK.** `readUTF()` blocks for up to 2 seconds (`setSoTimeout(2000)`). If `ACK k` arrives, we set `base = k + 1`. That one line is the cumulative ACK and the window slide. Then the outer loop goes round, step 1 sees free space in the window and sends the next new frame.

**The timeout = going back.** If 2 seconds pass with no ACK, `SocketTimeoutException` is thrown. Its catch block sets `next = base`. On the next round, step 1 starts sending again from `base`, so the lost frame and every frame after it in the window are re-sent. That single assignment is the "go back N".

We use one socket timeout as the single GBN timer (it times the oldest frame). We chose a real `setSoTimeout` over a fake printed timeout because it is one line, the pause is visible, and it shows as a 2 second gap in Wireshark.

**Receiver.** One variable, `expected`. If the frame number equals `expected`, accept it, send `ACK frame`, and `expected++`. Anything else is out of order: print and discard, send nothing. This is the receive window of size 1.

**Ending.** Sender sends `END`, both close, Wireshark shows the FIN packets.

## 7. How to run

Two terminals in this folder. Receiver first.

```
# Terminal 1
javac Receiver.java
java Receiver

# Terminal 2
javac Sender.java
java Sender
```

Real output with 6 frames, window 4, frame 2 lost (typed inputs shown after the prompts):

**Sender (Terminal 2)**

```
Enter number of frames: 6
Enter window size: 4
Which frame should be lost? (-1 for none): 2
Sent frame 0
Sent frame 1
Frame 2 LOST
Sent frame 3
Received ACK 0 -> window slides, base = 1
Sent frame 4
Received ACK 1 -> window slides, base = 2
Sent frame 5
TIMEOUT for frame 2 -> go back, resend from frame 2
Sent frame 2
Sent frame 3
Sent frame 4
Sent frame 5
Received ACK 2 -> window slides, base = 3
Received ACK 3 -> window slides, base = 4
Received ACK 4 -> window slides, base = 5
Received ACK 5 -> window slides, base = 6
All frames sent.
```

**Receiver (Terminal 1)**

```
Waiting for sender on port 5002...
Sender connected.
Received frame 0 -> accepted, sent ACK 0
Received frame 1 -> accepted, sent ACK 1
Received frame 3 -> out of order (expected 2), discarded
Received frame 4 -> out of order (expected 2), discarded
Received frame 5 -> out of order (expected 2), discarded
Received frame 2 -> accepted, sent ACK 2
Received frame 3 -> accepted, sent ACK 3
Received frame 4 -> accepted, sent ACK 4
Received frame 5 -> accepted, sent ACK 5
Transfer complete.
```

Read it together with the diagram in section 4: three frames (3, 4, 5) are discarded and later sent again.

## 8. Wireshark demo

**Same laptop (localhost).**

1. Open Wireshark, choose **Loopback: lo0** (traffic to 127.0.0.1 does not go through Wi-Fi). If no interfaces appear on macOS, install ChmodBPF from the Wireshark installer.
2. Start capture. Run Receiver, then Sender. Stop capture after "Transfer complete".
3. Filter: `tcp.port == 5002`. To see only packets carrying our messages: `tcp.port == 5002 && tcp.len > 0`.

**Two laptops (peer to peer).** Same Wi-Fi. On the Receiver laptop run `ifconfig en0`, note the `inet` address (e.g. 192.168.1.7), put it in place of `"127.0.0.1"` in `Sender.java`. Capture on **Wi-Fi: en0** with the same filter. Allow java through the macOS firewall prompt if it appears.

**What to point at.**

- **3-way handshake**: `[SYN]`, `[SYN, ACK]`, `[ACK]` between the Sender's random port and 5002.
- **Frames as TCP segments.** Click a packet with data and look at the bytes pane: `writeUTF` puts a 2 byte length first, so `FRAME 3` is `00 07 46 52 41 4d 45 20 33`, ASCII `..FRAME 3`.
- **The burst.** Several `FRAME` segments leave the Sender one after another without waiting for an ACK in between. That is the window in action (compare with experiment 5 where every frame waits for its ACK).
- **Our ACKs** (`..ACK 0`, `..ACK 1`) going the other way. These are application data, different from TCP's own `[ACK]` flag packets with Len = 0.
- **Go back.** After `FRAME 5` there is a 2 second gap in the Time column (the timeout), then `FRAME 2, 3, 4, 5` appear again. Frames 3, 4, 5 are visible twice in the capture.
- **Follow > TCP Stream** (right-click a packet) shows the whole exchange as text; good screenshot.
- **Teardown**: `[FIN, ACK]` packets at the end.

Note: since the Sender writes several frames back to back, TCP may sometimes pack two of our messages into one segment (Nagle's algorithm), e.g. `..FRAME 4..FRAME 5` in one packet. That is TCP being efficient, not a bug. Adding `s.setTcpNoDelay(true);` after creating the socket makes it send each message separately if you want a cleaner capture.

**The honest point.** Our Go-Back-N runs at the **application layer on top of TCP**. TCP is reliable, so frame 2 was never really lost; the Sender just skipped writing it. Wireshark therefore shows no "TCP Retransmission" warning; the resent frames are ordinary new TCP segments that happen to contain `FRAME 2` again. Real GBN would live at the data link layer or run over an unreliable channel such as UDP. Interestingly, TCP itself uses sliding windows internally, and you can see TCP's own window in each packet's "Window" field.

## 9. Writing it from scratch in the exam

**One base for all three experiments.** Experiments 5, 6 and 7 have identical socket setup; only the loop changes.

```java
// Receiver base (server)
ServerSocket ss = new ServerSocket(PORT);
Socket s = ss.accept();
DataInputStream din = new DataInputStream(s.getInputStream());
DataOutputStream dout = new DataOutputStream(s.getOutputStream());
while (true) {
    String msg = din.readUTF();
    if (msg.equals("END")) break;
    // ... parse frame number, decide, maybe dout.writeUTF("ACK " + x);
}
s.close(); ss.close();

// Sender base (client)
Scanner sc = new Scanner(System.in);   // n, w, lost
Socket s = new Socket("127.0.0.1", PORT);
DataInputStream din = new DataInputStream(s.getInputStream());
DataOutputStream dout = new DataOutputStream(s.getOutputStream());
s.setSoTimeout(2000);
// ... window loop
dout.writeUTF("END");
s.close();
```

**The GBN-specific part to memorise** is just this shape:

```
while (base < n) {
    while (next < base + w && next < n) { lose-or-send(next); next++; }
    try   { read ACK k;  base = k + 1; }
    catch (SocketTimeoutException e) { next = base; }
}
```

and on the receiver: `if (frame == expected) { ACK; expected++; } else discard;`

**Order to write.** Imports and `throws Exception`, Receiver fully (it is short), Sender inputs, socket setup, the two-step loop, `END`, close. Compile both, run Receiver first.

**Common mistakes.**
- Writing `next < w` instead of `next < base + w` (window never slides).
- Forgetting `next < n` (sends frames that do not exist).
- In the catch block writing `base = next` or resending only one frame: GBN must set `next = base`.
- Forgetting `lost = -1`, so frame 2 is lost forever.
- Receiver ACKing discarded frames with their own number (breaks the cumulative meaning).
- Starting Sender before Receiver (`Connection refused`) or reusing a port still held by an old process.

## 10. Viva questions

1. **Why is it called Go-Back-N?** On a timeout the sender goes back to the oldest unacknowledged frame and resends it and all frames after it, up to N frames.
2. **What is the sender and receiver window size in GBN?** Sender up to 2^m − 1, receiver exactly 1.
3. **Why can't the sender window be 2^m?** If all ACKs of a full window are lost, the resent first frame has the same number the receiver now expects for the next cycle, so a duplicate would be accepted as new data.
4. **What is a cumulative ACK?** ACK k means all frames up to k arrived. One ACK can confirm many frames, and a lost ACK is covered by a later one.
5. **What does the receiver do with out-of-order frames?** Discards them (receive window is 1), and either sends nothing or repeats the ACK of the last in-order frame. Ours sends nothing.
6. **How many timers does GBN need?** Logically one, for the oldest outstanding frame. When it expires everything from that frame is resent.
7. **How did you implement the timer?** `socket.setSoTimeout(2000)`; a `SocketTimeoutException` in `readUTF()` means time-out, and the catch sets `next = base`.
8. **Disadvantage of GBN?** Wastes bandwidth on noisy links: one lost frame forces many correctly received frames to be sent again.
9. **Advantage over Stop-and-Wait?** Pipelining: up to N frames in flight, efficiency N/(1+2a) instead of 1/(1+2a).
10. **What window size makes the link 100% utilised?** N ≥ 1 + 2a, i.e. the window must cover one round trip worth of frames (bandwidth-delay product).
11. **What is the bandwidth-delay product?** Bandwidth × RTT: how many bits fit in the pipe. The window should be at least this big to keep the sender busy.
12. **What is piggybacking?** Sending the ACK inside a data frame going the other way, instead of as a separate frame. Used in full duplex links; TCP does it.
13. **Does GBN use NAK?** Not normally; it relies on the timeout (some versions use NAK to trigger go-back early). NAK is typical of Selective Repeat.
14. **Where does the window "slide"?** When an ACK arrives, base moves to ack + 1, which frees slots on the right so new frames can be sent.
15. **What sequence numbers does your program use?** Plain frame numbers 0, 1, 2, ... for readability. A real m-bit protocol would use `frame % 2^m`.
16. **Which ARQ does TCP use?** Sliding window with cumulative ACKs like GBN, but it buffers out-of-order segments and with SACK resends only missing ones, closer to Selective Repeat.
17. **Is the loss real in your Wireshark capture?** No. TCP is reliable; our ARQ is simulated at the application layer and the "lost" frame was simply never written.
18. **GBN vs Selective Repeat in one line?** GBN: simple receiver, resends many frames. SR: complex receiver with buffer, resends only the lost one.
