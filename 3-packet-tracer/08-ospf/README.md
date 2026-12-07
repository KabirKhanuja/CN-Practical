# Experiment 8: Dynamic Routing Deployment via Single-Area OSPFv2

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions
4. The idea in plain English
5. Theory you need
6. Solution
7. Verify
8. RIP vs OSPF (useful for both experiments)
9. Viva questions

---

## 1. Aim

Dynamic Routing Deployment via Single-Area OSPFv2.

---

## 2. How to perform the practical

**Tools:** Cisco Packet Tracer only.
**Devices needed:** 3 routers (2911), 3 switches (2960), 3 PCs.

Menu and device names below may differ slightly by PT version. Hover over an icon in the bottom-left box to see its name.

### Step 1: Place the devices

Bottom-left device box: top row = category, bottom row = sub-type, models appear in the box to the right. Arrange the routers as a **triangle**, each with its switch and PC below it.

| Device | Picker path | Model to drag | Rename to |
|---|---|---|---|
| 3 routers | Network Devices → Routers | **2911** | R1, R2, R3 |
| 3 switches | Network Devices → Switches | **2960** (2960-24TT) | SW1, SW2, SW3 |
| 3 PCs | End Devices → End Devices | **PC** (PC-PT) | PC1, PC2, PC3 |

### Step 2: Cables

**Connections** (⚡). Don't use "Automatically Choose Connection Type": it picks random ports and the configs below won't match.

**Copper Straight-Through** (solid line) for the LAN side:

| From | Port | To | Port |
|---|---|---|---|
| PC1 | FastEthernet0 | SW1 | FastEthernet0/1 |
| PC2 | FastEthernet0 | SW2 | FastEthernet0/1 |
| PC3 | FastEthernet0 | SW3 | FastEthernet0/1 |
| SW1 | GigabitEthernet0/1 | R1 | GigabitEthernet0/0 |
| SW2 | GigabitEthernet0/1 | R2 | GigabitEthernet0/0 |
| SW3 | GigabitEthernet0/1 | R3 | GigabitEthernet0/0 |

**Copper Cross-Over** (dashed line) between routers:

| From | Port | To | Port |
|---|---|---|---|
| R1 | GigabitEthernet0/1 | R2 | GigabitEthernet0/1 |
| R1 | GigabitEthernet0/2 | R3 | GigabitEthernet0/1 |
| R2 | GigabitEthernet0/2 | R3 | GigabitEthernet0/2 |

Port rule: Gi0/0 = LAN, Gi0/1 = link to the lower-numbered router, Gi0/2 = link to the higher-numbered one. Router links stay red until configured.

### Step 3: IP addresses on the PCs

Click the PC → **Desktop** → **IP Configuration** → **Static**.

| PC | IP address | Subnet mask | Default gateway |
|---|---|---|---|
| PC1 | 192.168.1.10 | 255.255.255.0 | 192.168.1.1 |
| PC2 | 192.168.2.10 | 255.255.255.0 | 192.168.2.1 |
| PC3 | 192.168.3.10 | 255.255.255.0 | 192.168.3.1 |

The switches need no configuration.

### How to enter commands on a router (same for R1, R2, R3)

1. Click the router → **CLI** tab.
2. At `Would you like to enter the initial configuration dialog? [yes/no]:` type `no` and press Enter. Press Enter again to get `Router>`.
3. Copy the block for that router, click in the CLI window and paste: **Ctrl+V on the Windows lab PC** (or right-click → Paste); Cmd+V on Mac. Press **Enter** once at the end so the last line runs.
4. If paste doesn't work, type it. Short forms work: `en`, `conf t`, `int g0/0`, `no sh`.
5. If the CLI gets stuck, press **Ctrl+Shift+6** (same on Windows and Mac).
6. Screenshots: **Win+Shift+S** on Windows (Mac: Cmd+Shift+4). Save the .pkt often with **Ctrl+S** (Mac: Cmd+S).

These are the same configs as section 6, with the `!` comments removed so they paste cleanly. `write memory` at the end saves the config (same as `copy running-config startup-config`, without the extra prompt).

### Step 4: Configure R1

```
enable
configure terminal
hostname R1
no ip domain-lookup
line console 0
 logging synchronous
 exit
interface gigabitEthernet0/0
 description LAN 192.168.1.0
 ip address 192.168.1.1 255.255.255.0
 no shutdown
 exit
interface gigabitEthernet0/1
 description Link to R2
 ip address 10.0.12.1 255.255.255.252
 no shutdown
 exit
interface gigabitEthernet0/2
 description Link to R3
 ip address 10.0.13.1 255.255.255.252
 no shutdown
 exit
router ospf 1
 router-id 1.1.1.1
 network 192.168.1.0 0.0.0.255 area 0
 network 10.0.12.0 0.0.0.3 area 0
 network 10.0.13.0 0.0.0.3 area 0
 passive-interface gigabitEthernet0/0
 end
write memory
```

