# Experiment 4: CRC (Cyclic Redundancy Check)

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

Write a program for error detection and correction using CRC. Demonstrate the packets captured traces using Wireshark Packet Analyzer Tool for peer to peer mode.

---

## 2. How to perform the practical

Files needed: `Receiver.java`, `Sender.java` (both in this folder, also printed in section 6). Port: **5050**.
Tools: Java, two terminal windows, Wireshark.
The lab PC might be Windows. Everything below works the same there; differences are noted.

### Sample inputs

| Run | Sender asks | You type | What should happen |
|---|---|---|---|
| 1 (no error) | `Enter data bits:` | `100100` | |
| | `Enter generator (divisor):` | `1101` | CRC remainder `001`, codeword `100100001` |
| | `Enter bit position to flip (1 = leftmost, 0 = no error):` | `0` | Receiver: remainder `000`, sends ACK |
| 2 (with error) | `Enter data bits:` | `100100` | |
| | `Enter generator (divisor):` | `1101` | same codeword `100100001` |
| | `Enter bit position to flip ...` | `3` | sends `101100001`, Receiver: remainder `110`, NAK, sender resends, then ACK |

The Receiver asks nothing. You only type into the Sender.

### Step 1: Make a folder

Same on Mac and Windows (Command Prompt):
```
mkdir crc
cd crc
```

### Step 2: Create the two files

1. Open any editor (VS Code, Notepad, or `nano Receiver.java` on Mac).
2. Copy the code of `Receiver.java` and save it as **`Receiver.java`**.
3. Copy the code of `Sender.java` and save it as **`Sender.java`**.

The file name must match the class name (`public class Receiver`, `public class Sender`).

### Step 3: Compile both

```
javac Receiver.java Sender.java
```

No output means success. You now have `Receiver.class` and `Sender.class`.

### Step 4: Open Wireshark and start capturing (BEFORE running the programs)

1. Open **Wireshark**.
2. Pick the loopback interface (both programs talk to `127.0.0.1`):
   - **Mac:** double-click **Loopback: lo0**
   - **Windows:** double-click **Adapter for loopback traffic capture** (or "Npcap Loopback Adapter")
3. In the filter bar type `tcp.port == 5050` and press **Enter**.

### Step 5: Run 1, no error

**Terminal 1** (Receiver first, it is the server):
```
java Receiver
```
```
Waiting for sender on port 5050...
```

**Terminal 2:**
```
java Sender
```
Type `100100`, `1101`, `0` (see Sample inputs).

Terminal 2 ends with:
```
Codeword     : 100100001
Sent         : 100100001
Receiver says: ACK
```
Terminal 1 shows:
```
Received 100100001  remainder = 000
No error. Data = 100100 -> sending ACK
```
**📸 Screenshot both terminals.**

### Step 6: Run 2, with an error (the main demo)

The Receiver stops after the ACK, so start it again.

**Terminal 1:** `java Receiver`
**Terminal 2:** `java Sender`, then type `100100`, `1101`, `3`.

Terminal 2 (Sender):
```
Data + zeros : 100100000
CRC remainder: 001
Codeword     : 100100001
Enter bit position to flip (1 = leftmost, 0 = no error): 3
Sent         : 101100001
Receiver says: NAK
Resent       : 100100001
Receiver says: ACK
```
Terminal 1 (Receiver):
```
Received 101100001  remainder = 110
Error detected -> sending NAK (please resend)
Received 100100001  remainder = 000
No error. Data = 100100 -> sending ACK
```
**📸 Screenshot both terminals.** This shows detection (remainder `110`), NAK, and the resend.

### Wireshark: what to point at

1. Click the red **Stop** square.
2. Tip: change the filter to `tcp.port == 5050 && tcp.len > 0` to hide the empty TCP packets and see only our messages.
3. In the second group of packets (Run 2) you will see, in order:
   ```
   SYN / SYN, ACK / ACK          -> 3-way handshake
   PSH, ACK  Len=6               -> generator  "..1101"
   PSH, ACK  Len=11              -> ⭐ codeword WITH error  "..101100001"
   PSH, ACK  Len=5  (from 5050)  -> ⭐ our "..NAK"
   PSH, ACK  Len=11              -> ⭐ resent good codeword  "..100100001"
   PSH, ACK  Len=5  (from 5050)  -> our "..ACK"
   FIN, ACK ... ACK              -> connection closed
   ```
