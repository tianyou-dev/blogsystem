package com.youblog.blogsystem.service.category;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import com.youblog.blogsystem.entity.Category;
import com.youblog.blogsystem.mapper.CategoryMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService{

	// 可以删掉对 CategoryService 的注入，只需要 Mapper (甚至 Mapper 都不需要，父类自带了)
	// 如果不需要写自定义 SQL，构造函数都可以不要
	private final CategoryMapper categoryMapper;
	public CategoryServiceImpl(CategoryMapper categoryMapper){
		this.categoryMapper = categoryMapper;
	}

	// 获取categoryId和categoryName
	@Override
	@Transactional(readOnly = true)
	@Cacheable(value = "category")
	public List<Category> listCategory(Long categoryId, String categoryName){
		LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
		/*
		List<Category> wrapper = this.lambdaQuery()
				.list();
		return wrapper;
		 */
		if (categoryId != null) {
			wrapper.eq(Category::getCategoryId, categoryId);
		}
		if (StringUtils.isNotBlank(categoryName)) {
			wrapper.like(Category::getCategoryName, categoryName.trim());
		}
		return this.list(wrapper);
	}
}
