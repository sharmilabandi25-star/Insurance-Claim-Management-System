package com.insurance.user;

import com.insurance.user.entity.User;
import com.insurance.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testSaveUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@gmail.com");
        user.setPassword("password123");
        user.setRole("ROLE_CUSTOMER");
        user.setGrade("C1");
        user.setClaimLimit(100000.0);
        user.setUsedAmount(0.0);

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("testuser", savedUser.getUsername());
    }

    @Test
    public void testFindByUsername() {
        User user = new User();
        user.setUsername("finduser");
        user.setEmail("find@gmail.com");
        user.setPassword("password123");
        user.setRole("ROLE_OFFICER");
        user.setGrade("C2");
        user.setClaimLimit(200000.0);
        user.setUsedAmount(0.0);
        userRepository.save(user);

        Optional<User> foundUser = userRepository.findByUsername("finduser");

        assertTrue(foundUser.isPresent());
        assertEquals("ROLE_OFFICER", foundUser.get().getRole());
    }
}
