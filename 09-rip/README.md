# Experiment 9: Dynamic Routing Deployment via RIP

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions
4. The idea in plain English
5. Theory you need
6. Solution
7. Verify
8. RIP vs OSPF
9. Viva questions

---

## 1. Aim

Dynamic Routing Deployment via RIP.

---

## 2. How to perform the practical

**Tools:** Cisco Packet Tracer only.
**Devices needed:** 3 routers (2911), 3 switches (2960), 3 PCs. Same topology and addresses as experiment 8 (OSPF); only the routing part changes.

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
3. Copy the block for that router, click in the CLI window and paste (right-click → Paste, or Cmd+V / Ctrl+V). Press **Enter** once at the end so the last line runs.
4. If paste doesn't work, type it. Short forms work: `en`, `conf t`, `int g0/0`, `no sh`, `ver 2`, `no au`.

These are the same configs as section 6, with the `!` comments removed so they paste cleanly. `write memory` at the end saves the config (same as `copy running-config startup-config`, without the extra prompt). Only the 6 lines starting at `router rip` are RIP; the rest is the same interface setup as OSPF.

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
router rip
 version 2
 no auto-summary
 network 192.168.1.0
 network 10.0.0.0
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
router rip
 version 2
 no auto-summary
 network 192.168.2.0
 network 10.0.0.0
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
router rip
 version 2
 no auto-summary
 network 192.168.3.0
 network 10.0.0.0
 passive-interface gigabitEthernet0/0
 end
write memory
```

RIP sends updates every 30 s, so routes take a little while to appear. Wait 30 to 60 s or press **Fast Forward Time** a few times.

### Sample inputs (what to test)

| On | Type | Expected result |
|---|---|---|
| R1 (`#` prompt) | `show ip route` | `R 192.168.2.0/24 [120/1] via 10.0.12.2` and `R 192.168.3.0/24 [120/1] via 10.0.13.2` |
| R2, R3 | `show ip route` | the two other LANs as R routes, `[120/1]` |
| R1 | `show ip protocols` | version 2, timers 30/180/180/240, auto-summary off, networks 10.0.0.0 and 192.168.1.0, passive Gi0/0 |
| R1 | `debug ip rip`, wait ~30 s, then `undebug all` | "sending v2 update to 224.0.0.9" and "received v2 update" lines |
| PC1 → Command Prompt | `ping 192.168.2.10` (PC2) | replies, TTL=126 (first may time out: ARP) |
| PC1 | `ping 192.168.3.10` (PC3) | replies, **TTL=126** (two routers crossed) |
| PC2 | `ping 192.168.3.10` (PC3) | replies |
| PC1 | `tracert 192.168.3.10` | 192.168.1.1 → 10.0.13.2 → 192.168.3.10 (direct R1–R3 link) |
| Failover: R1 | shut Gi0/2, wait/Fast Forward, `show ip route rip` | 192.168.3.0 now `[120/2] via 10.0.12.2` |
| Failover: PC1 | `tracert 192.168.3.10` | 192.168.1.1 → 10.0.12.2 → 10.0.23.2 → 192.168.3.10 (via R2) |

### Step 7: Verify

1. R1# `show ip route`. 📸 Two R LANs with `[120/1]`.
2. R1# `show ip protocols`. 📸 This single screen proves version 2, timers, no auto-summary, networks and passive interface.
3. R1# `debug ip rip`, wait about 30 s (or Fast Forward). 📸 One "sending" and one "received" update. Then **`undebug all`**. Point out split horizon: the update R1 sends to R2 has no 192.168.2.0 entry.
4. PC1 → Command Prompt → `ping 192.168.3.10`. 📸 TTL=126.
5. PC1 → `tracert 192.168.3.10`. 📸 3 lines, going through 10.0.13.2 (R3 directly).

### Step 8: Failover demo

1. On PC1 start a non-stop ping: `ping -t 192.168.3.10` (leave it running).
2. On R1, break the direct R1–R3 link:
   ```
   configure terminal
   interface gigabitEthernet0/2
    shutdown
    do show ip route rip
   ```
   The routes through Gi0/2 disappear at once.
