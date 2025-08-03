package com.yupi.lantzSS.model.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.lantzSS.model.entity.Picture;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

import java.io.Serializable;
import java.util.List;

/**
 * <p>Project: lantzSS-backend
 * <p>Powered by Lantz On 2025/7/12
 *
 * @author Lantz
 * @version 1.0
 * @Description SearchVO
 * @since 1.8
 */
@Data
public class SearchVO implements Serializable {

    private static final long serialVersionUID = 5122462072199420523L;
    /**
     * 帖子列表
     */
    private List<PostVO> postList;

    /**
     * 图片列表
     */
    private List<Picture> pictureList;

    /**
     * 用户列表
     */
    private List<UserVO> userList;

    /**
     * 搜索列表
     */
    private List<?> dataList;

}
