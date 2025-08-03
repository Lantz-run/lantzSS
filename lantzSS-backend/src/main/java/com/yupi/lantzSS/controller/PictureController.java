package com.yupi.lantzSS.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.lantzSS.annotation.AuthCheck;
import com.yupi.lantzSS.common.BaseResponse;
import com.yupi.lantzSS.common.DeleteRequest;
import com.yupi.lantzSS.common.ErrorCode;
import com.yupi.lantzSS.common.ResultUtils;
import com.yupi.lantzSS.constant.UserConstant;
import com.yupi.lantzSS.exception.BusinessException;
import com.yupi.lantzSS.exception.ThrowUtils;
import com.yupi.lantzSS.model.dto.picture.PictureQueryRequest;
import com.yupi.lantzSS.model.dto.post.PostAddRequest;
import com.yupi.lantzSS.model.dto.post.PostEditRequest;
import com.yupi.lantzSS.model.dto.post.PostQueryRequest;
import com.yupi.lantzSS.model.dto.post.PostUpdateRequest;
import com.yupi.lantzSS.model.entity.Picture;
import com.yupi.lantzSS.model.entity.Post;
import com.yupi.lantzSS.model.entity.User;
import com.yupi.lantzSS.model.vo.PostVO;
import com.yupi.lantzSS.service.PictureService;
import com.yupi.lantzSS.service.PostService;
import com.yupi.lantzSS.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 帖子接口
 *
  
 */
@RestController
@RequestMapping("/picture")
@Slf4j
public class PictureController {

    @Resource
    private PictureService pictureService;

    /**
     * 分页获取列表（封装类）
     *
     * @param pictureQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<Picture>> listPictureVOByPage(@RequestBody PictureQueryRequest pictureQueryRequest,
                                                           HttpServletRequest request) {
        long current = pictureQueryRequest.getCurrent();
        long size = pictureQueryRequest.getPageSize();
        String searchText = pictureQueryRequest.getSearchText();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Picture> pictureList = pictureService.searchPicture(searchText, current, size);
        return ResultUtils.success(pictureList);
    }
}
