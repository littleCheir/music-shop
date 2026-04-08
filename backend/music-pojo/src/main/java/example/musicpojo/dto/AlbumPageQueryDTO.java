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
public class AlbumPageQueryDTO {

    private Integer page;
    private Integer pageSize;
    private Long albumId;
    private String aname;
    private Long singerId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

}