3. Wait for R2's next update (up to 30 s; press Fast Forward Time), then run `do show ip route rip` again. Now you see `R 192.168.3.0/24 [120/2] via 10.0.12.2`. 📸 2 hops via R2.
4. On PC1 some replies are lost during the wait (more than with OSPF), then they come back. Stop with **Ctrl+C**. 📸
5. PC1 → `tracert 192.168.3.10`. Now 4 lines, through 10.0.12.2 and 10.0.23.2. 📸
6. Bring the link back on R1:
   ```
   no shutdown
   end
   ```
   The 1-hop route via R3 returns at the next update.

### What to say to the examiner

> "Same triangle as the OSPF experiment, now running RIP version 2. RIP is distance vector: every 30 seconds each router sends its whole table to its neighbors, and they add one hop. The metric is hop count, maximum 15. The network command is classful, so `network 10.0.0.0` covers both router links. I used `no auto-summary` so real subnets are sent, and the LAN port is passive. R1 reaches PC3's LAN in 1 hop via R3: `[120/1]`, where 120 is RIP's administrative distance. When I shut the R1–R3 link, R1 learned the route from R2 at the next update, now 2 hops. It took longer than OSPF because RIP waits for periodic updates."

### If something goes wrong

| Problem | Fix |
|---|---|
| Router link red | Straight cable used, or port shut. Use Copper Cross-Over; `no shutdown` on both ends. |
| No R routes at all | Not waited long enough, or `network` lines missing. Fast Forward; check `show ip protocols`. |
| Only some routes | One router is missing `network 10.0.0.0` or its LAN line. Check every router. |
| Routes show as 10.0.0.0/8, or v1 updates | `version 2` / `no auto-summary` missing on one router. Add on all. |
| "Last update" time above 60 s and rising | Neighbor stopped sending (passive on the wrong port?). `show run \| section rip`. |
| Passive-interface typed on a link port | No updates over that link. Passive only on Gi0/0. |
| Routers have routes but PCs can't reach other LANs | PC gateway wrong. |
| First ping timeouts | ARP. Ping again. |
| CLI freezes on "Translating..." | Typo treated as hostname. Ctrl+Shift+6. `no ip domain-lookup` prevents it. |
| Screen flooded with RIP messages | `debug` still on. Type `undebug all` (or `u all`). |
| Setup dialog on boot | Fresh router. Type `no`. |

GUI fallback: Router → Config tab → Routing → RIP → type network → Add. It makes RIPv1 with auto-summary, so still add `version 2` and `no auto-summary` in the CLI.

---

## 3. Important points / likely questions for this practical

- **What kind of protocol is RIP?** Distance vector, using Bellman-Ford. Routers only know distance (hops) and direction (next hop), not the full map.
- **Metric and limit?** Hop count. Max 15; 16 = unreachable.
- **Timers?** Update 30 s, invalid 180 s, hold-down 180 s, flush 240 s.
- **What does `[120/1]` mean?** Administrative distance 120 (RIP) / 1 hop.
- **Why `version 2`?** v2 is classless (sends the mask), uses multicast 224.0.0.9, supports authentication. v1 is classful and broadcasts.
- **Why `no auto-summary`?** So real subnets are sent, not classful summaries like 10.0.0.0/8.
- **Why no mask in `network`?** RIP's network command is classful. `network 10.0.0.0` turns RIP on for all our 10.x links.
- **Split horizon?** Never advertise a route back out of the interface it was learned on. Stops count to infinity.
- **Why passive-interface on Gi0/0?** LAN still advertised, but no updates sent to PCs.
- **RIP vs OSPF in the failover?** RIP took up to 30 s (waits for the next update); OSPF reacted in seconds.

---

## 4. The idea in plain English

We use **exactly the same topology and addresses as experiment 8 (OSPF)**, so you only have to learn one network. Three routers in a triangle, each with a LAN. Only the routing protocol changes.