### Step 5: Configure R2

```
enable
configure terminal
hostname R2
no ip domain-lookup
line console 0
 logging synchronous
 exit
interface gigabitEthernet0/0
 description LAN 192.168.2.0
 ip address 192.168.2.1 255.255.255.0
 no shutdown
 exit
interface gigabitEthernet0/1
 description Link to R1
 ip address 10.0.12.2 255.255.255.252
 no shutdown
 exit
interface gigabitEthernet0/2
 description Link to R3
 ip address 10.0.23.1 255.255.255.252
 no shutdown
 exit
router ospf 1
 router-id 2.2.2.2
 network 192.168.2.0 0.0.0.255 area 0
 network 10.0.12.0 0.0.0.3 area 0
 network 10.0.23.0 0.0.0.3 area 0
 passive-interface gigabitEthernet0/0
 end
write memory
```

### Step 6: Configure R3

```
enable
configure terminal
hostname R3
no ip domain-lookup
line console 0
 logging synchronous
 exit
interface gigabitEthernet0/0
 description LAN 192.168.3.0
 ip address 192.168.3.1 255.255.255.0
 no shutdown
 exit
interface gigabitEthernet0/1
 description Link to R1
 ip address 10.0.13.2 255.255.255.252
 no shutdown
 exit
interface gigabitEthernet0/2
 description Link to R2
 ip address 10.0.23.2 255.255.255.252
 no shutdown
 exit
router ospf 1
 router-id 3.3.3.3
 network 192.168.3.0 0.0.0.255 area 0
 network 10.0.13.0 0.0.0.3 area 0
 network 10.0.23.0 0.0.0.3 area 0
 passive-interface gigabitEthernet0/0
 end
write memory
```

As each neighbor comes up you'll see a message like:
```
%OSPF-5-ADJCHG: Process 1, Nbr 2.2.2.2 on GigabitEthernet0/1 from LOADING to FULL, Loading Done
```
That means the two routers are now OSPF neighbors. Press **Fast Forward Time** a few times if things are slow.

### Sample inputs (what to test)

| On | Type | Expected result |
|---|---|---|
| R1, R2, R3 (`#` prompt) | `show ip ospf neighbor` | 2 neighbors each, state **FULL** (FULL/DR, FULL/BDR or FULL/DROTHER, all fine) |
| R1 | `show ip route` | `O 192.168.2.0/24 [110/2] via 10.0.12.2` and `O 192.168.3.0/24 [110/2] via 10.0.13.2` |
| R1 | `show ip protocols` | Router ID 1.1.1.1, the three networks, passive Gi0/0 |
| PC1 → Command Prompt | `ping 192.168.2.10` (PC2) | replies, TTL=126 (first may time out: ARP) |
| PC1 | `ping 192.168.3.10` (PC3) | replies, **TTL=126** (two routers crossed) |
| PC2 | `ping 192.168.3.10` (PC3) | replies |
| PC1 | `tracert 192.168.3.10` | 192.168.1.1 → 10.0.13.2 → 192.168.3.10 (direct R1–R3 link) |
| Failover: R1 | shut Gi0/2, then `show ip route ospf` | 192.168.3.0 now `[110/3] via 10.0.12.2` |
| Failover: PC1 | `tracert 192.168.3.10` | 192.168.1.1 → 10.0.12.2 → 10.0.23.2 → 192.168.3.10 (via R2) |

### Step 7: Verify

1. R1# `show ip ospf neighbor`. 📸 2.2.2.2 and 3.3.3.3, both FULL. (Do it on R2 and R3 too.)
2. R1# `show ip route`. 📸 The O routes with `[110/2]`.
3. R1# `show ip protocols`. 📸 Router ID, networks, passive interface.
4. PC1 → Command Prompt → `ping 192.168.3.10`. 📸 TTL=126.
5. PC1 → `tracert 192.168.3.10`. 📸 3 lines, going through 10.0.13.2 (R3 directly).

### Step 8: Failover demo (the highlight)

1. On PC1 start a non-stop ping: `ping -t 192.168.3.10` (leave it running).
2. On R1, break the direct R1–R3 link:
   ```
   configure terminal
   interface gigabitEthernet0/2
    shutdown
    do show ip route ospf
   ```
   You'll see `%OSPF-5-ADJCHG: ... Nbr 3.3.3.3 ... from FULL to DOWN`, and the route changes to `O 192.168.3.0/24 [110/3] via 10.0.12.2`. 📸
