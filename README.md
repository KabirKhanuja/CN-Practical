use cpp branch for cpp based codes 

main has only java

# CN Lab Exam: Index

Exam: **Tuesday 8 Dec 2026**. You perform one experiment from scratch, then the viva.

Every experiment folder has a `README.md` that starts with **how to perform the practical** (sample inputs, compile and run commands, expected output, what to check in Wireshark, what to say to the examiner, and what to do if something goes wrong) and **important questions**. After that come the theory, the code walkthrough and the full viva Q&A.

- **Windows first:** the lab PCs are Windows, so the Java steps show Windows first and Mac as a fallback. The C++ steps show Windows first, then Linux.
- **Java:** each programming experiment has a Java implementation. Run `java -version` first on the lab PC. Compile with `javac *.java`, then run `java Server` / `java Client` (always start the server/receiver first).
- **C++17:** the same practicals have C++ files alongside the Java files. Each experiment README has Windows (MinGW-w64) and Linux compilation and run commands. Start with the [C++ socket basics](1-socket-programs/00-socket-basics/README.md#c-implementation) for networking.

---

## Folder layout

The experiment numbers are the same as in the [official experiment list](experiments.md).

```
1-socket-programs/        00 (basics), 03, 04, 05, 06, 07, 10, 11, 12, 13, 18, 19
2-standalone-programs/    01, 16, 17
3-packet-tracer/          02 (2A), 02B, 08, 09, 15
4-wireshark-only/         14
```

### 1. Socket programs → start with `00-socket-basics`
Every program here is the **same TCP/UDP skeleton plus a small middle part**.

| # | Folder | Middle part | Port | Implementation |
|---|---|---|---|---|
| - | [00-socket-basics](1-socket-programs/00-socket-basics) | the TCP and UDP skeletons themselves | 5010 / 5013 | [Java](1-socket-programs/00-socket-basics/README.md#1-how-to-use-this) · [C++](1-socket-programs/00-socket-basics/README.md#c-implementation) |
| 3 | [03-hamming-code](1-socket-programs/03-hamming-code) | build 11-bit Hamming code, flip a bit, receiver corrects it | 5050 | [Java](1-socket-programs/03-hamming-code/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/03-hamming-code/README.md#c-implementation) |
| 4 | [04-crc](1-socket-programs/04-crc) | mod-2 division, receiver checks remainder, NAK → resend | 5050 | [Java](1-socket-programs/04-crc/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/04-crc/README.md#c-implementation) |
| 5 | [05-stop-and-wait-arq](1-socket-programs/05-stop-and-wait-arq) | 1 frame at a time, seq 0/1, timeout → resend | 5001 | [Java](1-socket-programs/05-stop-and-wait-arq/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/05-stop-and-wait-arq/README.md#c-implementation) |
| 6 | [06-go-back-n](1-socket-programs/06-go-back-n) | window N, lost frame → resend from it onward | 5002 | [Java](1-socket-programs/06-go-back-n/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/06-go-back-n/README.md#c-implementation) |
| 7 | [07-selective-repeat](1-socket-programs/07-selective-repeat) | window N, lost frame → resend only it | 5003 | [Java](1-socket-programs/07-selective-repeat/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/07-selective-repeat/README.md#c-implementation) |
| 10 | [10-tcp-hello-file-transfer](1-socket-programs/10-tcp-hello-file-transfer) | hello both ways + send a text file | 5010 | [Java](1-socket-programs/10-tcp-hello-file-transfer/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/10-tcp-hello-file-transfer/README.md#c-implementation) |
| 11 | [11-tcp-calculator](1-socket-programs/11-tcp-calculator) | "10 + 5" / "sin 30" → answer | 5011 | [Java](1-socket-programs/11-tcp-calculator/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/11-tcp-calculator/README.md#c-implementation) |
| 12 | [12-tcp-audio-video-transfer](1-socket-programs/12-tcp-audio-video-transfer) | send any file as bytes (byte[4096] loop) | 5012 | [Java](1-socket-programs/12-tcp-audio-video-transfer/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/12-tcp-audio-video-transfer/README.md#c-implementation) |
| 13 | [13-udp-file-transfer](1-socket-programs/13-udp-file-transfer) | same but UDP: chunks + END packet | 5013 | [Java](1-socket-programs/13-udp-file-transfer/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/13-udp-file-transfer/README.md#c-implementation) |
| 18 | [18-tcp-multithreaded-chat](1-socket-programs/18-tcp-multithreaded-chat) | receive thread + send loop | 5018 | [Java](1-socket-programs/18-tcp-multithreaded-chat/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/18-tcp-multithreaded-chat/README.md#c-implementation) |
| 19 | [19-udp-multithreaded-chat](1-socket-programs/19-udp-multithreaded-chat) | same with DatagramSocket | 5019 | [Java](1-socket-programs/19-udp-multithreaded-chat/README.md#2-how-to-perform-the-practical) · [C++](1-socket-programs/19-udp-multithreaded-chat/README.md#c-implementation) |

### 2. Standalone programs
| # | Folder | What | Implementation |
|---|---|---|---|
| 1 | [01-line-encoding](2-standalone-programs/01-line-encoding) | bits → Unipolar NRZ, Polar NRZ-L, Polar RZ, NRZ-I, AMI, Manchester, Diff Manchester | [Java](2-standalone-programs/01-line-encoding/README.md#2-how-to-perform-the-practical) · [C++](2-standalone-programs/01-line-encoding/README.md#c-implementation) |
| 16 | [16-dns-lookup](2-standalone-programs/16-dns-lookup) | name → IP and IP → name with `InetAddress` | [Java](2-standalone-programs/16-dns-lookup/README.md#2-how-to-perform-the-practical) · [C++](2-standalone-programs/16-dns-lookup/README.md#c-implementation) |
| 17 | [17-packet-analyzer-program](2-standalone-programs/17-packet-analyzer-program) | paste a Wireshark hex stream → decode Ethernet/IP/TCP/UDP (**use HexAnalyzer in the exam**) | [Java](2-standalone-programs/17-packet-analyzer-program/README.md#2-how-to-perform-the-practical) · [C++](2-standalone-programs/17-packet-analyzer-program/README.md#c-implementation) |

### 3. Packet Tracer (click steps + CLI)
| # | Folder | What |
|---|---|---|
| 2A | [02-small-network-and-commands](3-packet-tracer/02-small-network-and-commands) | 3 PCs on a switch (192.168.1.1–.3), ping + simulation, then the network commands |
| 2B | [02B-switch-router-config](3-packet-tracer/02B-switch-router-config) | 2 switches + 1 router (192.168.1.0 and 192.168.2.0), switch port config, MAC table |
| 8 | [08-ospf](3-packet-tracer/08-ospf) | 3 routers in a line R1–R2–R3, `router ospf 1` |
| 9 | [09-rip](3-packet-tracer/09-rip) | **same line topology**, `router rip` + `version 2` |
| 15 | [15-subnetting](3-packet-tracer/15-subnetting) | 192.168.1.0/24 → two /25 subnets, 1 router + 2 switches |

### 4. Wireshark only
| # | Folder | What |
|---|---|---|
| 14 | [14-wireshark-packet-formats](4-wireshark-only/14-wireshark-packet-formats) | capture and explain the Ethernet, IP, TCP and UDP headers |

---

## Things to remember on the day

- **Start the server or receiver first**, and use the same port number on both sides.
- **Wireshark on one PC:** Windows interface **"Adapter for loopback traffic capture"** (Mac: **Loopback: lo0**), with a filter like `tcp.port == 5010`. Across two PCs, use Wi-Fi/Ethernet and replace `127.0.0.1` with the other PC's IP from `ipconfig`.
- **Windows firewall popup** when running Java: click **Allow access**.
- **Notepad:** choose "Save as type: All files", or the file becomes `Sender.java.txt`.
- **Mac only:** don't use port 5000, because AirPlay already uses it.
- **Sliding window / CRC "loss" is simulated.** TCP underneath is already reliable. Say this if the examiner asks.
- **Packet Tracer:** if the router asks "initial configuration dialog? [yes/no]", answer `no`. Every router interface needs `no shutdown`.
- **Packet Tracer steps follow the class solution PDFs**, with their screenshots in each folder's `images/`.
- **Not yet tested on a real machine:**
  - Wireshark sections for experiments 05–07, 10–13, 18 and 19
  - everything that needs two PCs
