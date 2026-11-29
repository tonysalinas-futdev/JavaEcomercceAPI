package com.example.ecommerce.integrationTests.auth;


import com.example.ecommerce.auth.exceptions.otp.InvalidResetPasswordTokenException;
import com.example.ecommerce.auth.exceptions.otp.ResetPasswordTokenAlreadyConsumedException;
import com.example.ecommerce.auth.exceptions.otp.ResetPasswordTokenExpiredException;
import com.example.ecommerce.auth.model.ResetPasswordToken;
import com.example.ecommerce.auth.repository.ResetPasswordTokenRepository;
import com.example.ecommerce.auth.service.ResetPasswordTokenService;
import com.example.ecommerce.config.containers.TestContainerConfig;
import com.example.ecommerce.users.dtos.CreateUserDTO;
import com.example.ecommerce.users.enums.RoleEnum;
import com.example.ecommerce.users.models.User;
import com.example.ecommerce.users.services.AdminService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

import java.time.Instant;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Import(TestContainerConfig.class)

@Sql(
        scripts = {"/clean.sql", "/data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class TestResetPasswordTokenService {
    @Autowired
    private AdminService userService;

    @Autowired private ResetPasswordTokenService service;

    @Autowired private ResetPasswordTokenRepository repository;


    public User getSavedUserForTest() {
        CreateUserDTO data =
                CreateUserDTO.builder()
                        .name("Juan Antonio Chao")
                        .role(RoleEnum.USER)
                        .password("12345Abc#")
                        .email("tony@gmail.com")
                        .build();

        return userService.createUserByAdmin(data);
    }

    @Test
    void shouldCreateResetPasswordTokenWithCorrectUserIdAndExpirationDate(){
        User user = getSavedUserForTest();

        ResetPasswordToken token = service.create(user.getId());

        Assertions.assertNotNull(token.getUserId());
        Assertions.assertEquals(user.getId(), token.getUserId());
        Assertions.assertTrue(()-> Instant.now().isBefore(token.getExpiresAt()));
    }

    @Test
    void shouldVerifyResetTokenSuccessfully(){
        User user = getSavedUserForTest();

        ResetPasswordToken token = service.create(user.getId());

        Assertions.assertDoesNotThrow(()->service.verifyAndReturn(token.getValue()));

    }

    @Test
    void shouldThrowExpiredResetPasswordTokenWhenVerifyExpiredToken(){
        User user = getSavedUserForTest();

        ResetPasswordToken token = service.create(user.getId());
        token.setExpiresAt(Instant.now());
        repository.saveAndFlush(token);

        Assertions.assertThrows(ResetPasswordTokenExpiredException.class,()->service.verifyAndReturn(token.getValue()));

    }

    @Test
    void shouldThrowResetPasswordTokenAlreadyConsumedWhenVerifyConsumedToken(){
        User user = getSavedUserForTest();

        ResetPasswordToken token = service.create(user.getId());
        token.setConsumedAt(Instant.now());
        repository.saveAndFlush(token);

        Assertions.assertThrows(ResetPasswordTokenAlreadyConsumedException.class,()->service.verifyAndReturn(token.getValue()));

    }

    @Test
    void shouldThrowInvalidResetPasswordTokenWhenVerifyInvalidatedToken(){
        User user = getSavedUserForTest();

        ResetPasswordToken token = service.create(user.getId());
        token.setInvalid(true);
        repository.saveAndFlush(token);

        Assertions.assertThrows(InvalidResetPasswordTokenException.class,()->service.verifyAndReturn(token.getValue()));

    }
}