3. On PC1 the ping loses at most one or two replies, then continues. Stop it with **Ctrl+C**. 📸
4. PC1 → `tracert 192.168.3.10`. Now 4 lines, through 10.0.12.2 and 10.0.23.2 (via R2). 📸 This is the proof of dynamic rerouting.
5. Bring the link back on R1:
   ```
   no shutdown
   end
   ```
   After a few seconds (up to 40 s) the neighbor is FULL again and the direct route (`[110/2] via 10.0.13.2`) is back. Press Fast Forward Time if needed.

### What to say to the examiner

> "Three routers in a triangle, each with its own LAN, all in OSPF area 0. Each router has a router ID: 1.1.1.1, 2.2.2.2, 3.3.3.3. The network commands with wildcard masks turn OSPF on for the LAN and the two /30 links. Routers send hellos every 10 seconds, become FULL neighbors, flood LSAs so all of them have the same map, and run Dijkstra to pick the lowest-cost path. R1 reaches PC3's LAN directly via R3 at cost 2. The LAN port is passive, so it is advertised but no hellos go to the PCs. When I shut the R1–R3 link, the neighbor went down, SPF ran again, and the route changed to via R2 with cost 3. Tracert confirms the new path. That is dynamic routing."

### If something goes wrong

| Problem | Fix |
|---|---|
| Router-to-router link red | Straight cable used, or port shut. Use Copper Cross-Over; `no shutdown` on both ends. |
| No OSPF neighbor | A `network` line doesn't cover the link IP, wrong wildcard, or different areas. Check `show ip protocols` and `show ip ospf interface brief`. |
| Neighbor FULL but a LAN is missing from the routes | That LAN's `network 192.168.x.0 0.0.0.255 area 0` line is missing. |
| Router ID shows 192.168.x.1 or 10.x | router-id was set after OSPF started. At `#` type `clear ip ospf process` and answer `yes`. |
| Neighbor stuck in EXSTART/EXCHANGE | MTU mismatch (rare in PT). Make the MTU the same on both ends. |
| Ports used don't match the tables | Delete the cable and redo it with the exact ports from Step 2. |
| PC pings its gateway but not other LANs | PC gateway wrong, or OSPF not converged yet. Check `ipconfig`; Fast Forward. |
| First ping 1-2 timeouts | ARP on each hop. Ping again. |
| CLI freezes on "Translating..." | Typo treated as hostname. Ctrl+Shift+6. `no ip domain-lookup` prevents it. |
| Setup dialog on boot | Fresh router. Type `no`. |
| Pasted block ran only partly / drops lines | PT's CLI can't keep up with long pastes. Paste smaller chunks (the interface part first, then the `router ospf` part) with Ctrl+V (Mac: Cmd+V). Check with `show running-config`. |
| PT asks you to log in to Cisco NetAcad on startup | Use "Guest login" / skip if offered, or log in with your NetAcad account. Ask the lab assistant if neither works. |
| `ping -t` won't stop on the PT PC | Press Ctrl+C inside the PC's Command Prompt (same on Windows and Mac). |

Handy: `do show ip ospf neighbor` works from inside config mode; `show ip route ospf` shows only the O routes. Short forms: `sh ip os nei`, `sh ip ro`. Save the .pkt file at the end (File → Save, or Ctrl+S; Mac: Cmd+S).

---

## 3. Important points / likely questions for this practical

- **What kind of protocol is OSPF?** OSPF is a **link-state** protocol. That means **every router gets the full map of the network** and works out the shortest path by itself, using Dijkstra's algorithm.
- **Hello and dead timers?** Every **10 seconds** a router sends a small "hello, I'm alive" message to its neighbors. If it hears nothing for **40 seconds** (the dead timer), it decides the neighbor is gone. **Both sides must use the same timers**, the same area and the same subnet, or they won't become neighbors.
- **What does `[110/2]` mean?** **110 is the administrative distance**, which is how much the router trusts OSPF compared to other sources (lower is more trusted). **2 is the cost**, the total "distance" of that path.
- **How is cost calculated?** **Cost = 100 Mbps ÷ link speed.** So a 100 Mbps FastEthernet link costs 1. Gigabit should be 0.1, but cost can't go below 1, so it **also shows 1**.
- **Wildcard mask?** It's the **subnet mask flipped**: 0 means "this part must match" and 255 means "anything". So /24 (255.255.255.0) becomes **0.0.0.255**, and /30 (255.255.255.252) becomes **0.0.0.3**.
- **Router ID?** It's the **name of the router inside OSPF**, written like an IP (1.1.1.1). It comes from the `router-id` command if you set one; otherwise the highest loopback IP; otherwise the highest active interface IP.
- **Area 0?** **Area 0 is the backbone**, the central area that all others must connect to. Single-area OSPF means **all routers are in area 0**.
- **Why passive-interface on Gi0/0?** It means **"advertise this LAN, but don't send hellos into it"**. There are only PCs there, no routers, so hellos would be wasted, and it stops a fake router from joining.
- **Why /30 on router links?** A link between two routers **needs only 2 IP addresses**, and /30 gives exactly 2 usable ones, so **no addresses are wasted**.
- **What happened in the failover?** When I shut the R1–R3 link, **R1 lost R3 as a neighbor, told all routers the link was gone, and every router recalculated**. The route to 192.168.3.0 **switched to go through R2, with cost 3** instead of 2.

