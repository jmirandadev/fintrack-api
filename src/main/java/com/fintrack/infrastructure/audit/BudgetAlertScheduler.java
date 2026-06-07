package com.fintrack.infrastructure.audit;

import com.fintrack.application.service.BudgetService;
import com.fintrack.domain.repository.UserRepository;
import com.fintrack.infrastructure.persistence.repository.JpaUserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BudgetAlertScheduler {

    private final BudgetService budgetService;
    private final JpaUserRepository jpaUserRepository;

    public BudgetAlertScheduler(BudgetService budgetService,
                                 JpaUserRepository jpaUserRepository) {
        this.budgetService = budgetService;
        this.jpaUserRepository = jpaUserRepository;
    }

    // Se ejecuta cada hora
    @Scheduled(fixedRate = 3600000)
    public void checkBudgetAlerts() {
        // Verifica presupuestos de todos los usuarios activos
        jpaUserRepository.findAll().forEach(user -> {
            if (user.getStatus().name().equals("ACTIVE")) {
                budgetService.checkAndSendAlerts(user.getId());
            }
        });
    }
}