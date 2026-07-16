package com.example.roombooking.controller;

import com.example.roombooking.entity.Reservation;
import com.example.roombooking.entity.Room;
import com.example.roombooking.entity.User;
import com.example.roombooking.exception.DoubleBookingException;
import com.example.roombooking.repository.RoomRepository;
import com.example.roombooking.repository.UserRepository;
import com.example.roombooking.service.ReservationService;
import com.example.roombooking.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/reservations")
@Validated
@RequiredArgsConstructor // Lombok: finalフィールドのコンストラクタを自動生成（DIがすっきりします）
public class ReservationController {

    private final ReservationService reservationService;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    /**
     * 予約一覧画面 (GET /reservations)
     */
    @GetMapping
    public String list(HttpSession session, Model model) {
        Long loginUserId = SessionUtil.getLoginUserId(session);
        if (loginUserId == null) {
            return "redirect:/login";
        }

        List<Reservation> reservations = reservationService.findAllByUserId(loginUserId);
        model.addAttribute("reservations", reservations);
        return "reservations/list";
    }

    /**
     * 新規予約登録画面 (GET /reservations/new)
     */
    @GetMapping("/new")
    public String form(HttpSession session, Model model) {
        Long loginUserId = SessionUtil.getLoginUserId(session);
        if (loginUserId == null) {
            return "redirect:/login";
        }
        // 1. DBからすべての会議室（Room）の一覧を取得する
        List<Room> rooms = roomRepository.findAll();

        // 2. HTML側が "${rooms}" で受け取れるように Model に登録する
        model.addAttribute("rooms", rooms);

        model.addAttribute("reservation", new ReservationForm());
        return "reservations/form";
    }


    /**
     * 予約保存処理 (POST /reservations)
     */
    @PostMapping
    public String create(@ModelAttribute("reservation") ReservationForm form, RedirectAttributes redirectAttributes, HttpSession session, Model model) {
        Long loginUserId = SessionUtil.getLoginUserId(session);
        if (loginUserId == null) {
            return "redirect:/login";
        }

// =========================================================
        // 追加：過去日時チェック
        // =========================================================
        if (form.getStartTime() != null && form.getStartTime().isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("errorMessage", "過去の日時は予約できません。");
            return "redirect:/reservations/new";
        }

        // [相関バリデーション] 開始日時と終了日時の前後関係をチェック
        if (form.getStartTime() != null && form.getEndTime() != null) {
            if (form.getEndTime().isBefore(form.getStartTime()) || form.getEndTime().isEqual(form.getStartTime())) {
                redirectAttributes.addFlashAttribute("errorMessage", "終了日時は開始日時より後の時間を指定してください。");
                return "redirect:/reservations/new";
            }
        }

        try {
            Reservation reservation = new Reservation();

            User user = userRepository.findById(loginUserId)
                    .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません。"));
            reservation.setUser(user);

            Room room = roomRepository.findById(form.getRoomId())
                    .orElseThrow(() -> new IllegalArgumentException("部屋が見つかりません。"));
            reservation.setRoom(room);

            reservation.setStartTime(form.getStartTime());
            reservation.setEndTime(form.getEndTime());
            reservation.setMemo(form.getMemo());

            reservationService.save(reservation);

            redirectAttributes.addFlashAttribute("successMessage", "予約を確定しました。");
            return "redirect:/reservations";

        } catch (DoubleBookingException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/reservations/new";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "予約処理中にエラーが発生しました。時間や部屋の指定に誤りがないかご確認ください。");
            return "redirect:/reservations/new";
        }
    }

    // =========================================================================
    // 画面からの入力を安全に受け取るためのインナークラス (DTO)
    // =========================================================================

    @Data // Lombok: getter, setter, toString 等をすべて自動生成
    public static class ReservationForm {
        private Long roomId;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String memo;
    }
}