4. Click the first Len=11 packet. In the bottom pane, the right side shows `..101100001`. The first two bytes `00 09` are the length (9 characters) that `writeUTF` adds. **📸 Screenshot.**
5. Click the NAK packet, then the resent Len=11 packet (`..100100001`). **📸 Screenshot** the resend.
6. Nice extra: right-click any of these → **Follow → TCP Stream**. The whole conversation shows as text: `1101`, `101100001`, `NAK`, `100100001`, `ACK`. **📸 Screenshot.**

Say clearly: the `NAK` and `ACK` here are **our program's messages** (text inside the payload), not TCP's own ACK flag. TCP's ACK flag is in the header of almost every packet. Sometimes TCP may merge two small messages into one packet; that is normal.

### What to say to the examiner

> "The sender and receiver agree on the generator 1101, which has degree 3, so I append 3 zeros to the data 100100 and do mod-2 (XOR) division. The remainder 001 is the CRC, so the codeword is 100100001. I flipped bit 3 to simulate noise. The receiver divided 101100001 by 1101 and got remainder 110, which is not zero, so it detected an error and sent NAK. CRC cannot tell which bit is wrong, so the correction is done by retransmission: the sender resent the good codeword, the remainder was 000 and the receiver sent ACK. In Wireshark you can see the handshake, the corrupted codeword, our NAK, the resent codeword, our ACK, and the FIN teardown."

### If something goes wrong

| Problem | Fix |
|---|---|
| `Connection refused` | Receiver isn't running. Start `java Receiver` first. |
| `Address already in use` | Old Receiver still running. Close it (Ctrl+C) or wait a few seconds. Or change `5050` to `6000` in **both** files, compile again, and change the Wireshark filter. |
| `cannot find symbol ... repeat` when compiling | Lab PC has old Java (8). Replace `"0".repeat(gen.length() - 1)` with a loop: `String z = ""; for (int k = 1; k < gen.length(); k++) z += "0";` and use `data + z`. |
| `Could not find or load main class` | Compile first, run from inside the folder, type `java Sender` (not `java Sender.java`). |
| Wrong remainder (not `001`) | Appended `gen.length()` zeros instead of `gen.length() - 1`, or forgot the `if (r[i] == '1')` check. |
| `ArrayIndexOutOfBoundsException` | Loop must be `i <= r.length - gen.length()`. |
| Receiver says no error even with a flip | Receiver must divide the **whole** received codeword, not just the data part. |
| Programs hang | Both sides are waiting to read. The sender must write first, then read the reply. |
| Wireshark shows nothing | Wrong interface (must be loopback), filter typo, or capture started after the run. |
| Wireshark "no permission" (Mac) / no loopback adapter (Windows) | Mac: enable ChmodBPF (comes with Wireshark). Windows: Npcap must be installed with loopback support. |

### Two laptops (only if the examiner asks for real peer-to-peer)

1. On the receiver laptop find its IP: `ifconfig en0` (Mac) or `ipconfig` (Windows). Note the IPv4 address, e.g. `192.168.1.23`.
2. In `Sender.java`, set `RECEIVER_IP` to that IP. Compile again.
3. In Wireshark capture on **Wi-Fi** (not loopback). Same filter.
4. If a firewall popup asks to allow Java, click Allow.

---

## 3. Important points / likely questions for this practical

- **Why append 3 zeros?** The generator `1101` has 4 bits (degree 3), so the remainder is 3 bits. The zeros make room for it.
- **What is mod-2 division?** Long division where subtraction is XOR. No carries, no borrows.
- **How does the receiver decide?** It divides the whole received codeword by the generator. Remainder `000` = no error, anything else = error.
- **Can CRC correct errors?** No, it only detects. Correction is done by asking for a resend (NAK + retransmission, i.e. ARQ). Hamming is the one that corrects by itself.
- **Why did the sender flip a bit?** To simulate noise. On one laptop, real errors never happen.
- **Generator as a polynomial?** `1101` = x^3 + x^2 + 1.
- **Where is CRC used for real?** Ethernet and Wi-Fi use CRC-32 in the frame trailer (FCS). It is a data link layer job.
- **Why can't we see Ethernet's CRC in Wireshark?** The network card checks and removes the 4-byte FCS before Wireshark sees the frame. Loopback has no Ethernet frame at all.
- **Our ACK/NAK vs TCP ACK?** Ours are text in the payload. TCP's ACK is a flag in the TCP header that acknowledges bytes automatically.
- **What did Wireshark show?** Handshake, the corrupted codeword `101100001`, our `NAK`, the resent `100100001`, our `ACK`, then FIN.

