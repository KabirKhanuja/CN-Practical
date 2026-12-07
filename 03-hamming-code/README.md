# Experiment 3: Hamming Code (error detection and correction)

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions for this practical
4. The big picture
5. Theory and the worked example
6. The code
7. Sample output (real runs)
8. Wireshark in detail
9. Viva questions

---

## 1. Aim

Write a program for error detection and correction for 7/8 bits ASCII codes using Hamming Codes. Demonstrate the packets captured traces using Wireshark Packet Analyzer Tool for peer to peer mode.

---

## 2. How to perform the practical

You need: Java, two terminal windows, Wireshark.
The lab PC might be Windows. Everything below works the same there; differences are noted.

### Sample inputs

| Run | Sender asks | You type | Receiver should print |
|---|---|---|---|
| 1 (no error) | `Enter a character:` | `A` | |
| | `Enter bit position to flip (1-11, 0 = no error):` | `0` | `Syndrome = 0 -> no error`, `character 'A'` |
| 2 (with error) | `Enter a character:` | `A` | |
| | `Enter bit position to flip ...` | `6` | `Syndrome = 6 -> error at position 6`, corrected `10010000100`, `character 'A'` |
| 3 (optional) | `Enter a character:` | `k` | |
| | `Enter bit position to flip ...` | `11` | `Syndrome = 11`, corrected `11001010100`, `character 'k'` |

Expected codeword for `A`: `10010000100`. With bit 6 flipped it becomes `10010100100`.

### Step 1: Make a folder

**Mac:**
```bash
mkdir hamming
cd hamming
```

**Windows (Command Prompt):**
```
mkdir hamming
cd hamming
```

### Step 2: Create `Receiver.java`

1. Open any editor: VS Code, Notepad, or `nano Receiver.java` on Mac.
2. Type in the Receiver code from section 6.
3. Save it as **`Receiver.java`**, exactly that name. The file name must match `public class Receiver`.

### Step 3: Create `Sender.java`

Same thing: type in the Sender code from section 6 and save it as **`Sender.java`**.

### Step 4: Compile both

```bash
javac Receiver.java Sender.java
```

- No output means success. You'll now have `Receiver.class` and `Sender.class` in the folder.
- If there are errors, javac tells you the file and line number. It's usually a missing `;` or `}`, or a typo.

### Step 5: Open Wireshark and start capturing (BEFORE running the programs)

1. Open **Wireshark**.
2. Pick the loopback interface. Both programs are on one machine and talk to `127.0.0.1`, which only goes through loopback.
   - **Mac:** double-click **Loopback: lo0**
   - **Windows:** double-click **Adapter for loopback traffic capture** (or "Npcap Loopback Adapter")
3. In the filter bar at the top, type `tcp.port == 5050` and press **Enter**. Now only our program's packets show up.

### Step 6: Run without error first

**Terminal 1:**
```bash
java Receiver
```
It prints `Waiting for sender on port 5050...` and waits.

**Terminal 2:**
```bash
java Sender
```
Type `A` and press Enter, then type `0` (no error) and press Enter.

- **Terminal 1** shows `Syndrome = 0 -> no error` and `character 'A'`.
- **📸 Screenshot both terminals.**

### Step 7: Run again with an error

The Receiver stops after one message, so start it again.

**Terminal 1:**
```bash
java Receiver
```

**Terminal 2:**
```bash
java Sender
```
Type `A`, then `6` (flip bit 6).

- **Terminal 2** shows `Sending : 10010100100`, the corrupted codeword.
- **Terminal 1** shows `Syndrome = 6 -> error at position 6`, the corrected code `10010000100`, and `character 'A'`.
- **📸 Screenshot both terminals.** This is the main output of the experiment.

### Step 8: Look at the packets in Wireshark

1. Click the red **Stop** square.
2. You'll see two groups of about 10 packets, one group per run:
   ```
   SYN                 -> sender says "let's connect"
   SYN, ACK            -> receiver says "ok"
   ACK                 -> connected (3-way handshake done)
   PSH, ACK  Len=13    -> ⭐ THE DATA: our codeword
   ACK                 -> receiver's TCP: "got it"
   FIN, ACK ... ACK    -> connection closed
   ```
