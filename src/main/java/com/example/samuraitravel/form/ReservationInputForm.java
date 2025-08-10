package com.example.samuraitravel.form;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class ReservationInputForm {

    @NotNull(message = "予約日時を入力してください。")
    @Future(message = "未来の日付を選択してください。")
    private LocalDateTime reservationDateTime;

    @NotNull(message = "予約人数を入力してください。")
    @Min(value = 1, message = "予約人数は1人以上にしてください。")
    private Integer numberOfPeople;
    
    
    public LocalDate getCheckinDate() {
        return reservationDateTime != null ? reservationDateTime.toLocalDate() : null;
    }

    public LocalTime getCheckinTime() {
        return reservationDateTime != null ? reservationDateTime.toLocalTime() : null;
    }
}
