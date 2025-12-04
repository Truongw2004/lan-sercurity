#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Collector script used to gather devices from local network and push the
information to the Java backend via REST API.
"""
import json
import re
import subprocess
import time
from datetime import datetime
from ipaddress import ip_network

import requests

SERVER_URL = "http://localhost:8080/mang/api/collector"
NETWORK = "192.168.100.0/24"
KNOWN_DEVICE_IPS = [
    "192.168.100.149",  # iPhone
    "192.168.100.145",  # Laptop
]
SCAN_INTERVAL_SECONDS = 10
CONTINUOUS_SCAN = True

PING_COUNT_KNOWN = 5
PING_ALL_IPS = False

FILTER_ROUTER = True
FILTER_VIRTUAL_ADAPTERS = True
FILTER_MULTICAST = True
FILTER_INVALID_MAC = True
FILTER_ROUTER_HOSTNAME = True
DEBUG_MODE = True


def run_command(command):
    try:
        result = subprocess.run(command, capture_output=True, text=True, check=True)
        return result.stdout
    except subprocess.CalledProcessError:
        return ""


def ping_ip(ip, count=1):
    command = ["ping", "-n", str(count), "-w", "500", ip]
    run_command(command)


def ping_known_devices():
    if not KNOWN_DEVICE_IPS:
        return
    print("📱 Ping các thiết bị đã biết để cập nhật ARP...")
    for ip in KNOWN_DEVICE_IPS:
        ping_ip(ip, PING_COUNT_KNOWN)


def ping_network_ips():
    if not PING_ALL_IPS:
        return
    network = ip_network(NETWORK, strict=False)
    for ip in network.hosts():
        ping_ip(str(ip), 1)


def parse_arp_table():
    output = run_command(["arp", "-a"])
    devices = []
    pattern = re.compile(r"(\d+\.\d+\.\d+\.\d+)\s+([\da-fA-F-]{17})\s+(\w+)")
    for line in output.splitlines():
        match = pattern.search(line)
        if match:
            ip_addr = match.group(1)
            mac_addr = match.group(2).replace("-", ":").lower()
            hostname = ""
            devices.append({"ip": ip_addr, "mac": mac_addr, "hostname": hostname, "vendor": ""})
    return devices


def filter_devices(devices, network):
    filtered = []
    filtered_count = 0
    reasons = {}
    try:
        net = ip_network(network, strict=False)
        network_base = str(net.network_address).rsplit(".", 1)[0]
        router_ip = f"{network_base}.1"
    except ValueError:
        router_ip = None

    for device in devices:
        ip_addr = device.get("ip", "")
        mac = device.get("mac", "")
        hostname = (device.get("hostname") or "").lower()

        should_filter = False
        reason = ""

        if not ip_addr.startswith("192.168.100."):
            should_filter = True
            reason = "Không trong mạng 192.168.100.0/24"

        if FILTER_ROUTER and router_ip and ip_addr == router_ip:
            should_filter = True
            reason = "Router"

        if FILTER_VIRTUAL_ADAPTERS and mac:
            virtual_prefixes = ['00:50:56', '00:0c:29', '00:05:69', '08:00:27', '0a:00:27']
            if any(mac.startswith(prefix) for prefix in virtual_prefixes):
                should_filter = True
                reason = "Virtual adapter"

        if FILTER_MULTICAST and mac:
            if mac.startswith("01:00:5e") or mac.startswith("33:33") or mac == "ff:ff:ff:ff:ff:ff":
                should_filter = True
                reason = "Multicast/Broadcast"

        if FILTER_INVALID_MAC:
            if not mac or len(mac) != 17 or mac.count(":") != 5:
                should_filter = True
                reason = "Invalid MAC"
            if mac in {"00:00:00:00:00:00", "ff:ff:ff:ff:ff:ff"}:
                should_filter = True
                reason = "Invalid MAC"

        if FILTER_ROUTER_HOSTNAME and hostname:
            router_keywords = ['router', 'gateway', 'ap-', 'access-point', 'fpt', 'modem']
            if 'ap-ax3000c' not in hostname:
                if any(keyword in hostname for keyword in router_keywords):
                    should_filter = True
                    reason = "Router hostname"

        if should_filter:
            filtered_count += 1
            if reason:
                reasons[reason] = reasons.get(reason, 0) + 1
            if DEBUG_MODE:
                print(f"      🚫 Lọc (ảo): {ip_addr} ({mac}) - {reason}")
        else:
            filtered.append(device)
            if DEBUG_MODE:
                print(f"      ✅ Giữ lại (thật): {ip_addr} ({mac})")

    if DEBUG_MODE and filtered_count > 0:
        print(f"   🧹 Đã lọc {filtered_count} thiết bị ảo/virtual:")
        for reason, count in reasons.items():
            print(f"      - {reason}: {count}")

    return filtered


def scan_network():
    ping_known_devices()
    ping_network_ips()
    devices = parse_arp_table()
    return filter_devices(devices, NETWORK)


def send_to_server(devices):
    payload = {"devices": devices}
    headers = {"Content-Type": "application/json"}
    response = requests.post(SERVER_URL, data=json.dumps(payload), headers=headers, timeout=10)
    response.raise_for_status()
    print(f"✅ Đã gửi {len(devices)} thiết bị tới server")


def run_once(scan_number=1):
    print("=" * 60)
    print(f"🔍 Lần quét #{scan_number} - {datetime.now().strftime('%H:%M:%S')}")
    devices = scan_network()
    print(f"📊 Sau khi lọc còn {len(devices)} thiết bị thật")
    if devices:
        send_to_server(devices)
    else:
        print("⚠️ Không tìm thấy thiết bị nào để gửi")


def main():
    print("=" * 60)
    print("🛡️  Network Device Collector")
    print(f"📡 Mạng: {NETWORK}")
    print(f"🌐 Server: {SERVER_URL}")
    print(f"📱 Thiết bị đã biết: {', '.join(KNOWN_DEVICE_IPS) if KNOWN_DEVICE_IPS else 'Không có'}")
    print(f"⏱️ Chu kỳ quét: {SCAN_INTERVAL_SECONDS} giây")
    print(f"🔄 Chế độ: {'Quét liên tục' if CONTINUOUS_SCAN else 'Chỉ một lần'}")
    print("=" * 60)

    scan_number = 1
    while True:
        run_once(scan_number)
        if not CONTINUOUS_SCAN:
            break
        scan_number += 1
        time.sleep(SCAN_INTERVAL_SECONDS)


if __name__ == "__main__":
    main()




  