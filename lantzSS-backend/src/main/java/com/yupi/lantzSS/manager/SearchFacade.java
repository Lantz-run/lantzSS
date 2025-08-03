package com.yupi.lantzSS.manager;

/**
 * <p>Project: lantzSS-backend
 * <p>Powered by Lantz On 2025/7/16
 *
 * @author Lantz
 * @version 1.0
 * @Description SearchFacade
 * @since 1.8
 */

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.lantzSS.common.BaseResponse;
import com.yupi.lantzSS.common.ErrorCode;
import com.yupi.lantzSS.common.ResultUtils;
import com.yupi.lantzSS.dataSource.*;
import com.yupi.lantzSS.exception.BusinessException;
import com.yupi.lantzSS.exception.ThrowUtils;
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
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 搜索门面
 */
@Component
@Slf4j
public class SearchFacade {

    @Resource
    private PostDataSource postDataSource;

    @Resource
    private PictureDataSource pictureDataSource;

    @Resource
    private UserDataSource userDataSource;

    @Resource
    private DataSourceRegistry dataSourceRegistry;

    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

    public SearchVO SearchAll(@RequestBody SearchRequest searchRequest,
                                            HttpServletRequest request) {
        // 获取搜索文本
        String searchText = searchRequest.getSearchText();
        int current = searchRequest.getCurrent();
        int pageSize = searchRequest.getPageSize();
        String type = searchRequest.getType();
        SearchEnum searchEnum = SearchEnum.getEnumByValue(type);
        ThrowUtils.throwIf(StringUtils.isBlank(type), ErrorCode.PARAMS_ERROR);
        if (searchEnum == null) {
            // 使用线程工厂（BI项目）
            CompletableFuture<Page<PostVO>> postTask = CompletableFuture.supplyAsync(() -> {
                // 帖子
                Page<PostVO> postVOPage = postDataSource.doSearch(searchText, current, pageSize);
                return postVOPage;
            }, threadPoolExecutor);

            CompletableFuture<Page<Picture>> pictureTask = CompletableFuture.supplyAsync(() -> {
                // 图片
                Page<Picture> picturePage = pictureDataSource.doSearch(searchText, 1, 20);
                return picturePage;
            }, threadPoolExecutor);

            CompletableFuture<Page<UserVO>> userTask = CompletableFuture.supplyAsync(() -> {
                //用户
                Page<UserVO> userVOPage = userDataSource.doSearch(searchText, current, pageSize);
                return userVOPage;
            }, threadPoolExecutor);

            // join() 会阻塞当前线程，直到所有任务都执行完成
            CompletableFuture.allOf(userTask, postTask, pictureTask).join();
            try {
                Page<PostVO> postVOPage = postTask.get();
                Page<Picture> picturePage = pictureTask.get();
                Page<UserVO> userVOPage = userTask.get();
                SearchVO searchVO = new SearchVO();
                searchVO.setPostList(postVOPage.getRecords());
                searchVO.setPictureList(picturePage.getRecords());
                searchVO.setUserList(userVOPage.getRecords());

                return searchVO;
            } catch (Exception e){
                log.error("查询出现异常", e);
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "数据查询异常");
            }
        } else {
            SearchVO searchVO = new SearchVO();
            DataSource<?> typeDataSource = dataSourceRegistry.getDataSourceType(type);
            Page<?> typePage = typeDataSource.doSearch(searchText, current, pageSize);
            searchVO.setDataList(typePage.getRecords());
            return searchVO;
        }
    }
}
