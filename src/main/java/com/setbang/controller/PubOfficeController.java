package com.setbang.controller;

import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.setbang.domain.PubOfficeVO;
import com.setbang.service.PubOfficeService;
import com.setbang.service.SupportService;


@Controller
public class PubOfficeController {
	
	private static final Logger logger = LoggerFactory.getLogger(PubOfficeController.class);

	@Autowired
	private PubOfficeService pubOfficeService;
	
	@Autowired
	private SupportService supportService;
	
	/** 공유 오피스 예약 페이지 접근 **/
	@GetMapping("/pubOfficeBooking.do")
	public ModelAndView viewPubOffice(HttpSession session,PubOfficeVO vo,Model model) {
		logger.info("pubOffice.do 경로의 viewPubOffice controller 탔음");
		
		
		//공용 오피스 방 선택하는 콤보상자
		List<PubOfficeVO> pubUnits = pubOfficeService.selectPubOfficeCombo(vo);
		
		if(pubUnits != null) {
			model.addAttribute("pubUnits",pubUnits);
		}
		
		//대상 view(jsp)파일
		return new ModelAndView("pubOffice/pubOffice");
	}
	
	/**
	 *  특정 방+날짜의 예약된 시간 슬롯 목록을 반환 (Ajax)
	 *  JS에서 해당 슬롯들의 라디오 버튼을 비활성화하는 데 사용
	 **/
	@PostMapping("/compareTimes.do")
	@ResponseBody
	public List<String> compareTimes(@RequestParam String selectValue, @RequestParam String bookDate, PubOfficeVO vo) {
		logger.info("pubOffice.compareTimes - pubCode: {}, bookDate: {}", selectValue, bookDate);
		vo.setPubCode(Integer.parseInt(selectValue));
		vo.setBookDate(bookDate);

		List<PubOfficeVO> bookedList = pubOfficeService.selectCompareTimes(vo);
		return bookedList.stream()
				.map(PubOfficeVO::getBookStart)
				.collect(Collectors.toList());
	}
	
	
	/** 공유 오피스 예약  insert 처리 **/
	@PostMapping("/insertpubOfficeBooking.do")
	public ModelAndView insertPubBooking(PubOfficeVO vo,HttpSession session,Model model, HttpServletRequest request) {
		
		logger.info("PubOfficeController의 insertPubOfficeBooking method");
		
		String selectedValueStr = request.getParameter("selectedValue");
		if(selectedValueStr != null) {
			try {
				Integer selectedValue = Integer.valueOf(selectedValueStr);
				vo.setPubCode(selectedValue);
			} catch (NumberFormatException e) {
				// TODO: handle exception
				e.printStackTrace();
			}
		}

	String id = (String) session.getAttribute("sessionId");
	
	// ID로 Mem_code 가져오기
	int memcode = supportService.findMemcode(id);
	
	if(memcode != 0) {
		vo.setMemCode(memcode);
	}
	
	/**  MemCode를 직접 가져올 경우 그러나 성민이가 구현해둔 것을 공통으로 사용하고 있어서 이 코드는 사용 안하고 주석 처리 **/
	
	vo.setPubTime(vo.getBookStart());

	// 서버 측 중복 예약 확인
	int duplicateCount = pubOfficeService.checkDuplicate(vo);
	if (duplicateCount > 0) {
		logger.warn("중복 예약 시도 - pubCode: {}, bookDate: {}, bookStart: {}",
				vo.getPubCode(), vo.getBookDate(), vo.getBookStart());
		return new ModelAndView("redirect:/pubOfficeBooking.do?error=duplicate");
	}

	pubOfficeService.updatePubOfficeY(vo);
	pubOfficeService.insertPubOffice(vo);
	return new ModelAndView("redirect:/pubbookinglist.do");
	
	}//insertbooking 메소드 끝나는 위치 
	
}
