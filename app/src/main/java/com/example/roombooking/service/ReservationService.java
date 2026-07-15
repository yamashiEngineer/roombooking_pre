package com.example.roombooking.service;

import com.example.roombooking.entity.Reservation;
import com.example.roombooking.exception.DoubleBookingException;
import com.example.roombooking.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;

    /**
     * 指定されたユーザーの予約一覧を最新順で取得します。
     *
     * @param userId ログイン中のユーザーID
     * @return 予約リスト
     */
    @Transactional(readOnly = true)
    public List<Reservation> findAllByUserId(Long userId) {
        return reservationRepository.findByUserIdOrderByStartTimeDesc(userId);
    }

    /**
     * 新規予約をデータベースに保存します。
     * 保存直前にダブルブッキングのチェックを行い、重複があれば例外をスローします。
     *
     * @param reservation Controllerから渡された予約エンティティ
     */
    @Transactional
    public void save(Reservation reservation) {
        // 【重要】ダブルブッキングの判定
        boolean isOverlapping = reservationRepository.existsByRoomIdAndStartTimeLessThanAndEndTimeGreaterThan(
                reservation.getRoom().getId(),
                reservation.getEndTime(),
                reservation.getStartTime()
        );

        if (isOverlapping) {
            // 重複している場合はデータベースに保存せず、独自の例外を投げて処理を中断する
            throw new DoubleBookingException("指定された時間帯はすでに他の予約が入っています。別の時間や部屋を指定してください。");
        }

        // 重複がなければ保存を実行
        reservationRepository.save(reservation);
    }

    /**
     * 予約をキャンセル（削除）します。
     * 他人の予約を勝手に削除できないよう、所有者のチェックを行います。
     *
     * @param reservationId 削除対象の予約ID
     * @param loginUserId   操作を実行しようとしているログインユーザーのID
     */
    @Transactional
    public void delete(Long reservationId, Long loginUserId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("指定された予約が見つかりません。"));

        // セキュリティチェック：予約の所有者とログインユーザーが一致するか
        if (!reservation.getUser().getId().equals(loginUserId)) {
            throw new IllegalStateException("他のユーザーの予約はキャンセルできません。");
        }

        reservationRepository.delete(reservation);
    }
}