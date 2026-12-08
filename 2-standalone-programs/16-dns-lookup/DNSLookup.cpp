#include "../../1-socket-programs/Socket.h"

#include <iostream>
#include <memory>
#include <sstream>
#include <vector>

using namespace std;

string trim(const string& text) {
    size_t first = text.find_first_not_of(" \t\r\n");
    if (first == string::npos) return "";
    return text.substr(first, text.find_last_not_of(" \t\r\n") - first + 1);
}

using AddressList = unique_ptr<addrinfo, decltype(&freeaddrinfo)>;

AddressList lookup(const string& host) {
    addrinfo hints{};
    hints.ai_family = AF_UNSPEC;              // ask for both IPv4 and IPv6
    hints.ai_socktype = SOCK_STREAM;          // one entry per address, not per socket type
    addrinfo* result = nullptr;
    const char* name = host.empty() ? "127.0.0.1" : host.c_str();
    if (getaddrinfo(name, nullptr, &hints, &result) != 0) {
        throw runtime_error(host);
    }
    return AddressList(result, freeaddrinfo);
}

string numericAddress(const addrinfo& entry) {
    if (entry.ai_family == AF_INET) {
        return ipAddress(*reinterpret_cast<const sockaddr_in*>(entry.ai_addr));
    }

    // Print eight hexadecimal groups, like Inet6Address.getHostAddress().
    const auto& address = *reinterpret_cast<const sockaddr_in6*>(entry.ai_addr);
    const unsigned char* bytes = address.sin6_addr.s6_addr;
    ostringstream out;
    for (int i = 0; i < 16; i += 2) {
        if (i > 0) out << ':';
        out << hex << ((bytes[i] << 8) | bytes[i + 1]);
    }
    if (address.sin6_scope_id) out << '%' << dec << address.sin6_scope_id;
    return out.str();
}

int main() try {
    startSockets();

    while (true) {
        cout << "\n--- DNS LOOKUP MENU ---\n"
                  << "1. Host name -> IP address\n"
                  << "2. IP address -> Host name\n"
                  << "3. Exit\n"
                  << "Enter choice: ";
        string input;
        if (!getline(cin, input)) break;
        string choice = trim(input);

        try {
            if (choice == "1") {
                cout << "Enter host name: ";
                if (!getline(cin, input)) break;
                string host = trim(input);

                // 1. Forward lookup (A / AAAA records).
                AddressList all = lookup(host);
                vector<string> printed;
                for (int family : {AF_INET, AF_INET6}) {
                    for (addrinfo* a = all.get(); a; a = a->ai_next) {
                        if (a->ai_family != family) continue;
                        string ip = numericAddress(*a);
                        if (find(printed.begin(), printed.end(), ip) == printed.end()) {
                            cout << host << " -> " << ip << '\n';
                            printed.push_back(ip);
                        }
                    }
                }
            } else if (choice == "2") {
                cout << "Enter IP address: ";
                if (!getline(cin, input)) break;
                string ip = trim(input);

                // 2. Reverse lookup (PTR record). A numeric input needs no forward query here.
                AddressList all = lookup(ip);
                addrinfo* a = all.get();
                for (addrinfo* entry = a; entry; entry = entry->ai_next) {
                    if (entry->ai_family == AF_INET) {
                        a = entry;
                        break;
                    }
                }
                char name[NI_MAXHOST]{};
                int result = getnameinfo(a->ai_addr, static_cast<AddressLength>(a->ai_addrlen),
                                         name, sizeof(name), nullptr, 0, NI_NAMEREQD);
                string numeric = numericAddress(*a);

                // Like Java's getCanonicalHostName, check that the name resolves back to this IP.
                bool confirmed = false;
                if (result == 0) {
                    try {
                        AddressList forward = lookup(name);
                        for (addrinfo* entry = forward.get(); entry; entry = entry->ai_next) {
                            if (numericAddress(*entry) == numeric) confirmed = true;
                        }
                    } catch (const runtime_error&) {
                        // No matching forward record.
                    }
                }
                string canonical = confirmed ? name : numeric;
                if (canonical == ip) cout << "No PTR record found for " << ip << '\n';
                else cout << ip << " -> " << canonical << '\n';
            } else if (choice == "3") {
                cout << "Bye.\n";
                break;
            } else {
                cout << "Invalid choice.\n";
            }
        } catch (const runtime_error& e) {
            cout << "Could not resolve: " << e.what() << '\n';
        }
    }
} catch (const exception& e) {
    cerr << e.what() << '\n';
    return 1;
}
