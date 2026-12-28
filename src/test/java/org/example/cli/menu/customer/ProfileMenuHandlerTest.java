package org.example.cli.menu.customer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.example.cli.ConsoleIO;
import org.example.exception.DataAccessException;
import org.example.model.entity.User;
import org.example.model.enums.UserRole;
import org.example.model.vo.Address;
import org.example.service.api.AddressBookUseCase;
import org.example.service.api.UserProfileUseCase;
import org.example.service.port.IdGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProfileMenuHandlerTest {

    private static final User CUSTOMER = new User(
            "usr-1", "Ali Rezaei", "ali@aut.ac.ir", "09121112233",
            "hash", UserRole.CUSTOMER, LocalDateTime.of(2026, 11, 25, 10, 0)
    );

    @Test
    void constructorsDoNotDependOnIdGenerator() {
        for (Constructor<?> ctor : ProfileMenuHandler.class.getConstructors()) {
            boolean usesIdGenerator = Arrays.stream(ctor.getParameterTypes())
                    .anyMatch(type -> type.equals(IdGenerator.class));
            assertFalse(usesIdGenerator, "ProfileMenuHandler must not depend on IdGenerator");
        }
    }

    @Test
    void printsStorageErrorAndExitsLoopWhenLoadProfileFails() {
        UserProfileUseCase failingProfile = new UserProfileUseCase() {
            @Override
            public User getProfile(String userId) {
                throw new DataAccessException("profile store unavailable");
            }

            @Override
            public void updateProfile(String userId, String fullName, String phone) {
                throw new DataAccessException("profile store unavailable");
            }
        };
        AddressBookUseCase unusedAddressBook = new AddressBookUseCase() {
            @Override
            public void addAddress(String userId, Address address) {
                throw new AssertionError("Should not be called");
            }

            @Override
            public Address addAddress(String userId, AddressDraft draft) {
                throw new AssertionError("Should not be called");
            }

            @Override
            public void updateAddress(String userId, Address address) {
                throw new AssertionError("Should not be called");
            }

            @Override
            public void removeAddress(String userId, String addressId) {
                throw new AssertionError("Should not be called");
            }

            @Override
            public void setDefaultAddress(String userId, String addressId) {
                throw new AssertionError("Should not be called");
            }
        };

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ConsoleIO io = new ConsoleIO(
                new ByteArrayInputStream(new byte[0]),
                new PrintStream(buffer, true, StandardCharsets.UTF_8)
        );
        ProfileMenuHandler handler = new ProfileMenuHandler(failingProfile, unusedAddressBook, io, io);

        handler.handleProfileManagement(CUSTOMER);

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Storage error: profile store unavailable"));
    }

    @Test
    void printsStorageErrorWhenAddingAddressDraftFails() {
        UserProfileUseCase profileUseCase = new UserProfileUseCase() {
            @Override
            public User getProfile(String userId) {
                return CUSTOMER;
            }

            @Override
            public void updateProfile(String userId, String fullName, String phone) {
                throw new DataAccessException("update failed");
            }
        };
        AddressBookUseCase failingAddressBook = new AddressBookUseCase() {
            @Override
            public void addAddress(String userId, Address address) {
                throw new AssertionError("Draft overload should be used");
            }

            @Override
            public Address addAddress(String userId, AddressDraft draft) {
                throw new DataAccessException("address write failed");
            }

            @Override
            public void updateAddress(String userId, Address address) {
                throw new DataAccessException("address write failed");
            }

            @Override
            public void removeAddress(String userId, String addressId) {
                throw new DataAccessException("address write failed");
            }

            @Override
            public void setDefaultAddress(String userId, String addressId) {
                throw new DataAccessException("address write failed");
            }
        };

        String input = String.join("\n",
                "Ali Rezaei",
                "09121112233",
                "Tehran",
                "Tehran",
                "Hafez St",
                "1234567890",
                "Home",
                "yes"
        ) + "\n";
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ConsoleIO io = new ConsoleIO(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8)
        );
        ProfileMenuHandler handler = new ProfileMenuHandler(profileUseCase, failingAddressBook, io, io);

        handler.promptAddAddress(CUSTOMER.getId());

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Storage error: address write failed"));
    }
}
