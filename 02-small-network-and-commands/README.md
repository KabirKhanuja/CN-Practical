# Experiment 2A: Small Wired + Wireless Network and Network Commands

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions
4. The idea in plain English
5. Theory you need
6. Solution in Packet Tracer
7. Verify
8. Network commands
9. Viva questions

---

## 1. Aim

Set up a small wired and wireless network of 2 to 4 computers using Hub/Switch/Access point. It includes installation of LAN Cards, Preparation of Cables/ Installation and Configuration of Access Point, Assigning unique IP addresses and use of ping utility. Hands on for network commands - ping, pathping, ipconfig/ifconfig, arp, netstat, nbtstat, nslookup, route, traceroute/tracert, nmap.

(Switch and router configuration, which is 2B, is in the sibling folder `../02B-switch-router-config/`.)

---

## 2. How to perform the practical

**Tools:** Cisco Packet Tracer for the network, plus the Command Prompt on the lab Windows PC (or Terminal on your Mac) for the commands PT doesn't have.
**Devices needed:** 1 switch (2960), 2 PCs, 1 access point (AccessPoint-PT), 1 laptop with a wireless card (WPC300N).

Menu and device names below may differ slightly by PT version. If you can't find something, hover over the icons in the bottom-left box: PT shows the name.

### Step 1: Place the devices

Bottom-left device box: the top row is the category, the bottom row is the sub-type, and the models appear in the box to the right. Drag each one onto the white workspace.

| Device | Picker path | Model to drag | Rename to |
|---|---|---|---|
| Switch | Network Devices → Switches | **2960** (2960-24TT) | Switch0 |
| 2 PCs | End Devices → End Devices | **PC** (PC-PT) | PC0, PC1 |
| Access point | Network Devices → Wireless Devices | **AccessPoint-PT** | AccessPoint0 |
| Laptop | End Devices → End Devices | **Laptop** (Laptop-PT) | Laptop0 |

To rename: click the name label under the device and type.

### Step 2: Put a wireless card in the laptop (do this first so you don't forget)

The laptop comes with a wired card. Swap it for a wireless one:

1. Click Laptop0 → **Physical** tab.
2. Click the **power button** on the laptop picture to switch it off (the small green light goes off).
3. Drag the existing module **PT-LAPTOP-NM-1CFE** (bottom of the laptop picture) back into the **Modules** list on the left. The slot is now empty.
4. From the Modules list, drag **WPC300N** into the empty slot.
5. Click the power button again to switch it on.

📸 Screenshot the Physical tab with WPC300N fitted. This is the "installing a LAN card" part of the aim.

### Step 3: Cables

Click **Connections** (the ⚡ lightning icon) → **Copper Straight-Through** (solid black line). Click the first device, choose the port from the popup, then click the second device and choose its port.

| From | Port | To | Port |
|---|---|---|---|
| PC0 | FastEthernet0 | Switch0 | FastEthernet0/1 |
| PC1 | FastEthernet0 | Switch0 | FastEthernet0/2 |
| AccessPoint0 | Port 0 | Switch0 | FastEthernet0/3 |

The laptop gets no cable. Links start orange; click **Fast Forward Time** (bottom bar, near the clock) a few times until all are green.

### Step 4: IP addresses

Click the device → **Desktop** → **IP Configuration** → **Static**. When you click the mask box, PT fills 255.255.255.0 by itself. Leave the gateway blank (no router here).

| Device | IP address | Subnet mask | Gateway |
|---|---|---|---|
| PC0 | 192.168.10.10 | 255.255.255.0 | (blank) |
| PC1 | 192.168.10.11 | 255.255.255.0 | (blank) |
| Laptop0 | 192.168.10.20 | 255.255.255.0 | (blank) |

