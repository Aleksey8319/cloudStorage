package ru.netology.cloudStorage.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;
import ru.netology.cloudStorage.dto.UserDto;
import ru.netology.cloudStorage.entity.UserEntity;
import ru.netology.cloudStorage.model.Token;
import ru.netology.cloudStorage.repository.UsersRepository;
import ru.netology.cloudStorage.security.JWTToken;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTToken jwtToken;

    public Token login(UserDto userDto) {
        log.info("Ищем пользователя по логину: {}", userDto.getLogin());
        var userFound = usersRepository.findByLogin(userDto.getLogin())
                .orElseThrow(() -> new UsernameNotFoundException("Такого пользователя нет в базе данных"));
        log.info("Пользователь {} найден\n Его данные: {}", userDto.getLogin(), userFound);

////       шифруем пароли для заполнения БД
//        encodePasswordFromBD();

        //проверяем закодированный пароль из БД
        if (passwordEncoder.matches(userDto.getPassword(), userFound.getPassword())) {
            String token = jwtToken.generateToken(userFound);
            return new Token(token);
        } else {
            throw new UsernameNotFoundException("Пользователь с таким паролем не найден");
        }
    }


    public void encodePasswordFromBD() {
        log.info("Шифруем пароли для БД");
        var listPassword = usersRepository.findAllByLogin();
        for (String s : listPassword) {
            var resultEncode = passwordEncoder.encode(s);
            System.out.println(s.length());
            log.info("Исходный пароль: {} и Зашифрованный пароль: {}", s, resultEncode);
        }
    }

    public String logout(String authToken, HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserEntity userEntity = usersRepository.findUserEntitiesByLogin(auth.getPrincipal().toString()).orElseThrow(()
                -> new UsernameNotFoundException("Пользователь не найден"));
        log.info("Пользователь выходит из системы: {}", userEntity.getLogin());
        SecurityContextLogoutHandler securityContextLogoutHandler = new SecurityContextLogoutHandler();
        securityContextLogoutHandler.logout(request, response, auth);
        jwtToken.removeToken(authToken);
        log.info("Токен {} удален из списка активных токенов для пользователя {} .", authToken, userEntity);
        return userEntity.getLogin();
    }
}