RIP works like gossip between neighbors. Every 30 seconds each router turns to the routers directly next to it and reads out its whole routing table: "I can reach 192.168.1.0 in 0 hops, 10.0.12.0 in 0 hops...". The neighbor hears this, adds 1 hop (because it has to go through the speaker to get there), and if that's better than what it already knows, it writes it down: "192.168.1.0, 1 hop, via R1". Next round, it gossips that to its own neighbors, who add another hop, and so on. Nobody ever sees the whole map. Each router only knows "for network X, the **distance** is N hops and the **direction** (vector) is that neighbor". That's why it's called **distance vector**.

In our triangle, R1 hears about 192.168.3.0 from R3 directly (1 hop) and also from R2 (2 hops, via R3). It keeps the 1-hop route. If we shut the R1–R3 link, that route vanishes and R1 keeps listening: at R2's next update it hears "192.168.3.0, 1 hop from me", adds one, and installs it as 2 hops via R2. Traffic flows again. Compared to OSPF it's slower to react, and it judges paths only by hop count, so a 1-hop path over a slow link beats a 2-hop path over fast links. But it's dead simple to configure: just tell it which networks are yours.

```
                     PC1 192.168.1.10
                         |
                      [SW1]
                         | Gi0/0  192.168.1.1
                    +---------+
                    |   R1    |
                    +---------+
          10.0.12.1 Gi0/1   Gi0/2 10.0.13.1
                   /               \
      10.0.12.0/30/                 \10.0.13.0/30
                 /                   \
      10.0.12.2 Gi0/1               Gi0/1 10.0.13.2
          +---------+             +---------+
          |   R2    |-------------|   R3    |
          +---------+ Gi0/2  Gi0/2+---------+
              |   10.0.23.1  10.0.23.2  |
              |     10.0.23.0/30        |
        Gi0/0 | 192.168.2.1      Gi0/0  | 192.168.3.1
           [SW2]                     [SW3]
              |                         |
     PC2 192.168.2.10          PC3 192.168.3.10
```

Port rule (same as exp 8): Gi0/0 = LAN; Gi0/1 = link to lower-numbered neighbor router; Gi0/2 = link to higher-numbered one. Lower-numbered router gets .1 on each /30.

---

## 5. Theory you need

**Distance vector + Bellman-Ford.** Each router keeps, for every destination, the best (distance, next hop). When neighbor N says "I reach X in d hops", the router computes d + 1 and keeps the minimum over all neighbors: D(X) = min over neighbors N of { 1 + D_N(X) }. That's the Bellman-Ford equation.

**Metric = hop count.** Number of routers to cross. Directly connected = 0 in the table; a neighbor's connected network = 1. **Maximum 15 hops; 16 = infinity (unreachable).** So RIP can't run networks wider than 15 routers.

**Timers.**
| Timer | Value | Meaning |
|---|---|---|
| Update | 30 s | send the full table to neighbors |
| Invalid | 180 s | no update heard for a route → mark it unreachable (metric 16) |
| Hold-down | 180 s | ignore worse news about a route that just went bad (prevents flapping/loops) |
| Flush | 240 s | delete the route from the table |

**Count to infinity (the classic problem).** Line A - B - C, and C's LAN dies. C removes it. But before C tells B, B sends its normal update to C: "I reach that LAN in 2 hops" (it actually learned that from C). C believes it: "OK, 3 hops via B". Then B hears C say 3, updates to 4. They keep bouncing, adding one each round, until both hit 16 = infinity. Meanwhile packets loop between B and C. Fixes:
- **Split horizon:** never advertise a route back out of the interface you learned it on. B won't tell C about C's own LAN.
- **Route poisoning / poison reverse:** when a route dies, advertise it with metric 16 immediately; poison reverse = advertise routes back to the neighbor you learned them from, but with metric 16 ("don't use me for that").
- **Hold-down timers** and **triggered updates** (send immediately on a change instead of waiting 30 s).
- The 16-hop limit itself caps how long the count can go.

