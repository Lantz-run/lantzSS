package com.yupi.lantzSS.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.lantzSS.model.dto.post.PostQueryRequest;
import com.yupi.lantzSS.model.entity.Picture;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.lantzSS.model.entity.Post;

import java.util.List;

/**
 * @author 少年的魂
 * @description 针对表【picture(图片)】的数据库操作Service
 * @createDate 2025-07-09 22:48:44
 */
public interface PictureService {
    /**
     * 查询图片
     * @param searchText
     * @param pageNum
     * @param pageSize
     * @return
     */
    Page<Picture> searchPicture(String searchText, long pageNum, long pageSize);

}