3. Click the **PSH, ACK** packet of the second run. In the bottom pane (hex + text), the right side shows `..10010100100`.
4. **📸 Screenshot this**, with the packet selected and the codeword visible.
5. Optional, but a nice screenshot: right-click that packet → **Follow → TCP Stream**. A window shows the codeword as plain text.

### Step 9: Explain it to the examiner (what to say)

> "The sender converts 'A' to 7-bit ASCII, adds 4 parity bits at positions 1, 2, 4, 8 with even parity, and gets the 11-bit codeword. I flipped bit 6 to simulate noise. The receiver redid the parity checks: P2 and P4 failed, so the syndrome is 2 + 4 = 6. It flipped bit 6 back and got 'A'. In Wireshark you can see the TCP handshake, then this data packet carrying the corrupted codeword, then the connection closing. No resend request was sent, because Hamming corrects the error at the receiver itself."

### If something goes wrong

| Problem | Fix |
|---|---|
| `Connection refused` | Receiver isn't running. Start `java Receiver` first. |
| `Address already in use` | Port is busy. Wait a few seconds, or change `5050` to `6000` in **both** files, then compile again and change the Wireshark filter too. |
| `Could not find or load main class` | Run `javac` first, and run from inside the folder. Type `java Sender`, not `java Sender.java`. |
| Wrong letter at the receiver | Positions numbered from the wrong side. It must be `charAt(11 - pos)` and print from 11 down to 1. |
| Wireshark shows nothing | Wrong interface (must be loopback), or filter typo, or capture started after the programs ran. |
| Wireshark "no permission" (Mac) | Install/enable ChmodBPF (it comes with Wireshark), then reopen Wireshark. |

### Two laptops (only if the examiner asks for real peer-to-peer)

1. On the receiver laptop, find its IP: `ifconfig en0` (Mac) or `ipconfig` (Windows). Note the IPv4 address, e.g. `192.168.1.23`.
2. In `Sender.java`, change `"127.0.0.1"` to that IP. Compile again.
3. In Wireshark, capture on **Wi-Fi** (not loopback). The filter is the same.
4. If a firewall popup asks to allow Java, click Allow.

---

## 3. Important points / likely questions for this practical

- **Sender or receiver, who checks?** Only the receiver. The sender just adds parity bits.
- **Does the receiver ask for a resend?** No. Hamming corrects the bit itself (forward error correction). CRC would need a resend.
- **Why flip a bit on purpose?** Real errors almost never happen on one laptop, so we simulate noise.
- **Parity bits for 7 data bits?** 4, because 2^4 = 16 >= 7 + 4 + 1. Total 11 bits. For 8 data bits it's still 4 (12 bits).
- **Where are parity bits?** Positions 1, 2, 4, 8 (powers of 2), counted from the right.
- **What is the syndrome?** The sum of the parity checks that failed. 0 = no error, otherwise it's the position of the bad bit (6 = P2 + P4 failed).
- **Limit?** Corrects only 1-bit errors. A 2-bit error gives a wrong syndrome.
- **What did Wireshark show?** 3-way handshake, one PSH,ACK packet with the corrupted codeword `10010100100` in the payload (`00 0b` = length 11 written by `writeUTF`), then FIN. No resend packet.
- **Why TCP, not UDP?** Either works. TCP is reliable, so the only error is the one we simulate, and the handshake is visible. In real life Hamming works at the data link layer, below TCP/UDP.

---

## 4. The big picture

### Who does what?

There are two programs, running in two terminals (or on two laptops).

```
 SENDER                                   RECEIVER
 ------                                   --------
 only ENCODES                             CHECKS and CORRECTS
 (adds parity bits)                       (finds the bad bit and flips it back)

 'A'
  -> 7 data bits 1000001
  -> add 4 parity bits
  -> 10010000100
  -> flip one bit on purpose (fake noise)
  -> 10010100100  ----- network ----->    10010100100
                                          -> redo the parity checks
                                          -> syndrome = 6
                                          -> flip bit 6 back -> 10010000100
                                          -> remove parity bits -> 1000001 -> 'A'
```

