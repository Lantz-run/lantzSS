package com.yupi.lantzSS.model.dto.picture;

import com.yupi.lantzSS.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询请求
 *
  
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PictureQueryRequest extends PageRequest implements Serializable {

    /**
     * 标题
     */
    private String searchText;

    private static final long serialVersionUID = 1L;
}