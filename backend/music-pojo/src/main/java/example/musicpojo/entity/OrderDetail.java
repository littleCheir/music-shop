package example.musicpojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetail {

    private Long odid;
    private Long oid;
    private Integer kind;
    private Long moaId;
    private Integer price;

}