**The checking happens only at the receiver.** The sender never checks anything. It just builds the codeword and sends it.

**Does the receiver tell the sender "bit 6 is wrong, send again"? No.** That's the whole point of Hamming code: the receiver can **fix the error by itself**, because the syndrome tells it exactly which bit is wrong. Nothing is sent back and nothing is resent. This is called **forward error correction (FEC)**.

Compare with CRC (experiment 4). CRC can only say "something is wrong", not where. So there the receiver **does** reply NAK and the sender **does** resend.

| | Hamming | CRC |
|---|---|---|
| Finds that there's an error? | Yes | Yes |
| Knows which bit? | Yes (syndrome) | No |
| Fixes it how? | Receiver flips the bit itself | Receiver asks the sender to resend |
| Anything sent back? | No | Yes (ACK/NAK) |

### Why does the sender flip a bit on purpose?

A real network almost never corrupts a bit, and on one laptop it never does. If we waited for real noise, the demo would never show a correction. So the sender **asks you which bit to flip** (or 0 for no error), to act like noise on the wire. This is a simulation, and it's fine to say so in the viva.

### What's inside each program

| Sender.java (client) | Receiver.java (server) |
|---|---|
| 1. Read a character, e.g. `A` → ASCII 65 | 1. Open port 5050 and wait for the sender |
| 2. Put its 7 bits into positions 3, 5, 6, 7, 9, 10, 11 | 2. Receive the 11-bit codeword |
| 3. Calculate P1, P2, P4, P8 (even parity) | 3. Redo the 4 parity checks; each failed one adds 1/2/4/8 to the **syndrome** |
| 4. Print the codeword | 4. Syndrome 0 = no error, else flip the bit at that position |
| 5. Ask which bit to flip (fake noise) | 5. Remove parity bits → turn the 7 bits back into a character |
| 6. Connect to the receiver and send | |

### What is Wireshark for?

Wireshark is like a **CCTV camera on the network**. It records every packet going in or out of your laptop and lets you open each one and look inside.

The programs' output only shows what the programs *say* happened. Wireshark is the **proof** that the codeword really left the sender as a packet, travelled over the network, and arrived at the receiver. In the data packet you can literally read `10010100100`, the codeword **with the error in it**. That proves the receiver got the wrong bits and fixed them on its own, with no resend.

---

## 5. Theory and the worked example

### How many parity bits?

For m data bits, pick the smallest r such that:
```
2^r  >=  m + r + 1
```

| Data bits m | Parity bits r | Total | Check |
|---|---|---|---|
| 4 | 3 | 7 (the classic (7,4) code) | 8 >= 8 |
| 7 (7-bit ASCII) | 4 | 11 | 16 >= 12 |
| 8 (8-bit ASCII / byte) | 4 | 12 | 16 >= 13 |

The `+1` is because the syndrome must also be able to say "no error" (value 0).

### Positions (class convention: numbered from the RIGHT)

```
Position : 11 10  9  8  7  6  5  4  3  2  1
Holds    : d7 d6 d5 P8 d4 d3 d2 P4 d1 P2 P1
```

Parity bits sit at powers of 2 (1, 2, 4, 8); data fills the rest.

### Which positions does each parity bit check?

Your paper method: P1 → check 1, skip 1. P2 → check 2, skip 2. P4 → check 4, skip 4. P8 → check 8, skip 8.

```
P1 checks 1, 3, 5, 7, 9, 11
P2 checks 2, 3, 6, 7, 10, 11
P4 checks 4, 5, 6, 7
P8 checks 8, 9, 10, 11
```

**The same rule in binary:** a parity bit p checks every position whose binary form has p's bit turned on.

```
pos  binary   checked by
 1   0001     P1
 2   0010        P2
 3   0011     P1 P2
 4   0100           P4
 5   0101     P1    P4
 6   0110        P2 P4
 7   0111     P1 P2 P4
 8   1000              P8
 9   1001     P1       P8
10   1010        P2    P8
11   1011     P1 P2    P8
```

