package fixtures;

import com.example.usermanagement.domain.User;
import com.example.usermanagement.dto.UserDto;

import java.time.Instant;
import java.util.List;
import java.util.stream.LongStream;

public final class UserMother {
    private UserMother() {}

    public static User user(long id) {
        return User.builder()
                .id(id)
                .email("user" + id + "@example.com")
                .name("User " + id)
                .createdAt(Instant.EPOCH)
                .build();
    }

    public static List<User> users(int count) {
        return LongStream.rangeClosed(1, count)
                .mapToObj(UserMother::user)
                .toList();
    }

    public static UserDto dto(long id) {
        return new UserDto(id, "user" + id + "@example.com", "User " + id, Instant.EPOCH);
    }
}
