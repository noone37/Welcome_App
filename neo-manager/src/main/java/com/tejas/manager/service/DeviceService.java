// package com.tejas.manager.service;

// import java.util.*;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Service;

// import com.tejas.manager.entity.*;
// import com.tejas.manager.repository.*;

// import jakarta.transaction.Transactional;

// @Service
// public class DeviceService {

//     @Autowired
//     private ClusterRepository clusterRepository;

//     @Autowired
//     private AddressResourceRepository addressResourceRepository;

//     // @Transactional
//     // public ArrayList<AddressResource> blockFirstNAvailableResources(Agent agent,
//     // int n) {
//     // ArrayList<AddressResource> availableResources =
//     // (ArrayList<AddressResource>) addressResourceRepository
//     // .findByAgentAndAvailability(agent, AddressResource.Status.INACTIVE);
//     // // ArrayList<AddressResource> availableResources =
//     // // addressResourceService.getNAvailableResources(agent, n);
//     // // return availableResources;

//     // if (availableResources.size() < n)
//     // throw new IllegalStateException("Not enough Virtual Addresses available.");

//     // ArrayList<AddressResource> toBlock = availableResources.subList(0, n);

//     // for (AddressResource resource : toBlock) {
//     // resource.setAvailability(AddressResource.Status.BLOCKED);
//     // }

//     // return toBlock;

//     // }

//     @Transactional
//     public ArrayList<AddressResource> blockFirstNAvailableResources(Agent agent, int n) {
//         ArrayList<AddressResource> availableResources = new ArrayList<>(
//                 addressResourceRepository.findByAgentAndAvailability(agent, AddressResource.Status.INACTIVE));

//         if (availableResources.size() < n) {
//             throw new IllegalStateException("Not enough Virtual Addresses available.");
//         }

//         ArrayList<AddressResource> toBlock = new ArrayList<>(availableResources.subList(0, n));

//         for (AddressResource resource : toBlock) {
//             resource.setAvailability(AddressResource.Status.BLOCKED);
//         }

//         return toBlock;
//     }

//     public void createDevices(Agent agent, Cluster cluster) {

//         Map<String, String> basicFields = cluster.getBasicFields();
//         String baseName = basicFields.get("baseName");
//         Integer clusterSize = Integer.parseInt(basicFields.get("clusterSize"));
//         ArrayList<AddressResource> availableResources = blockFirstNAvailableResources(agent, clusterSize);
//         // return availableResources;

//         // for (Integer i = 0; i < cluster.getClusterSize(); i++) {
//         for (Integer i = 0; i < clusterSize; i++) {
//             Device newDevice = new Device();
//             newDevice.setDeviceName(baseName+"-"+String.valueOf(i+1));
//             // newDevice.setDeviceName(cluster.getBaseName()+"-"+String.valueOf(i+1));
//             newDevice.setAddressResource(availableResources.get(i));
//             cluster.addToCluster(newDevice);
//             // newDevice.setCluster(cluster); 
//             // deviceRepository.save(newDevice);
//         }
//         clusterRepository.save(cluster);
//     }

//
// }
