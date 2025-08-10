package com.example.samuraitravel.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.samuraitravel.service.UserService;

@Controller
@RequestMapping("/reset")
public class PasswordResetController {

    @Autowired
    private UserService userService;

    @GetMapping("/form")
    public String showResetForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "reset_form";
    }

    
    @PostMapping("/request")
    public String processResetRequest(@RequestParam String email, RedirectAttributes redirectAttributes) {
        userService.sendResetToken(email);
        // フラッシュ属性にメッセージをセット
        redirectAttributes.addFlashAttribute("message", "リセットリンクを送信しました。メールをご確認ください。");
        // ログイン画面へリダイレクト
        return "redirect:/login";
    }

    @PostMapping("/password")
    public String resetPassword(@RequestParam String token, @RequestParam String newPassword, Model model) {
        boolean success = userService.resetPassword(token, newPassword);
        if (success) {
            model.addAttribute("message", "パスワードが変更されました");
            return "login";
        } else {
            model.addAttribute("error", "トークンが無効または期限切れです");
            return "reset_form";
        }
    }

}