This binary view is what the code uses: `(pos & p) != 0` means "position pos is checked by p". It's also why the syndrome works. Position 6 = `0110` is checked only by P2 and P4, so if exactly P2 and P4 fail, the bad bit must be 2 + 4 = 6.

### Worked example: encoding 'A' (even parity)

**Step 1.** `A` = 65 = `1000001`, so d7=1, d6=0, d5=0, d4=0, d3=0, d2=0, d1=1.

**Step 2.** Put the data in the non-parity positions:
```
Position : 11 10  9  8  7  6  5  4  3  2  1
Holds    : d7 d6 d5 P8 d4 d3 d2 P4 d1 P2 P1
Value    :  1  0  0  ?  0  0  0  ?  1  ?  ?
```

**Step 3.** Set each parity bit so its group has an **even** number of 1s:
```
P1: positions 3,5,7,9,11  = 1,0,0,0,1  -> two 1s  (even) -> P1 = 0
P2: positions 3,6,7,10,11 = 1,0,0,0,1  -> two 1s  (even) -> P2 = 0
P4: positions 5,6,7       = 0,0,0      -> zero 1s (even) -> P4 = 0
P8: positions 9,10,11     = 0,0,1      -> one 1   (odd)  -> P8 = 1
```

**Step 4.** Codeword:
```
Position : 11 10  9  8  7  6  5  4  3  2  1
Value    :  1  0  0  1  0  0  0  0  1  0  0     ->  10010000100
```

### Worked example: correcting an error

Noise flips position 6. The receiver gets `10010100100`:
```
Position : 11 10  9  8  7  6  5  4  3  2  1
Value    :  1  0  0  1  0  1  0  0  1  0  0
                          ^ flipped
```

The receiver recounts each group, **including** the parity bit itself. Even = OK (0), odd = failed (1):
```
C1: positions 1,3,5,7,9,11  = 0,1,0,0,0,1 -> 2 -> even -> C1 = 0
C2: positions 2,3,6,7,10,11 = 0,1,1,0,0,1 -> 3 -> odd  -> C2 = 1
C4: positions 4,5,6,7       = 0,0,1,0     -> 1 -> odd  -> C4 = 1
C8: positions 8,9,10,11     = 1,0,0,1     -> 2 -> even -> C8 = 0

Syndrome = C8 C4 C2 C1 = 0 1 1 0 = 6   -> bit 6 is wrong, flip it back
Corrected: 10010000100 -> data bits (11,10,9,7,6,5,3) = 1000001 = 'A'
```
Syndrome 0000 means no error.

### 8-bit variant (12-bit codeword)

For 8 data bits you still need 4 parity bits (16 >= 13). Data goes in positions 3, 5, 6, 7, 9, 10, 11, 12, and P8 now checks 8, 9, 10, 11, 12.

In the code:
- Change `11` to `12` everywhere.
- Make the array `new int[13]`.
- In the receiver, use `charAt(12 - pos)`.

### Limits

- The minimum Hamming distance is 3. So it can **correct 1-bit errors**, or **detect up to 2-bit errors**, but not both at once.
- With 2 errors, the syndrome points to a wrong position and the "correction" makes it worse. Adding one extra overall parity bit gives **SEC-DED** (single error correct, double error detect), which is used in ECC RAM.

---

## 6. The code

The Receiver is the server, so start it first. The Sender is the client.

**Port note:** use **5050**, not 5000. On a Mac, port 5000 is taken by AirPlay, so `new ServerSocket(5000)` fails with "Address already in use". On Windows lab PCs either works.

### Sender.java