**RIPv1 vs RIPv2.**
| | RIPv1 | RIPv2 |
|---|---|---|
| Classful/classless | Classful: no mask in updates | Classless: mask sent, supports VLSM/CIDR |
| Updates sent to | Broadcast 255.255.255.255 | Multicast 224.0.0.9 |
| Authentication | No | Yes (MD5) |
| Auto-summary | Always | On by default, can turn off |

Both use UDP port 520.

**Auto-summary.** RIP by default summarizes subnets to their classful boundary when advertising across a different major network. E.g. 10.0.12.0/30 sent out of a 192.168.x interface becomes "10.0.0.0/8". This breaks **discontiguous** networks: if 172.16.1.0/24 hangs off R1 and 172.16.2.0/24 off R3, with 10.x links in between, both routers advertise "172.16.0.0/16" and traffic goes to the wrong place. `no auto-summary` sends real subnets. In our design nothing is discontiguous, but always type it.

**Why `network` is classful.** RIP's `network` command takes a **classful network number**, no mask. `network 10.0.0.0` turns RIP on for every interface in 10.x.x.x (all our /30 links in one line), `network 192.168.1.0` for the LAN. Even if you type `network 10.0.12.0`, IOS stores it as `10.0.0.0`.

**Administrative distance (AD).** If two sources give a route to the same network, the router trusts the lower AD.

| Source | AD |
|---|---|
| Connected | 0 |
| Static | 1 |
| EIGRP (internal) | 90 |
| OSPF | 110 |
| RIP | 120 |
| External EIGRP | 170 |
| Unknown / unusable | 255 |

So if you ran both RIP and OSPF, the OSPF routes would be installed.

---

## 6. Solution

### 6.1 IP plan (identical to exp 8)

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

### 6.2 Build steps

1. Drag three **2911** routers, three **2960** switches, three **PC**s. Triangle layout.
2. **Copper Straight-Through:** PCx Fa0 → SWx Fa0/1, SWx Gi0/1 → Rx Gi0/0.
3. **Copper Cross-Over** between routers: R1 Gi0/1 ↔ R2 Gi0/1, R1 Gi0/2 ↔ R3 Gi0/1, R2 Gi0/2 ↔ R3 Gi0/2.
4. PC IPs + gateways.
5. Each router: `no` to the setup dialog, then the block below.

### 6.3 R1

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
router rip                                       ! start RIP
 version 2                                       ! classless, multicast 224.0.0.9
 no auto-summary                                 ! send real subnets, not 10.0.0.0/8
 network 192.168.1.0                             ! LAN (classful number, no mask)
 network 10.0.0.0                                ! covers both /30 links (10.0.12.x and 10.0.13.x)
 passive-interface gigabitEthernet0/0            ! advertise the LAN, but don't send updates to PCs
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
router rip
 version 2
 no auto-summary
 network 192.168.2.0
 network 10.0.0.0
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
router rip
 version 2
 no auto-summary
 network 192.168.3.0
 network 10.0.0.0
 passive-interface gigabitEthernet0/0
 end
copy running-config startup-config
```

**GUI fallback:** Router → Config tab → Routing → **RIP** → type a network → Add. It's quick, but it creates RIPv1 with auto-summary, so still go to CLI and add `router rip` / `version 2` / `no auto-summary`.

---

## 7. Verify

RIP needs up to 30 s per round to spread routes. Wait ~30 to 60 s or press **Fast Forward Time**.

**R1# show ip route**
```
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
       D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
       ...
Gateway of last resort is not set

     10.0.0.0/8 is variably subnetted, 5 subnets, 2 masks
C       10.0.12.0/30 is directly connected, GigabitEthernet0/1
L       10.0.12.1/32 is directly connected, GigabitEthernet0/1
C       10.0.13.0/30 is directly connected, GigabitEthernet0/2
L       10.0.13.1/32 is directly connected, GigabitEthernet0/2
R       10.0.23.0/30 [120/1] via 10.0.12.2, 00:00:21, GigabitEthernet0/1
                     [120/1] via 10.0.13.2, 00:00:12, GigabitEthernet0/2
     192.168.1.0/24 is variably subnetted, 2 subnets, 2 masks
