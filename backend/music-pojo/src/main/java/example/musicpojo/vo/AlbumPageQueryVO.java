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
public class AlbumPageQueryVO {

    private Long albumId;
    private String aname;
    private String singer;
    private Integer price;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
