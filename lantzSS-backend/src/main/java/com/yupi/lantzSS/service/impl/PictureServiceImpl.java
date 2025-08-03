package com.yupi.lantzSS.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.lantzSS.common.ErrorCode;
import com.yupi.lantzSS.exception.BusinessException;
import com.yupi.lantzSS.model.entity.Picture;
import com.yupi.lantzSS.service.PictureService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author 少年的魂
 * @description 针对表【picture(图片)】的数据库操作Service实现
 * @createDate 2025-07-09 22:48:44
 */
@Service
public class PictureServiceImpl implements PictureService {

    @Override
    public Page<Picture> searchPicture(String searchText, long pageNum, long pageSize) {
//        String url = "https://cn.bing.com/images/search?q=王者荣耀壁纸&first=1";
//        String url = "https://www.bing.com/images/search?q=沧元图壁纸&form=HDRSC3&first=1&cw=1177&ch=773";
        long current = (pageNum - 1) * pageSize;
        String url = String.format("https://cn.bing.com/images/search?q=%s&first=%s", searchText, current);
        Document doc = null;
        try {
            doc = Jsoup.connect(url).get();
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "数据获取异常");
        }
        Elements elements = doc.select(".iuscp");
        List<Picture> pictureList = new ArrayList<>();
        for (Element img : elements) {
            // 获取图片的 murl
            String m = img.select(".iusc").get(0).attr("m");
            // json 转对象
            Map<String, Object> map = JSONUtil.toBean(m, Map.class);
            String murl = (String) map.get("murl");
            // 获取图片的 title
            String title = img.select(".inflnk").get(0).attr("aria-label");
            // 插入数据库
            Picture picture = new Picture();
            picture.setTitle(title);
            picture.setUrl(murl);
            pictureList.add(picture); // 数据持久化
            // 不用插入到自己的数据库中
//            boolean result = this.saveBatch(pictureList);
//            if (!result) {
//                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "插入数据失败，数据库错误");
//            }
            if (pictureList.size() >= pageSize) {
                break;
            }
        }
        Page<Picture> picturePage = new Page<>(pageNum, pageSize);
        picturePage.setRecords(pictureList);
        return picturePage;
    }
}




