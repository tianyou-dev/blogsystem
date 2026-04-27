package com.youblog.blogsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youblog.blogsystem.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
