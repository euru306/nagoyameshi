package com.example.samuraitravel.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordResetForm {
    @NotBlank
    private String token;

    @NotBlank
    @Size(min = 6, message = "6文字以上にしてください")
    private String newPassword;

    // getter/setter
}
