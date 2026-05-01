package com.transportpro.auth.domain;

import com.transportpro.auth.domain.event.*;
import com.transportpro.auth.domain.exception.*;
import com.transportpro.auth.domain.model.User;
import com.transportpro.auth.domain.valueobject.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.*;

@DisplayName("User — Tests unitaires domaine")
class UserTest {

    private static final UserId SYSTEM = UserId.of("00000000-0000-0000-0000-000000000001");

    @Nested @DisplayName("Email VO")
    class EmailVOTest {
        @Test void should_accept_valid_email() {
            assertThatNoException().isThrownBy(() -> Email.of("ahmed@test.com"));
        }
        @ParameterizedTest
        @ValueSource(strings = {"", "  ", "notanemail", "@domain.com"})
        void should_reject_invalid_email(String invalid) {
            assertThatThrownBy(() -> Email.of(invalid)).isInstanceOf(InvalidEmailException.class);
        }
        @Test void should_normalize_lowercase() {
            assertThat(Email.of("AHMED@TEST.COM").value()).isEqualTo("ahmed@test.com");
        }
    }

    @Nested @DisplayName("Password VO")
    class PasswordVOTest {
        @Test void should_accept_strong_password() {
            assertThatNoException().isThrownBy(() -> Password.fromPlainText("Password1!"));
        }
        @ParameterizedTest
        @ValueSource(strings = {"short", "nouppercase1!", "NoDigits!", "NoSpecial1"})
        void should_reject_weak_password(String weak) {
            assertThatThrownBy(() -> Password.fromPlainText(weak)).isInstanceOf(WeakPasswordException.class);
        }
        @Test void should_match_correctly() {
            var pwd = Password.fromPlainText("Password1!");
            assertThat(pwd.matches("Password1!")).isTrue();
            assertThat(pwd.matches("wrong")).isFalse();
        }
    }

    @Nested @DisplayName("User.create()")
    class CreateTest {
        @Test void should_create_active_user() {
            var user = buildUser();
            assertThat(user.isActive()).isTrue();
            assertThat(user.getFailedLoginAttempts()).isZero();
            assertThat(user.getId()).isNotNull();
        }
        @Test void should_emit_user_created_event() {
            assertThat(buildUser().getDomainEvents()).hasSize(1)
                .first().isInstanceOf(UserCreatedEvent.class);
        }
    }

    @Nested @DisplayName("Login attempts")
    class LoginTest {
        @Test void should_block_after_5_failed_attempts() {
            var user = buildUser();
            user.clearDomainEvents();
            IntStream.range(0, 5).forEach(i -> user.recordFailedLogin());
            assertThat(user.isBlocked()).isTrue();
            assertThat(user.getDomainEvents()).anyMatch(e -> e instanceof UserBlockedEvent);
        }
        @Test void should_not_block_before_5() {
            var user = buildUser();
            IntStream.range(0, 4).forEach(i -> user.recordFailedLogin());
            assertThat(user.isBlocked()).isFalse();
        }
        @Test void should_reset_counter_on_success() {
            var user = buildUser();
            user.recordFailedLogin();
            user.recordSuccessfulLogin();
            assertThat(user.getFailedLoginAttempts()).isZero();
        }
        @Test void should_emit_login_event_on_success() {
            var user = buildUser();
            user.clearDomainEvents();
            user.recordSuccessfulLogin();
            assertThat(user.getDomainEvents()).anyMatch(e -> e instanceof UserLoggedInEvent);
        }
    }

    @Nested @DisplayName("Role permissions")
    class RoleTest {
        @Test void super_admin_can_manage_users()  { assertThat(Role.SUPER_ADMIN.canManageUsers()).isTrue(); }
        @Test void employee_cannot_manage_users()  { assertThat(Role.EMPLOYEE.canManageUsers()).isFalse(); }
        @Test void manager_can_approve_bookings()  { assertThat(Role.MANAGER.canApproveBookings()).isTrue(); }
        @Test void driver_can_drive()              { assertThat(Role.DRIVER.canDrive()).isTrue(); }
    }

    @Nested @DisplayName("User lifecycle")
    class LifecycleTest {
        @Test void should_soft_delete() {
            var user = buildUser();
            user.clearDomainEvents();
            user.softDelete(SYSTEM);
            assertThat(user.isDeleted()).isTrue();
            assertThat(user.getDomainEvents()).anyMatch(e -> e instanceof UserDeletedEvent);
        }
        @Test void should_change_role() {
            var user = buildUser();
            user.changeRole(Role.MANAGER, SYSTEM);
            assertThat(user.getRole()).isEqualTo(Role.MANAGER);
        }
    }

    private User buildUser() {
        return User.create(
            Email.of("ahmed@transportpro.com"),
            Password.fromPlainText("Password1!"),
            Role.EMPLOYEE, SYSTEM
        );
    }
}
