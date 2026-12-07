package com.example.msaccountreservation.repository;

import com.example.msaccountreservation.entity.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountStatusRepository extends JpaRepository<AccountStatus, Integer> {
}
