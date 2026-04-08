package example.musicserver.server;

import example.musiccommen.constant.OperationType;
import example.musicpojo.entity.Web;
import example.musicserver.annotation.AutoFill;

public interface WebService {

    /**
     * 获取网站信息
     * @return
     */
    Web get();

    /**
     * 修改网站信息
     * @param web
     */
    void updateWebInfo(Web web);
}
