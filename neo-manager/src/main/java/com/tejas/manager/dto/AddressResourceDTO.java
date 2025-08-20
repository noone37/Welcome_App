// package com.tejas.manager.dto;

// import com.tejas.manager.entity.*;
// import com.tejas.manager.entity.AddressResource.Status;

// import lombok.*;


// @Data
// @AllArgsConstructor
// public class AddressResourceDTO {

//     private String networkAddress;
//     private Status availability = Status.INACTIVE;

//     public static AddressResourceDTO fromEntity(AddressResource addressResource) {
//         return new AddressResourceDTO(
//             addressResource.getNetworkAddress(),
//             addressResource.getAvailability()
//         );
//     }

//     public static AddressResource toEntity(AddressResourceDTO addressResourceDTO) {
//         AddressResource addressResource = new AddressResource();
//         addressResource.setNetworkAddress(addressResourceDTO.getNetworkAddress());
//         addressResource.setAvailability(addressResourceDTO.getAvailability());
//         return addressResource;
//     }
// }
