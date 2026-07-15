package com.example.roombooking.exception;

/**
 * 予約日時の重複（ダブルブッキング）が発生した際にスローされるビジネスロジック例外。
 */
public class DoubleBookingException extends RuntimeException {

    /**
     * エラーメッセージを受け取るコンストラクタ
     *
     * @param message 画面に表示するエラーメッセージ
     */
    public DoubleBookingException(String message) {
        super(message);
    }
}