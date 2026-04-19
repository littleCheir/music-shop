package example.musicpojo.dto;

import lombok.Data;

@Data
public class OrderStatusUpdateDTO {

    private Long oid;
    private Integer status;

}
