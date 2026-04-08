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
public class Collection {

    private Long coId;
    private Long uid;
    private Long kind;
    private Long moaId;
    private String moaName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
