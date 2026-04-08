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
public class Category {

    private Long categoryId;
    private String cname;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
