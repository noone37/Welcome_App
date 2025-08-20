package com.tejas.manager.service;

import java.util.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.stereotype.Service;

import com.tejas.manager.payload.*;
import com.tejas.manager.payload.AddressResourcePayload.AddressSet;
import com.tejas.manager.payload.AddressResourcePayload.Range;


@Service
public class AddressGeneratorService {

    public List<String> generateIpPortCombos(AddressResourcePayload payload) {
        List<String> excludedIps = payload.getExcludedRange().getIpRangeList();
        List<String> excludedPorts = payload.getExcludedRange().getPortRangeList();

        Set<String> excludedCombos = new HashSet<>();
        for (String ip : excludedIps) {
            for (String port : excludedPorts) {
                excludedCombos.add(ip + ":" + port);
            }
        }

        List<String> result = new LinkedList<String>();

        for (AddressSet set : payload.getIncludedRange()) {
            List<String> ips = expandIpRanges(set.getIpRangeList());
            List<String> ports = expandPortRanges(set.getPortRangeList());

            for (String ip : ips) {
                for (String port : ports) {
                    String combo = ip + ":" + port;
                    if (!excludedCombos.contains(combo)) {
                        result.add(combo);
                    }
                }
            }
        }

        return result;
    }

    private List<String> expandIpRanges(List<Range> ipRanges) {
        List<String> allIps = new ArrayList<>();
        for (Range range : ipRanges) {
            allIps.addAll(getAllIpsInRange(range.getStart(), range.getEnd()));
        }
        return allIps;
    }

    private List<String> expandPortRanges(List<Range> portRanges) {
        List<String> allPorts = new ArrayList<>();
        for (Range range : portRanges) {
            int start = Integer.parseInt(range.getStart());
            int end = Integer.parseInt(range.getEnd());
            for (int port = start; port <= end; port++) {
                allPorts.add(String.valueOf(port));
            }
        }
        return allPorts;
    }

    // IPv4 only
    private List<String> getAllIpsInRange(String startIp, String endIp) {
        List<String> ips = new ArrayList<>();
        try {
            long start = ipToLong(startIp);
            long end = ipToLong(endIp);
            for (long ip = start; ip <= end; ip++) {
                ips.add(longToIp(ip));
            }
        } catch (Exception e) {
            throw new RuntimeException("Invalid IP range: " + startIp + " - " + endIp, e);
        }
        return ips;
    }

    private long ipToLong(String ipAddress) throws UnknownHostException {
        byte[] octets = InetAddress.getByName(ipAddress).getAddress();
        long result = 0;
        for (byte octet : octets) {
            result = (result << 8) | (octet & 0xFF);
        }
        return result;
    }

    private String longToIp(long ip) {
        return String.format("%d.%d.%d.%d",
                (ip >> 24) & 0xFF,
                (ip >> 16) & 0xFF,
                (ip >> 8) & 0xFF,
                ip & 0xFF);
    }
}
