package example.musicpojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SingerPageQueryDTO {

    private Integer page;
    private Integer pageSize;
    private Long singerId;
    private String sname;
    private Integer gender;

}
