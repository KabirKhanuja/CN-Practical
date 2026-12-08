# Experiment 16: DNS Lookup

[Java](#2-how-to-perform-the-practical) · [C++](#c-implementation) · [Pseudocode](#pseudocode)

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions for this practical
4. The idea in plain English
5. Theory you need
6. Solution
7. How to run (real output, Wireshark)
8. Doing it in the exam (skeleton, common mistakes)
9. Viva questions

---

## 1. Aim

Write a program for DNS lookup. Given an IP address as input, it should return URL and vice Versa.

---

## 2. How to perform the practical

| Files | Tools |
|---|---|
| `DNSLookup.java` (one file, code in section 6) | Java (javac/java), a terminal, Wireshark, internet connection |

The lab PCs are **Windows**, so every step below is for **Windows Command Prompt** first. "On Mac:" lines are only for the fallback (your own laptop).

### Step 0: Check Java

Open **Command Prompt** (Start menu, type `cmd`, Enter):
```
java -version
javac -version
```
Both should print a version. If `javac` is "not recognized", see the table at the end of this section. This program uses only `InetAddress` and `Scanner`, so it works on **any Java version, even Java 8**.

On Mac: same two commands in Terminal.

### Step 1: Make a folder

```
mkdir dns
cd dns
```
(Same on Mac.) Tip: `cls` clears the Command Prompt screen (`clear` on Mac).

### Step 2: Create `DNSLookup.java`

1. On Windows: open **Notepad** (or VS Code if installed) and type in the code from section 6.
2. File > Save As, go to the `dns` folder, set **"Save as type: All files"**, and name it **`DNSLookup.java`**. Otherwise Notepad saves `DNSLookup.java.txt`.
3. The name must match `public class DNSLookup` exactly (capital D, N, S, L).
4. Check with `dir` that `DNSLookup.java` is there.

On Mac: `nano DNSLookup.java` (or VS Code), paste, save. Check with `ls`.

### Step 3: Compile

```
javac DNSLookup.java
```
No output means success. If there is an error, javac shows the line number (usually a missing `;`, `}` or the try/catch).

### Step 4: Get your own IP and flush the DNS cache

1. Find your own IP and your DNS server, so you can recognise them in Wireshark:
   ```
   ipconfig /all
   ```
   Look under the **Ethernet adapter** (or **Wireless LAN adapter Wi-Fi**) block for **IPv4 Address** (your PC) and **DNS Servers** (where the queries will go).
2. Empty the Windows DNS cache, so the next lookups really go out on the network and are not answered from memory:
   ```
   ipconfig /flushdns
   ```
   It prints `Successfully flushed the DNS Resolver Cache.`

On Mac: `ifconfig en0` shows your IP (`inet ...`), `scutil --dns | grep nameserver` shows the DNS server, and `sudo dscacheutil -flushcache; sudo killall -HUP mDNSResponder` flushes the cache (asks for your password).

### Step 5: Start Wireshark first (so the DNS packets get caught)

1. Open **Wireshark** from the Start menu.
2. The start page lists the interfaces with small moving graphs. Double-click the **real network interface** that has a moving graph:
   - **Windows lab PC:** **Ethernet** (wired LAN) or **Wi-Fi** (wireless). Names may look like "Ethernet", "Ethernet 2" or "Wi-Fi".
   - **Not** "Adapter for loopback traffic capture" and not VirtualBox / VMware adapters. DNS goes to a real DNS server, not to 127.0.0.1.
   - On Mac: **Wi-Fi: en0**.
3. In the display filter bar type `dns` and press **Enter**.

### Sample inputs (what to type, what you should get)

| Menu choice | You type | You should get |
|---|---|---|
| `1` | `google.com` | several lines `google.com -> 142.250.x.x` (IPv4), maybe also IPv6 lines `2404:6800:...` |
| `1` | `www.vit.edu` | two lines, e.g. `www.vit.edu -> 65.2.224.244` and `www.vit.edu -> 3.7.241.250` |
| `2` | `8.8.8.8` | `8.8.8.8 -> dns.google` |
| `2` | `1.1.1.1` | `1.1.1.1 -> one.one.one.one` |
| `2` | `192.168.1.1` (any private IP) | `No PTR record found for 192.168.1.1` |
| `1` | `no-such-host-abc.xyz` (a fake name) | `Could not resolve: no-such-host-abc.xyz: ...` |
| `3` | | `Bye.` and the program ends |

The exact IPs for google.com and vit.edu change from run to run and place to place (big sites have many servers). That is normal.

### Step 6: Run the program

```
java DNSLookup
```

You see the menu:
```
--- DNS LOOKUP MENU ---
1. Host name -> IP address
2. IP address -> Host name
3. Exit
Enter choice:
```

**6a. Forward lookup (name to IP).** Type `1`, Enter, then `google.com`, Enter.
```
Enter host name: google.com
google.com -> 142.250.67.14
google.com -> 2404:6800:4000:1010:0:0:0:8b
google.com -> 2404:6800:4000:1010:0:0:0:66
...
```
Then `1` and `www.vit.edu`:
```
Enter host name: www.vit.edu
www.vit.edu -> 65.2.224.244
www.vit.edu -> 3.7.241.250
```
- **📸 Screenshot the terminal.**

**6b. Reverse lookup (IP to name).** Type `2`, then `8.8.8.8`:
```
Enter IP address: 8.8.8.8
8.8.8.8 -> dns.google
```
Then `2` and `1.1.1.1`:
```
Enter IP address: 1.1.1.1
1.1.1.1 -> one.one.one.one
```
- **📸 Screenshot the terminal.**

**6c. The two "failure" cases.** Type `2`, then a private IP:
```
Enter IP address: 192.168.1.1
No PTR record found for 192.168.1.1
```
Type `1`, then a fake name:
```
Enter host name: no-such-host-abc.xyz
Could not resolve: no-such-host-abc.xyz: nodename nor servname provided, or not known
```
(That last part is the Mac message. On Windows the text after the last `:` is different, for example `No such host is known`. The `Could not resolve:` part is from our program.)

Then type `3` to exit (`Bye.`).
- **📸 Screenshot the terminal.**

### Step 7 (good extra): forward then reverse on the same IP

Take one IPv4 address that google.com gave you and reverse it with option 2. Example from a real run:
```
google.com -> 74.125.126.102          (option 1)
74.125.126.102 -> ik-in-f102.1e100.net  (option 2)
```
The reverse name is **not** google.com. That is correct, not a bug:
- The A record (google.com to IP) and the PTR record (IP to name) are **separate records**, kept by different people. Nothing forces them to match.
- One Google server serves many sites (google.com, youtube.com, gmail...), but an IP can have only one PTR name, so Google uses its own server name under `1e100.net`.

But `8.8.8.8 -> dns.google` and `dns.google -> 8.8.8.8` **do** match, because Google set both records to agree for its DNS service.

### Step 8: Check with nslookup (same answers)

In Command Prompt (same command on Mac):
```
nslookup google.com
nslookup 8.8.8.8
```
`nslookup 8.8.8.8` prints `Name: dns.google` on Windows (`name = dns.google` on Mac). The first lines show which DNS server answered.
- **📸 Screenshot.**

### Wireshark part

1. Click the red **Stop** square after the lookups.
2. With filter `dns` you see pairs of lines like:
   ```
   192.168.1.10 -> 192.168.1.1  DNS  Standard query 0x94c5 A google.com
   192.168.1.1 -> 192.168.1.10  DNS  Standard query response 0x94c5 A google.com A 142.250.x.x ...
   192.168.1.10 -> 192.168.1.1  DNS  Standard query 0xf71b PTR 8.8.8.8.in-addr.arpa
   192.168.1.1 -> 192.168.1.10  DNS  Standard query response 0xf71b PTR 8.8.8.8.in-addr.arpa PTR dns.google
   ```
   (Your own IP and DNS server IP will be different.)
3. Point at:
   - **Query and response pair:** the same **transaction ID** (e.g. `0x94c5`) links the question and its answer.
   - **UDP port 53:** click the query, expand **User Datagram Protocol** in the middle pane: `Dst Port: 53`. In the response it is `Src Port: 53`.
   - **The PTR query:** the reverse lookup asks for `8.8.8.8.in-addr.arpa` (IP written backwards plus `.in-addr.arpa`). Filter `dns.qry.type == 12` shows only PTR queries.
   - Expand **Domain Name System (response) > Answers** to see the A records (IPs) or the PTR name, plus the **TTL**.
4. **📸 Screenshot** the packet list with one query/response pair, and one with the response expanded (Answers visible).

**If the `dns` filter shows nothing:**
- **Windows (lab PC):** Windows normally sends plain DNS on UDP port 53, so the Java program's own queries should show up. If they don't, the answer probably came from the cache: run `ipconfig /flushdns` and look the name up again, or try a new name (e.g. `www.wikipedia.org`). Also check you picked the Ethernet / Wi-Fi interface, not loopback.
- **Mac (fallback):** macOS may send DNS **encrypted** (DNS over HTTPS), so the Java program's lookups never appear as `dns`. Run `nslookup google.com` and `nslookup 8.8.8.8` in Terminal while capturing: nslookup always sends plain DNS on port 53, so those packets will show. Flush the cache with `sudo dscacheutil -flushcache`.

### What to say to the examiner

> "My program uses Java's InetAddress class. Option 1 is a forward lookup: getAllByName sends a DNS query for the A and AAAA records and prints every IP, because big sites like google.com have many servers. Option 2 is a reverse lookup: getCanonicalHostName sends a PTR query for the IP written backwards under in-addr.arpa, so 8.8.8.8 gives dns.google. A private IP has no PTR record, so Java returns the IP itself and I print 'No PTR record'. A fake name throws UnknownHostException, which I catch so the menu keeps running. In Wireshark you can see each query and its response with the same transaction ID, over UDP port 53."

### If something goes wrong

| Problem | Fix |
|---|---|
| Windows: `'javac' is not recognized as an internal or external command` | The JDK is not on PATH. Use the full path, e.g. `"C:\Program Files\Java\jdk-17\bin\javac" DNSLookup.java` and `"C:\Program Files\Java\jdk-17\bin\java" DNSLookup` (check the real folder name in `C:\Program Files\Java\`). Or ask the lab assistant. |
| Windows: `javac: file not found: DNSLookup.java` | Notepad added `.txt`. Check with `dir`. Save again with "Save as type: All files", or `ren DNSLookup.java.txt DNSLookup.java`. |
| `class DNSLookup is public, should be declared in a file named DNSLookup.java` | Class name and file name must match exactly, including capitals. |
| Lab PC has **Java 8** | No change needed: `InetAddress`, `Scanner`, `nextLine()` all exist in Java 8. |
| Wireshark shows **no interfaces** (Windows) | Close Wireshark and open it again with right-click > **Run as administrator**. If still empty, **Npcap** (the capture driver) is not installed; ask the lab assistant. |
| Wireshark shows no DNS (Windows) | Run `ipconfig /flushdns` and look up a name again; make sure you picked Ethernet / Wi-Fi, not loopback. |
| `Could not resolve` for every name | No internet. Check Wi-Fi / LAN cable, try `ping 8.8.8.8`. Some college networks block outside DNS; `ipconfig /all` shows which DNS server the PC uses. |
| Menu skips the input prompt | You used `nextInt()`. Use `nextLine()` for every input. |
| Compile error "unreported exception UnknownHostException" | The try/catch around the lookups is missing. |
| Option 2 just prints the same IP back | You used `getHostAddress()`. Use `getCanonicalHostName()`. |
| Only one IP for google.com | You used `getByName`. Use `getAllByName`. |
| `Could not find or load main class` | Compile first, run from inside the folder, type `java DNSLookup` (no `.java`). |
| Wireshark shows no DNS (Mac) | macOS may use encrypted DNS; capture `nslookup` instead. See "If the dns filter shows nothing" above. |
| Only want IPv4 lines | `java -Djava.net.preferIPv4Stack=true DNSLookup` |

---

## 3. Important points / likely questions for this practical

- **What does DNS do?** DNS is like the internet's phone book: it **turns names like `google.com` into IP addresses** (forward lookup) and **IP addresses back into names** (reverse lookup).
- **Which port and protocol?** DNS uses **port 53, normally over UDP**. It switches to **TCP port 53** only when the answer is too big for one UDP packet, or when a whole zone is copied between servers.
- **Which record types did you use?** For name to IP I used **A records (IPv4)** and **AAAA records (IPv6)**. For IP to name I used the **PTR record** ("pointer" record, which stores the name for an IP).
- **How is a reverse query written?** You **write the IP backwards and add `.in-addr.arpa`**. So `1.2.3.4` asks for `4.3.2.1.in-addr.arpa`. (`8.8.8.8` looks the same backwards.)
- **Why does google.com's IP reverse to `...1e100.net`, not google.com?** Because the **name-to-IP record and the IP-to-name record are separate records**, and nothing forces them to match. One Google server serves google.com, youtube.com, gmail and more, but an IP can have **only one PTR name**, so Google uses its own server name.
- **Why no PTR for 192.168.1.1?** It is a **private IP** that only exists inside your own network, so **no public DNS server has a name for it**.
- **Which Java methods?** **`InetAddress.getAllByName()`** for name to IP, **`getHostAddress()`** to print the IP as text, and **`getCanonicalHostName()`** for IP to name. If a name can't be found, Java throws **`UnknownHostException`**.
- **How do you match a query with its response in Wireshark?** Both packets carry the **same transaction ID**, a random number like `0x94c5` that the client puts in the question and the server copies into the answer.
- **Why might a second lookup not show in Wireshark?** Because the answer is **saved in the cache** for a while (its **TTL**, "time to live", in seconds), so the PC answers from memory and sends **no new packet**. On Windows, `ipconfig /flushdns` clears that cache.
- **Why does google.com give many IPs?** Because **many servers run the same site**. Giving out several IPs **spreads the load** across them, and if one server is down the client can use another.

---

## 4. The idea in plain English

Computers talk using IP addresses like `142.250.183.14`, but people remember names like `google.com`. DNS (Domain Name System) is the phone book that connects the two.

Our program is a small menu. Pick 1, type a name, it asks DNS "what is the address of this name?" and prints every IP it gets back. Pick 2, type an IP, it asks the opposite question "what name belongs to this address?" and prints the name.

Here is what actually happens when you type `google.com` the first time:

```
 Your program           Your PC / router          Root server     .com TLD server     google's server
 (InetAddress)          (recursive resolver)      (".")           ("com.")            (authoritative)
      |                         |                     |                  |                   |
      |-- google.com ? -------->|                     |                  |                   |
      |                         |-- google.com ? ---->|                  |                   |
      |                         |<- ask .com servers -|                  |                   |
      |                         |-- google.com ? ----------------------->|                   |
      |                         |<- ask ns1.google.com ------------------|                   |
      |                         |-- google.com ? ------------------------------------------->|
      |                         |<- A 142.250.183.14 (TTL 300) ------------------------------|
      |<- 142.250.183.14 -------|   (saved in cache for 300 s)
```

The program asks once (a **recursive** query: "give me the final answer"). The resolver does the running around (**iterative** queries: each server says "I don't know, ask him"). The next person who asks within the TTL gets the answer straight from the cache.

Reverse lookup (IP to name) works with a special trick. The IP is written backwards under a special domain, and DNS is asked for a **PTR** record:

```
8.8.8.8          ->  ask PTR for  8.8.8.8.in-addr.arpa       ->  dns.google
142.250.183.14   ->  ask PTR for  14.183.250.142.in-addr.arpa ->  tzdela-ba-in-f14.1e100.net
192.168.1.10     ->  no PTR record exists                     ->  you just get the IP back
```

Important: a reverse lookup only works if the owner of that IP block bothered to create a PTR record. Many don't. Also, the reverse name need not be the "website" name: 142.250.183.14 is a Google server, but its PTR says `1e100.net`, not `google.com`. That is normal: one server hosts many sites, but an IP has only one PTR.

---

## 5. Theory you need

**DNS hierarchy.** It is an upside-down tree.
```
                       . (root)        13 root server names (a..m.root-servers.net)
           /           |          \
        com           org          in            <- TLD (Top-Level Domain) servers
       /    \           |           \
   google  example   wikipedia      co / ac / edu ...
     |                                  <- authoritative servers for each domain
    www
```
- **Root server:** knows where every TLD server is.
- **TLD server:** knows the authoritative servers for each domain under `.com`, `.in` and so on.
- **Authoritative server:** holds the actual records for a domain (the final answer).
- **Recursive resolver** (your ISP / router / 8.8.8.8): does the whole search for the client and caches results.

**Recursive vs iterative.**
- Recursive: client asks one server and expects the final answer (client to resolver).
- Iterative: the server replies with a referral, "ask this other server" (resolver to root/TLD/authoritative).

**Record types.**

| Type | Meaning | Example |
|------|---------|---------|
| A | name to IPv4 | google.com A 142.250.183.14 |
| AAAA | name to IPv6 | google.com AAAA 2404:6800:... |
| CNAME | alias to another name | www.example.com CNAME example.com |
| MX | mail server for the domain | gmail.com MX gmail-smtp-in.l.google.com |
| NS | name server for the domain | google.com NS ns1.google.com |
| PTR | IP to name (reverse) | 8.8.8.8.in-addr.arpa PTR dns.google |
| SOA, TXT | zone info, text (SPF, verification) | |

**Transport.** DNS uses **port 53**, normally over **UDP** (one small question, one small answer, no handshake needed, fast). It uses **TCP** port 53 when the answer is too big for one UDP message (more than 512 bytes classically) and for **zone transfers** (AXFR) between primary and secondary servers.

**Caching and TTL.** Every answer has a TTL (time to live) in seconds. Resolvers, the OS and even Java keep the answer until TTL expires, which saves time and load. This is why a second lookup of the same name is instant and may not show up in Wireshark.

**nslookup.** The command-line tool to query DNS by hand (same on macOS and Windows):
```
nslookup google.com          forward lookup (A/AAAA)
nslookup 8.8.8.8             reverse lookup (PTR)
nslookup -type=MX gmail.com  ask for a specific record type
nslookup google.com 1.1.1.1  ask a specific DNS server
```
"Non-authoritative answer" means the reply came from a resolver's cache, not from google's own server.

**Java classes used.** `java.net.InetAddress`:
- `InetAddress.getAllByName(name)`: forward lookup, returns all A and AAAA addresses.
- `InetAddress.getByName(ip)`: when given an IP literal it just wraps it, no DNS query.
- `a.getCanonicalHostName()`: does the reverse (PTR) query. If there is no PTR it returns the IP string itself. (`getHostName()` also works, but it may return a cached name if the object was made from a name.)
- `UnknownHostException`: thrown when the name cannot be resolved.

---

## Pseudocode

**DNSLookup**

```text
REPEAT:
    Show the forward lookup, reverse lookup, and exit options
    IF the user chooses forward lookup:
        Read a host name and resolve its IPv4 and IPv6 addresses
        Print each address returned
    ELSE IF the user chooses reverse lookup:
        Read an IP address and look up its canonical host name
        Print the host name or report that no PTR name was found
    ELSE IF the user chooses exit: stop
    ELSE: report an invalid choice
    IF name or address resolution fails: report the lookup error
```

## 6. Solution

```java
import java.net.*;
import java.util.Scanner;

public class DNSLookup {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println();
            System.out.println("--- DNS LOOKUP MENU ---");
            System.out.println("1. Host name -> IP address");
            System.out.println("2. IP address -> Host name");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            String choice = sc.nextLine().trim();

            try {

                // 1. Forward lookup (A / AAAA records)

                if (choice.equals("1")) {

                    System.out.print("Enter host name: ");
                    String host = sc.nextLine().trim();

                    // one name can have many IPs, so get all of them
                    InetAddress[] all = InetAddress.getAllByName(host);

                    for (InetAddress a : all) {
                        System.out.println(host + " -> " + a.getHostAddress());
                    }
                }

                // 2. Reverse lookup (PTR record)

                else if (choice.equals("2")) {

                    System.out.print("Enter IP address: ");
                    String ip = sc.nextLine().trim();

                    // with an IP literal, getByName does NOT query DNS
                    InetAddress a = InetAddress.getByName(ip);

                    // this line does the reverse (PTR) query
                    String name = a.getCanonicalHostName();

                    if (name.equals(ip)) {
                        System.out.println("No PTR record found for " + ip);
                    }
                    else {
                        System.out.println(ip + " -> " + name);
                    }
                }

                // 3. Exit

                else if (choice.equals("3")) {
                    System.out.println("Bye.");
                    break;
                }

                else {
                    System.out.println("Invalid choice.");
                }
            }
            catch (UnknownHostException e) {
                System.out.println("Could not resolve: " + e.getMessage());
            }
        }

        sc.close();
    }
}
```

**Walkthrough**

- **Menu loop.** Same pattern as the TCP menu programs: print options, read a line, `if / else if` on the choice, loop until 3. Reading with `nextLine()` everywhere avoids the classic `nextInt()` leftover-newline bug.
- **Option 1 (forward).** `getAllByName` sends the DNS query (A and AAAA) through the OS resolver and returns an array, because big sites have several servers. `getHostAddress()` turns each into text like `142.251.106.113`.
- **Option 2 (reverse).** `getByName(ip)` just builds the object (no network). `getCanonicalHostName()` sends the PTR query for `x.x.x.x.in-addr.arpa`. If no PTR exists, Java gives the IP back, so we compare and print a friendly message.
- **try/catch.** A wrong or non-existent name throws `UnknownHostException`; we catch it inside the loop so the menu keeps running.

---

## 7. How to run

```
cd lab-exam\2-standalone-programs\16-dns-lookup
javac DNSLookup.java
java DNSLookup
```
(On Mac use `/` instead of `\` in the path.)

**Real output** (run on 2026-12-06, home Wi-Fi; your IP values will differ, big sites rotate IPs):

```
--- DNS LOOKUP MENU ---
1. Host name -> IP address
2. IP address -> Host name
3. Exit
Enter choice: 1
Enter host name: google.com
google.com -> 142.251.106.113
google.com -> 142.251.106.101
google.com -> 142.251.106.139
google.com -> 142.251.106.102
google.com -> 142.251.106.100
google.com -> 142.251.106.138
google.com -> 2404:6800:4000:100e:0:0:0:71
google.com -> 2404:6800:4000:100e:0:0:0:65
google.com -> 2404:6800:4000:100e:0:0:0:64
google.com -> 2404:6800:4000:100e:0:0:0:8a