C       192.168.1.0/24 is directly connected, GigabitEthernet0/0
L       192.168.1.1/32 is directly connected, GigabitEthernet0/0
R    192.168.2.0/24 [120/1] via 10.0.12.2, 00:00:21, GigabitEthernet0/1
R    192.168.3.0/24 [120/1] via 10.0.13.2, 00:00:12, GigabitEthernet0/2
```
`R 192.168.3.0/24 [120/1] via 10.0.13.2, 00:00:12`: learned by RIP, AD 120, **1 hop**, next hop R3, last update 12 s ago (this counter resets every ~30 s; if it goes past 30, updates are missing). 10.0.23.0 is 1 hop both ways, so both paths are installed.

**R1# show ip protocols**
```
Routing Protocol is "rip"
Sending updates every 30 seconds, next due in 17 seconds
Invalid after 180 seconds, hold down 180, flushed after 240
Outgoing update filter list for all interfaces is not set
Incoming update filter list for all interfaces is not set
Redistributing: rip
Default version control: send version 2, receive 2
  Interface             Send  Recv  Triggered RIP  Key-chain
  GigabitEthernet0/1    2     2
  GigabitEthernet0/2    2     2
Automatic network summarization is not in effect
Maximum path: 4
Routing for Networks:
        10.0.0.0
        192.168.1.0
Passive Interface(s):
        GigabitEthernet0/0
Routing Information Sources:
        Gateway         Distance      Last Update
        10.0.12.2            120      00:00:09
        10.0.13.2            120      00:00:21
Distance: (default is 120)
```
This one command proves: version 2, timers 30/180/180/240, auto-summary off, networks, passive interface.

**R1# show ip rip database** (layout varies slightly by PT version)
```
10.0.12.0/30    directly connected, GigabitEthernet0/1
10.0.13.0/30    directly connected, GigabitEthernet0/2
10.0.23.0/30
    [1] via 10.0.12.2, 00:00:09, GigabitEthernet0/1
    [1] via 10.0.13.2, 00:00:21, GigabitEthernet0/2
192.168.1.0/24    directly connected, GigabitEthernet0/0
192.168.2.0/24
    [1] via 10.0.12.2, 00:00:09, GigabitEthernet0/1
192.168.3.0/24
    [1] via 10.0.13.2, 00:00:21, GigabitEthernet0/2
```

**R1# debug ip rip** (watch for ~30 s, then turn off)
```
RIP: sending  v2 update to 224.0.0.9 via GigabitEthernet0/1 (10.0.12.1)
RIP: build update entries
      10.0.13.0/30 via 0.0.0.0, metric 1, tag 0
      192.168.1.0/24 via 0.0.0.0, metric 1, tag 0
      192.168.3.0/24 via 0.0.0.0, metric 2, tag 0
RIP: received v2 update from 10.0.12.2 on GigabitEthernet0/1
      10.0.23.0/30 via 0.0.0.0 in 1 hops
      192.168.2.0/24 via 0.0.0.0 in 1 hops
      192.168.3.0/24 via 0.0.0.0 in 2 hops
R1# undebug all
```
Point out **split horizon**: in the update R1 sends to R2, there is no 192.168.2.0 and no 10.0.12.0 entry, because R1 learned/shares those via that same interface. Stop debugging with `undebug all` (or `u all`).

**PC1 → PC3:**
```
C:\>ping 192.168.3.10
Reply from 192.168.3.10: bytes=32 time<1ms TTL=126

C:\>tracert 192.168.3.10
  1   0 ms      0 ms      0 ms      192.168.1.1
  2   0 ms      0 ms      0 ms      10.0.13.2
  3   0 ms      0 ms      0 ms      192.168.3.10
