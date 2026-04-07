package com.setbang.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.setbang.domain.PubOfficeVO;
import com.setbang.service.PubOfficeService;

@Component
public class AutoPubOfficeScheduler {

	@Autowired
	private PubOfficeService pubOfficeService;

	// 공유공간 예약여부 일마다 변경 - 자정이 되면 모든 공유공간의 PUB_YN을 N으로 초기화
	@Scheduled(cron = "0 0 0 * * ?")
	public void updatePubOfficeN() {
		pubOfficeService.updatePubOfficeN(0); // 0: WHERE 절 없이 전체 초기화
		//pubOfficeService.deleteOfficeBooking(); // 예약 이력 삭제가 필요하면 활성화
	}
	
}
