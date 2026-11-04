package com.br.corebyte.mapper;

import com.br.corebyte.dto.user.UserRequestDTO;
import com.br.corebyte.dto.user.UserRequestUpdateDTO;
import com.br.corebyte.dto.user.UserResponseDTO;
import com.br.corebyte.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()

        );
    }

    public User toEntity(UserRequestDTO requestDTO) {
        User user = new User();

        user.setName(requestDTO.name());
        user.setEmail(requestDTO.email());
        user.setPassword(requestDTO.password());

        return user;

    }

    public void updateEntity(
            UserRequestUpdateDTO requestUpdateDTO,
            User user) {

        user.setName(requestUpdateDTO.name());
        user.setEmail(requestUpdateDTO.email());
        user.setPassword(requestUpdateDTO.password());
    }
}
