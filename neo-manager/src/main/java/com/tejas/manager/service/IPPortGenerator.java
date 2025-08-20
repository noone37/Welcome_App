package com.tejas.manager.service;
import java.util.*;


public class IPPortGenerator {

    public static List<String> generateIpPortCombos(String startIp, String stopIp, int startPort, int stopPort) {
        List<String> networkAddressList = new LinkedList<>();

        long startIpLong = ipToLong(startIp);
        long stopIpLong = ipToLong(stopIp);

        for (int port = startPort; port <= stopPort; port++) {
            for (long ipLong = startIpLong; ipLong <= stopIpLong; ipLong++) {
                String ip = longToIp(ipLong);
                int lastOctet = Integer.parseInt(ip.substring(ip.lastIndexOf('.') + 1));
                if (lastOctet == 0 || lastOctet == 255) {
                    continue; // Skip broadcast and multicast
                }
                networkAddressList.add(ip + ":" + port);
            }
        }

        return networkAddressList;
    }

    private static long ipToLong(String ipAddress) {
        String[] ipParts = ipAddress.split("\\.");
        long ip = 0;
        for (int i = 0; i < 4; i++) {
            ip <<= 8;
            ip |= Integer.parseInt(ipParts[i]) & 0xFF;
        }
        return ip;
    }

    private static String longToIp(long ip) {
        return String.format("%d.%d.%d.%d",
                (ip >> 24) & 0xFF,
                (ip >> 16) & 0xFF,
                (ip >> 8) & 0xFF,
                ip & 0xFF);
    }

    public static void main(String[] args) {
        // Example
        String startIp = "1.1.1.1";
        String stopIp = "1.1.3.1";
        int startPort = 830;
        int stopPort = 832;

        List<String> result = generateIpPortCombos(startIp, stopIp, startPort, stopPort);
        result.forEach(System.out::println);
    }
}