```java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

    static final String RECEIVER_IP = "127.0.0.1";   // other laptop's IP for peer-to-peer
    static final int PORT = 5050;   // not 5000: macOS AirPlay Receiver uses 5000

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a character: ");
        char ch = sc.next().charAt(0);
        int ascii = ch;

        // h[1..11] holds the codeword. Position 1 is the RIGHTMOST bit.
        int[] h = new int[12];

        // 1) Put the 7 data bits in the non-parity positions (3,5,6,7,9,10,11), LSB first
        for (int pos = 1; pos <= 11; pos++) {
            if (pos == 1 || pos == 2 || pos == 4 || pos == 8) continue;   // parity places
            h[pos] = ascii % 2;
            ascii = ascii / 2;
        }

        // 2) Parity bit p (1,2,4,8) checks every position whose binary has p's bit set. Even parity.
        for (int p = 1; p <= 8; p = p * 2) {
            int count = 0;
            for (int pos = 1; pos <= 11; pos++) {
                if ((pos & p) != 0 && pos != p) count += h[pos];
            }
            h[p] = count % 2;
        }

        String code = "";
        for (int pos = 11; pos >= 1; pos--) code += h[pos];       // print position 11 ... 1
        System.out.println("7-bit ASCII of '" + ch + "' : " + Integer.toBinaryString(ch));
        System.out.println("Hamming code (pos 11..1): " + code);

        // 3) Simulate a channel error
        System.out.print("Enter bit position to flip (1-11, 0 = no error): ");
        int e = sc.nextInt();
        if (e >= 1 && e <= 11) {
            h[e] = 1 - h[e];
            code = "";
            for (int pos = 11; pos >= 1; pos--) code += h[pos];
        }
        System.out.println("Sending : " + code);

        // 4) Send over TCP
        Socket socket = new Socket(RECEIVER_IP, PORT);
        DataOutputStream dout = new DataOutputStream(socket.getOutputStream());
        dout.writeUTF(code);
        dout.flush();
        socket.close();
    }
}
```

### Receiver.java

```java
import java.io.*;
import java.net.*;

public class Receiver {

    static final int PORT = 5050;   // not 5000: macOS AirPlay Receiver uses 5000

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket socket = server.accept();
        DataInputStream din = new DataInputStream(socket.getInputStream());

        String code = din.readUTF();
        System.out.println("Received (pos 11..1): " + code);

        // Leftmost char is position 11, rightmost is position 1
        int[] h = new int[12];
        for (int pos = 1; pos <= 11; pos++) h[pos] = code.charAt(11 - pos) - '0';

        // 1) Recheck each parity group. Odd count = that check failed -> add p to syndrome
        int syndrome = 0;
        for (int p = 1; p <= 8; p = p * 2) {
            int count = 0;
            for (int pos = 1; pos <= 11; pos++) {
                if ((pos & p) != 0) count += h[pos];
            }
            if (count % 2 != 0) syndrome += p;
        }

        // 2) Syndrome = position of the wrong bit (0 means no error)
        if (syndrome == 0) {
            System.out.println("Syndrome = 0 -> no error");
        } else {
            System.out.println("Syndrome = " + syndrome + " -> error at position " + syndrome);
            h[syndrome] = 1 - h[syndrome];
            String fixed = "";
            for (int pos = 11; pos >= 1; pos--) fixed += h[pos];
            System.out.println("Corrected code      : " + fixed);
        }

        // 3) Take the data bits back out (position 11 is the MSB)
        int ascii = 0;
        for (int pos = 11; pos >= 1; pos--) {
            if (pos == 1 || pos == 2 || pos == 4 || pos == 8) continue;
            ascii = ascii * 2 + h[pos];
        }
        System.out.println("Data bits = " + Integer.toBinaryString(ascii) + " -> character '" + (char) ascii + "'");

        socket.close();
        server.close();
    }
}
```

### What each block does

**Sender**

1. **Read a character.** `sc.next().charAt(0)` takes the first character typed. `int ascii = ch;` gives its ASCII number (A = 65).
2. **Place the data bits.** Walk positions 1 to 11 and skip 1, 2, 4, 8 (parity places). At every other position, put `ascii % 2` (the lowest bit), then do `ascii = ascii / 2`.
   - This is the normal "decimal to binary" method. It produces bits from right to left, which matches our numbering: d1 lands at position 3 and d7 at position 11.
3. **Compute parity.** `p` goes 1, 2, 4, 8.
   - `(pos & p) != 0` is the skip/check rule (see section 5). For example, `6 & 2 = 2`, so 6 is in P2's group; `6 & 1 = 0`, so it isn't in P1's.
   - Count the 1s in the group, not counting `p` itself. `h[p] = count % 2` makes the total even.
