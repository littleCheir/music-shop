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
public class ShoppingCart {

    private Long spid;
    private Long uid;
    private Integer kind;
    private Long moaId;
    private Integer maoPrice;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
