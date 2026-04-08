package example.musicserver.server.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import example.musiccommen.constant.MessageConstant;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.PageResult;
import example.musicpojo.dto.SingerPageQueryDTO;
import example.musicpojo.entity.Singer;
import example.musicpojo.vo.MusicPageQueryVO;
import example.musicserver.mapper.MusicMapper;
import example.musicserver.mapper.SingerMapper;
import example.musicserver.server.SingerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SingerServiceImpl implements SingerService {

    @Autowired
    private SingerMapper singerMapper;

    /**
     * 歌手分页查询
     * @param singerPageQueryDTO
     * @return
     */
    @Override
    public Object getSingerList(SingerPageQueryDTO singerPageQueryDTO) {
        int pageNum = singerPageQueryDTO.getPage() != null ? singerPageQueryDTO.getPage() : 1;
        int pageSize = singerPageQueryDTO.getPageSize() != null ? singerPageQueryDTO.getPageSize() : 10;
        PageHelper.startPage(pageNum, pageSize);

        Page<Singer> page = singerMapper.getSingerList(singerPageQueryDTO);

        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 添加歌手
     * @param singer
     */
    @Override
    public void add(Singer singer) {
        // todo 所有添加操作需要判断必填选项是否为空
        if(singer.getSname() == null || singer.getGender() == null) {
            throw new BaseException(MessageConstant.ALL_NOT_NULL);
        }
        singerMapper.add(singer);
    }

    /**
     * 修改歌手
     * @param singer
     */
    @Override
    public void update(Singer singer) {
        // todo 所有修改操作也需要判断必填选项是否为空
        if(singer.getSname() == null || singer.getGender() == null) {
            throw new BaseException(MessageConstant.ALL_NOT_NULL);
        }
        singerMapper.update(singer);
    }

    /**
     * 删除歌手
     * @param ids
     */
    @Override
    @Transactional
    public void delete(List<Long> ids) {
        //判断歌手是否关联了歌曲，如果关联了则无法删除
        List<Integer> count = singerMapper.getMusicCountBySingerId(ids);
        for (Integer i : count) {
            if(i > 0) {
                throw new BaseException(MessageConstant.SINGER_RELATED_MUSIC);
            }
        }
        singerMapper.delete(ids);
    }

    @Override
    public Singer getById(Long sid) {
        return singerMapper.getById(sid);
    }

}
