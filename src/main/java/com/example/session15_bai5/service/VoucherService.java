package com.example.session15_bai5.service;

import com.example.session15_bai5.entity.AppUser;
import com.example.session15_bai5.entity.UserVoucher;
import com.example.session15_bai5.entity.Voucher;
import com.example.session15_bai5.exception.VoucherException;
import com.example.session15_bai5.repository.AppUserRepository;
import com.example.session15_bai5.repository.UserVoucherRepository;
import com.example.session15_bai5.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final AppUserRepository appUserRepository;
    private final UserVoucherRepository userVoucherRepository;

    @Transactional
    public void applyVoucher(Long userId, String voucherCode) {

        if (userId == null || userId <= 0) {
            throw new VoucherException("Người dùng không hợp lệ");
        }

        if (voucherCode == null || voucherCode.trim().isEmpty()) {
            throw new VoucherException("Mã voucher không được để trống");
        }

        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new VoucherException("Không tìm thấy người dùng"));

        Voucher voucher = voucherRepository.findByCodeForUpdate(voucherCode.trim())
                .orElseThrow(() -> new VoucherException("Mã giảm giá không tồn tại"));

        LocalDateTime now = LocalDateTime.now();

        if (!"ACTIVE".equalsIgnoreCase(voucher.getStatus())) {
            throw new VoucherException("Mã giảm giá đã bị vô hiệu hóa");
        }

        if (voucher.getStartTime() != null && now.isBefore(voucher.getStartTime())) {
            throw new VoucherException("Mã giảm giá chưa đến thời gian sử dụng");
        }

        if (voucher.getEndTime() != null && now.isAfter(voucher.getEndTime())) {
            throw new VoucherException("Mã giảm giá đã hết hạn");
        }

        if (voucher.getUsedQuantity() >= voucher.getTotalQuantity()) {
            throw new VoucherException("Mã giảm giá đã hết lượt sử dụng");
        }

        boolean alreadyUsed = userVoucherRepository.existsByUserIdAndVoucherId(
                user.getId(),
                voucher.getId()
        );

        if (alreadyUsed) {
            throw new VoucherException("Bạn đã sử dụng mã giảm giá này rồi");
        }

        try {
            voucher.setUsedQuantity(voucher.getUsedQuantity() + 1);
            voucherRepository.save(voucher);

            UserVoucher userVoucher = UserVoucher.builder()
                    .user(user)
                    .voucher(voucher)
                    .usedAt(now)
                    .build();

            userVoucherRepository.save(userVoucher);

        } catch (DataIntegrityViolationException e) {
            throw new VoucherException("Bạn đã sử dụng mã giảm giá này rồi");
        }
    }
}