# Experiment 2B: Switch and Router Configuration, Switch Port Assignment

**Contents**
1. Aim
2. How to perform the practical
3. Important points / likely questions
4. The idea in plain English
5. Theory you need
6. Solution
7. Verify
8. Viva questions

---

## 1. Aim

Switch and Router Configuration using Cisco Packet Tracer and Switch Port Assignment.

---

## 2. How to perform the practical

**Tools:** Cisco Packet Tracer only.
**Devices needed:** 1 router (2911), 2 switches (2960), 4 PCs.

Menu and device names below may differ slightly by PT version. Hover over an icon in the bottom-left box to see its name.

### Step 1: Place the devices

Bottom-left device box: top row = category, bottom row = sub-type, models appear in the box to the right.

| Device | Picker path | Model to drag | Rename to |
|---|---|---|---|
| Router | Network Devices → Routers | **2911** | R1 |
| 2 switches | Network Devices → Switches | **2960** (2960-24TT) | SW0, SW1 |
| 4 PCs | End Devices → End Devices | **PC** (PC-PT) | PC0, PC1, PC2, PC3 |

Put SW0 with PC0, PC1 on the left (LAN A), SW1 with PC2, PC3 on the right (LAN B), R1 in the middle.

### Step 2: Cables

**Connections** (⚡) → **Copper Straight-Through** for every cable. Click a device, pick the port from the popup, click the other device, pick its port.

| From | Port | To | Port |
|---|---|---|---|
| PC0 | FastEthernet0 | SW0 | FastEthernet0/1 |
| PC1 | FastEthernet0 | SW0 | FastEthernet0/2 |
| PC2 | FastEthernet0 | SW1 | FastEthernet0/1 |
| PC3 | FastEthernet0 | SW1 | FastEthernet0/2 |
| SW0 | GigabitEthernet0/1 | R1 | GigabitEthernet0/0 |
| SW1 | GigabitEthernet0/1 | R1 | GigabitEthernet0/1 |

The two links touching R1 stay **red** until you configure the router (router ports are off by default). That's expected.

### Step 3: IP addresses on the PCs

Click the PC → **Desktop** → **IP Configuration** → **Static**. Do this while the router is still booting.

| PC | IP address | Subnet mask | Default gateway |
|---|---|---|---|
| PC0 | 192.168.10.10 | 255.255.255.0 | 192.168.10.1 |
| PC1 | 192.168.10.11 | 255.255.255.0 | 192.168.10.1 |
| PC2 | 192.168.20.10 | 255.255.255.0 | 192.168.20.1 |
| PC3 | 192.168.20.11 | 255.255.255.0 | 192.168.20.1 |

The gateway is the router's IP in **that PC's own LAN**.

### How to enter commands on a router or switch (same for every device)

1. Click the device → **CLI** tab.
2. If you see `Would you like to enter the initial configuration dialog? [yes/no]:`, type `no` and press Enter. (Switches usually don't ask.)
3. Press Enter once more to get the `Router>` or `Switch>` prompt.
4. Copy the block for that device, click inside the CLI window and paste (right-click → Paste, or Cmd+V / Ctrl+V). Press **Enter** once at the end so the last line runs.
5. If paste doesn't work, type the lines. Short forms work: `en`, `conf t`, `int g0/0`, `no sh`.

The blocks below are the same configs as in section 6, with the `!` comments removed so they paste cleanly. They end with `write memory`, which saves the config (same as `copy running-config startup-config`, but without the extra prompt).

### Step 4: Configure R1 (router)

R1 → CLI → `no` at the dialog → paste:

```
enable
configure terminal
hostname R1
no ip domain-lookup
enable secret class
service password-encryption
banner motd #Authorized access only - R1#
line console 0
 password cisco
 login
 logging synchronous
 exit
interface gigabitEthernet0/0
 description Link to SW0 - LAN A
 ip address 192.168.10.1 255.255.255.0
 no shutdown
 exit
interface gigabitEthernet0/1
 description Link to SW1 - LAN B
 ip address 192.168.20.1 255.255.255.0
 no shutdown
 end
write memory
```

You'll see `%LINK-5-CHANGED: Interface GigabitEthernet0/0, changed state to up` and the red links turn green (press Fast Forward Time if they're slow).

### Step 5: Configure SW0

