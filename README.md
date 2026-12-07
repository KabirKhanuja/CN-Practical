# CN Lab Exam: Index

Exam: **Tuesday 8 Dec 2026**. You perform one experiment from scratch, then the viva.
Every folder has a `README.md` that starts with **how to perform the practical** (sample inputs, compile and run commands, expected output, what to check in Wireshark, what to say to the examiner) and **important questions**, followed by the theory, the code walkthrough and the full viva Q&A.

All programs are **Java 17**. Run any of them with `javac *.java` then `java Server` / `java Client` (server or receiver first).

---

## The 19 experiments, grouped by "what you actually do"

### Family A: Socket programs (one skeleton, learn once) → start with `00-socket-basics`
Every program in this family is the **same TCP/UDP skeleton plus a small middle part**.

| # | Folder | Middle part | Port |
|---|---|---|---|
| 3 | 03-hamming-code | build 11-bit Hamming code, flip a bit, receiver corrects it | 5050 |
| 4 | 04-crc | mod-2 division, receiver checks remainder, NAK → resend | 5050 |
| 5 | 05-stop-and-wait-arq | 1 frame at a time, seq 0/1, timeout → resend | 5001 |
| 6 | 06-go-back-n | window N, lost frame → resend from it onward | 5002 |
| 7 | 07-selective-repeat | window N, lost frame → resend only it | 5003 |
| 10 | 10-tcp-hello-file-transfer | hello both ways + send a text file | 5010 |
| 11 | 11-tcp-calculator | "10 + 5" / "sin 30" → answer | 5011 |
| 12 | 12-tcp-audio-video-transfer | send any file as bytes (byte[4096] loop) | 5012 |
| 13 | 13-udp-file-transfer | same but UDP: chunks + END packet | 5013 |
| 18 | 18-tcp-multithreaded-chat | receive thread + send loop | 5018 |
| 19 | 19-udp-multithreaded-chat | same with DatagramSocket | 5019 |

### Family B: Standalone programs
| # | Folder | What |
|---|---|---|
| 1 | 01-line-encoding | bits → NRZ / NRZ-I / AMI / Manchester / Diff Manchester levels + waveform |
| 16 | 16-dns-lookup | name → IP and IP → name with `InetAddress` |
| 17 | 17-packet-analyzer-program | paste a Wireshark hex stream → decode Ethernet/IP/TCP/UDP (**write HexAnalyzer in the exam**) |

### Family C: Packet Tracer (click steps + CLI)
| # | Folder | What |
|---|---|---|
| 2A | 02-small-network-and-commands | switch + PCs + access point, plus all the network commands |
| 2B | 02B-switch-router-config | 2 LANs + router, switch port / VLAN assignment |
| 8 | 08-ospf | 3 routers in a triangle, `router ospf 1` |
| 9 | 09-rip | **same triangle**, `router rip` |
| 15 | 15-subnetting | /24 → four /26 subnets, router-on-a-stick |

### Family D: Wireshark only
| # | Folder | What |
|---|---|---|
| 14 | 14-wireshark-packet-formats | capture + explain Ethernet, IP, TCP, UDP headers |

---

## Study plan

**Sunday (today)**
1. `00-socket-basics`: memorise the TCP and UDP skeletons. This one note covers 11 experiments.
2. Experiments 10, 11, 12: type each one yourself without looking, then run it.
3. Experiments 18, 19 (chat with threads).

**Monday**
1. Experiments 05, 06, 07 (sliding window). Same base code; only the loop changes.
2. Experiments 03, 04, 01 (Hamming, CRC, line encoding). Practise the hand-worked examples too; viva loves them.
3. Packet Tracer: build 2B once, then the OSPF triangle, then swap OSPF for RIP. Then subnetting.
4. Experiment 13, then 16, 17, 14.
5. Read the viva Q&A section of every README.

**Tuesday morning**: skim the "writing it from scratch" section of each folder.

---

## Things to remember on the day

- **Don't use port 5000 on a Mac.** AirPlay already uses it. Anything else above 1024 is fine.
- **Start the server or receiver first**, and use the same port number on both sides.
- **Wireshark on one laptop:** use the **Loopback: lo0** interface (Windows: "Adapter for loopback traffic capture") with the filter `tcp.port == 5010`. Across two laptops, use Wi-Fi and replace `127.0.0.1` with the other laptop's IP.
- **Sliding window / CRC "loss" is simulated.** TCP underneath is already reliable. Say this if the examiner asks.
- **Packet Tracer:** if the router asks "initial configuration dialog? [yes/no]", answer `no`. Every router interface needs `no shutdown`.
- **Not yet tested on a real machine:**
  - Packet Tracer sample outputs (written from memory)
  - Wireshark sections for experiments 05–07, 10–13, 18 and 19
  - everything that needs two laptops

  Do one quick run of each before Tuesday.
