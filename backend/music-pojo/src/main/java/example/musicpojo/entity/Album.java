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
public class Album {

    private Long albumId;
    private String aname;
    private Long singerId;
    private Integer price;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