SW0 → CLI → paste:

```
enable
configure terminal
hostname SW0
no ip domain-lookup
enable secret class
service password-encryption
banner motd #Authorized access only - SW0#
line console 0
 password cisco
 login
 logging synchronous
 exit
interface fastEthernet0/1
 description PC0
 switchport mode access
 exit
interface fastEthernet0/2
 description PC1
 switchport mode access
 exit
interface gigabitEthernet0/1
 description Uplink to R1 Gi0/0
 switchport mode access
 exit
interface range fastEthernet0/3 - 24
 description UNUSED
 shutdown
 exit
interface vlan 1
 ip address 192.168.10.2 255.255.255.0
 no shutdown
 exit
ip default-gateway 192.168.10.1
end
write memory
```

### Step 6: Configure SW1

SW1 → CLI → paste:

```
enable
configure terminal
hostname SW1
no ip domain-lookup
enable secret class
service password-encryption
banner motd #Authorized access only - SW1#
line console 0
 password cisco
 login
 logging synchronous
 exit
interface fastEthernet0/1
 description PC2
 switchport mode access
 exit
interface fastEthernet0/2
 description PC3
 switchport mode access
 exit
interface gigabitEthernet0/1
 description Uplink to R1 Gi0/1
 switchport mode access
 exit
interface range fastEthernet0/3 - 24
 description UNUSED
 shutdown
 exit
interface vlan 1
 ip address 192.168.20.2 255.255.255.0
 no shutdown
 exit
ip default-gateway 192.168.20.1
end
write memory
```

**Passwords you just set:** if you close and reopen a CLI it asks `Password:` → type `cisco`. Then `enable` asks again → type `class`.

### Sample inputs (what to test)

| On | Type | Expected result |
|---|---|---|
| PC0 → Command Prompt | `ping 192.168.10.11` (PC1, same LAN) | replies, **TTL=128** |
| PC0 | `ping 192.168.10.1` (own gateway) | replies (TTL=255, the router itself) |
| PC0 | `ping 192.168.20.10` (PC2, other LAN) | replies, **TTL=127** (first may time out: ARP) |
| PC3 → Command Prompt | `ping 192.168.10.11` (PC1) | replies, TTL=127 |
| PC0 | `tracert 192.168.20.10` | 2 hops: 192.168.10.1, then 192.168.20.10 |
| R1 → CLI (`R1#`) | `show ip interface brief` | Gi0/0 and Gi0/1 **up / up** with their IPs |
| R1 | `show ip route` | two **C** lines: 192.168.10.0/24 and 192.168.20.0/24 |
| SW0 → CLI (`SW0#`) | `show mac address-table` | PC0 on Fa0/1, PC1 on Fa0/2, router MAC on Gi0/1 |
| SW0 | `show interfaces description` | your port labels PC0, PC1, Uplink, UNUSED |

### Step 7: Verify

1. R1# `show ip interface brief`. 📸 Gi0/0 and Gi0/1 both `up up`.
2. R1# `show ip route`. 📸 Two C routes and two L routes.
3. PC0 → Command Prompt → `ping 192.168.10.11` then `ping 192.168.20.10`. 📸 Put both in one screenshot: TTL=128 vs TTL=127.
4. PC0 → `tracert 192.168.20.10`. 📸 2 hops.
5. SW0# `show mac address-table`. 📸
6. R1# `show running-config` (press Space to scroll). 📸 The top part showing hostname, encrypted passwords, banner.

### Step 8: Switch port assignment with VLANs (do this once the ping works)

This is the "switch port assignment" part. On SW0 (`SW0#` prompt), paste:

```
configure terminal
vlan 10
 name LAB-A
 exit
vlan 20
 name GUEST
 exit
interface range fastEthernet0/1 - 2
 switchport mode access
 switchport access vlan 10
 exit
interface gigabitEthernet0/1
 switchport access vlan 10
 end
show vlan brief
```

📸 `show vlan brief`: Fa0/1, Fa0/2, Gi0/1 in VLAN 10 (LAB-A). PC0 → PC2 ping still works.

**Prove VLANs isolate:** move PC1 to VLAN 20:

```
configure terminal
interface fastEthernet0/2
 switchport access vlan 20
 end
```

