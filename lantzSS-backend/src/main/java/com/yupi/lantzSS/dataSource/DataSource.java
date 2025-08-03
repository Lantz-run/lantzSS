package com.yupi.lantzSS.dataSource;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * <p>Project: lantzSS-backend
 * <p>Powered by Lantz On 2025/7/16
 *
 * @author Lantz
 * @version 1.0
 * @Description DataSource 数据源
 * @since 1.8
 */

public interface DataSource<T> {

    /**
     * 搜索
     * @param searchText
     * @param pageNum
     * @param pageSize
     * @return
     */
    Page<T> doSearch(String searchText, long pageNum, long pageSize);

}
