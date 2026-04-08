package example.musicserver.server;

import example.musiccommen.result.PageResult;
import example.musicpojo.dto.UserPageQueryDTO;
import example.musicpojo.entity.User;

import java.util.List;

public interface UserService {

    /**
     * 添加用户
     * @param user
     */
    void add(User user);

    /**
     * 修改密码
     * @param password
     */
    void updatePassword(String password);

    /**
     * 条件查询
     * @param userPageQueryDTO
     * @return
     */
    PageResult getByCondition(UserPageQueryDTO userPageQueryDTO);

    /**
     * 修改用户信息
     * @param user
     */
    void update(User user);

    /**
     * 删除用户
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 根据id查询用户
     * @param uid
     * @return
     */
    User findById(Long uid);
}
