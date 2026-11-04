package com.br.corebyte.service;

import com.br.corebyte.dto.user.UserPasswordUdpateDTO;
import com.br.corebyte.dto.user.UserRequestDTO;
import com.br.corebyte.dto.user.UserRequestUpdateDTO;
import com.br.corebyte.dto.user.UserResponseDTO;
import com.br.corebyte.entity.User;
import com.br.corebyte.exception.userException.InvalidCurrentPasswordException;
import com.br.corebyte.exception.userException.UserAlreadyExistsException;
import com.br.corebyte.exception.userException.UserNotFoundException;
import com.br.corebyte.mapper.UserMapper;
import com.br.corebyte.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository repository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, UserMapper mapper, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDTO register(UserRequestDTO requestDTO) {
        if (repository.existsByEmailIgnoreCase(requestDTO.email())) {
            throw new UserAlreadyExistsException(requestDTO.email());
        }

        User user = mapper.toEntity(requestDTO);

        user.setPassword(passwordEncoder.encode(requestDTO.password()));

        return mapper.toResponseDTO(repository.save(user));

    }

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> listAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO searchById(UUID id) {
        return repository.findById(id)
                .map(mapper::toResponseDTO)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public UserResponseDTO searchByName(String name) {
        return repository.findByName(name)
                .map(mapper::toResponseDTO)
                .orElseThrow(() -> new UserNotFoundException(name));
    }

    @Transactional
    public UserResponseDTO update(
            UUID id,
            UserRequestUpdateDTO requestUpdateDTO) {

        User userUpdate = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (repository.existsByEmailIgnoreCaseAndIdNot(
                requestUpdateDTO.email(), id)) {
            throw new UserAlreadyExistsException(
                    requestUpdateDTO.email()
            );
        }

        mapper.updateEntity(requestUpdateDTO, userUpdate);

        return mapper.toResponseDTO(repository.save(userUpdate));
    }

    @Transactional
    public void updatePassword(
            UUID id,
            UserPasswordUdpateDTO passwordUdpateDTO) {

        User user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if(!passwordEncoder.matches(
                passwordUdpateDTO.currentPassword(),
                user.getPassword())) {
            throw new InvalidCurrentPasswordException();
        }

        user.setPassword(
                passwordEncoder.encode(passwordUdpateDTO.newPassword())
        );

        repository.save(user);
    }

    @Transactional
    public void delete(UUID id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        repository.delete(user);
    }
}