4. **Show the codeword.** Print positions 11 down to 1, so position 1 ends up on the right.
5. **Fake an error.** The user types a position, and `h[e] = 1 - h[e]` flips it (0→1 or 1→0). Then rebuild the string.
6. **Send.** `new Socket(ip, port)` connects to the receiver, and `writeUTF(code)` sends the string.

**Receiver**

1. **Wait.** `new ServerSocket(5050)` opens the port and `accept()` waits for the sender. Then `readUTF()` reads the codeword.
2. **Unpack.** Put the string into `h[1..11]`.
   - The leftmost character (index 0) is position 11, so position `pos` is at index `11 - pos`.
   - `- '0'` turns the character `'1'` into the number 1.
3. **Syndrome.** For each `p`, count the 1s in its group, this time **including** `p` itself. If the count is odd, that check failed, so add `p` to the syndrome. The total is the bad position.
4. **Correct.** If the syndrome isn't 0, flip `h[syndrome]`.
5. **Extract the data.** Walk positions 11 down to 1, skip the parity positions, and do `ascii = ascii * 2 + bit` (binary to decimal). Print `(char) ascii`.

---

## 7. Sample output (real runs)

### No error

Sender:
```
Enter a character: A
7-bit ASCII of 'A' : 1000001
Hamming code (pos 11..1): 10010000100
Enter bit position to flip (1-11, 0 = no error): 0
Sending : 10010000100
```

Receiver:
```
Waiting for sender on port 5050...
Received (pos 11..1): 10010000100
Syndrome = 0 -> no error
Data bits = 1000001 -> character 'A'
```

### Error at position 6

Sender:
```
Enter a character: A
7-bit ASCII of 'A' : 1000001
Hamming code (pos 11..1): 10010000100
Enter bit position to flip (1-11, 0 = no error): 6
Sending : 10010100100
```

Receiver:
```
Waiting for sender on port 5050...
Received (pos 11..1): 10010100100
Syndrome = 6 -> error at position 6
Corrected code      : 10010000100
Data bits = 1000001 -> character 'A'
```

### 'k', error at position 11

Sender:
```
Enter a character: k
7-bit ASCII of 'k' : 1101011
Hamming code (pos 11..1): 11001010100
Enter bit position to flip (1-11, 0 = no error): 11
Sending : 01001010100
```

Receiver:
```
Waiting for sender on port 5050...
Received (pos 11..1): 01001010100
Syndrome = 11 -> error at position 11
Corrected code      : 11001010100
Data bits = 1101011 -> character 'k'
```

---

## 8. Wireshark in detail

### The full packet list (real capture of the error-at-6 run, on lo0)

```
No. Source     Destination  Info
1   127.0.0.1  127.0.0.1    58003 -> 5050 [SYN]              <- handshake 1
2   127.0.0.1  127.0.0.1    5050 -> 58003 [SYN, ACK]         <- handshake 2
3   127.0.0.1  127.0.0.1    58003 -> 5050 [ACK]              <- handshake 3
4   127.0.0.1  127.0.0.1    [TCP Window Update] 5050 -> 58003 [ACK]
5   127.0.0.1  127.0.0.1    58003 -> 5050 [PSH, ACK] Len=13  <- OUR DATA
6   127.0.0.1  127.0.0.1    5050 -> 58003 [ACK] Ack=14       <- receiver ACKs the 13 bytes
7   127.0.0.1  127.0.0.1    58003 -> 5050 [FIN, ACK]         <- sender closes
8   127.0.0.1  127.0.0.1    5050 -> 58003 [ACK]
9   127.0.0.1  127.0.0.1    5050 -> 58003 [FIN, ACK]         <- receiver closes
10  127.0.0.1  127.0.0.1    58003 -> 5050 [ACK]
```

### The data packet (packet 5), bottom pane

The last 13 bytes are our data:
```
00 0b 31 30 30 31 30 31 30 30 31 30 30      ..10010100100
```

### What each part means

- **Packets 1–3: TCP 3-way handshake** (SYN, SYN-ACK, ACK). The connection is set up before any data is sent.
  - 58003 is a random ("ephemeral") port the OS gave the sender. 5050 is our receiver's port.