Enter choice: 1
Enter host name: www.vit.edu
www.vit.edu -> 65.2.224.244
www.vit.edu -> 13.206.18.221

Enter choice: 2
Enter IP address: 8.8.8.8
8.8.8.8 -> dns.google

Enter choice: 2
Enter IP address: 1.1.1.1
1.1.1.1 -> one.one.one.one

Enter choice: 2
Enter IP address: 142.250.183.14
142.250.183.14 -> tzdela-ba-in-f14.1e100.net

Enter choice: 2
Enter IP address: 192.168.1.10
No PTR record found for 192.168.1.10

Enter choice: 1
Enter host name: no-such-host-abc.xyz
Could not resolve: no-such-host-abc.xyz: nodename nor servname provided, or not known

Enter choice: 5
Invalid choice.

Enter choice: 3
Bye.
```
(Repeated menu lines trimmed. The IPv6 lines appear because this network has IPv6; on a lab LAN you may only see IPv4. To force IPv4 only: `java -Djava.net.preferIPv4Stack=true DNSLookup`.)

**Seeing it in Wireshark**

1. Start capture on Wi-Fi (en0) or Ethernet, display filter: `dns`
2. Run a lookup (use a name you have not looked up recently, because of caching).
3. You will see a pair: `Standard query 0x.... A name` and `Standard query response 0x.... A name A x.x.x.x`. The same transaction ID links the two. Expand **User Datagram Protocol**: destination port 53.
4. For reverse lookup, filter `dns.qry.type == 12` (12 = PTR) and look for `x.x.x.x.in-addr.arpa`.

Real capture (made with `nslookup google.com` and `nslookup 8.8.8.8` on this Mac, filter `dns`; local IPs shown as example values):
```
3  192.168.1.10 -> 192.168.1.1    DNS  70 Standard query 0x94c5 A google.com
4  192.168.1.1 -> 192.168.1.10    DNS 166 Standard query response 0x94c5 A google.com A 142.250.146.101 A 142.250.146.138 A 142.250.146.102 ...
7  192.168.1.10 -> 192.168.1.1    DNS  80 Standard query 0xf71b PTR 8.8.8.8.in-addr.arpa
8  192.168.1.1 -> 192.168.1.10    DNS 104 Standard query response 0xf71b PTR 8.8.8.8.in-addr.arpa PTR dns.google
```

**A real gotcha found while testing on this Mac:** when the Java program ran, the `dns` filter showed **nothing**. The capture showed UDP traffic to `8.8.8.8` port **443** instead. This Mac's system resolver uses encrypted DNS (DNS over HTTPS/QUIC to Google DNS), so Wireshark cannot see the queries in plain text. `nslookup` talks to the DNS server directly on port 53, which is why the capture above was made with nslookup. The lab PCs almost certainly use plain DNS, so the Java program's queries should appear under `dns` there. If they don't: (a) the answer may be cached, try a new name; (b) the OS may use encrypted DNS; run `nslookup` in parallel to show the examiner what a DNS packet looks like.

---

## 8. Doing it in the exam

**Skeleton to memorise**

```
import java.net.*; import java.util.Scanner;
loop {
    print menu 1/2/3, read choice
    try {
        1: host -> InetAddress[] all = InetAddress.getAllByName(host);
              for each: print a.getHostAddress()
        2: ip   -> InetAddress a = InetAddress.getByName(ip);
              name = a.getCanonicalHostName();
              if name.equals(ip) -> "No PTR record" else print name
        3: break
    } catch (UnknownHostException e) { print }
}
```

Only three methods to remember: `getAllByName`, `getHostAddress`, `getCanonicalHostName`.

**Good test IPs for reverse lookup:** `8.8.8.8` (dns.google), `1.1.1.1` (one.one.one.one), `208.67.222.222` (a Cisco OpenDNS name), `142.250.183.14` (a 1e100.net Google name). Avoid relying on a random website's IP, many have no PTR.

**Common mistakes**

- Using `getByName(ip).getHostAddress()` for reverse lookup: that just prints the IP back. You need `getCanonicalHostName()` (or `getHostName()`).
- Using `getByName(host)` for forward lookup: returns only one IP. `getAllByName` returns all.
- Mixing `nextInt()` and `nextLine()`: the menu skips the input prompt.
- Forgetting the try/catch: `UnknownHostException` is a checked exception, code won't compile.
- Typing `https://google.com` instead of `google.com`: DNS resolves host names, not URLs.

