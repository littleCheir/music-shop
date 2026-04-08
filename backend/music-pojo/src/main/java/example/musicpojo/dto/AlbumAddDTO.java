package example.musicpojo.dto;

import example.musicpojo.entity.AlbumMusic;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class AlbumAddDTO {

    private Long albumId;
    private String aname;
    private Long singerId;
    private Integer price;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<AlbumMusic> MusicList = new ArrayList<>();

}
