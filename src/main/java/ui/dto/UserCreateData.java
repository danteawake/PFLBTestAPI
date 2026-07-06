package ui.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserCreateData {
    String firstName;
    String lastName;
    Integer age;
    String sex;
    Double money;
}
