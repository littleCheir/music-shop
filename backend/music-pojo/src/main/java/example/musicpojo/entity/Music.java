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
public class Music {

    private Long mid;
    private String mname;
    private Long singerId;
    private Long categoryId;
    private Integer duration;
    private Integer playCount;
    private Integer price;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;


}
