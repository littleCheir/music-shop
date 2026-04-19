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
public class ShoppingCartVO {

    private Long spid;
    private Long uid;
    private Long kind;
    private String name;
    private Long moaId;
    private Long price;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
