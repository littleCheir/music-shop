package example.musicpojo.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserPageQueryDTO {

    private Integer page;
    private Integer pageSize;
    private String username;
    private String phone;
    private Long role;
    private Integer status;
    private Integer gender;

}
