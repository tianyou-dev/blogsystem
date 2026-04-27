package com.youblog.blogsystem.controller;

import com.youblog.blogsystem.response.ResponseCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HeartBeatController {

	@GetMapping("/api/heartbeat")
	public ResponseCode<Long> heartBeat(){
//		System.currentTimeMillis();返回毫秒时间戳
		Long timeMillis = System.currentTimeMillis();
		return ResponseCode.buildResponse(timeMillis);
	}
}