---

## 4. The idea in plain English

Think of a shopkeeper sending a box of 100100 sweets. To be sure nothing gets lost, he and the customer agree on a secret number beforehand, say 13. He adds a few extra sweets so the total divides **exactly** by 13. If the customer counts the box and it does not divide by 13, something went wrong on the way.

CRC is the same idea, but with bits and a special kind of division called **mod-2 division**, where subtraction is just XOR (no borrows, no carries).

- Sender and receiver agree on a **generator** (divisor), e.g. `1101`. It has 4 bits, so the CRC will be 3 bits.
- **Sender:** take the data `100100`, add 3 zeros -> `100100000`, divide by `1101`, keep the 3-bit **remainder** `001`. Replace the zeros with it: codeword `100100001`. This codeword now divides exactly by `1101` (remainder 000).
- **Receiver:** divide whatever arrives by `1101`. Remainder `000` -> accept. Anything else -> an error happened.

```
 Sender.java                                               Receiver.java
 -----------                                               -------------
 data 100100, gen 1101
 100100 + 000 -> divide -> rem 001
 codeword 100100001
 (user flips bit 3 to fake noise)
 101100001  ======= TCP port 5050 =====================>  101100001 / 1101 -> rem 110
                                                           not zero -> ERROR
            <====================================== "NAK"
 resend 100100001 ====================================>   100100001 / 1101 -> rem 000
            <====================================== "ACK"  OK, data = 100100
```

**Important honesty point:** CRC only **detects** errors. It cannot tell **which** bit is wrong. So how does the aim say "correction"? In real networks the receiver simply asks for the frame again (or the sender times out and resends). That is **ARQ** (Automatic Repeat reQuest). Our program shows exactly that: the receiver replies NAK and the sender resends the good copy. "Correction by retransmission". If an examiner asks "can CRC correct?", say: "Not in normal use. It detects, and correction is done by retransmission. Hamming code is the one that corrects."

## 5. Theory you need

### Bits as polynomials

A bit string is written as a polynomial: each 1 is a power of x, counting from the right starting at 0.

```
1101   = 1*x^3 + 1*x^2 + 0*x^1 + 1*x^0  = x^3 + x^2 + 1
100100 = x^5 + x^2
```

The **degree** of the generator (highest power) = r = number of CRC bits. For `1101`, r = 3.

### Why append n-1 zeros?

If the generator has n bits, its degree is r = n - 1 and the remainder is always at most r bits. Appending r zeros is the same as multiplying the data by x^r: it **makes room** at the end for the remainder. Then data * x^r + remainder is exactly divisible by the generator (in mod-2, adding the remainder is the same as subtracting it).

### Mod-2 division rules

- XOR: 0^0 = 0, 1^1 = 0, 0^1 = 1, 1^0 = 1. No carries, no borrows.
- At each step look at the leading bit: if 1, XOR with the generator; if 0, XOR with all zeros (i.e. just move on).
- Drop the leading bit (now 0), bring down the next bit, repeat until all bits are used.

### Full worked example: data 100100, generator 1101

```
                1 1 1 1 0 1        <- quotient (we don't need it)
          ___________________
   1101  )  1 0 0 1 0 0 0 0 0      <- 100100 followed by 3 zeros
            1 1 0 1                   leading 1 -> XOR 1101
            -------
              1 0 0 0              <- drop leading 0, bring down next bit
              1 1 0 1
              -------
                1 0 1 0
                1 1 0 1
                -------
                  1 1 1 0
                  1 1 0 1
                  -------
                    0 1 1 0        <- leading bit is 0 -> XOR 0000
                    0 0 0 0
                    -------
                      1 1 0 0
                      1 1 0 1
                      -------
                        0 0 1      <- REMAINDER = CRC
```

Codeword = `100100` + `001` = **`100100001`**.

Receiver check (no error): `100100001 / 1101` gives remainder `000` -> accept.

Receiver check (bit 3 from the left flipped, `101100001`): the program gives remainder `110` -> not zero -> error detected.

