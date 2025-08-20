// package com.tejas.manager.dto;

// import com.tejas.manager.entity.Device;

// import lombok.*;


// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// public class DeviceDTO {

//     private String deviceName;
//     private Device.Status deviceStatus = Device.Status.TERMINATED;
//     private AddressResourceDTO addressResourceDTO;

//     public static DeviceDTO fromEntity(Device device) {
//         if (device == null) return null;
//         return new DeviceDTO(
//             device.getDeviceName(),
//             device.getDeviceStatus(),
//             AddressResourceDTO.fromEntity(device.getAddressResource())
//         );
//     }

//     // Convert DTO to Entity
//     public static Device toEntity(DeviceDTO deviceDTO) {
//         if (deviceDTO == null) return null;
//         Device device = new Device();
//         device.setDeviceName(deviceDTO.getDeviceName());
//         device.setDeviceStatus(deviceDTO.getDeviceStatus());
//         if (deviceDTO.getAddressResourceDTO() != null)
//             device.setAddressResource(
//                 AddressResourceDTO.toEntity(
//                     deviceDTO.getAddressResourceDTO())
//             );
//         return device;
//     }

//     public void validateDTO(OperationType operationType) {
//         switch (operationType) {
//             case UPDATE:
//                 if (deviceStatus == null)
//                     throw new NullPointerException("Device-Status must not be null");
//             case CREATE, DELETE:
//                 if (deviceName == null)
//                     throw new NullPointerException("Device-Name must not be null");
//                 break;
//         }
//     }
// }