From PC1: `ping 192.168.10.10` (PC0, same switch, same subnet) now **fails**. 📸 Then put it back:

```
configure terminal
interface fastEthernet0/2
 switchport access vlan 10
 end
write memory
```

Optional port security on PC0's port is in section 6.6, Step C.

### What to say to the examiner

> "There are two LANs, 192.168.10.0/24 and 192.168.20.0/24, joined by router R1. A router port is shut by default and has no IP, so I gave each port the gateway IP of its LAN and did `no shutdown`. I also set the hostname, an enable secret, a console password and a banner, and saved with write memory. On the switches I named and described the ports, made the PC ports access ports, and shut the unused ports. That is switch port assignment. Ping inside a LAN shows TTL 128; across the router it is TTL 127 and tracert shows 2 hops, so the router really forwarded it. No routing protocol is needed because both networks are directly connected, as the C routes show. Finally I put the ports in VLAN 10 and moved one PC to VLAN 20 to show that different VLANs can't talk without a router."

### If something goes wrong

| Problem | Fix |
|---|---|
| Router links stay red | Forgot `no shutdown`. `conf t`, `int g0/0`, `no shutdown` (same for g0/1). |
| Same-LAN ping works, cross-LAN fails | PC gateway missing or wrong. Gateway = router IP of that PC's LAN. |
| First ping has 1 timeout | ARP. Ping again. |
| CLI freezes with "Translating..." | A typo was treated as a hostname. Press Ctrl+Shift+6. `no ip domain-lookup` prevents it. |
| `% Invalid input detected` at `ip address` | Not in interface mode. Type `int g0/0` first. |
| `% Ambiguous command` | Abbreviation too short. Type more letters. |
| `Password:` prompt | Console password is `cisco`, enable secret is `class`. |
| Pasted block ran only partly | Paste again, or type the missing lines. Check with `show running-config`. |
| `% overlaps with GigabitEthernet0/0` | Both router ports given the same network. Each port needs a different network. |
| Ping fails after the VLAN change | Uplink Gi0/1 and PC ports in different VLANs. `show vlan brief` and fix. |
| Port went red after port-security test | It's err-disabled. On that interface: `shutdown` then `no shutdown`. |

Handy: `?` after any word lists the options (`show ?`); Tab completes words; `do show ip interface brief` works from inside config mode. No-CLI fallback: Router → Config tab → GigabitEthernet0/0 → tick **On**, type IP and mask (PT shows the matching commands at the bottom). Save the .pkt file at the end (File → Save).

---

## 3. Important points / likely questions for this practical

- **Why does the router need an IP on each port but the switch doesn't?** Each router port is the gateway of a different network. A switch forwards by MAC; its VLAN 1 IP is only for remote management.
- **Why `no shutdown`?** Router interfaces are administratively down by default. Switch ports are up by default.
- **CLI modes?** `>` user → `enable` → `#` privileged → `configure terminal` → `(config)#` → `interface g0/0` → `(config-if)#`. `exit` goes back one level, `end` goes to `#`.
- **enable secret vs enable password?** Secret is stored hashed and wins if both are set.
- **Running vs startup config?** Running is in RAM and lost on reload. `copy run start` / `write memory` saves to NVRAM (startup).
- **Why TTL 127 across LANs?** PC sends with 128, the router takes 1 off.
- **Why no routing protocol?** Both networks are directly connected to R1 (C routes).
- **What is switch port assignment?** Deciding each port's role: access or trunk, which VLAN, port security, description, or shut down.
- **Can two PCs in different VLANs on the same switch ping?** No, not without a router.
- **Broadcast domains here?** 2, one per router interface.

---

## 4. The idea in plain English

You already know how to make one LAN: PCs on a switch, all in 192.168.10.x. Now picture two labs in the college: Lab A uses 192.168.10.0/24 and Lab B uses 192.168.20.0/24. PC0 in Lab A wants to ping PC2 in Lab B. PC0 looks at the destination, sees it is not in its own network, and so it hands the packet to its **default gateway**, 192.168.10.1. That gateway is one leg of a router. The router has a second leg, 192.168.20.1, sitting in Lab B. It looks at its routing table, sees "192.168.20.0 is directly connected on Gi0/1", and pushes the packet out of that leg. PC2 replies the same way in reverse.