### What errors does CRC catch? (generator of degree r)

| Error type | Detected? |
|---|---|
| All single-bit errors | Yes, if the generator has at least 2 terms (x^r and 1) |
| All double-bit errors | Yes, if the generator does not divide x^t + 1 for t up to the frame length |
| All odd numbers of bit errors | Yes, if (x + 1) is a factor of the generator |
| All burst errors of length <= r | Yes |
| Burst of length r + 1 | With probability 1 - (1/2)^(r-1) |
| Longer bursts | With probability 1 - (1/2)^r |

Our toy generator `1101` = x^3 + x^2 + 1 has value 1 at x = 1 (1+1+1 = 1 in mod 2), so (x+1) is **not** a factor; it does not guarantee catching every odd error. Real generators are chosen carefully.

### Standard generators

| Name | Polynomial | Used in |
|---|---|---|
| CRC-8 | x^8 + x^2 + x + 1 | ATM cell header (HEC) |
| CRC-16-CCITT | x^16 + x^12 + x^5 + 1 | HDLC, Bluetooth, X.25 |
| CRC-32 | x^32 + x^26 + x^23 + x^22 + x^16 + x^12 + x^11 + x^10 + x^8 + x^7 + x^5 + x^4 + x^2 + x + 1 (0x04C11DB7) | Ethernet FCS, Wi-Fi, ZIP, PNG |

### Parity vs Checksum vs CRC vs Hamming

