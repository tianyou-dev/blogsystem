package com.youblog.blogsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youblog.blogsystem.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