A router out of the box does nothing: every interface is **shut down** and has no IP. So the "router configuration" part is: give it a name, protect it with passwords, put an IP on each leg, and turn each leg on with `no shutdown`. A switch, on the other hand, works out of the box, so "switch configuration" is about naming, securing, describing ports, and deciding **which port does what**. That last part is "switch port assignment": every port is told its role (access port for a PC, which VLAN it belongs to, maybe locked to one MAC address).

Because the router is in the middle, the ping reply comes back with **TTL=127** instead of 128: the router took 1 off. And `tracert` shows **2 hops**: the gateway, then PC2.

```
       LAN A: 192.168.10.0/24                         LAN B: 192.168.20.0/24

  PC0 .10     PC1 .11                                    PC2 .10     PC3 .11
     |           |                                          |           |
   Fa0/1       Fa0/2                                      Fa0/1       Fa0/2
  +-----------------+                                    +-----------------+
  |   SW0 (2960)    |                                    |   SW1 (2960)    |
  +-----------------+                                    +-----------------+
         Gi0/1                                                  Gi0/1
           |                                                      |
           |  straight-through                 straight-through   |
           |                                                      |
         Gi0/0  192.168.10.1                   192.168.20.1  Gi0/1
         +------------------------------------------------------+
         |                     R1 (2911)                        |
         +------------------------------------------------------+
```

---

## 5. Theory you need

**Why a router?** A switch connects hosts **within** one network. A router connects **different** networks. Each router interface is a different network and is the default gateway for that network.

**Cisco IOS modes (the prompt tells you where you are):**

```
Router>                      user EXEC: look only (ping, show a few things)
   | enable
Router#                      privileged EXEC: all show commands, copy, reload, debug
   | configure terminal
Router(config)#              global config: hostname, passwords, banner, routing
   | interface g0/0
Router(config-if)#           interface config: ip address, no shutdown, description
   | line console 0
Router(config-line)#         line config: console / vty passwords

exit  = go back one level        end (or Ctrl+Z) = jump straight back to #
```

**Passwords.** `enable secret` protects the jump from `>` to `#` and is stored as a hash (MD5). `enable password` is the old, weakly stored one; if both are set, secret wins. `line console 0` + `password` + `login` protects the console cable. `service password-encryption` scrambles the plain-text passwords in the running config (weak, type 7).

**Running vs startup config.** Everything you type goes into **running-config** (RAM) and is lost on reload. `copy running-config startup-config` (or `write memory` / `wr`) saves it to NVRAM.

**What "switch port assignment" means.** Deciding, port by port, what each switch port is for:
- **Access port** (`switchport mode access`): carries one VLAN, for an end device.
- **Trunk port** (`switchport mode trunk`): carries many VLANs (tagged with 802.1Q), for switch-to-switch or switch-to-router-on-a-stick.
- **VLAN membership** (`switchport access vlan 10`): which VLAN (logical LAN) that port belongs to. Ports in different VLANs cannot talk without a router, even on the same switch.
- **Port security**: which/how many MAC addresses may use a port.

By default every port is in **VLAN 1** and in "dynamic auto" mode.

**VLAN.** A Virtual LAN splits one physical switch into several separate broadcast domains. VLAN 10 ports only hear VLAN 10 broadcasts.

---

## 6. Solution

### 6.1 IP plan

| Device | Interface | IP | Mask | Gateway | Connects to |
|---|---|---|---|---|---|
| R1 | Gi0/0 | 192.168.10.1 | 255.255.255.0 | | SW0 Gi0/1 |
| R1 | Gi0/1 | 192.168.20.1 | 255.255.255.0 | | SW1 Gi0/1 |
| SW0 | VLAN 1 (optional, mgmt only) | 192.168.10.2 | 255.255.255.0 | 192.168.10.1 | |
| SW1 | VLAN 1 (optional, mgmt only) | 192.168.20.2 | 255.255.255.0 | 192.168.20.1 | |
| PC0 | Fa0 | 192.168.10.10 | 255.255.255.0 | 192.168.10.1 | SW0 Fa0/1 |
| PC1 | Fa0 | 192.168.10.11 | 255.255.255.0 | 192.168.10.1 | SW0 Fa0/2 |
| PC2 | Fa0 | 192.168.20.10 | 255.255.255.0 | 192.168.20.1 | SW1 Fa0/1 |
| PC3 | Fa0 | 192.168.20.11 | 255.255.255.0 | 192.168.20.1 | SW1 Fa0/2 |

