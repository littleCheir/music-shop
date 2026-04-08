package example.musicpojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MusicPageQueryVO {

    private Integer mid;
    private String mname;
    private String singer;
    private String category;
    private String album;
    private Integer duration;
    private Integer playCount;
    private Integer price;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;

}
