package com.youblog.blogsystem.service.category;

import com.baomidou.mybatisplus.extension.service.IService;
import com.youblog.blogsystem.entity.Category;

import java.util.List;


public interface CategoryService extends IService<Category> {

	List<Category> listCategory(Long categoryId, String categoryName);
}