### 6.2 Build steps

1. **Network Devices → Routers → 2911**: drag one, rename R1.
2. **Switches → 2960**: drag two, rename SW0, SW1.
3. **End Devices → PC**: drag four, rename PC0 to PC3.
4. Cables, all **Copper Straight-Through**:
   - PC0 Fa0 → SW0 Fa0/1, PC1 Fa0 → SW0 Fa0/2
   - PC2 Fa0 → SW1 Fa0/1, PC3 Fa0 → SW1 Fa0/2
   - SW0 **Gi0/1** → R1 **Gi0/0**
   - SW1 **Gi0/1** → R1 **Gi0/1**
5. The router-side links stay **red** until you do `no shutdown`. That's expected.
6. Set the PC IPs + gateways from the table (Desktop → IP Configuration).
7. Click R1 → **CLI** tab. If you see `Would you like to enter the initial configuration dialog? [yes/no]:` type `no` and press Enter, then press Enter again at "Press RETURN to get started".
8. Paste/type the router config below, then each switch config.

### 6.3 R1 configuration

```
enable                                         ! > to #
configure terminal                             ! # to (config)#
hostname R1                                    ! name the router
no ip domain-lookup                            ! typo won't freeze CLI doing a DNS lookup
enable secret class                            ! hashed password for privileged mode
service password-encryption                    ! scramble plain-text passwords in config
banner motd #Authorized access only - R1#      ! message shown at login
line console 0                                 ! console line
 password cisco                                ! console password
 login                                         ! actually ask for it
 logging synchronous                           ! log messages don't break your typing
 exit
interface gigabitEthernet0/0                   ! leg towards LAN A
 description Link to SW0 - LAN A               ! label (shows in show run / show int desc)
 ip address 192.168.10.1 255.255.255.0         ! gateway IP of LAN A
 no shutdown                                   ! router ports are off by default: turn on
 exit
interface gigabitEthernet0/1                   ! leg towards LAN B
 description Link to SW1 - LAN B
 ip address 192.168.20.1 255.255.255.0         ! gateway IP of LAN B
 no shutdown
 end                                           ! back to R1#
copy running-config startup-config             ! save (press Enter at the [startup-config]? prompt)
```

After each `no shutdown` you will see:
```
%LINK-5-CHANGED: Interface GigabitEthernet0/0, changed state to up
%LINEPROTO-5-UPDOWN: Line protocol on Interface GigabitEthernet0/0, changed state to up
```

### 6.4 SW0 configuration (basic + port assignment)

```
enable
configure terminal
hostname SW0                                   ! name the switch
no ip domain-lookup
enable secret class
service password-encryption
banner motd #Authorized access only - SW0#
line console 0
 password cisco
 login
 logging synchronous
 exit
interface fastEthernet0/1                      ! port for PC0
 description PC0                               ! label the port
 switchport mode access                        ! fixed access port (one VLAN, end device)
 exit
interface fastEthernet0/2                      ! port for PC1
 description PC1
 switchport mode access
 exit
interface gigabitEthernet0/1                   ! uplink to router
 description Uplink to R1 Gi0/0
 switchport mode access
 exit
interface range fastEthernet0/3 - 24           ! all unused ports
 description UNUSED
 shutdown                                      ! security best practice: disable unused ports
 exit
interface vlan 1                               ! OPTIONAL: management IP only
 ip address 192.168.10.2 255.255.255.0
 no shutdown
 exit
ip default-gateway 192.168.10.1                ! OPTIONAL: so the switch can be managed from LAN B
end
copy running-config startup-config
```

### 6.5 SW1 configuration

Same as SW0 with these changes: `hostname SW1`, descriptions PC2/PC3, uplink description `Uplink to R1 Gi0/1`, management IP `192.168.20.2`, `ip default-gateway 192.168.20.1`.

