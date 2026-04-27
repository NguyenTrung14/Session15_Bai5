package com.example.session15_bai5.controller;

import com.example.session15_bai5.exception.VoucherException;
import com.example.session15_bai5.service.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
public class VoucherController {

    private final VoucherService voucherService;

    @PostMapping("/apply-voucher")
    public String applyVoucher(
            @RequestParam String voucherCode,
            Model model
    ) {
        Long userId = 1L;

        try {
            voucherService.applyVoucher(userId, voucherCode);
            model.addAttribute("successMessage", "Áp dụng mã giảm giá thành công");

        } catch (VoucherException e) {
            model.addAttribute("errorMessage", e.getMessage());

        } catch (CannotAcquireLockException e) {
            model.addAttribute("errorMessage", "Hệ thống đang bận, vui lòng thử lại sau");

        } catch (Exception e) {
            model.addAttribute("errorMessage", "Không thể áp dụng mã giảm giá");
        }

        return "cart";
    }
}