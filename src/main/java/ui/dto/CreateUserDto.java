package ui.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder(toBuilder = true)
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateUserDto {
    String firstName;
    String lastName;
    Integer age;
    String sex;
    Double money;

    public static CreateUserDto createUserStandard() {
        return CreateUserDto.builder()
                .firstName("Oleg")
                .lastName("Egorov")
                .age(25)
                .sex("MALE")
                .money(1000.0)
                .build();
    }
}
