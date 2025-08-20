// package com.tejas.manager.service;

// import java.util.*;
// import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Service;

// import com.tejas.manager.dto.*;
// import com.tejas.manager.entity.*;
// import com.tejas.manager.payload.*;
// import com.tejas.manager.repository.AddressPoolRepository;
// import com.tejas.manager.repository.AgentRepository;


// @Service
// public class AddressPoolService {

//     @Autowired
//     private AgentService agentService;

//     @Autowired
//     private AgentRepository agentRepository;

//     @Autowired
//     private AddressPoolRepository addressPoolRepository;

//     @Autowired
//     private AddressGeneratorService addressGeneratorService;

//     // public List<String> createAddressResources(AddressResourcePayload payload) {
//     public List<String> createAddressResources(AddressResourcePayload payload) {

//         AgentDTO agentDTO = payload.getAgentDTO();
//         agentDTO.validateDTO(OperationType.UPDATE);
//         Agent agent = agentService.verifyAgent(agentDTO);

//         List<String> addressCombos = addressGeneratorService.generateIpPortCombos(payload);

//         List<AddressResource> addressResources = addressCombos.stream()
//                 .map(networkAddr -> {
//                     AddressResource ar = new AddressResource();
//                     ar.setNetworkAddress(networkAddr);
//                     return ar;
//                 })
//                 .collect(Collectors.toList());
//         agent.addAddressResources(addressResources);
//         // agent.setCapacity(agent.getCapacity()+addressResources.size());
//         agentRepository.save(agent);

//         return addressCombos;
//     }

//     public List<AddressPool> fetchAddressPools(AgentDTO agentDTO) {
//         agentDTO.validateDTO(OperationType.READ);
//         Agent agent = agentService.verifyAgent(agentDTO);
//         return addressPoolRepository.findByAgent(agent);
//     }
// }
