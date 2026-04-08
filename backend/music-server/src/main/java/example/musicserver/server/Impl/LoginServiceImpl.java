package example.musicserver.server.Impl;

import example.musicpojo.entity.User;
import example.musicserver.mapper.LoginMapper;
import example.musicserver.server.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private LoginMapper loginMapper;

    /**
     * 登录
     * @param user
     * @return
     */
    @Override
    public User login(User user) {
        return loginMapper.get(user);
    }
}
