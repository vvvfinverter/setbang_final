package com.setbang.service;


import java.util.List;

import com.setbang.domain.PubOfficeVO;

public interface PubOfficeService {

	/**
	 * 공용 오피스 방 선택하는 콤보상자
	 * @param vo
	 * @return
	 */
	List<PubOfficeVO> selectPubOfficeInfo(PubOfficeVO vo);
	
	/**
	 * 공용 오피스 카테고리 
	 * @param vo
	 * @return
	 */
	PubOfficeVO selectPubCat(PubOfficeVO vo);
	
	
	/**
	 * memcode 조회 그러나 성민이 코드를 공유해서 사용 중이라 현재 사용 안하고 있음
	 * @param vo
	 * @return
	 */
	public PubOfficeVO selectMemCode(PubOfficeVO vo);
	
	/**
	 * 공용 오피스 콤보상자
	 * @param vo
	 * @return
	 */
	public List<PubOfficeVO> selectPubOfficeCombo(PubOfficeVO vo);
	
	/**
	 *  특정 방+날짜의 예약된 시간 슬롯 전체 조회
	 *  @param vo (pubCode, bookDate)
	 *  @return 예약된 시간 슬롯 목록
	 **/
	public List<PubOfficeVO> selectCompareTimes(PubOfficeVO vo);

	/**
	 * INSERT 전 중복 예약 확인
	 * @param vo (pubCode, bookDate, bookStart)
	 * @return 예약 건수 (0이면 예약 가능)
	 */
	public int checkDuplicate(PubOfficeVO vo);
	
	/**
	 * booking 테이블 insert
	 * @param vo
	 */
	public void insertPubOffice(PubOfficeVO vo);
	
	/**
	 * 공용오피스 사용여부 Y로 변경
	 * @param vo
	 * @return
	 */
	public int updatePubOfficeY(PubOfficeVO vo);
	
	/**
	 * 공용오피스 사용여부 N으로 자정이 될 시 자동 변경
	 * @param pubCode
	 * @return
	 */
	public int updatePubOfficeN(int pubCode);
	
	/**
	 * 공용오피스 예약 자정이 될 시 전체 삭제
	 */
	public void deleteOfficeBooking();
	
}
