// package com.tejas.manager.dto;

// import com.tejas.manager.entity.*;

// import lombok.*;


// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// public class UserDTO {

//     private String username;
//     private String passwd;
//     private User.Role role;
//     // private UserGroupDTO userGroupDTO;

//     // Entity to DTO
//     public static UserDTO fromEntity(User user) {
//         if (user == null) return null;
//         return new UserDTO(
//             user.getUsername(),
//             user.getPasswd(),
//             user.getRole()
//             // ,
//             // UserGroupDTO.fromEntity(user.getUserGroup())
//         );
//     }
//     // DTO to Entity
//     public static User toEntity(UserDTO userDTO) {
//         if (userDTO == null) return null;
//         User user = new User();
//         user.setUsername(userDTO.getUsername());
//         user.setPasswd(userDTO.getPasswd());
//         user.setRole(userDTO.getRole());
//         return user;
//     }

//     public void validateDTO(OperationType operationType) {
//         switch (operationType) {
//             case CREATE:
//                 if (role == null)
//                     throw new NullPointerException("User-Role must not be null");
//                 if (passwd == null)
//                     throw new NullPointerException("Password must not be null");
//                 // if (userGroupDTO == null)
//                 //     throw new NullPointerException("Group Info must not be null");
//             case DELETE, UPDATE:
//                 if (username == null)
//                     throw new NullPointerException("User-Name must not be null");
//                 break;
//         }
//     }
// }
