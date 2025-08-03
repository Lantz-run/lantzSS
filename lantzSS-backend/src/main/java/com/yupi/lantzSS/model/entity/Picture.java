package com.yupi.lantzSS.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 图片
 */
@Data
public class Picture implements Serializable {

    private static final long serialVersionUID = 4722542585181626096L;
    /**
     * 标题
     */
    private String title;

    /**
     * 图片路由
     */
    private String url;

}