---

## 4. The idea in plain English

Three college campuses, each with its own router and its own LAN: R1 has 192.168.1.0, R2 has 192.168.2.0, R3 has 192.168.3.0. The three routers are wired to each other in a **triangle**, so between any two campuses there are two possible paths: the direct link, or the long way round through the third router.

Out of the box, each router only knows the networks plugged directly into it. R1 has no idea 192.168.3.0 exists. We could type static routes on every router, but if a link breaks, static routes don't adapt. So we let the routers talk to each other with **OSPF**.

Here is the story of what OSPF does. As soon as you enable it, R1 starts shouting small **Hello** packets out of every OSPF interface every 10 seconds ("I'm 1.1.1.1, anyone here?"). R2 hears it, replies, and they become **neighbors**. Then they swap their whole maps: each router describes its links ("I have 192.168.1.0/24 and links to R2 and R3, cost 1 each") in packets called **LSAs**. These are flooded to every router in the area, so after a few seconds **all three routers hold the same map** of the whole network (the link-state database). Each router then runs **Dijkstra's shortest path first** algorithm on that map, with itself as the root, and puts the best paths in its routing table.

So R1 learns "192.168.3.0 is reachable via R3 directly, cost 2" (the long way via R2 would cost 3). Now the fun part: if we shut the R1–R3 link, R1 and R3 lose the neighbor, flood a new LSA saying "that link is gone", everyone re-runs Dijkstra, and within seconds traffic from PC1 to PC3 flows through R2 instead. That's dynamic routing, and that's why we chose the triangle.

```
                     PC1 192.168.1.10
                         |
                      [SW1]
                         | Gi0/0  192.168.1.1
                    +---------+
                    |   R1    |  router-id 1.1.1.1
                    +---------+
          10.0.12.1 Gi0/1   Gi0/2 10.0.13.1
                   /               \
      10.0.12.0/30/                 \10.0.13.0/30
                 /                   \
      10.0.12.2 Gi0/1               Gi0/1 10.0.13.2
          +---------+             +---------+
          |   R2    |-------------|   R3    |
          +---------+ Gi0/2  Gi0/2+---------+
   2.2.2.2    |   10.0.23.1  10.0.23.2  |   3.3.3.3
              |     10.0.23.0/30        |
        Gi0/0 | 192.168.2.1      Gi0/0  | 192.168.3.1
           [SW2]                     [SW3]
              |                         |
     PC2 192.168.2.10          PC3 192.168.3.10
```

Port rule so you never get confused: **Gi0/0 = LAN. Gi0/1 = link to the lower-numbered neighbor router, Gi0/2 = link to the higher-numbered one** (for R1 that's R2 on Gi0/1 and R3 on Gi0/2; for R3 it's R1 on Gi0/1 and R2 on Gi0/2). On each /30 link the lower-numbered router takes .1.

---

## 5. Theory you need

**Static vs dynamic routing.** Static: you type every route by hand, no overhead, but no automatic recovery. Dynamic: routers exchange information and recompute routes when the topology changes.

**Link state (OSPF) vs distance vector (RIP).** In distance vector, each router only tells its neighbors "I can reach X in N hops" (routing by rumour). In link state, each router tells **everyone** what its own links are, so every router has the full map and calculates paths itself.

**How OSPF works, in order:**
1. **Hello** packets every **10 s** on Ethernet (multicast **224.0.0.5**). If no hello for **40 s** (dead interval = 4 × hello), the neighbor is declared down. Hello/dead timers must **match** on both sides, plus same area, same subnet/mask, and same authentication, or they won't become neighbors.
2. **Neighbor states:** Down → Init → 2-Way → ExStart → Exchange → Loading → **Full**. FULL means the databases are synchronized.
3. **LSAs** (Link State Advertisements) are the "map pieces". They are carried in LSU packets and flooded through the area. Five OSPF packet types: Hello, DBD (database description), LSR (request), LSU (update), LSAck.
4. **SPF / Dijkstra:** each router builds a shortest-path tree from the LSDB with itself as root.
5. Results go into the routing table marked **O**, administrative distance **110**.