```
enable
configure terminal
hostname SW1
no ip domain-lookup
enable secret class
service password-encryption
banner motd #Authorized access only - SW1#
line console 0
 password cisco
 login
 logging synchronous
 exit
interface fastEthernet0/1
 description PC2
 switchport mode access
 exit
interface fastEthernet0/2
 description PC3
 switchport mode access
 exit
interface gigabitEthernet0/1
 description Uplink to R1 Gi0/1
 switchport mode access
 exit
interface range fastEthernet0/3 - 24
 description UNUSED
 shutdown
 exit
interface vlan 1
 ip address 192.168.20.2 255.255.255.0
 no shutdown
 exit
ip default-gateway 192.168.20.1
end
copy running-config startup-config
```

### 6.6 Extension: VLAN-based switch port assignment (on SW0)

This is the "real" meaning of switch port assignment. We create named VLANs and assign ports to them.

**Step A: put LAN A in VLAN 10 (everything still works).**

```
enable
configure terminal
vlan 10                                        ! create VLAN 10
 name LAB-A                                    ! give it a name
 exit
vlan 20
 name GUEST
 exit
interface range fastEthernet0/1 - 2            ! PC0, PC1 ports
 switchport mode access
 switchport access vlan 10                     ! assign these ports to VLAN 10
 exit
interface gigabitEthernet0/1                   ! the router uplink must be in the same VLAN
 switchport access vlan 10
 end
show vlan brief                                ! check assignment
```

Ping PC0 → PC2 still works, because PC0, PC1 and the router port are all in VLAN 10 together.

**Step B: prove VLANs isolate. Move PC1's port to VLAN 20.**

```
configure terminal
interface fastEthernet0/2
 switchport access vlan 20                     ! PC1 now alone in VLAN 20
 end
```

