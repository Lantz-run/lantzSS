package com.yupi.lantzSS.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.lantzSS.common.BaseResponse;
import com.yupi.lantzSS.common.ErrorCode;
import com.yupi.lantzSS.common.ResultUtils;
import com.yupi.lantzSS.exception.BusinessException;
import com.yupi.lantzSS.exception.ThrowUtils;
import com.yupi.lantzSS.manager.SearchFacade;
import com.yupi.lantzSS.model.dto.picture.PictureQueryRequest;
import com.yupi.lantzSS.model.dto.post.PostQueryRequest;
import com.yupi.lantzSS.model.dto.search.SearchRequest;
import com.yupi.lantzSS.model.dto.user.UserQueryRequest;
import com.yupi.lantzSS.model.entity.Picture;
import com.yupi.lantzSS.model.enums.SearchEnum;
import com.yupi.lantzSS.model.vo.PostVO;
import com.yupi.lantzSS.model.vo.SearchVO;
import com.yupi.lantzSS.model.vo.UserVO;
import com.yupi.lantzSS.service.PictureService;
import com.yupi.lantzSS.service.PostService;
import com.yupi.lantzSS.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 帖子接口
 *
  
 */
@RestController
@RequestMapping("/search")
@Slf4j
public class SearchController {

    @Resource
    private SearchFacade searchFacade;

    /**
     * 聚合搜索
     * @param searchRequest
     * @param request
     * @return
     */
    @PostMapping("/all")
    public BaseResponse<SearchVO> SearchAll(@RequestBody SearchRequest searchRequest,
                                                  HttpServletRequest request) {
       return  ResultUtils.success(searchFacade.SearchAll(searchRequest, request));
    }
}