**Cost (metric).** cost = reference bandwidth / interface bandwidth = **10^8 / bandwidth in bps** (reference 100 Mbps). FastEthernet (100 Mbps) = 1, Ethernet (10 Mbps) = 10, a T1 serial (1.544 Mbps) = 64. GigabitEthernet would be 0.1 but cost can't go below 1, so it's also **1**. That's why on modern networks you set `auto-cost reference-bandwidth 1000` (on every router) so that Gig = 1 and Fast = 10. The total cost of a route = sum of outgoing interface costs along the path.

**Router ID.** A 32-bit number written like an IP that names the router in OSPF. Chosen as: (1) `router-id` command, else (2) highest loopback IP, else (3) highest active interface IP. We set it manually: 1.1.1.1, 2.2.2.2, 3.3.3.3.

**Areas.** OSPF can split a big network into areas to keep LSDBs small. **Area 0 is the backbone**; every other area must connect to it. "Single-area" means everything is in area 0.

**DR/BDR.** On a multi-access segment (Ethernet), routers elect a **Designated Router** and a **Backup DR** so that everybody syncs with the DR instead of with everyone else (fewer adjacencies). Highest OSPF priority wins (default 1), tie → highest router ID. Priority 0 = never DR. Election is not pre-emptive: whoever is up first may keep the role. DR listens on 224.0.0.6.

**Wildcard mask.** The `network` command uses an inverted mask: 0 = "must match", 1 = "don't care". Wildcard = 255.255.255.255 − subnet mask.

| Subnet mask | Wildcard |
|---|---|
| 255.255.255.0 (/24) | 0.0.0.255 |
| 255.255.255.252 (/30) | 0.0.0.3 |
| 255.255.255.192 (/26) | 0.0.0.63 |
| 255.255.0.0 (/16) | 0.0.255.255 |

`network 10.0.12.0 0.0.0.3 area 0` means "any of my interfaces whose IP falls in 10.0.12.0 to 10.0.12.3: run OSPF on it, put it in area 0, and advertise its network".

**Why OSPF over RIP?** No 15-hop limit, fast convergence (triggered LSAs, not 30 s timers), cost based on bandwidth not hop count, classless with VLSM, no routing loops (every router has the full map), areas for scalability, open standard.

---

## 6. Solution

### 6.1 IP plan

| Device | Interface | IP / mask | Connects to |
|---|---|---|---|
| R1 | Gi0/0 | 192.168.1.1 /24 | SW1 Gi0/1 |
| R1 | Gi0/1 | 10.0.12.1 /30 (255.255.255.252) | R2 Gi0/1 |
| R1 | Gi0/2 | 10.0.13.1 /30 | R3 Gi0/1 |
| R2 | Gi0/0 | 192.168.2.1 /24 | SW2 Gi0/1 |
| R2 | Gi0/1 | 10.0.12.2 /30 | R1 Gi0/1 |
| R2 | Gi0/2 | 10.0.23.1 /30 | R3 Gi0/2 |
| R3 | Gi0/0 | 192.168.3.1 /24 | SW3 Gi0/1 |
| R3 | Gi0/1 | 10.0.13.2 /30 | R1 Gi0/2 |
| R3 | Gi0/2 | 10.0.23.2 /30 | R2 Gi0/2 |
| PC1 | Fa0 | 192.168.1.10 /24, GW 192.168.1.1 | SW1 Fa0/1 |
| PC2 | Fa0 | 192.168.2.10 /24, GW 192.168.2.1 | SW2 Fa0/1 |
| PC3 | Fa0 | 192.168.3.10 /24, GW 192.168.3.1 | SW3 Fa0/1 |

