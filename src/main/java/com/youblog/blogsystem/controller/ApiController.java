package com.youblog.blogsystem.controller;

import com.youblog.blogsystem.entity.Category;
import com.youblog.blogsystem.response.ResponseCode;
import com.youblog.blogsystem.service.category.CategoryService;
import com.youblog.blogsystem.service.user.UserDetailService;
import com.youblog.blogsystem.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

	private final CategoryService categoryService;
	private final UserDetailService userDetailService;

	public ApiController(CategoryService categoryService, UserDetailService userDetailService){
		this.categoryService = categoryService;
		this.userDetailService = userDetailService;
	}

	/**
	 * 获取分类id和名字
	 * @param categoryId
	 * @param categoryName
	 * @return
	 */
	@GetMapping("/categories")
	public ResponseCode<List<Category>> getCategories(
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) String categoryName){
		return ResponseCode.buildResponse(
				categoryService.listCategory(categoryId, categoryName));
	}

	@PostMapping("/register")
	public ResponseCode<UserVO> userRegister(@Valid @RequestBody UserVO vo){
		// 校验数据，密码加密，对合法的对象持久化
		UserVO register = userDetailService.userRegister(vo);
		return ResponseCode.buildResponse(register);
	}
}
