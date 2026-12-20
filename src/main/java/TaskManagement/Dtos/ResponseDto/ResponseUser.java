package TaskManagement.Dtos.ResponseDto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"id", "authUserId", "username", "roles", "profileCompleted", "name", "email", "address", "age"})
@Data
@Getter
@Setter
public class ResponseUser {
    private Long id;
    private Long authUserId;
    private String username;
    private List<String> roles;
    private boolean profileCompleted;
    private String name;
    private String email;
    private String address;
    private Integer age;
}
