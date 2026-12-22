package com.maverickTech.stayHub.service;


import com.maverickTech.stayHub.dto.LoginDto;
import com.maverickTech.stayHub.dto.SignUpRequestDto;
import com.maverickTech.stayHub.dto.UserDto;
import com.maverickTech.stayHub.entity.User;
import com.maverickTech.stayHub.entity.enums.Role;
import com.maverickTech.stayHub.exception.ResourceNotFoundException;
import com.maverickTech.stayHub.repository.UserRepository;
import com.maverickTech.stayHub.security.JWTService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    public UserDto signUp(SignUpRequestDto signUpRequestDto){

        User user = userRepository.findByEmail(signUpRequestDto.getEmail()).orElse(null);

        if(user != null){
            throw new RuntimeException("User is already present with same email id");
        }

        User newUser = modelMapper.map(signUpRequestDto, User.class);
        newUser.setRoles(Set.of(Role.GUEST));
        newUser.setPassword(passwordEncoder.encode(signUpRequestDto.getPassword()));

        newUser = userRepository.save(newUser);

        return modelMapper.typeMap(User.class, UserDto.class)
                .addMappings( mapper -> {
                    mapper.map(User::getUserId, UserDto::setId);
                    mapper.map(User::getEmail, UserDto::setEmail);
                    mapper.map(User::getDisplayUsername, UserDto::setUsername);
                })
                .map(newUser);

    }

    public String[] login(LoginDto loginDto){
         Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginDto.getEmail() , loginDto.getPassword()
        ));

         User user = (User) authentication.getPrincipal();

         String[] arr = new String[2];
         arr[0] = jwtService.generateAccessToken(user);
         arr[1] = jwtService.generateRefreshToken(user);

         return arr;
    }

    public String refereshToken(String refreshToken){

        Long id = jwtService.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("user does not exist with id: "+ id)
        );

        return jwtService.generateAccessToken(user);

    }

}
