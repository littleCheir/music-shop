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
public class CollectionPageQueryDTO {

    private Integer page;
    private Integer pageSize;
    private Long uid;
    private Long kind;
    private Long moaId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

}
