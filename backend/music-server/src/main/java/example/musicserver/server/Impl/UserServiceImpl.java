package example.musicserver.server.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.result.PageResult;
import example.musicpojo.dto.UserPageQueryDTO;
import example.musicpojo.entity.User;
import example.musicserver.mapper.UserMapper;
import example.musicserver.server.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 添加用户
     * @param user
     */
    @Override
    public void add(User user) {
        userMapper.add(user);
    }

    /**
     * 修改密码
     * @param password
     */
    @Override
    public void updatePassword(String password) {
        Long uid = ThreadLocalContext.getCurrentId();
        log.info(String.valueOf(uid));

        //创建user对象
        User user = User.builder()
                .password(password)
                .uid(uid)
                .build();
        userMapper.update(user);
    }

    /**
     * 根据条件查询用户
     * @param userPageQueryDTO
     * @return
     */
    @Override
    public PageResult getByCondition(UserPageQueryDTO userPageQueryDTO) {
        int pageNum = userPageQueryDTO.getPage() != null ? userPageQueryDTO.getPage() : 1;
        int pageSize = userPageQueryDTO.getPageSize() != null ? userPageQueryDTO.getPageSize() : 10;

        PageHelper.startPage(pageNum, pageSize);

        User user = User.builder()
                .username(userPageQueryDTO.getUsername())
                .phone(userPageQueryDTO.getPhone())
                .gender(userPageQueryDTO.getGender())
                .status(userPageQueryDTO.getStatus())
                .build();
        Page users = userMapper.getByCondition(user);
        return new PageResult(users.getTotal(), users.getResult());
    }

    /**
     * 修改用户信息
     * @param user
     */
    @Override
    public void update(User user) {
        userMapper.update(user);
    }

    /**
     * 删除用户
     * @param ids
     */
    @Override
    public void delete(List<Long> ids) {
        userMapper.delete(ids);
    }

    @Override
    public User findById(Long uid) {
        return userMapper.findById(uid);
    }

}
