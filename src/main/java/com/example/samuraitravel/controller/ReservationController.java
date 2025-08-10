package com.example.samuraitravel.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.entity.Reservation;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.form.ReservationInputForm;
import com.example.samuraitravel.repository.HouseRepository;
import com.example.samuraitravel.repository.ReservationRepository;
import com.example.samuraitravel.security.UserDetailsImpl;
import com.example.samuraitravel.service.ReservationService;
import com.example.samuraitravel.service.StripeService;


@Controller
public class ReservationController {
    private final ReservationRepository reservationRepository;   
    private final HouseRepository houseRepository;
    private final ReservationService reservationService; 
    private final StripeService stripeService;
    
    
    
    private DayOfWeek convertToDayOfWeek(String jpDay) {
        switch (jpDay) {
            case "月曜日": return DayOfWeek.MONDAY;
            case "火曜日": return DayOfWeek.TUESDAY;
            case "水曜日": return DayOfWeek.WEDNESDAY;
            case "木曜日": return DayOfWeek.THURSDAY;
            case "金曜日": return DayOfWeek.FRIDAY;
            case "土曜日": return DayOfWeek.SATURDAY;
            case "日曜日": return DayOfWeek.SUNDAY;
            default: throw new IllegalArgumentException("不正な曜日: " + jpDay);
        }
    }
    
    
    
    
      
    public ReservationController(ReservationRepository reservationRepository, HouseRepository houseRepository, ReservationService reservationService, StripeService stripeService) {
        this.reservationRepository = reservationRepository; 
        this.houseRepository = houseRepository;
        this.reservationService = reservationService;
        this.stripeService = stripeService;
    }    

    @GetMapping("/reservations")
    public String index(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl, @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable, Model model) {
        User user = userDetailsImpl.getUser();
        Page<Reservation> reservationPage = reservationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        
        model.addAttribute("reservationPage", reservationPage);         
        
        return "reservations/index";
    }
    
    @PostMapping("/houses/{id}/reservations/input")
    public String postInput(@PathVariable(name = "id") Integer id,
                            @ModelAttribute @Validated ReservationInputForm reservationInputForm,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {

        House house = houseRepository.getReferenceById(id);
        model.addAttribute("house", house);

        LocalDate checkinDate = reservationInputForm.getCheckinDate();
        LocalTime checkinTime = reservationInputForm.getCheckinTime(); // フォームに時間がある場合

        // 定休日チェック
        String regularHoliday = house.getRegularHoliday(); // 例："火曜日"
        DayOfWeek holiday = convertToDayOfWeek(regularHoliday); // 火曜日 → DayOfWeek.TUESDAY など
        if (checkinDate != null && checkinDate.getDayOfWeek().equals(holiday)) {
            FieldError error = new FieldError(bindingResult.getObjectName(), "checkinDate", "定休日のため予約できません。");
            bindingResult.addError(error);
        }

        // 営業時間チェック（例："11:00〜20:00"）
        if (checkinTime != null && house.getBusinessHours() != null) {
            String[] times = house.getBusinessHours().split("〜");
            if (times.length == 2) {
                LocalTime open = LocalTime.parse(times[0]);
                LocalTime close = LocalTime.parse(times[1]);

                if (checkinTime.isBefore(open) || checkinTime.isAfter(close)) {
                    FieldError error = new FieldError(bindingResult.getObjectName(), "checkinTime", "営業時間外のため予約できません。");
                    bindingResult.addError(error);
                }
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "予約内容に不備があります。");
            return "houses/show";
        }

        redirectAttributes.addFlashAttribute("reservationInputForm", reservationInputForm);
        return "redirect:/houses/" + id + "/reservations/confirm";
    }


    @GetMapping("/houses/{id}/reservations/confirm")
    public String confirm(@PathVariable(name = "id") Integer id,
                          @ModelAttribute ReservationInputForm reservationInputForm,
                          @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                          HttpServletRequest httpServletRequest,
                          Model model) 
    {        
        House house = houseRepository.getReferenceById(id);
        User user = userDetailsImpl.getUser(); 
                
        LocalDateTime reservationDateTime = reservationInputForm.getReservationDateTime();
        LocalDate reservationDate = reservationDateTime.toLocalDate();
        LocalTime reservationTime = reservationDateTime.toLocalTime();
 
//        // 価格を計算する
//        Integer price = house.getPrice();        
//        Integer amount = reservationService.calculateAmount(checkinDate, checkoutDate, price);
//        
//        ReservationRegisterForm reservationRegisterForm = new ReservationRegisterForm(house.getId(), user.getId(), checkinDate.toString(), checkoutDate.toString(), reservationInputForm.getNumberOfPeople(), amount);
//        
//        String sessionId = stripeService.createStripeSession(house.getName(), reservationRegisterForm, httpServletRequest);
//        
       model.addAttribute("house", house);  
//        model.addAttribute("reservationRegisterForm", reservationRegisterForm);       
//        model.addAttribute("sessionId", sessionId);
        
        return "reservations/confirm";
    }
    
    /*
    @PostMapping("/houses/{id}/reservations/create")
    public String create(@ModelAttribute ReservationRegisterForm reservationRegisterForm) {                
        reservationService.create(reservationRegisterForm);        
        
        return "redirect:/reservations?reserved";
    }
    */
    
    
    
}