---

## 9. Viva questions

1. **What is DNS?** DNS (Domain Name System) **maps domain names to IP addresses**, like a phone book for the internet. It is not one big server but **many servers arranged in a tree** (root, then .com, then google.com). It is an **application layer** protocol.
2. **Which port and transport does DNS use?** **Port 53.** Normal queries use **UDP**. **TCP** is used when the answer is too big for UDP or when copying a whole zone between servers.
3. **Why UDP for normal queries?** A DNS lookup is **just one small question and one small answer**, so setting up a TCP connection first would be slower than the lookup itself. If the answer is lost, the client **simply asks again**.
4. **What is forward vs reverse lookup?** **Forward lookup is name to IP**, using A (IPv4) and AAAA (IPv6) records. **Reverse lookup is IP to name**, using a **PTR record**.
5. **How is a reverse lookup query formed?** The **IP is written backwards and `.in-addr.arpa` is added**. So `1.2.3.4` becomes `4.3.2.1.in-addr.arpa`. It is written backwards so the most general part comes last, the same way as in a normal domain name.
6. **Why does reverse lookup sometimes return the IP itself?** Because **no PTR record exists for that IP**, which is common for private IPs and many hosting servers. In that case Java just gives back the IP text, and my program prints "No PTR record found".
7. **Explain the DNS hierarchy.** DNS is a tree. At the top are the **root servers**, below them the **TLD servers** for endings like `.com`, `.org`, `.in`, and below those the **authoritative servers** that hold the real records for each domain (like google.com's own servers). A lookup walks down this tree.
8. **Recursive vs iterative query?** In a **recursive** query the client says "**give me the final answer**", and the server does all the work. That is what my PC asks its local DNS server. In an **iterative** query the server just says "**I don't know, ask this other server**". That is how the local DNS server talks to root and .com servers.
9. **What are A, AAAA, CNAME, MX, NS records?** **A** gives an IPv4 address, **AAAA** gives an IPv6 address, **CNAME** says "this name is another name for that name" (an alias), **MX** gives the mail server of a domain, and **NS** gives the name server that is in charge of a domain.
10. **What is TTL in DNS?** TTL (Time To Live) is **how many seconds an answer may be kept in the cache** before it must be asked for again. For example TTL 300 means the answer is reused for 5 minutes.
11. **What does "Non-authoritative answer" in nslookup mean?** It means **the answer came from my local DNS server's cache**, not directly from the server that actually owns the domain. It is still correct, just second-hand.
12. **Why does google.com return many IPs?** Because **many servers run the same site**. Returning several IPs **spreads users across servers (load balancing)** and keeps the site working if one server fails. DNS may also change their order each time (round robin).
13. **Which Java class did you use?** **`java.net.InetAddress`**. **`getAllByName()`** for name to IP, and **`getCanonicalHostName()`** for IP to name.
14. **getHostName() vs getCanonicalHostName()?** Both can do a reverse lookup. **`getHostName()` may just return the name the object was created with**, without asking DNS. **`getCanonicalHostName()` always asks DNS for the full official name**, so it is the safer choice for reverse lookup.
15. **Which exception is thrown and when?** **`UnknownHostException`**, when the name **cannot be turned into an IP**, for example the domain does not exist or there is no network. I catch it so the menu keeps running.
16. **What is a zone transfer?** A zone transfer is **copying all the records of a domain from the main DNS server to a backup DNS server**. It is called AXFR and it **uses TCP**, because the data is large.
17. **What is DNS over HTTPS?** It means **DNS questions are sent encrypted inside normal HTTPS traffic on port 443**, so nobody on the network can read or fake them. Because they are encrypted, **Wireshark's `dns` filter cannot show them**.
18. **Where is the DNS server address configured?** Usually it is **given automatically by DHCP**, mostly pointing to the router. You can see it with **`ipconfig /all` on Windows** (the "DNS Servers" line), or `scutil --dns` on Mac.

## C++ implementation

Use [`DNSLookup.cpp`](DNSLookup.cpp). This program uses [Socket.h](../../1-socket-programs/Socket.h) for Winsock startup and the platform resolver headers.

Open a terminal in this experiment folder. The examples use C++17.

### Compile

**Windows (MinGW-w64 g++)**

```powershell
g++ -std=c++17 DNSLookup.cpp -o DNSLookup.exe -lws2_32
```

**Linux (g++)**

```bash
g++ -std=c++17 DNSLookup.cpp -o DNSLookup.out
```

### Run

| Program | Windows | Linux |
|---|---|---|
| DNSLookup | `.\DNSLookup.exe` | `./DNSLookup.out` |

Try 1 and `localhost`, then 2 and `127.0.0.1`. Use the same host names and IP addresses as in the Java practical for the DNS and Wireshark steps. Answers and address order depend on the system resolver and available records.

### Walkthrough

`getaddrinfo` returns addresses for the host. The program walks its linked list, then frees it with `freeaddrinfo`. `getnameinfo` with `NI_NAMEREQD` requires a hostname result to succeed.

### C++ viva questions

**Why use `AF_UNSPEC` with `getaddrinfo`?**

It allows both IPv4 and IPv6 results.