Router IDs: R1 = 1.1.1.1, R2 = 2.2.2.2, R3 = 3.3.3.3. Process ID 1 everywhere (process ID is local, it doesn't have to match, but keep it 1).

Why /30 on links: a router-to-router link only needs 2 host addresses. /30 = 4 addresses = network, 2 hosts, broadcast. No waste.

### 6.2 Build steps

1. Drag three **2911** routers (R1, R2, R3), three **2960** switches (SW1, SW2, SW3), three **PC** (PC1, PC2, PC3). Arrange as a triangle.
2. **Copper Straight-Through:** PCx Fa0 → SWx Fa0/1; SWx Gi0/1 → Rx Gi0/0.
3. **Copper Cross-Over** (dashed line) between routers:
   - R1 Gi0/1 ↔ R2 Gi0/1
   - R1 Gi0/2 ↔ R3 Gi0/1
   - R2 Gi0/2 ↔ R3 Gi0/2
   
   (The lightning "Automatically Choose Connection Type" also works, but it picks the first free port, so you lose control of which Gi port is used. Use Cross-Over and pick ports yourself.)
4. PC IPs and gateways.
5. On each router CLI: answer `no` to the initial configuration dialog, then paste its block below.

### 6.3 R1

```
enable
configure terminal
hostname R1
no ip domain-lookup                              ! stop typo DNS lookups
line console 0
 logging synchronous                             ! keep OSPF messages from breaking your typing
 exit
interface gigabitEthernet0/0
 description LAN 192.168.1.0
 ip address 192.168.1.1 255.255.255.0            ! gateway for PC1
 no shutdown
 exit
interface gigabitEthernet0/1
 description Link to R2
 ip address 10.0.12.1 255.255.255.252           ! /30 link to R2
 no shutdown
 exit
interface gigabitEthernet0/2
 description Link to R3
 ip address 10.0.13.1 255.255.255.252           ! /30 link to R3
 no shutdown
 exit
router ospf 1                                    ! start OSPF process 1
 router-id 1.1.1.1                               ! set ID BEFORE neighbors form
 network 192.168.1.0 0.0.0.255 area 0            ! LAN: run OSPF here and advertise it
 network 10.0.12.0 0.0.0.3 area 0                ! link to R2
 network 10.0.13.0 0.0.0.3 area 0                ! link to R3
 passive-interface gigabitEthernet0/0            ! advertise LAN but send no hellos to PCs
 end
copy running-config startup-config
```

### 6.4 R2

```
enable
configure terminal
hostname R2
no ip domain-lookup
line console 0
 logging synchronous
 exit
interface gigabitEthernet0/0
 description LAN 192.168.2.0
 ip address 192.168.2.1 255.255.255.0
 no shutdown
 exit
interface gigabitEthernet0/1
 description Link to R1
 ip address 10.0.12.2 255.255.255.252
 no shutdown
 exit
interface gigabitEthernet0/2
 description Link to R3
 ip address 10.0.23.1 255.255.255.252
 no shutdown
 exit
router ospf 1
 router-id 2.2.2.2
 network 192.168.2.0 0.0.0.255 area 0
 network 10.0.12.0 0.0.0.3 area 0
 network 10.0.23.0 0.0.0.3 area 0
 passive-interface gigabitEthernet0/0
 end
copy running-config startup-config
```

### 6.5 R3

```
enable
configure terminal
hostname R3
no ip domain-lookup
line console 0
 logging synchronous
 exit
interface gigabitEthernet0/0
 description LAN 192.168.3.0
 ip address 192.168.3.1 255.255.255.0
 no shutdown
 exit
interface gigabitEthernet0/1
 description Link to R1
 ip address 10.0.13.2 255.255.255.252
 no shutdown
 exit
interface gigabitEthernet0/2
 description Link to R2
 ip address 10.0.23.2 255.255.255.252
 no shutdown
 exit
router ospf 1
 router-id 3.3.3.3
 network 192.168.3.0 0.0.0.255 area 0
 network 10.0.13.0 0.0.0.3 area 0
 network 10.0.23.0 0.0.0.3 area 0
 passive-interface gigabitEthernet0/0
 end
copy running-config startup-config
```

When the second router of a pair is configured you'll see:
```
%OSPF-5-ADJCHG: Process 1, Nbr 2.2.2.2 on GigabitEthernet0/1 from LOADING to FULL, Loading Done
```
That line is the proof that the adjacency formed.

**Optional extras (only if asked):**
- Point-to-point links skip the DR/BDR election: on each router-to-router interface `ip ospf network point-to-point`. Then neighbor state shows `FULL/  -`.
- Make Gig and Fast costs different: `auto-cost reference-bandwidth 1000` under `router ospf 1` on **all** routers.
- Change cost by hand: `ip ospf cost 50` on an interface (used to force a path).
- Alternative network statement per exact interface: `network 10.0.12.1 0.0.0.0 area 0`.

---

## 7. Verify

**R1# show ip ospf neighbor**
```
Neighbor ID     Pri   State           Dead Time   Address         Interface
2.2.2.2           1   FULL/DR         00:00:35    10.0.12.2       GigabitEthernet0/1
3.3.3.3           1   FULL/DR         00:00:32    10.0.13.2       GigabitEthernet0/2
```
**FULL** is what matters. DR/BDR depends on who booted first, so you may see `FULL/BDR` instead; both are fine. Dead Time counts down from 40 and resets to 40 every hello (10 s).

**R1# show ip route**
```
Gateway of last resort is not set

     10.0.0.0/8 is variably subnetted, 5 subnets, 2 masks
C       10.0.12.0/30 is directly connected, GigabitEthernet0/1
L       10.0.12.1/32 is directly connected, GigabitEthernet0/1
C       10.0.13.0/30 is directly connected, GigabitEthernet0/2
L       10.0.13.1/32 is directly connected, GigabitEthernet0/2
O       10.0.23.0/30 [110/2] via 10.0.12.2, 00:02:10, GigabitEthernet0/1
                     [110/2] via 10.0.13.2, 00:02:10, GigabitEthernet0/2
     192.168.1.0/24 is variably subnetted, 2 subnets, 2 masks
C       192.168.1.0/24 is directly connected, GigabitEthernet0/0
L       192.168.1.1/32 is directly connected, GigabitEthernet0/0
O    192.168.2.0/24 [110/2] via 10.0.12.2, 00:02:10, GigabitEthernet0/1
O    192.168.3.0/24 [110/2] via 10.0.13.2, 00:02:10, GigabitEthernet0/2
```
How to read `O 192.168.3.0/24 [110/2] via 10.0.13.2`: learned by OSPF, AD 110, cost 2 (R1 Gi0/2 = 1 + R3 Gi0/0 = 1), next hop R3. 10.0.23.0 has **two equal-cost paths** (cost 2 either way), so OSPF load-balances over both.

**R1# show ip protocols**
```
Routing Protocol is "ospf 1"
  Outgoing update filter list for all interfaces is not set
  Incoming update filter list for all interfaces is not set
  Router ID 1.1.1.1
  Number of areas in this router is 1. 1 normal 0 stub 0 nssa
  Maximum path: 4
  Routing for Networks:
    192.168.1.0 0.0.0.255 area 0
    10.0.12.0 0.0.0.3 area 0
    10.0.13.0 0.0.0.3 area 0
  Passive Interface(s):
    GigabitEthernet0/0
  Routing Information Sources:
    Gateway         Distance      Last Update
    1.1.1.1              110      00:03:01
    2.2.2.2              110      00:02:15
    3.3.3.3              110      00:02:12
  Distance: (default is 110)
```

Other good ones: `show ip ospf interface brief` (cost and state per interface), `show ip ospf database` (the LSDB: one Router LSA per router, Network LSAs from DRs), `show ip ospf` (router ID, SPF run count).

**PC1 → PC3:**
```
C:\>ping 192.168.3.10
Reply from 192.168.3.10: bytes=32 time<1ms TTL=126
...
C:\>tracert 192.168.3.10

Tracing route to 192.168.3.10 over a maximum of 30 hops:

  1   0 ms      0 ms      0 ms      192.168.1.1
  2   0 ms      0 ms      0 ms      10.0.13.2
  3   0 ms      0 ms      0 ms      192.168.3.10

Trace complete.
```
TTL=126 = two routers crossed. Path uses the direct R1–R3 link.

**Failover demo (the highlight):**
```
R1# configure terminal
R1(config)# interface gigabitEthernet0/2
R1(config-if)# shutdown
%OSPF-5-ADJCHG: Process 1, Nbr 3.3.3.3 on GigabitEthernet0/2 from FULL to DOWN, Neighbor Down: Interface down or detached
R1(config-if)# do show ip route ospf
O    192.168.3.0/24 [110/3] via 10.0.12.2, 00:00:04, GigabitEthernet0/1
...
```
Now from PC1:
```
C:\>tracert 192.168.3.10
  1   0 ms      0 ms      0 ms      192.168.1.1
  2   0 ms      0 ms      0 ms      10.0.12.2
  3   0 ms      0 ms      0 ms      10.0.23.2
  4   0 ms      0 ms      0 ms      192.168.3.10
```
Cost went from 2 to 3 and the path goes via R2. Bring it back with `no shutdown`; within ~a few seconds to 40 s the neighbor returns to FULL and the direct route is back. (Tip: start `ping -t 192.168.3.10` on PC1 before the shutdown; you'll see at most a reply or two lost.)

---

## 8. RIP vs OSPF (useful for both experiments)

| | RIP (v2) | OSPF (v2) |
|---|---|---|
| Type | Distance vector | Link state |
| Algorithm | Bellman-Ford | Dijkstra (SPF) |
| Metric | Hop count | Cost (based on bandwidth) |
| Max size | 15 hops (16 = unreachable) | No hop limit |
| Updates | Full table every 30 s | Hellos every 10 s, LSAs only on change (refresh every 30 min) |
| Convergence | Slow, can count to infinity | Fast |
| Knows | Only what neighbors say | Full topology map of the area |
| Classless/VLSM | Yes (v2), v1 no | Yes |
| Admin distance | 120 | 110 |
| Transport | UDP 520, multicast 224.0.0.9 | IP protocol 89, multicast 224.0.0.5 / .6 |
| Hierarchy | Flat | Areas, area 0 backbone |
| Resources | Low CPU/memory | More CPU/memory |
| Best for | Small simple networks | Medium to large networks |

---

## 9. Viva questions

1. **What is OSPF?** OSPF stands for **Open Shortest Path First**. It is a **link-state routing protocol** used inside one organisation: every router learns the full map of the network and picks the **lowest-cost path** using Dijkstra's algorithm. "Open" means it is a public standard, not Cisco-only.
2. **Link state vs distance vector?** In **link state (OSPF), every router tells everyone about its own links**, so each router has the full map and calculates paths itself. In **distance vector (RIP), a router only tells its neighbors "I can reach X in N hops"**, so it trusts what it hears without seeing the full picture.
3. **What algorithm does OSPF use?** **Dijkstra's shortest path first (SPF)** algorithm. Each router puts itself at the root and works out the cheapest path to every network from its own map.
4. **What are the hello and dead timers?** The **hello timer (10 s)** is how often a router says "I'm alive" to its neighbors. The **dead timer (40 s)** is how long it waits without a hello before saying the neighbor is down. **They must match on both routers**, or they won't become neighbors.
5. **How is OSPF cost calculated?** **Cost = 100 Mbps ÷ link speed**, so a 100 Mbps link costs 1 and a 10 Mbps link costs 10. The **cost of a route is the sum of the costs of the links** it goes out through.
6. **Why is GigabitEthernet also cost 1, and how do you fix it?** 100 Mbps ÷ 1000 Mbps gives 0.1, but **cost can't go below 1**, so it is rounded up to 1. Fix it with **`auto-cost reference-bandwidth 1000`** on all routers, so Gigabit = 1 and FastEthernet = 10.
7. **What is a wildcard mask?** It's the **subnet mask flipped**: **0 means "must match", 255 means "anything"**. So for a /24 network the wildcard is 0.0.0.255, and for a /30 link it is 0.0.0.3. OSPF uses it in the `network` command.
8. **What does the `network` command actually do in OSPF?** It says: **"turn on OSPF on any of my interfaces whose IP falls in this range, put them in this area, and advertise their networks."** It does not advertise anything that isn't on a matching interface.
9. **What is the router ID and how is it chosen?** It's a **unique name for the router inside OSPF**, written like an IP, for example 1.1.1.1. It comes from the **`router-id` command first**; if not set, the highest loopback IP; if none, the highest active interface IP.
10. **What is area 0?** **Area 0 is the backbone area.** In big networks OSPF is split into areas, and every area must connect to area 0. In single-area OSPF, **everything is in area 0**.
11. **What are DR and BDR and why?** On a shared Ethernet segment with many routers, they **elect one Designated Router (DR) and a Backup (BDR)**. Everyone **exchanges maps only with the DR** instead of with every other router, which **cuts down the traffic**. The router with the highest priority wins; if tied, the highest router ID.
12. **What is an LSA? Name OSPF packet types.** An **LSA (Link State Advertisement) is one "piece of the map"**: a router saying "these are my links and their costs". The 5 packet types are **Hello, DBD** (summary of my map), **LSR** (request for a missing piece), **LSU** (the update with the actual LSAs) and **LSAck** (acknowledgement).
13. **List the OSPF neighbor states.** **Down, Init, 2-Way, ExStart, Exchange, Loading, Full.** **Full** means the two routers have exactly the same map, which is what we want.
14. **What does `[110/2]` mean?** **110 is OSPF's administrative distance** (how much the router trusts this source) and **2 is the cost** of the path. For R1 to PC3's LAN: 1 for R1's link + 1 for R3's LAN link = 2.
15. **What is administrative distance?** It is **how much a router trusts the source of a route; lower is more trusted**. If two sources give a route to the same network, the lower one wins. Connected 0, static 1, EIGRP 90, **OSPF 110, RIP 120**, so OSPF beats RIP.
16. **What is the process ID in `router ospf 1`?** It's just a **local number for the OSPF process on that router**. It **doesn't have to match** between routers; only the area must match.
17. **Why use passive-interface on the LAN?** It **advertises the LAN to other routers but doesn't send hellos into it**. There are only PCs on that side, so hellos would be wasted, and it also **stops a fake router on the LAN from joining** OSPF.
18. **Why OSPF over RIP?** The main reason: **OSPF picks paths by link speed (cost), while RIP only counts routers (hops)**, so RIP may choose a slow path. OSPF also **recovers faster** after a failure and has **no 15-hop limit**.
19. **What happened when you shut the R1–R3 link?** R1 **lost R3 as a neighbor**, sent out an update saying the link was gone, and **every router recalculated** its paths. The route to 192.168.3.0 **changed to go via R2, with cost 3** instead of 2, and the ping continued.
20. **Why /30 for router links?** A link between two routers **needs only 2 IP addresses**. A /30 has 4 addresses: network, 2 usable, broadcast, so it's **exactly enough with no waste**.
