// package com.tejas.manager.dto;

// import java.util.LinkedList;
// import java.util.List;
// import java.util.stream.Collectors;

// import com.tejas.manager.entity.*;
// import lombok.*;

// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// public class UserGroupDTO {

//     private String groupName;
//     private UserDTO manager;
//     private List<UserDTO> usersList = new LinkedList<UserDTO>();

//     // Entity to DTO
//     public static UserGroupDTO fromEntity(UserGroup userGroup) {
//         if (userGroup == null)
//             return null;
//         return new UserGroupDTO(
//                 userGroup.getGroupName(),
//                 UserDTO.fromEntity(userGroup.getManager()),
//                 userGroup.getUsersList().stream()
//                         .map(UserDTO::fromEntity)
//                         .collect(Collectors.toList()));
//     }

//     // DTO to Entity
//     public static UserGroup toEntity(UserGroupDTO userGroupDTO) {
//         if (userGroupDTO == null)   return null;
//         UserGroup userGroup = new UserGroup();
//         userGroup.setGroupName(userGroupDTO.getGroupName());
//         userGroup.setManager(UserDTO.toEntity(userGroupDTO.getManager()));
//         userGroup.setUsersList(
//             userGroupDTO.getUsersList().stream()
//             .map(UserDTO::toEntity)
//             .collect(Collectors.toList())
//         );
//         return userGroup;
//     }

//     public void validateDTO(OperationType operationType) {
//         switch (operationType) {
//             case CREATE, DELETE, UPDATE:
//                 if (groupName == null)
//                     throw new NullPointerException("Group-Name must not be null");
//                 if (manager == null)
//                     throw new NullPointerException("Manager details must not be null");
//                 break;
//         }
//     }
// }
