package com.yupi.lantzSS.dataSource;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.lantzSS.common.ErrorCode;
import com.yupi.lantzSS.constant.CommonConstant;
import com.yupi.lantzSS.exception.BusinessException;
import com.yupi.lantzSS.exception.ThrowUtils;
import com.yupi.lantzSS.mapper.PostFavourMapper;
import com.yupi.lantzSS.mapper.PostMapper;
import com.yupi.lantzSS.mapper.PostThumbMapper;
import com.yupi.lantzSS.model.dto.post.PostEsDTO;
import com.yupi.lantzSS.model.dto.post.PostQueryRequest;
import com.yupi.lantzSS.model.entity.Post;
import com.yupi.lantzSS.model.entity.PostFavour;
import com.yupi.lantzSS.model.entity.PostThumb;
import com.yupi.lantzSS.model.entity.User;
import com.yupi.lantzSS.model.vo.PostVO;
import com.yupi.lantzSS.model.vo.UserVO;
import com.yupi.lantzSS.service.PostService;
import com.yupi.lantzSS.service.UserService;
import com.yupi.lantzSS.utils.SqlUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子服务实现
 */
@Service
@Slf4j
public class PostDataSource implements DataSource<PostVO> {

    @Resource
    private PostService postService;

    /**
     * 帖子搜索
     * @param searchText
     * @param pageNum
     * @param pageSize
     * @return
     */

    @Override
    public Page<PostVO> doSearch(String searchText, long pageNum, long pageSize) {
        PostQueryRequest postQueryRequest = new PostQueryRequest();
        postQueryRequest.setSearchText(searchText);
        postQueryRequest.setPageSize((int) pageSize);
        postQueryRequest.setCurrent((int) pageNum);
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = servletRequestAttributes.getRequest();
        Page<Post> postPage = postService.searchFromEs(postQueryRequest);
        return postService.getPostVOPage(postPage, request);
    }
}




