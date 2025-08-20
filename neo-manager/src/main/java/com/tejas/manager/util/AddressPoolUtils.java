package com.tejas.manager.util;

import com.tejas.manager.entity.AddressPool;
import lombok.experimental.UtilityClass;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class AddressPoolUtils {

    public static AddressPool generateAddressPoolRange(String startIp, int startPort, int count, String rangeBy) {
        AddressPool pool = new AddressPool();

        if ("ip".equalsIgnoreCase(rangeBy)) {
            long startIpLong = ipToLong(startIp);
            long stopIpLong = startIpLong + count - 1;

            pool.setStartIp(longToIp(startIpLong));
            pool.setStopIp(longToIp(stopIpLong));
            pool.setStartPort(startPort);
            pool.setStopPort(startPort);

        } else if ("port".equalsIgnoreCase(rangeBy)) {
            pool.setStartIp(startIp);
            pool.setStopIp(startIp);
            pool.setStartPort(startPort);
            pool.setStopPort(startPort + count - 1);

        } else {
            throw new IllegalArgumentException("Invalid rangeBy. Must be 'ip' or 'port'.");
        }

        return pool;
    }

    public static void isOverlapping(AddressPool newPool, List<AddressPool> existingPools) {
        long newStartIp = ipToLong(newPool.getStartIp());
        long newStopIp = ipToLong(newPool.getStopIp());
        int newStartPort = newPool.getStartPort();
        int newStopPort = newPool.getStopPort();

        for (AddressPool existing : existingPools) {
            long existingStartIp = ipToLong(existing.getStartIp());
            long existingStopIp = ipToLong(existing.getStopIp());
            int existingStartPort = existing.getStartPort();
            int existingStopPort = existing.getStopPort();

            // Check if IP ranges overlap
            boolean ipOverlap = newStartIp <= existingStopIp && newStopIp >= existingStartIp;

            // Check if port ranges overlap
            boolean portOverlap = newStartPort <= existingStopPort && newStopPort >= existingStartPort;

            if (ipOverlap && portOverlap)
                throw new IllegalArgumentException(
                        "Address Pool range overlaps with ranges\n" +
                        "Ports: (" + existingStartPort + ", " + existingStopPort + ")\n" +
                        "IPs: (" + longToIp(existingStartIp) + ", " + longToIp(existingStopIp) + ")"
                );
        }
    }

    public static List<String> getIpPortListFromPool(AddressPool pool) {
        List<String> result = new ArrayList<>();

        long startIpLong = ipToLong(pool.getStartIp());
        long stopIpLong = ipToLong(pool.getStopIp());

        for (long ip = startIpLong; ip <= stopIpLong; ip++) {
            for (int port = pool.getStartPort(); port <= pool.getStopPort(); port++) {
                result.add(longToIp(ip) + ":" + port);
            }
        }

        return result;
    }

    public static long ipToLong(String ipAddress) {
        try {
            byte[] octets = InetAddress.getByName(ipAddress).getAddress();
            long result = 0;
            for (byte octet : octets) {
                result = result << 8 | (octet & 0xff);
            }
            return result;
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("Invalid IP address: " + ipAddress, e);
        }
    }

    public static String longToIp(long ip) {
        return String.format(
                "%d.%d.%d.%d",
                (ip >> 24) & 0xff, (ip >> 16) & 0xff, (ip >> 8) & 0xff, ip & 0xff);
    }

    public static String detectRangeBy(AddressPool addressPool) {
        int startPort = addressPool.getStartPort();
        int stopPort = addressPool.getStopPort();
        String startIp = addressPool.getStartIp();
        String stopIp = addressPool.getStopIp();

        boolean ipRange = !startIp.equals(stopIp) && startPort == stopPort;
        boolean portRange = startIp.equals(stopIp) && startPort != stopPort;
        boolean single = startIp.equals(stopIp) && startPort == stopPort;

        if (ipRange) {
            return "ip";
        } else if (portRange || single) {
            return "port";
        } else {
            throw new IllegalArgumentException("Cannot detect rangeBy: unsupported AddressPool configuration.");
        }
    }

}