(Laptop0's IP can also be set in Step 6 inside Config → Wireless0.)

### Step 5: Configure the access point

Click AccessPoint0 → **Config** tab → on the left click **Port 1** (the radio side). Set:

| Field | Value |
|---|---|
| SSID | `LAB-WIFI` |
| Authentication | **WPA2-PSK** |
| PSK Pass Phrase | `cnlab1234` |
| Encryption Type | **AES** |

📸 Screenshot this page.

### Step 6: Connect the laptop to Wi-Fi

Click Laptop0 → **Config** tab → on the left **Interface → Wireless0**. Type exactly the same values: SSID `LAB-WIFI`, **WPA2-PSK**, pass phrase `cnlab1234`, **AES**. Under IP Configuration choose **Static**: 192.168.10.20 / 255.255.255.0.

Other way: Desktop → **PC Wireless** → Connect tab → Refresh → pick LAB-WIFI → Connect → enter the key.

Within a few seconds dashed radio waves appear between AccessPoint0 and Laptop0. That means it has joined.

📸 Screenshot the whole topology with the wireless link visible.

### Sample inputs (what to type and test)

All tests are typed in Desktop → **Command Prompt** of the device named.

| On | Type | Expected result |
|---|---|---|
| PC0 | `ipconfig` | IPv4 192.168.10.10, mask 255.255.255.0 |
| PC0 | `ping 192.168.10.11` | 4 replies from PC1, TTL=128 (first may time out: ARP) |
| PC0 | `ping 192.168.10.20` | replies from Laptop0, slower times (wireless), TTL=128 |
| PC1 | `ping 192.168.10.20` | replies from Laptop0 |
| Laptop0 | `ping 192.168.10.10` | replies from PC0 |
| PC0 | `arp -a` | two entries: .11 and .20 with their MACs, type dynamic |
| PC0 | `tracert 192.168.10.20` | 1 hop only: 192.168.10.20 itself |
| Switch0 → CLI | `enable` then `show mac address-table` | MACs learned on Fa0/1, Fa0/2, Fa0/3 |

On the real Windows lab PC / Mac (commands PT doesn't support, or that need the internet):

```
ipconfig /all              (Mac: ifconfig en0)
ping google.com            (Mac: ping -c 4 google.com)
tracert google.com         (Mac: traceroute google.com)
pathping -n google.com     (Windows only)
nslookup google.com
arp -a
netstat -ano               (Mac: netstat -an)
nbtstat -n                 (Windows only)
route print                (Mac: netstat -rn)
nmap -sn <subnet>          e.g. nmap -sn 192.168.1.0/24, using the network from your ipconfig
```

If the lab blocks the internet, replace `google.com` with the lab gateway IP shown by `ipconfig` (the "Default Gateway" line).

### Step 7: Verify the network in PT

1. PC0 → Desktop → Command Prompt → `ping 192.168.10.11`. 📸 Replies, TTL=128.
2. `ping 192.168.10.20` (the laptop, over Wi-Fi). If the first line is "Request timed out", run it again: that was ARP. 📸 4/4 replies.
3. Laptop0 → Command Prompt → `ping 192.168.10.10`. 📸
4. PC0 → `arp -a`. 📸 Both MACs listed.

Success = every pair (PC0, PC1, Laptop0) can ping every other.

### Step 8: The network commands checklist

PT's Command Prompt only supports some commands (type `help` there to see the list). `pathping`, `nbtstat`, `route` and `nmap` are **not** in PT: run them on the real Windows lab PC (Start → type `cmd` → Enter) or your Mac Terminal, and tell the examiner why.

| # | Command | Where to run | Exact syntax | 📸 What to screenshot |
|---|---|---|---|---|
| 1 | ipconfig | PT PC0 | `ipconfig` and `ipconfig /all` | IPv4, mask, Physical Address (MAC) |
| 2 | ping | PT PC0 | `ping 192.168.10.11` | "Reply from ... TTL=128" lines |
| 3 | arp | PT PC0 (after pinging) | `arp -a` | IP → MAC table |
| 4 | tracert | PT PC0 | `tracert 192.168.10.20` | 1 hop |
| 5 | netstat | PT PC0, then Windows lab PC | PT: `netstat` · Windows: `netstat -ano` · Mac: `netstat -an` | Proto / Local / Foreign / State columns |
| 6 | nslookup | Windows lab PC / Mac (PT needs a DNS server) | `nslookup google.com` | Server line + Name/Address answer |
| 7 | ipconfig / ifconfig | Windows lab PC / Mac | Windows: `ipconfig /all` · Mac: `ifconfig en0` | your real IP, mask, MAC, gateway |
| 8 | ping (real) | Windows / Mac | Windows: `ping google.com` · Mac: `ping -c 4 google.com` | replies with time and TTL |
| 9 | tracert / traceroute | Windows / Mac | Windows: `tracert google.com` · Mac: `traceroute google.com` | the list of hops |
| 10 | pathping | Windows lab PC only | `pathping -n google.com` (takes a few minutes) | the final Lost/Sent table |
| 11 | nbtstat | Windows lab PC only | `nbtstat -n` | local NetBIOS names table |
| 12 | route | Windows / Mac | Windows: `route print` · Mac: `netstat -rn` | the default route line (0.0.0.0 or `default`) |
| 13 | arp (real) | Windows / Mac | `arp -a` | gateway's MAC in the table |
| 14 | nmap | Windows / Mac, only if installed | `nmap -sn 192.168.1.0/24` (use your own network from ipconfig) | "Host is up" list |

Only run `nmap` on the lab network. If it isn't installed, say so and explain what it does.

### Hub variant (only if the examiner says "use a hub")

Use **Network Devices → Hubs → Hub-PT** instead of the 2960. Same cables, same IPs. To show the difference, switch to **Simulation** mode (bottom-right), filter to ICMP only, ping PC0 → PC1 and press **Capture/Forward**: the hub copies the packet to every port, the switch sends it only to PC1.

### What to say to the examiner

> "I made one LAN, 192.168.10.0/24. PC0 and PC1 are wired to a 2960 switch with straight-through cables because PC and switch are unlike devices. The access point is plugged into the same switch, so the laptop is in the same LAN. I replaced the laptop's Ethernet card with a WPC300N wireless card, and the AP and laptop use the same SSID LAB-WIFI with WPA2-PSK and AES. Every device has a unique IP with the same mask. All pings succeed with TTL 128, which means no router is in between. The first ping timed out because of ARP. Then I ran the network commands; pathping, nbtstat, route and nmap are not in Packet Tracer, so I ran them on the real machine."

### If something goes wrong

| Problem | Fix |
|---|---|
| Laptop doesn't join Wi-Fi | SSID or key typed differently (case-sensitive), Authentication left "Disabled" on one side, or AES vs TKIP mismatch. Check both screens. |
| Can't drag the WPC300N into the laptop | Laptop is still powered on. Switch it off first. |
| Links stay orange | Wait, or press Fast Forward Time. |
| Link is red | Wrong cable or wrong port. Delete it and use Copper Straight-Through. |
| First ping "Request timed out" | ARP. Ping again. |
| Ping fails completely | Two devices with the same IP, or a typo in the IP/mask. Run `ipconfig` on both. |
| PT says the mask is invalid / empty | Click the mask box so it auto-fills 255.255.255.0. |
| `pathping` / `nbtstat` / `route` say "Invalid Command" in PT | Not supported in PT. Run them on the real Windows PC. |
| `nslookup` times out in PT | No DNS server in the PT network. Run it on the real PC. |
| `ping google.com` fails on lab PC | Internet blocked. Ping the lab gateway IP instead. |

---

## 3. Important points / likely questions for this practical

- **Why straight-through cables?** PC to switch and AP to switch are unlike devices. Crossover is for like devices (PC-PC, switch-switch, PC-router).
- **Why is the laptop in the same LAN as the PCs?** The AP is a Layer 2 bridge plugged into the same switch, so it just extends the LAN over radio.
- **Why no default gateway?** Everyone is in 192.168.10.0/24. A gateway is only needed to leave the LAN.
- **Why TTL=128?** Windows (and PT PCs) start at 128. No router decremented it, so the hosts are on the same LAN.
- **Why did the first ping time out?** PC0 first had to ARP for the destination MAC.
- **What is an SSID and why WPA2-PSK with AES?** SSID is the Wi-Fi network name. WPA2 with AES is strong; WEP is broken. PSK means one shared passphrase (8 to 63 characters).
- **Hub vs switch?** Hub (Layer 1) repeats to all ports, one collision domain. Switch (Layer 2) learns MACs and sends only to the right port.
- **Why does `arp -a` show only some hosts?** It shows only hosts on the same LAN that you have talked to recently.
- **ping vs tracert vs pathping?** ping tests one host. tracert lists the hops. pathping lists the hops and the packet loss at each one.
- **Which commands can't run in PT?** pathping, nbtstat, route, nmap. They are run on the real Windows/Mac machine.

---

## 4. The idea in plain English

Imagine a small lab room. There are two desktops on the table and one laptop on the sofa. You want all three to talk to each other.

The desktops are easy: each one has a LAN card (a NIC), you plug a cable from that card into a switch, and the switch becomes the meeting point. The laptop has no cable, so you put an access point (AP) on the same switch. The AP is just a "wireless port" of the switch: it takes radio frames from the laptop and turns them into normal Ethernet frames on the cable, and the other way round. Because the AP is plugged into the same switch, the laptop ends up in the **same LAN** as the desktops.

Being on the same wire is not enough to talk. Each machine needs a unique address in the same network, so we give them 192.168.10.10, .11 and .20, all with mask 255.255.255.0. Now PC0 can say "who has 192.168.10.20?" (ARP), learn the laptop's MAC, and send it a ping. If the reply comes back, the whole chain (NIC, cable, switch, AP, Wi-Fi security, IP addressing) is proven to work.

The second half of the experiment is about the tools a network engineer uses to look at such a network: `ipconfig` to see my own address, `ping` to test reachability, `arp -a` to see who I have already talked to, `tracert` to see the path, `nslookup` to test DNS, `netstat` to see my open connections, `route print` to see my routing table, `nbtstat` for Windows names, `pathping` for per-hop loss, and `nmap` to discover hosts and open ports.

```
                     192.168.10.0 /24   (one LAN, one broadcast domain)

     PC0 (.10)                PC1 (.11)
        |  Fa0                   |  Fa0
        | straight-through       | straight-through
        |                        |
     Fa0/1                    Fa0/2
   +------------------------------------+
   |          Switch0 (2960-24TT)       |
   +------------------------------------+
                    Fa0/3
                     | straight-through
                     | Port 0
              +--------------+
              | AccessPoint0 |   SSID: LAB-WIFI
              |  (AP-PT)     |   WPA2-PSK, key: cnlab1234
              +--------------+
                    )))  Port 1 (radio)
                    )))
              +--------------+
              |   Laptop0    |  WPC300N wireless card
              |   (.20)      |
              +--------------+
```

---

## 5. Theory you need

**LAN card (NIC).** The Network Interface Card is the hardware that puts frames on the wire or air. It has a burned-in 48-bit MAC address. "Installing a LAN card" on a real PC means: switch off, open the case, insert the PCIe card, screw it, boot, install the driver, check Device Manager → Network adapters (Windows) or System Settings → Network (Mac). In Packet Tracer the same thing happens in the **Physical** tab: power off the device, drag a module out or in, power on.

**Hub vs switch.** A hub is a dumb repeater (Layer 1). Every bit that comes in on one port is copied out of every other port, so all PCs share one collision domain and work half-duplex. A switch (Layer 2) learns which MAC is on which port (the MAC address table) and forwards a frame only to the port of the destination. Each switch port is its own collision domain and runs full-duplex. Both hub and switch keep everything in **one broadcast domain**. Only a router splits broadcast domains.

**Access point.** A Layer 2 bridge between Wi-Fi (802.11) and Ethernet (802.3). It does not route and does not give IPs by itself (a "wireless router" like WRT300N does: it is router + switch + AP + DHCP server in one box). The AP advertises an **SSID** (network name), and with **WPA2-PSK** every client must know the same pre-shared key. WPA2 uses AES encryption.

**IP addressing.** Every host on the LAN needs a unique IP in the same network and the same mask. Same network means the network part (here the first 24 bits, 192.168.10) is identical. Two PCs with the same IP give an "IP address conflict".

**ping.** Sends ICMP Echo Request, expects ICMP Echo Reply. The first ping in a fresh network often loses its first reply (or the first one is slow) because ARP has to resolve the MAC first.

**Cables.**

| Cable | Wiring | Use between | Rule |
|---|---|---|---|
| Straight-through | T568B on both ends (or A-A) | PC ↔ switch, switch ↔ router, PC ↔ hub, AP ↔ switch | **unlike** devices |
| Crossover | T568A on one end, T568B on the other | PC ↔ PC, switch ↔ switch, router ↔ router, **PC ↔ router**, hub ↔ hub | **like** devices |
| Rollover (console) | pin 1↔8, 2↔7 ... fully reversed | PC serial/USB ↔ router/switch console port | for CLI access |

Why "like vs unlike": a PC and a router both transmit on pins 1,2 and receive on 3,6. Two of them face to face need the wires swapped so that one's transmit reaches the other's receive. A switch already swaps internally, so PC ↔ switch uses a straight cable. Modern ports have **Auto-MDIX** and fix this automatically, but the exam wants the rule.

**Colour order (pin 1 to 8), hold the plug with the clip facing down, gold pins facing you:**

| Pin | T568A | T568B |
|---|---|---|
| 1 | White-Green | White-Orange |
| 2 | Green | Orange |
| 3 | White-Orange | White-Green |
| 4 | Blue | Blue |
| 5 | White-Blue | White-Blue |
| 6 | Orange | Green |
| 7 | White-Brown | White-Brown |
| 8 | Brown | Brown |

Memory trick: A and B only swap the **orange and green pairs** (pins 1,2 ↔ 3,6). Blue and brown never move.

**Crimping a cable (real lab, 6 steps):**
1. Strip about 2 to 3 cm of the outer jacket with the stripper on the crimping tool.
2. Untwist the four pairs and straighten them.
3. Arrange them in T568B order (or A for one end of a crossover).
4. Flatten them side by side and cut straight so about 1.2 cm sticks out.
5. Push them into the RJ-45 plug (clip down) until every wire touches the front of the plug and the jacket sits inside the plug.
6. Crimp firmly. Do the other end, then test with a LAN tester: straight shows lights 1-1, 2-2 ... 8-8; crossover shows 1-3, 2-6, 3-1, 6-2.

---

## 6. Solution in Packet Tracer

### 6.1 IP plan

| Device | Interface | IP address | Mask | Gateway | Connected to |
|---|---|---|---|---|---|
| PC0 | FastEthernet0 | 192.168.10.10 | 255.255.255.0 | (blank, or 192.168.10.1) | Switch0 Fa0/1 |
| PC1 | FastEthernet0 | 192.168.10.11 | 255.255.255.0 | (blank) | Switch0 Fa0/2 |
| AccessPoint0 | Port 0 | no IP needed | | | Switch0 Fa0/3 |
| Laptop0 | Wireless0 | 192.168.10.20 | 255.255.255.0 | (blank) | AP over Wi-Fi |
| Switch0 | | no IP needed | | | |

No gateway is needed because nobody leaves the LAN. If the examiner wants it filled, put 192.168.10.1 (there's no router, so it just won't be used).

Wireless settings: SSID `LAB-WIFI`, Authentication `WPA2-PSK`, Passphrase `cnlab1234` (WPA2 needs 8 to 63 characters), Encryption `AES`.

### 6.2 Build steps, wired part

1. Bottom-left device box → **Network Devices → Switches** → drag a **2960** (2960-24TT) to the workspace.
2. **End Devices** → drag two **PC** (PC-PT). Rename by clicking the label: PC0, PC1.
3. **Connections** (lightning icon) → **Copper Straight-Through** (solid black line). Click PC0 → choose **FastEthernet0** → click Switch0 → choose **FastEthernet0/1**. Repeat PC1 → Fa0/2.
4. Wait for the link lights to go from orange to green (the switch runs spanning tree for about 30 seconds first, or click the fast-forward **Fast Forward Time** button at the bottom).
5. Click PC0 → **Desktop → IP Configuration** → Static → IP 192.168.10.10, mask is auto-filled 255.255.255.0 when you click the mask box. Close. Same for PC1 with .11.

### 6.3 Build steps, wireless part

1. **Network Devices → Wireless Devices** → drag an **AccessPoint-PT**.
2. Copper Straight-Through from AccessPoint0 **Port 0** to Switch0 **Fa0/3**.
3. Click AccessPoint0 → **Config** tab → left side **Port 1** (that is the radio side):
   - SSID: `LAB-WIFI`
   - Authentication: select **WPA2-PSK**
   - PSK Pass Phrase: `cnlab1234`
   - Encryption Type: **AES**
4. **End Devices** → drag a **Laptop** (Laptop-PT). By default it has a wired Ethernet card, so we "install a wireless LAN card":
   - Click Laptop0 → **Physical** tab.
   - Click the **power button** on the laptop picture to turn it off (the green light goes off). Modules can't be changed with power on.
   - Drag the existing module **PT-LAPTOP-NM-1CFE** (the Ethernet card at the bottom of the laptop picture) back into the **Modules** list on the left. This removes it.
   - From the Modules list drag **WPC300N** (Linksys wireless N card) into the empty slot.
   - Power on again.
5. Laptop0 → **Config** tab → left side **Interface → Wireless0**:
   - SSID: `LAB-WIFI`
   - Authentication: **WPA2-PSK**, PSK Pass Phrase `cnlab1234`, Encryption **AES**
   - IP Configuration: **Static**, IP 192.168.10.20, mask 255.255.255.0
   
   (Alternative: Desktop → **PC Wireless** → Connect tab → Refresh → select LAB-WIFI → Connect → enter key. Then Desktop → IP Configuration for the static IP.)
6. A dashed wireless line/radio waves appear between AP and Laptop0 within a few seconds. That is the association.

### 6.4 Hub variant (if the examiner says "use a hub")

Same steps but use **Network Devices → Hubs → Hub-PT** instead of the switch. PCs connect with Copper Straight-Through. Same IPs. Ping works the same.

To **show the difference**, switch to **Simulation mode** (bottom-right, the stopwatch tab), set Edit Filters to show only ICMP, ping PC0 → PC1 and click **Capture/Forward**:
- With the hub, the envelope is copied to **every** port, and the other PCs drop it (red X).
- With the switch (after it has learned the MACs), the envelope goes **only** to PC1.

### 6.5 CLI

There is no CLI to type in 2A; switches and APs work out of the box. The only "configuration" is the IP on each PC and the SSID/key on the AP and laptop. If you want to prove the switch learned MACs, open Switch0 → CLI:

```
Switch> enable                    ! go to privileged mode
Switch# show mac address-table    ! which MAC is on which port
```

---

## 7. Verify

**On PC0 → Desktop → Command Prompt:**

```
C:\>ipconfig

FastEthernet0 Connection:(default port)

   Connection-specific DNS Suffix..:
   Link-local IPv6 Address.........: FE80::201:42FF:FE5A:1B01
   IPv6 Address....................: ::
   IPv4 Address....................: 192.168.10.10
   Subnet Mask.....................: 255.255.255.0
   Default Gateway.................: ::
                                     0.0.0.0
```

```
C:\>ping 192.168.10.20

Pinging 192.168.10.20 with 32 bytes of data:

Request timed out.
Reply from 192.168.10.20: bytes=32 time=18ms TTL=128
Reply from 192.168.10.20: bytes=32 time=9ms TTL=128
Reply from 192.168.10.20: bytes=32 time=11ms TTL=128

Ping statistics for 192.168.10.20:
    Packets: Sent = 4, Received = 3, Lost = 1 (25% loss),
```

The first "Request timed out" is normal: ARP was resolving the laptop's MAC. Ping again and you get 4/4. Wireless replies are slower (several ms) than wired (`time<1ms`).

```
C:\>arp -a
  Internet Address      Physical Address      Type
  192.168.10.20         0060.2f3a.9c41        dynamic
```

**Success =** PC0 ↔ PC1, PC0 ↔ Laptop0, PC1 ↔ Laptop0 all reply; TTL=128 (no router in between, so nothing decremented it).

---

## 8. Network commands

**Where can you run what?** Packet Tracer's PC Command Prompt is a mini simulation. It supports `ping`, `ipconfig` (with `/all`, `/release`, `/renew`), `arp -a` / `arp -d`, `tracert`, `netstat`, `nslookup`, plus `telnet`, `ssh`, `ftp`. It does **not** support `pathping`, `nbtstat`, `route`, `nmap`. Type `help` in the PT prompt to see its list. Run those four on the real Windows lab PC (cmd) or on your Mac Terminal.

### ping: is the host reachable?
- **Does:** sends ICMP Echo Requests and measures replies (reachability, round-trip time, loss, TTL).
- **Windows:** `ping 192.168.10.11` sends 4. `ping -t ip` = continuous (Ctrl+C to stop). `ping -n 10 ip` = 10 packets. `ping -l 1000 ip` = 1000-byte payload. `ping -a ip` = also resolve name. `ping -i 5 ip` = set TTL to 5. `ping -4 google.com` = force IPv4.
- **macOS/Linux:** `ping -c 4 google.com` (without `-c` it runs forever, Ctrl+C). `-s 1000` size, `-t` on mac is a timeout, not continuous. `ping -m 5` (mac) sets TTL.
- **Output meaning:** `Reply from X: bytes=32 time=1ms TTL=128`. "Request timed out" = no reply in time (host down, firewall, no route back). "Destination host unreachable" = a router or your own PC says there's no route / ARP failed. Default starting TTL: Windows 128, Linux/mac 64, Cisco 255. TTL=127 means one router in between.

### pathping: ping + tracert combined (Windows only)
- **Does:** finds every hop like tracert, then pings each hop for ~25 seconds per hop and shows **packet loss per hop**. Tells you which router is dropping packets.
- **Windows:** `pathping google.com`, `pathping -n google.com` (no DNS names, faster), `pathping -q 10 ip` (10 queries per hop), `pathping -h 15 ip` (max hops).
- **macOS/Linux:** no built-in equivalent. `mtr google.com` (install with `brew install mtr`) does the same idea live.
- **Output:** first a hop list, then "Computing statistics for N seconds...", then a table with `Lost/Sent = Pct` for each link and node.

### ipconfig / ifconfig: what is my address?
- **Does:** shows the IP, mask, gateway, MAC and DNS of your interfaces.
- **Windows:** `ipconfig` (summary), `ipconfig /all` (MAC = "Physical Address", DHCP, DNS servers, lease times), `ipconfig /release` and `/renew` (DHCP), `ipconfig /flushdns`, `ipconfig /displaydns`.
- **macOS:** `ifconfig` (all), `ifconfig en0` (Wi-Fi is usually en0). Look for `inet 192.168.1.5 netmask 0xffffff00` (0xffffff00 = 255.255.255.0) and `ether` = MAC. Shortcut: `ipconfig getifaddr en0` prints only the IP. Linux: `ip addr` (or `ifconfig` if net-tools is installed).

### arp: the IP → MAC cache
- **Does:** shows/edits the ARP table: which MAC belongs to which IP on my LAN.
- **Windows:** `arp -a` show; `arp -d *` clear all (admin cmd); `arp -d 192.168.10.11` clear one; `arp -s 192.168.10.11 00-aa-bb-cc-dd-ee` add static.
- **macOS:** `arp -a`, `sudo arp -d -a` (clear all), `arp -n` style flags. Linux: `ip neigh`.
- **Output:** IP, MAC, type dynamic/static. Only hosts on the **same LAN** appear. For a remote host you will see the **gateway's** MAC, not the remote host's (good viva point). Empty table? You haven't talked to anyone yet: ping first.

### netstat: my connections and ports
- **Does:** lists active TCP/UDP connections, listening ports, routing table and protocol statistics.
- **Windows:** `netstat -a` (all, including listening), `-n` (numbers, no name lookup), `-o` (PID), `-b` (program name, admin), `-r` (routing table, same as `route print`), `-s` (per-protocol stats), `-e` (Ethernet stats). Typical: `netstat -ano`.
- **macOS:** `netstat -an` (connections), `netstat -rn` (routing table), `netstat -s`; `lsof -i -P` shows which app owns which port.
- **Output columns:** Proto, Local Address (my IP:port), Foreign Address (remote IP:port), State (LISTENING, ESTABLISHED, TIME_WAIT, CLOSE_WAIT, SYN_SENT). In PT, `netstat` on a PC after opening a web page shows the HTTP connection to port 80.

### nbtstat: NetBIOS over TCP/IP (Windows only)
- **Does:** shows NetBIOS names (Windows computer/workgroup names) and the NetBIOS name cache. Old Windows file-sharing naming, works on UDP 137/138 and TCP 139.
- **Windows:** `nbtstat -n` (my local NetBIOS names), `nbtstat -A 192.168.1.20` (names of remote machine by IP, capital A), `nbtstat -a PCNAME` (by name), `nbtstat -c` (name cache), `nbtstat -r` (names resolved by broadcast/WINS), `nbtstat -R` (purge and reload cache).
- **macOS:** no nbtstat. Closest: `smbutil lookup PCNAME` and `smbutil status 192.168.1.20`.
- **Output:** a table of Name, `<00>`/`<20>` type codes (`<00>` workstation, `<20>` file server), Type UNIQUE/GROUP, Status Registered. If NetBIOS is disabled, you get "Host not found".

### nslookup: ask DNS
- **Does:** queries a DNS server to turn a name into an IP (or the reverse). Tests whether DNS works.
- **Both Windows and mac:** `nslookup google.com`, `nslookup google.com 8.8.8.8` (ask a specific server), `nslookup -type=mx gmail.com` (mail servers), `-type=ns`, `-type=aaaa`, `nslookup 8.8.8.8` (reverse lookup). mac also has `dig google.com` and `host google.com`.
- **Output:** first `Server:` and `Address:` = the DNS server that answered, then `Name:` and `Address(es):` = the answer. "Non-authoritative answer" = it came from a cache, not from the domain's own server. In PT, nslookup only works if you placed a DNS server and set it on the PC; otherwise it times out.

### route: view/edit the routing table
- **Does:** shows which gateway/interface the OS uses for each destination network, and lets you add/remove routes.
- **Windows:** `route print` (same as `netstat -r`), `route add 10.0.0.0 mask 255.0.0.0 192.168.1.1` (temporary), `route -p add ...` (persistent), `route delete 10.0.0.0`. Needs admin cmd for add/delete.
- **macOS:** `netstat -rn` to view (route has no "print"), `route -n get default` (shows default gateway), `sudo route add -net 10.0.0.0/8 192.168.1.1`, `sudo route delete -net 10.0.0.0/8`. Linux: `ip route` / `route -n`.
- **Output:** the line with destination `0.0.0.0` mask `0.0.0.0` (Windows) or `default` (mac) is the **default route** pointing at your gateway. Lower "Metric" is preferred.

### traceroute / tracert: which routers are on the path?
- **Does:** lists each router (hop) between you and the destination. It sends packets with TTL=1, 2, 3...; each router that drops one (TTL reached 0) sends back ICMP Time Exceeded, revealing itself.
- **Windows:** `tracert google.com`, `tracert -d ip` (no DNS names, much faster), `tracert -h 15 ip` (max hops). Uses ICMP Echo.
- **macOS/Linux:** `traceroute google.com`, `traceroute -n` (no names), `traceroute -I` (use ICMP instead of the default UDP probes).
- **Output:** one line per hop with three times. `* * *` = that hop didn't reply (often a firewall), not necessarily a failure. In our single-LAN topology there is just **1 hop**: the destination itself.

### nmap: who is on the network and what ports are open
- **Does:** network scanner. Host discovery, port scanning, service/OS detection. Not built into Windows or mac; install from nmap.org (Windows, includes Zenmap GUI) or `brew install nmap` on Mac. **Only scan networks you own or are allowed to (the lab LAN).**
- **Commands:**
  - `nmap -sn 192.168.1.0/24` ping sweep: which hosts are up, no port scan.
  - `nmap 192.168.1.10` scan the 1000 most common TCP ports of one host.
  - `nmap -p 22,80,443 192.168.1.10` specific ports; `-p-` all 65535.
  - `nmap -sV 192.168.1.10` detect service versions.
  - `sudo nmap -O 192.168.1.10` guess the OS (needs root/admin).
  - `nmap -A 192.168.1.10` aggressive: OS + versions + scripts + traceroute.
- **Output:**
  ```
  Nmap scan report for 192.168.1.10
  Host is up (0.0040s latency).
  Not shown: 997 closed tcp ports (conn-refused)
  PORT    STATE SERVICE
  22/tcp  open  ssh
  80/tcp  open  http
  443/tcp open  https
  ```
  `open` = a program is listening, `closed` = reachable but nothing listening, `filtered` = a firewall dropped the probe.

---

## 9. Viva questions

1. **What is a NIC and what does "installing a LAN card" mean in PT?** The hardware interface with a MAC address that connects a host to the network. In PT you power off, drag a module in the Physical tab, and power on.
2. **Hub vs switch?** Hub is Layer 1, repeats bits to all ports, one collision domain, half duplex. Switch is Layer 2, learns MACs and forwards only to the right port, one collision domain per port, full duplex.
3. **Switch vs access point vs wireless router?** Switch connects wired hosts. AP bridges wireless clients onto the wired LAN (Layer 2). A wireless router (WRT300N) is router + switch + AP + DHCP in one box.
4. **Straight-through vs crossover, when to use each?** Straight for unlike devices (PC-switch, switch-router). Crossover for like devices (PC-PC, switch-switch, router-router, PC-router).
5. **T568A vs T568B?** They differ only by swapping the orange and green pairs. B-B = straight, A-B = crossover.
6. **What is Auto-MDIX?** A port feature that detects the cable type and swaps transmit/receive pins internally, so either cable works.
7. **What is an SSID?** The name of the wireless network that the AP broadcasts.
8. **Why WPA2-PSK and not WEP?** WEP is broken (RC4, weak IVs, crackable in minutes). WPA2 uses AES-CCMP and is far stronger. PSK means everyone shares one passphrase.
9. **What does ping use?** ICMP Echo Request (type 8) and Echo Reply (type 0). It works at the network layer, no ports.
10. **Why does the first ping often time out?** The sender must first ARP for the destination MAC; the first packet is dropped or delayed while ARP completes.
11. **What does TTL in the ping reply tell you?** Windows hosts start at 128, Linux at 64. Each router decrements it by 1, so 128 means same LAN and 127 means one router.
12. **How does tracert work?** Sends packets with TTL 1, 2, 3...; each router that drops one returns ICMP Time Exceeded, so you learn every hop.
13. **ping vs pathping?** ping tests one destination. pathping finds every hop and measures loss at each one, so it tells you where the loss is.
14. **What does `arp -a` show for a host in another network?** Nothing for that host. You'll only see the default gateway's MAC, because frames to remote hosts go to the gateway.
15. **netstat -ano: what do the columns mean?** Protocol, local IP:port, remote IP:port, state (LISTENING, ESTABLISHED...), and the owning process ID.
16. **What is nbtstat used for?** Viewing NetBIOS names and the NetBIOS name cache on Windows (`-n` local names, `-A ip` remote names, `-c` cache).
17. **What does nslookup do, and what is a "non-authoritative answer"?** Queries DNS for name ↔ IP. Non-authoritative means it came from a resolver's cache, not the zone's own server.
18. **`route print` vs `netstat -rn`?** Both show the routing table; `route print` on Windows, `netstat -rn` on mac/Linux (`netstat -r` also works on Windows). The 0.0.0.0/0 (default) route points at the gateway.
19. **What does `nmap -sn` do vs plain `nmap ip`?** `-sn` only finds which hosts are up (ping sweep). Plain `nmap ip` scans the 1000 common TCP ports of that host.
20. **Why doesn't the switch need an IP address?** It forwards by MAC at Layer 2. An IP on a switch (on interface VLAN 1) is only for managing it remotely via Telnet/SSH.
