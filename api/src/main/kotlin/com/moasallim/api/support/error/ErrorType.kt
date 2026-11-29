package com.moasallim.api.support.error

import org.springframework.http.HttpStatus

enum class ErrorType(val status: HttpStatus, val code: String, val message: String) {
    /** 범용 에러 */
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR.reasonPhrase, "일시적인 오류가 발생했습니다."),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, HttpStatus.BAD_REQUEST.reasonPhrase, "잘못된 요청입니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, HttpStatus.NOT_FOUND.reasonPhrase, "존재하지 않는 요청입니다."),
    CONFLICT(HttpStatus.CONFLICT, HttpStatus.CONFLICT.reasonPhrase, "이미 존재하는 리소스입니다."),

    /** 인증/인가 관련 에러 */
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "인증이 필요합니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "유효하지 않은 토큰입니다."),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "EXPIRED_TOKEN", "만료된 토큰입니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "접근 권한이 없습니다."),

    /** 회원 관련 에러 */
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "회원을 찾을 수 없습니다."),

    /** 가계부 관련 에러 */
    BUDGET_BOOK_NOT_FOUND(HttpStatus.NOT_FOUND, "BUDGET_BOOK_NOT_FOUND", "가계부를 찾을 수 없습니다."),
    BUDGET_BOOK_ACCESS_DENIED(HttpStatus.FORBIDDEN, "BUDGET_BOOK_ACCESS_DENIED", "해당 가계부에 접근 권한이 없습니다."),
    BUDGET_BOOK_OWNER_ONLY(HttpStatus.FORBIDDEN, "BUDGET_BOOK_OWNER_ONLY", "가계부 소유자만 수행할 수 있습니다."),
    BUDGET_BOOK_ALREADY_MEMBER(HttpStatus.CONFLICT, "BUDGET_BOOK_ALREADY_MEMBER", "이미 가계부에 참여 중입니다."),
    BUDGET_BOOK_OWNER_CANNOT_LEAVE(HttpStatus.BAD_REQUEST, "BUDGET_BOOK_OWNER_CANNOT_LEAVE", "가계부 소유자는 탈퇴할 수 없습니다."),

    /** 가계부 멤버 관련 에러 */
    BUDGET_BOOK_MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "BUDGET_BOOK_MEMBER_NOT_FOUND", "가계부 멤버를 찾을 수 없습니다."),

    /** 초대 코드 관련 에러 */
    INVALID_INVITE_CODE(HttpStatus.NOT_FOUND, "INVALID_INVITE_CODE", "유효하지 않은 초대 코드입니다."),

    /** 예산 관련 에러 */
    MONTHLY_BUDGET_NOT_FOUND(HttpStatus.NOT_FOUND, "MONTHLY_BUDGET_NOT_FOUND", "월간 예산을 찾을 수 없습니다."),

    /** 카테고리 관련 에러 */
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "카테고리를 찾을 수 없습니다."),
    CATEGORY_ALREADY_EXISTS(HttpStatus.CONFLICT, "CATEGORY_ALREADY_EXISTS", "이미 존재하는 카테고리입니다."),

    /** 내역 관련 에러 */
    TRANSACTION_NOT_FOUND(HttpStatus.NOT_FOUND, "TRANSACTION_NOT_FOUND", "내역을 찾을 수 없습니다."),
    RECURRING_TRANSACTION_NOT_FOUND(HttpStatus.NOT_FOUND, "RECURRING_TRANSACTION_NOT_FOUND", "정기 지출 내역을 찾을 수 없습니다."),

    /** 관리비 관련 에러 */
    MAINTENANCE_FEE_NOT_FOUND(HttpStatus.NOT_FOUND, "MAINTENANCE_FEE_NOT_FOUND", "관리비 납입 내역을 찾을 수 없습니다."),

    /** 음식물 쓰레기 관련 에러 */
    FOOD_WASTE_NOT_FOUND(HttpStatus.NOT_FOUND, "FOOD_WASTE_NOT_FOUND", "음식물 쓰레기 기록을 찾을 수 없습니다."),

    /** 공과금 관련 에러 */
    UTILITY_BILL_NOT_FOUND(HttpStatus.NOT_FOUND, "UTILITY_BILL_NOT_FOUND", "공과금 내역을 찾을 수 없습니다."),

    /** 파일 관련 에러 */
    FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_UPLOAD_FAILED", "파일 업로드에 실패했습니다."),
    FILE_TOO_LARGE(HttpStatus.BAD_REQUEST, "FILE_TOO_LARGE", "파일 크기가 제한을 초과했습니다."),
    INVALID_FILE_TYPE(HttpStatus.BAD_REQUEST, "INVALID_FILE_TYPE", "지원하지 않는 파일 형식입니다."),

    /** 소비 목표 관련 에러 */
    SPENDING_GOAL_NOT_FOUND(HttpStatus.NOT_FOUND, "SPENDING_GOAL_NOT_FOUND", "소비 목표를 찾을 수 없습니다."),

    /** 자산 관련 에러 */
    ASSET_ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "ASSET_ACCOUNT_NOT_FOUND", "자산 계좌를 찾을 수 없습니다."),

    /** 단가 설정 관련 에러 */
    UNIT_PRICE_NOT_FOUND(HttpStatus.NOT_FOUND, "UNIT_PRICE_NOT_FOUND", "단가 설정을 찾을 수 없습니다."),

    /** AI 관련 에러 */
    GEMINI_API_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "GEMINI_API_ERROR", "AI 서비스에 일시적인 오류가 발생했습니다."),
}
