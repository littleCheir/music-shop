package example.musicpojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Singer {

    private Long singerId;
    private String sname;
    private Integer gender;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
