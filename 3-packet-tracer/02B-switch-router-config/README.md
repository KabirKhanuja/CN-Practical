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
4. Copy the block for that device, click inside the CLI window and paste: **Ctrl+V on the Windows lab PC** (or right-click → Paste); Cmd+V on Mac. Press **Enter** once at the end so the last line runs.
5. If paste doesn't work, type the lines. Short forms work: `en`, `conf t`, `int g0/0`, `no sh`.
6. If the CLI gets stuck (for example "Translating..."), press **Ctrl+Shift+6** (same on Windows and Mac).
7. Screenshots: **Win+Shift+S** on Windows (Mac: Cmd+Shift+4). Save the .pkt often with **Ctrl+S** (Mac: Cmd+S).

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
| Pasting a whole block drops some lines | PT's CLI can't keep up with long pastes. Paste smaller chunks (5 to 10 lines) with Ctrl+V (Mac: Cmd+V), then check with `show running-config`. |
| PT asks you to log in to Cisco NetAcad on startup | Use "Guest login" / skip if offered, or log in with your NetAcad account. Ask the lab assistant if neither works. |
| Ctrl+V does nothing in the CLI | Click inside the CLI window first, or right-click → Paste. |

Handy: `?` after any word lists the options (`show ?`); Tab completes words; `do show ip interface brief` works from inside config mode. No-CLI fallback: Router → Config tab → GigabitEthernet0/0 → tick **On**, type IP and mask (PT shows the matching commands at the bottom). Save the .pkt file at the end (File → Save, or Ctrl+S; Mac: Cmd+S).

---

## 3. Important points / likely questions for this practical

- **Why does the router need an IP on each port but the switch doesn't?** Because **each router port is the gateway (exit door) of a different network**, and PCs send packets to that IP. A switch works with MAC addresses, so it needs an IP only if you want to log in to it remotely.
- **Why `no shutdown`?** Because **router ports are switched off by default** ("administratively down"). `no shutdown` turns them on. Switch ports are already on.
- **CLI modes?** `>` is **user mode** (only look). `enable` takes you to `#` **privileged mode** (all show commands). `configure terminal` takes you to `(config)#` to change settings, and `interface g0/0` goes into one port. `exit` goes back one step, `end` jumps back to `#`.
- **enable secret vs enable password?** **enable secret is stored scrambled (hashed)**, so nobody can read it from the config. enable password is stored almost in plain text. If both are set, **secret wins**.
- **Running vs startup config?** **Running config is in RAM and is lost when the router restarts.** Startup config is saved permanently. `write memory` (or `copy run start`) copies running into startup.
- **Why TTL 127 across LANs?** The PC starts TTL at 128 and **every router takes 1 off**. We crossed one router, so we got 127.
- **Why no routing protocol?** Because **both networks are plugged directly into R1**, so it already knows them. `show ip route` shows them as "C" (connected).
- **What is switch port assignment?** It means **deciding the job of each switch port**: is it for a PC (access) or for another switch (trunk), which VLAN it is in, its label, whether it is locked to one MAC, or shut down if unused.
- **Can two PCs in different VLANs on the same switch ping?** **No, not without a router.** Different VLANs behave like two separate switches, even though it's one box.
- **Broadcast domains here?** **2, one for each router port.** A broadcast domain is the area a "shout to everyone" message reaches, and routers stop broadcasts, so each side of R1 is separate.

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

1. **Why does the router need an IP on each interface but the switch doesn't?** Each router port is **the gateway of a different network**, and PCs send their packets to that IP to leave their LAN. A switch **forwards using MAC addresses**, so it only needs an IP if you want to log in to it remotely for management.
2. **What does `no shutdown` do and why is it needed?** It **switches the port on**. Cisco **router ports are off by default**, so without it the link stays red. Switch ports are on by default.
3. **Name the CLI modes and how to move between them.** **User mode `>`** (look only) → type `enable` → **privileged mode `#`** (all show commands) → `configure terminal` → **global config `(config)#`** → `interface g0/0` → **interface config**. `exit` goes back one step and `end` jumps straight back to `#`.
4. **enable password vs enable secret?** **enable secret is stored as a hash** (scrambled one-way, so it can't be read back), and it wins if both are set. enable password is stored in plain text, or with a very weak scramble if you turn on service password-encryption.
5. **Running-config vs startup-config?** **Running-config is the live settings in RAM and is lost on reboot.** Startup-config is saved in NVRAM (memory that survives power off) and loaded at boot. `copy run start` or `write memory` saves it.
6. **Why is TTL 127 for a cross-network ping?** The PC sends with TTL 128 and **each router subtracts 1**. One router in between gives 127.
7. **What do C and L mean in `show ip route`?** **C = a network directly connected** to that router port. **L = the router's own IP** on that port (a "/32" route, meaning just that one address).
8. **Why don't we need a routing protocol here?** Because **both networks are plugged directly into the same router**, so it already knows both. Routing protocols are only needed to learn about networks that are further away.
9. **What is a default gateway?** It is **the router's IP that a PC sends packets to when the destination is outside its own network**. For PC0 it is 192.168.10.1.
10. **What is switch port assignment?** It means **deciding the job of each switch port**: access or trunk, which VLAN it belongs to, port security, a description, or shutting it down if unused.
11. **Access port vs trunk port?** An **access port carries one VLAN and goes to a PC**. A **trunk port carries many VLANs between switches (or to a router)**; each frame gets a small 802.1Q tag that says which VLAN it belongs to, so the other side can keep them apart.
12. **What is a VLAN and why use it?** A VLAN **splits one physical switch into several separate LANs**. Broadcasts stay inside their own VLAN, which **improves security and reduces traffic**, and you can group people by department instead of by where they sit.
13. **Can two PCs in different VLANs on the same switch ping each other?** **No, not without a router.** To connect VLANs you need inter-VLAN routing, for example one router port split into sub-interfaces (router-on-a-stick) or a Layer 3 switch.
14. **What is the default VLAN?** **VLAN 1.** Every port is in VLAN 1 until you change it.
15. **What is port security?** It **limits which MAC addresses (and how many) can use a switch port**. If a different device is plugged in, the port reacts; the default reaction is to **shut the port down**. (The other modes are protect = silently drop, restrict = drop and log.)
16. **What does `show mac address-table` show, and why isn't PC2's MAC in SW0's table?** It shows **which MAC address the switch has seen on which port**. PC2's MAC is not there because **the router replaces the source MAC with its own** when it forwards the packet into LAN A.
17. **How many broadcast and collision domains are in this topology?** **2 broadcast domains**, one per router port, because routers stop broadcasts. **6 collision domains**, because every used switch port is its own collision domain: 3 on SW0 and 3 on SW1.
18. **What is `no ip domain-lookup` for?** Without it, **if you mistype a command the router thinks it's a hostname and tries to look it up in DNS**, which freezes the CLI for a while. This command stops that.
19. **What cable connects PC directly to a router?** **A crossover cable**, because a PC and a router send on the same pins, so the wires must be crossed. Switch to router is straight-through.
