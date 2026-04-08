package example.musicserver.server.Impl;

import example.musicpojo.entity.Web;
import example.musicserver.mapper.WebMapper;
import example.musicserver.server.WebService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WebServiceImpl implements WebService {

    @Autowired
    private WebMapper webMapper;

    @Override
    public Web get() {
        return webMapper.get();
    }

    @Override
    public void updateWebInfo(Web web) {
        webMapper.updateWebInfo(web);
    }
}