| Method | Detects | Corrects? | Typical use |
|---|---|---|---|
| Single parity | Any odd number of bit errors | No | Serial links, simple memory |
| Checksum (16-bit one's complement sum) | Most errors, weaker than CRC | No | IP header, TCP, UDP |
| CRC | All bursts <= r, all single-bit, very strong | No (retransmit) | Ethernet, Wi-Fi, HDLC (Data Link) |
| Hamming | All 1-bit and 2-bit errors | Yes, 1-bit | ECC RAM, FEC |

## 6. Solution

Two files. Receiver is the server (start it first). Sender is the client. The `divide()` method is identical in both.

> Port note: we use **5050**, not 5000. On macOS, port 5000 is taken by the AirPlay Receiver, so a server on 5000 fails with "Address already in use".

### Sender.java

```java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

    static final String RECEIVER_IP = "127.0.0.1";   // other laptop's IP for peer-to-peer
    static final int PORT = 5050;                     // not 5000: macOS AirPlay Receiver uses 5000

    // Mod-2 (XOR) long division. Returns the remainder (last gen.length()-1 bits).
    static String divide(String dividend, String gen) {
        char[] r = dividend.toCharArray();
        for (int i = 0; i <= r.length - gen.length(); i++) {
            if (r[i] == '1') {                            // leading bit 1 -> XOR with generator
                for (int j = 0; j < gen.length(); j++) {
                    r[i + j] = (r[i + j] == gen.charAt(j)) ? '0' : '1';
                }
            }                                             // leading bit 0 -> skip (XOR with 000..)
        }
        return new String(r).substring(r.length - (gen.length() - 1));
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter data bits: ");
        String data = sc.next();
        System.out.print("Enter generator (divisor): ");
        String gen = sc.next();

        // 1) Append (n-1) zeros, divide, append remainder
        String padded = data + "0".repeat(gen.length() - 1);
        String crc = divide(padded, gen);
        String codeword = data + crc;
        System.out.println("Data + zeros : " + padded);
        System.out.println("CRC remainder: " + crc);
        System.out.println("Codeword     : " + codeword);

        // 2) Simulate a channel error
        System.out.print("Enter bit position to flip (1 = leftmost, 0 = no error): ");
        int e = sc.nextInt();
        char[] c = codeword.toCharArray();
        if (e >= 1 && e <= c.length) c[e - 1] = (c[e - 1] == '0') ? '1' : '0';
        String sent = new String(c);

        // 3) Send generator + codeword over TCP, then wait for ACK / NAK
        Socket socket = new Socket(RECEIVER_IP, PORT);
        DataInputStream din = new DataInputStream(socket.getInputStream());
        DataOutputStream dout = new DataOutputStream(socket.getOutputStream());
        dout.writeUTF(gen);
        dout.writeUTF(sent);
        System.out.println("Sent         : " + sent);

        String reply = din.readUTF();
        System.out.println("Receiver says: " + reply);
        if (reply.equals("NAK")) {                        // "correction" = retransmit the good copy
            dout.writeUTF(codeword);
            System.out.println("Resent       : " + codeword);
            System.out.println("Receiver says: " + din.readUTF());
        }
        socket.close();
    }
}
```

### Receiver.java

```java
import java.io.*;
import java.net.*;

public class Receiver {

    static final int PORT = 5050;

    // Same mod-2 division as the sender
    static String divide(String dividend, String gen) {
        char[] r = dividend.toCharArray();
        for (int i = 0; i <= r.length - gen.length(); i++) {
            if (r[i] == '1') {
                for (int j = 0; j < gen.length(); j++) {
                    r[i + j] = (r[i + j] == gen.charAt(j)) ? '0' : '1';
                }
            }
        }
        return new String(r).substring(r.length - (gen.length() - 1));
    }

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(PORT);
        System.out.println("Waiting for sender on port " + PORT + "...");
        Socket socket = server.accept();
        DataInputStream din = new DataInputStream(socket.getInputStream());
        DataOutputStream dout = new DataOutputStream(socket.getOutputStream());

        String gen = din.readUTF();
        while (true) {
            String code = din.readUTF();
            String rem = divide(code, gen);
            System.out.println("Received " + code + "  remainder = " + rem);

            if (rem.contains("1")) {                       // non-zero remainder
                System.out.println("Error detected -> sending NAK (please resend)");
                dout.writeUTF("NAK");
            } else {
                String data = code.substring(0, code.length() - (gen.length() - 1));
                System.out.println("No error. Data = " + data + " -> sending ACK");
                dout.writeUTF("ACK");
                break;
            }
        }
        socket.close();
        server.close();
    }
}
```

### Walkthrough, block by block

**`divide(dividend, gen)` (both files)**

1. Copy the dividend into a `char[]` so we can change bits in place.
2. Outer loop `i` slides the generator from left to right. It stops when the generator would hang off the end (`i <= length - gen.length()`).
3. If the bit at `i` is `'1'`, XOR the generator into `r[i..i+n-1]`. "XOR of two chars" is written as: same -> `'0'`, different -> `'1'`. If the bit is `'0'`, do nothing (that is the "XOR with 0000" step).
4. When the loop ends, everything except the last `n-1` chars is 0. Those last `n-1` chars are the remainder, returned by `substring`.

**Sender**

1. Read data and generator from the keyboard.
2. `"0".repeat(gen.length() - 1)` makes the n-1 zeros. Divide to get the CRC, then `codeword = data + crc`.
3. Ask for a position to flip (1 = leftmost). Flip that char in a copy (`sent`); keep `codeword` as the good copy.
4. Connect, send the generator and then `sent` with `writeUTF`. (In real life the generator is fixed by the standard, e.g. CRC-32 for Ethernet; we send it just so you don't have to type it twice.)
5. Read the reply. If `NAK`, resend the good `codeword` and print the second reply.

**Receiver**

1. `ServerSocket(5050)`, `accept()`, open input and output streams.
2. Read the generator once. Then loop: read a codeword, divide it.
3. If the remainder contains any `1`, it is an error: send `NAK` and wait for the next copy.
4. If the remainder is all zeros, strip the last n-1 bits to get the data, send `ACK` and stop.

## 7. How to run

Two terminals in this folder.

Terminal 1:

```bash
javac Receiver.java Sender.java
java Receiver
```

Terminal 2:

```bash
java Sender
```

(Clean up afterwards with `rm *.class`.)

### Real output: no error

Sender:

```
Enter data bits: 100100
Enter generator (divisor): 1101
Data + zeros : 100100000
CRC remainder: 001
Codeword     : 100100001
Enter bit position to flip (1 = leftmost, 0 = no error): 0
Sent         : 100100001
Receiver says: ACK
```

Receiver:

```
Waiting for sender on port 5050...
Received 100100001  remainder = 000
No error. Data = 100100 -> sending ACK
```

### Real output: error at bit 3, detected and retransmitted

Sender:

```
Enter data bits: 100100
Enter generator (divisor): 1101
Data + zeros : 100100000
CRC remainder: 001
Codeword     : 100100001
Enter bit position to flip (1 = leftmost, 0 = no error): 3
Sent         : 101100001
Receiver says: NAK
Resent       : 100100001
Receiver says: ACK
```

Receiver:

```
Waiting for sender on port 5050...
Received 101100001  remainder = 110
Error detected -> sending NAK (please resend)
Received 100100001  remainder = 000
No error. Data = 100100 -> sending ACK
```

## 8. Wireshark demo

### Same laptop

1. Open **Wireshark**. Double-click **Loopback: lo0** (127.0.0.1 traffic only shows up there).
2. Display filter: `tcp.port == 5050`, press Enter.
3. Run `java Receiver`, then `java Sender` with `100100`, `1101`, flip `3`.
4. Stop the capture.

### Two laptops (peer to peer)

1. On the receiver laptop: `ifconfig en0`, note the `inet` IP (e.g. `192.168.1.23`).
2. In `Sender.java` set `RECEIVER_IP` to that IP. Same Wi-Fi/hotspot for both.
3. In Wireshark choose **Wi-Fi: en0**, same filter. Allow incoming connections for java if macOS asks.

### What you will see (real capture of the error run, on lo0)

```
No. Info
1   58004 -> 5050 [SYN]                     <- 3-way handshake
2   5050 -> 58004 [SYN, ACK]
3   58004 -> 5050 [ACK]
4   [TCP Window Update] 5050 -> 58004 [ACK]
5   58004 -> 5050 [PSH, ACK] Len=6          <- generator "1101"
6   5050 -> 58004 [ACK]
7   58004 -> 5050 [PSH, ACK] Len=11         <- codeword WITH error "101100001"
8   5050 -> 58004 [ACK]
9   5050 -> 58004 [PSH, ACK] Len=5          <- "NAK" from receiver
10  58004 -> 5050 [ACK]
11  58004 -> 5050 [PSH, ACK] Len=11         <- retransmitted good codeword "100100001"
12  5050 -> 58004 [ACK]
13  5050 -> 58004 [PSH, ACK] Len=5          <- "ACK" from receiver
14  58004 -> 5050 [ACK]
15  5050 -> 58004 [FIN, ACK]                <- teardown
16  58004 -> 5050 [ACK]
17  58004 -> 5050 [FIN, ACK]
18  5050 -> 58004 [ACK]
```

Payload bytes (bottom hex pane) of the data packets:

```
pkt 5 : 00 04 31 31 30 31                      ..1101
pkt 7 : 00 09 31 30 31 31 30 30 30 30 31       ..101100001   <- bit 3 flipped
pkt 9 : 00 03 4e 41 4b                         ..NAK
pkt 11: 00 09 31 30 30 31 30 30 30 30 31       ..100100001   <- correct copy
pkt 13: 00 03 41 43 4b                         ..ACK
```

### What to say to the examiner

- **Handshake (1-3):** SYN, SYN-ACK, ACK sets up the TCP connection.
- **Packet 7:** the corrupted codeword travels; you can read `101100001` in the ASCII column. The first 2 bytes (`00 09`) are the length added by `writeUTF` (9 characters). `31` = `'1'`, `30` = `'0'`.
- **Packet 9:** our application-level NAK. The receiver's CRC check found a non-zero remainder.
- **Packet 11:** the retransmission. This is the "correction" part of the aim: CRC detects, retransmission corrects.
- **Packet 13:** our application ACK. Do not confuse it with the TCP `[ACK]` flag on packets 6, 8, 10, 12, 14, which is TCP acknowledging bytes.
- **15-18:** FIN/ACK connection teardown.
- **Where is the real CRC-32 of Ethernet?** Every Ethernet frame ends with a 4-byte **FCS** (Frame Check Sequence) = CRC-32. Wireshark usually does **not** show it, because the network card checks and strips the FCS before handing the frame to the OS. On lo0 there is no Ethernet at all (just a 4-byte loopback header), so there is no FCS there either. You may see "[FCS Status: Unverified]" or no FCS field. Our program does CRC at the application level so we can see it.

## 9. Writing it from scratch in the exam

### Skeleton to memorise

```java
static String divide(String dividend, String gen) {
    char[] r = dividend.toCharArray();
    for (int i = 0; i <= r.length - gen.length(); i++)
        if (r[i] == '1')
            for (int j = 0; j < gen.length(); j++)
                r[i + j] = (r[i + j] == gen.charAt(j)) ? '0' : '1';
    return new String(r).substring(r.length - (gen.length() - 1));
}

// SENDER
String crc = divide(data + "0".repeat(gen.length() - 1), gen);
String codeword = data + crc;
// flip a bit, writeUTF(gen), writeUTF(sent), readUTF reply, if NAK resend codeword

// RECEIVER
String gen = din.readUTF();
while (true) {
    String code = din.readUTF();
    if (divide(code, gen).contains("1")) dout.writeUTF("NAK");
    else { dout.writeUTF("ACK"); break; }
}
```

### Order to write it in

1. `divide()` first and test it in `main` with `100100000` / `1101` -> must print `001`.
2. Socket shells: Receiver (`ServerSocket`, `accept`, in/out streams), Sender (`Socket`, in/out streams).
3. Sender logic (append zeros, divide, codeword, flip, send).
4. Receiver loop (divide, NAK or ACK).
5. Copy `divide()` into the other file.

### Common mistakes

- Appending `gen.length()` zeros instead of `gen.length() - 1`.
- Loop bound `i < r.length` instead of `i <= r.length - gen.length()` (gives `ArrayIndexOutOfBoundsException`).
- Forgetting the `if (r[i] == '1')` check (XORing even when the leading bit is 0) gives a wrong remainder.
- Receiver dividing the data instead of the whole received codeword.
- Using port 5000 on a Mac (AirPlay). Starting the Sender before the Receiver (`Connection refused`).
- Sender and receiver both waiting to read at the same time (deadlock): the sender must write first, then read the reply.

## 10. Viva questions

1. **What is CRC?** A detection method that treats the data as a polynomial, divides it by a generator using mod-2 arithmetic, and sends the remainder along with the data.
2. **Why append n-1 zeros?** The remainder has at most n-1 bits (degree of generator). The zeros make room for it; it is multiplying the data by x^(n-1).
3. **Write 1101 as a polynomial.** x^3 + x^2 + 1. Degree 3, so CRC is 3 bits.
4. **How does the receiver decide?** Divides the whole received codeword by the generator. Remainder 0 = accept, non-zero = error.
5. **Can CRC correct errors?** Not in normal use; it only detects. Correction is by retransmission (ARQ: Stop-and-Wait, Go-Back-N, Selective Repeat). We showed NAK + resend.
6. **What errors does CRC detect?** All single-bit errors; all odd-number errors if (x+1) is a factor; all bursts of length <= r; most longer bursts.
7. **Can an error go undetected?** Yes, if the error pattern itself is divisible by the generator (a multiple of it). Very rare with good generators.
8. **Why mod-2 / XOR?** No carries/borrows, so it is very fast in hardware (shift register + XOR gates).
9. **Where is CRC used?** Ethernet and Wi-Fi FCS (CRC-32), HDLC/PPP, Bluetooth (CRC-16), ATM header (CRC-8), storage (disks, ZIP, PNG).
10. **Why can't you see the Ethernet FCS in Wireshark?** The NIC checks the CRC-32 in hardware and strips the 4-byte FCS before the OS (and Wireshark) gets the frame. Loopback (lo0) has no Ethernet frame at all.
11. **CRC vs checksum?** Checksum = one's complement sum (used in IP/TCP/UDP), simple in software but weaker. CRC = polynomial division, stronger, done in hardware at the Data Link Layer.
12. **CRC vs Hamming?** CRC detects (very well, including bursts) but cannot correct. Hamming can correct single-bit errors.
13. **CRC vs parity?** Single parity only detects odd numbers of bit errors, misses all even ones and most bursts.
14. **What is a burst error?** Several consecutive bits damaged, common in real channels (noise lasts longer than one bit). CRC is designed to catch them.
15. **Properties of a good generator?** Should not be divisible by x (last bit 1), should have (x+1) as a factor (catches odd errors), and should be large enough degree for the frame size.
16. **Which layer does CRC belong to?** Data Link Layer (frame trailer). TCP/UDP/IP use checksums instead.
17. **What did you see in Wireshark?** 3-way handshake, data packets with the codeword in ASCII (with the error), our NAK, the retransmitted codeword, our ACK, and FIN/ACK teardown.
18. **Difference between our "ACK" and the TCP ACK flag?** Ours is application data (3 letters in the payload). TCP's ACK flag is in the TCP header and acknowledges received bytes automatically.
