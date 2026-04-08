package example.musicpojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MusicPageQueryDTO {

    private Integer page;
    private Integer pageSize;
    private String mname;
    private Integer singerId;
    private Integer albumId;
    private Integer categoryId;

}