Now from PC1: `ping 192.168.10.10` (PC0, same subnet, same switch!) **fails**, and `ping 192.168.10.1` fails too. PC1 is in a different broadcast domain, so its ARP never reaches PC0 or the router. Put it back with `switchport access vlan 10` and it works again. (To route between VLANs you need a router with sub-interfaces: that's router-on-a-stick, used in experiment 15.)

**Step C (optional): port security on PC0's port.**

```
configure terminal
interface fastEthernet0/1
 switchport mode access                        ! port security needs a static access port
 switchport port-security                      ! turn it on
 switchport port-security maximum 1            ! only one MAC allowed
 switchport port-security mac-address sticky   ! learn the first MAC and remember it
 switchport port-security violation shutdown   ! wrong MAC -> port goes err-disabled
 end
show port-security interface fastEthernet0/1
```

To test: ping from PC0 once (MAC learned), then plug a different PC into Fa0/1 and ping: the port shuts down (red). Fix with `shutdown` then `no shutdown` on the interface.

---

## 7. Verify

**R1# show ip interface brief**
```
Interface              IP-Address      OK? Method Status                Protocol
GigabitEthernet0/0     192.168.10.1    YES manual up                    up
GigabitEthernet0/1     192.168.20.1    YES manual up                    up
GigabitEthernet0/2     unassigned      YES unset  administratively down down
Vlan1                  unassigned      YES unset  administratively down down
```
`up/up` is what you want. `administratively down` = you forgot `no shutdown`. `down/down` = cable missing or other end is off.

**R1# show ip route**
```
Codes: L - local, C - connected, S - static, R - RIP, M - mobile, B - BGP
       D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area
       ...
Gateway of last resort is not set

     192.168.10.0/24 is variably subnetted, 2 subnets, 2 masks
C       192.168.10.0/24 is directly connected, GigabitEthernet0/0
L       192.168.10.1/32 is directly connected, GigabitEthernet0/0
     192.168.20.0/24 is variably subnetted, 2 subnets, 2 masks
C       192.168.20.0/24 is directly connected, GigabitEthernet0/1
L       192.168.20.1/32 is directly connected, GigabitEthernet0/1
```
C = the network on that interface, L = the router's own address on it. No routing protocol is needed because both networks are directly connected.

**PC0 → Command Prompt**
```
C:\>ping 192.168.20.10

Pinging 192.168.20.10 with 32 bytes of data:

Request timed out.
Reply from 192.168.20.10: bytes=32 time<1ms TTL=127
Reply from 192.168.20.10: bytes=32 time<1ms TTL=127
Reply from 192.168.20.10: bytes=32 time<1ms TTL=127
```
**TTL=127** proves one router was crossed (PT PCs start at 128). Compare with `ping 192.168.10.11` (same LAN) which shows TTL=128. The first timeout is ARP (PC0 → gateway and router → PC2).

```
C:\>tracert 192.168.20.10

Tracing route to 192.168.20.10 over a maximum of 30 hops:

  1   0 ms      0 ms      0 ms      192.168.10.1
  2   0 ms      0 ms      0 ms      192.168.20.10

Trace complete.
```
2 hops: the gateway, then the destination.

**SW0# show mac address-table**
```
          Mac Address Table
-------------------------------------------

Vlan    Mac Address       Type        Ports
----    -----------       --------    -----

   1    0001.6421.a5b3    DYNAMIC     Fa0/1
   1    000c.cf3e.2a01    DYNAMIC     Gi0/1
   1    0060.7012.4c9d    DYNAMIC     Fa0/2
```
The router's MAC appears on Gi0/1. Note: PC2's MAC never appears on SW0, because the router rewrites the frame with its own MAC. (After the VLAN extension, the Vlan column shows 10.)

**SW0# show vlan brief** (after the extension)
```
VLAN Name                             Status    Ports
---- -------------------------------- --------- -------------------------------
1    default                          active    Fa0/3, Fa0/4, ... Gi0/2
10   LAB-A                            active    Fa0/1, Fa0/2, Gi0/1
20   GUEST                            active
1002 fddi-default                     active
1003 token-ring-default               active
1004 fddinet-default                  active
1005 trnet-default                    active
```

Other useful checks: `show running-config`, `show interfaces description`, `show interfaces status` (switch), `show version`, `show port-security`.

---

## 8. Viva questions

1. **Why does the router need an IP on each interface but the switch doesn't?** Each router interface is the gateway of a different network and routes by IP. A switch forwards by MAC; its IP (on VLAN 1) is only for remote management.
2. **What does `no shutdown` do and why is it needed?** It enables the interface. Cisco router interfaces are administratively down by default; switch ports are up by default.
3. **Name the CLI modes and how to move between them.** User `>` → `enable` → privileged `#` → `configure terminal` → global `(config)#` → `interface x` → `(config-if)#`. `exit` goes back one, `end` goes to `#`.
4. **enable password vs enable secret?** Secret is stored hashed (MD5) and overrides password. Password is plain text (or weak type 7 with service password-encryption).
5. **Running-config vs startup-config?** Running is the live config in RAM, lost on reboot. Startup is saved in NVRAM and loaded at boot. `copy run start` saves.
6. **Why is TTL 127 for a cross-network ping?** The PC sends with TTL 128 and the router decrements it by 1.
7. **What do C and L mean in `show ip route`?** C = directly connected network, L = local /32 host route for the router's own interface IP.
8. **Why don't we need a routing protocol here?** Both networks are directly connected to the same router, so it already knows both.
9. **What is a default gateway?** The router IP a host sends packets to when the destination is outside its own network.
10. **What is switch port assignment?** Configuring what each port does: access or trunk mode, which VLAN it belongs to, port security, description, or shutting it down.
11. **Access port vs trunk port?** Access carries one VLAN untagged to an end device. Trunk carries many VLANs tagged with 802.1Q between switches/routers.
12. **What is a VLAN and why use it?** A logical LAN on a switch. It separates broadcast domains, improves security and lets you group users by function, not location.
13. **Can two PCs in different VLANs on the same switch ping each other?** No, not without a router (inter-VLAN routing: router-on-a-stick or a Layer 3 switch).
14. **What is the default VLAN?** VLAN 1. All ports start in VLAN 1.
15. **What is port security?** Limiting which/how many MAC addresses can use a port. Violation modes: protect, restrict, shutdown (default).
16. **What does `show mac address-table` show, and why isn't PC2's MAC in SW0's table?** MAC-to-port mappings the switch learned. PC2 is in another network; frames from it reach SW0 with the router's MAC as source.
17. **How many broadcast and collision domains are in this topology?** 2 broadcast domains (one per router interface). Collision domains: one per switch port in use: 3 on SW0 + 3 on SW1 = 6.
18. **What is `no ip domain-lookup` for?** Stops the router treating mistyped commands as hostnames and trying DNS, which freezes the CLI.
19. **What cable connects PC directly to a router?** Crossover (like devices). Switch to router is straight-through.
