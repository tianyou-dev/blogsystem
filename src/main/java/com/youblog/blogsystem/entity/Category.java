package com.youblog.blogsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("category")
public class Category {

	@TableId(type = IdType.AUTO)
	private Long categoryId;

	private String categoryName;

	private Long sort;

	private Integer parentId;

	@TableLogic(value = "0",delval = "1")
	private Integer status;
}
