package com.finance.dashboard.service;

import com.finance.dashboard.dto.UserDTO;
import com.finance.dashboard.enums.Role;

import java.util.List;

public interface UserService {
    UserDTO createUser(UserDTO userDTO);
    List<UserDTO> getAllUsers();
    UserDTO updateUserRole(Long userId, Role role);
    UserDTO updateUserStatus(Long userId, Boolean status);
}