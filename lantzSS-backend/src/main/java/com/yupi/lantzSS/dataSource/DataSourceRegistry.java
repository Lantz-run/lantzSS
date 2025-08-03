package com.yupi.lantzSS.dataSource;

import com.yupi.lantzSS.model.enums.SearchEnum;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>Project: lantzSS-backend
 * <p>Powered by Lantz On 2025/7/18
 *
 * @author Lantz
 * @version 1.0
 * @Description DataSourceRegistry
 * @since 1.8
 */

@Component
public class DataSourceRegistry {

    @Resource
    private PostDataSource postDataSource;

    @Resource
    private PictureDataSource pictureDataSource;

    @Resource
    private UserDataSource userDataSource;

    private Map<String, DataSource<T>> dataSourceMap;

    @PostConstruct
    public void doInit(){
         dataSourceMap= new HashMap(){{
            put(SearchEnum.POST.getValue(), postDataSource);
            put(SearchEnum.PICTURE.getValue(), pictureDataSource);
            put(SearchEnum.USER.getValue(), userDataSource);
        }};
    }

    public DataSource<?> getDataSourceType(String type){
        if (dataSourceMap == null){
            return null;
        }
        return dataSourceMap.get(type);
    }
}
