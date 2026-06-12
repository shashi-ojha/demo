package com.example.demo.service;

import com.example.demo.dto.UserRequestDTO;
import com.example.demo.dto.UserResponseDTO;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    private User toModel(UserRequestDTO dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        return user;
    }

    public Page<UserResponseDTO> getAllUsers(int  page,
                                             int size,
                                             String sortBy,
                                             String direction) {

        log.info("Fetching Users - page. {} size. {}, sortBy. {}", page, size, sortBy);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return userRepository.findAll(pageable).map(this::toResponseDTO);
    }

    public UserResponseDTO getUserById(Long id) {
        log.info("Getting user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(()  -> new UserNotFoundException(id));
        return toResponseDTO(user);

    }

    public UserResponseDTO createUser(UserRequestDTO dto) {
        log.info("Creating user: {}", dto.getName());
        User user = toModel(dto);
        return toResponseDTO(userRepository.save(user));
    }

    //PUT - Update user
    public UserResponseDTO updateUser(Long id, UserRequestDTO dto) {
        log.info("Updating user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(()-> new UserNotFoundException(id));
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        return toResponseDTO(userRepository.save(user));
    }

    //DELETE - delete user
    public void deleteUser(Long id) {
        log.warn("Deleting user with id: {}", id);
        userRepository.findById(id)
                .orElseThrow(()-> new UserNotFoundException(id));
        userRepository.deleteById(id);
    }
}