- **Packet 5: our data.** Flags PSH, ACK, with `Len=13`.
  - `00 0b` is a 2-byte length that `writeUTF` adds in front of the string: 0x0b = 11 characters.
  - Then come 11 bytes of `31` and `30`, the ASCII codes of the characters `'1'` and `'0'`. The text column on the right shows `10010100100`, the codeword **with the error at position 6**.
- **Packet 6: ACK.** `Ack=14` means 1 + 13 bytes were received. This is TCP's own acknowledgement, not something our program sends.
- **Packets 7–10: teardown.** Each side sends FIN and gets an ACK (4-way close).

### Extra points if asked

- We send the bits as text characters, so they're easy to read in Wireshark. A real system would pack the 11 bits into 2 bytes.
- Loopback (lo0) has no Ethernet header, just a 4-byte "Null/Loopback" header. On Wi-Fi (two laptops) you'd also see an Ethernet header with MAC addresses.
- There's no packet going back that asks for a resend. That's visible proof of forward error correction.

---

## 9. Viva questions

1. **What is Hamming code?** An error-correcting code that adds r parity bits at power-of-2 positions so the receiver can find and fix a single-bit error.
2. **How many parity bits for m data bits?** The smallest r with 2^r >= m + r + 1. For 7 bits, r = 4 (11 total). For 8 bits, r = 4 (12 total).
3. **Why are the parity bits at positions 1, 2, 4, 8?** Each of those positions has only one 1 in binary, so each parity bit belongs to exactly one check group, and the failed checks add up to the error position.
4. **What is the syndrome?** The binary number made from the parity check results (C8 C4 C2 C1). 0 means no error; otherwise it's the error position.
5. **Where is the error checked: sender or receiver?** Receiver. The sender only adds the parity bits.
6. **Does the receiver ask the sender to resend?** No. Hamming corrects the error at the receiver itself (forward error correction). CRC would need a resend.
7. **Even vs odd parity?** Even: the total number of 1s in the group (including the parity bit) is even. Odd: the total is odd. We used even.
8. **What is Hamming distance? What's the minimum distance of this code?** The number of bit positions in which two codewords differ. Hamming code has d_min = 3.
9. **How many errors can it detect / correct?** Detect d_min − 1 = 2. Correct (d_min − 1)/2 = 1.
10. **What happens with a 2-bit error?** The syndrome isn't zero but points to the wrong bit, so the receiver "corrects" the wrong bit. The fix is SEC-DED (one extra overall parity bit).
11. **Error detection vs error correction?** Detection only knows something is wrong (parity, checksum, CRC). Correction also knows where (Hamming), so no retransmission is needed.
12. **Where is Hamming code used?** ECC memory (RAM), satellite/space links, storage. Anywhere retransmission is expensive or impossible.
13. **Single parity bit vs Hamming?** One parity bit detects any odd number of bit errors but can't locate them. Hamming uses multiple parity bits to locate one error.
14. **Hamming vs CRC?** Hamming corrects single-bit errors with small overhead for small data. CRC only detects, but catches burst errors very well, which is why it's used in Ethernet frames.
15. **Which OSI layer does error control belong to?** The Data Link Layer. The transport layer also has end-to-end checksums.
16. **What is code rate / redundancy?** Code rate = m/n, so 7/11 for 7-bit ASCII. Redundancy = r/n = 4/11.
17. **Why did you use TCP? What did you see in Wireshark?** TCP gives a reliable connection that's easy to use with Java sockets. In Wireshark: the 3-way handshake (SYN, SYN-ACK, ACK), one PSH/ACK data packet with our codeword visible as text, then the FIN/ACK teardown.
18. **What are the 2 extra bytes `00 0b` in the payload?** `writeUTF` sends a 2-byte length before the string: 0x0b = 11 characters.
19. **Why capture on loopback and not Wi-Fi?** Traffic to 127.0.0.1 never reaches the network card; it stays inside the laptop. With two laptops you'd capture on Wi-Fi.
20. **What is a burst error?** Two or more bits in a row corrupted. Plain Hamming can't correct it; interleaving, CRC or Reed-Solomon is used instead.
