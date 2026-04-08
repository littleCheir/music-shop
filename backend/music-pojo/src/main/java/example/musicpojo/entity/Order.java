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
public class Order {

    private Long oid;
    private Long uid;
    private Long status;
    private Integer price;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
