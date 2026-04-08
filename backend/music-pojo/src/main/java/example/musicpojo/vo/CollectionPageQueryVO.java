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
public class CollectionPageQueryVO {

    private Long coid;
    private String mname;
    private Integer kind;
    private String moaName;

}