```

**Failover demo:**
```
R1(config)# interface gigabitEthernet0/2
R1(config-if)# shutdown
R1(config-if)# do show ip route rip
```
Straight away the routes via Gi0/2 disappear. After the next update from R2 (up to 30 s, press Fast Forward):
```
R    192.168.3.0/24 [120/2] via 10.0.12.2, 00:00:05, GigabitEthernet0/1
```
Now 2 hops via R2. `tracert` from PC1 shows 192.168.1.1 → 10.0.12.2 → 10.0.23.2 → 192.168.3.10. `no shutdown` to restore; the 1-hop route returns at the next update.

---

## 8. RIP vs OSPF

| | RIP (v2) | OSPF (v2) |
|---|---|---|
| Type | Distance vector | Link state |
| Algorithm | Bellman-Ford | Dijkstra (SPF) |
| Metric | Hop count | Cost (based on bandwidth) |
| Max size | 15 hops (16 = unreachable) | No hop limit |
| Updates | Full table every 30 s | Hellos every 10 s, LSAs only on change |
| Convergence | Slow, can count to infinity | Fast |
| Knows | Only what neighbors say | Full topology map of the area |
| Classless/VLSM | Yes (v2), v1 no | Yes |
| Admin distance | 120 | 110 |
| Transport | UDP 520, multicast 224.0.0.9 | IP protocol 89, multicast 224.0.0.5 / .6 |
| Hierarchy | Flat | Areas, area 0 backbone |
| Config | `network` classful, no mask | `network` + wildcard + area |
| Best for | Small simple networks | Medium to large networks |

---

## 9. Viva questions

1. **What is RIP?** Routing Information Protocol: a distance-vector interior routing protocol using hop count as metric and Bellman-Ford.
2. **Why is it called distance vector?** Each route is just a distance (hop count) and a direction (next-hop neighbor). Routers don't know the full topology.
3. **What is RIP's metric and its limit?** Hop count. Max 15; 16 means unreachable.
4. **How often does RIP send updates, and what?** Every 30 s, the entire routing table, to its neighbors.
5. **Name the RIP timers.** Update 30, invalid 180, hold-down 180, flush 240 seconds.
6. **What is count to infinity?** After a route fails, two routers keep advertising it to each other with ever-increasing hop counts until it reaches 16, causing loops meanwhile.
7. **What is split horizon?** Never advertise a route out of the interface it was learned on.
8. **What is poison reverse / route poisoning?** Route poisoning advertises a failed route with metric 16. Poison reverse sends routes back to the neighbor they came from with metric 16.
9. **RIPv1 vs RIPv2?** v1 is classful, broadcasts, no authentication. v2 is classless (sends masks, supports VLSM), multicasts to 224.0.0.9, supports authentication.
10. **Why `no auto-summary`?** So RIPv2 advertises actual subnets instead of classful summaries, which breaks discontiguous networks.
11. **Why does `network` take no mask in RIP?** It is classful; it enables RIP on all interfaces within that classful network. `network 10.0.0.0` covers all our 10.x links.
12. **What does `[120/1]` mean?** AD 120 (RIP) / metric 1 hop.
13. **What is administrative distance? Give values.** How trusted a route source is, lower is better: connected 0, static 1, EIGRP 90, OSPF 110, RIP 120.
14. **If both RIP and OSPF know a route, which is used?** OSPF, because AD 110 < 120.
15. **What port does RIP use?** UDP 520.
16. **What is Bellman-Ford here?** D(X) = min over neighbors N of (cost to N + N's distance to X); RIP applies it with cost 1 per hop.
17. **What is passive-interface?** The interface's network is still advertised, but no RIP updates are sent out of it (no point sending to PCs).
18. **Why is RIP slow to converge?** It waits for periodic 30 s updates and uses hold-down timers before accepting new information.
19. **A 1-hop path over a 64 kbps link vs 2 hops over Gigabit: which does RIP pick?** The 1-hop slow path, because it only counts hops. OSPF would pick the fast path.
20. **What happened when you shut R1–R3?** The direct route vanished; at R2's next update R1 learned 192.168.3.0 via R2 at 2 hops.
