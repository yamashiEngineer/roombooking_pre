package com.example.roombooking.repository;

import com.example.roombooking.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * ログインユーザーの予約一覧を取得します。
     * （UXを考慮し、予約の開始日時が「新しい順（降順）」になるように OrderBy を追加しています）
     * * @param userId ユーザーID
     * @return 該当ユーザーの予約リスト
     */
    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    /**
     * 【超重要】ダブルブッキング（時間の重複）を判定します。
     * * 既存の予約と新しい予約が「重なっている」条件：
     * 1. 既存予約の開始日時 が 新規予約の終了日時 より「前 (LessThan)」である
     * 2. 既存予約の終了日時 が 新規予約の開始日時 より「後 (GreaterThan)」である
     * ※この2つを同時に満たす場合、時間は重複しています（10:00-11:00 と 11:00-12:00 のような連続した予約は重複とみなしません）。
     *
     * @param roomId 部屋ID
     * @param newEndTime 新規リクエストの終了日時
     * @param newStartTime 新規リクエストの開始日時
     * @return 1件でも重複があれば true、なければ false
     */
    boolean existsByRoomIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long roomId,
            LocalDateTime newEndTime,
            LocalDateTime newStartTime
    );
}