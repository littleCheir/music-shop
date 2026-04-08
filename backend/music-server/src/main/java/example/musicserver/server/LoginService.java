package example.musicserver.server;

import example.musicpojo.entity.User;

public interface LoginService {

    /**
     * 登录
     * @param user
     * @return
     */
    User login(User user);

}
