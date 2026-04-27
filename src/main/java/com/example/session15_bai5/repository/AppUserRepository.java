package com.example.session15_bai5.repository;

import com.example.session15_bai5.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
}