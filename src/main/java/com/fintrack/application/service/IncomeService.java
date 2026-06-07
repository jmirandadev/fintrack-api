package com.fintrack.application.service;

import com.fintrack.application.dto.request.IncomeRequest;
import com.fintrack.application.dto.response.IncomeResponse;
import com.fintrack.domain.exception.ResourceNotFoundException;
import com.fintrack.domain.model.Income;
import com.fintrack.domain.repository.IncomeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;

    public IncomeService(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    public IncomeResponse create(UUID userId, IncomeRequest request) {
        Income income = new Income();
        income.setUserId(userId);
        income.setAmount(request.getAmount());
        income.setCurrency(request.getCurrency());
        income.setSourceType(Income.IncomeSource.valueOf(request.getSourceType()));
        income.setIncomeDate(request.getIncomeDate());
        income.setDescription(request.getDescription());
        income.setCreatedAt(LocalDateTime.now());
        income.setUpdatedAt(LocalDateTime.now());

        return toResponse(incomeRepository.save(income));
    }

    public List<IncomeResponse> findAll(UUID userId, LocalDate from, LocalDate to) {
        List<Income> incomes;
        if (from != null && to != null) {
            incomes = incomeRepository.findByUserIdAndDateBetween(userId, from, to);
        } else {
            incomes = incomeRepository.findByUserId(userId);
        }
        return incomes.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public IncomeResponse findById(UUID userId, UUID incomeId) {
        return toResponse(incomeRepository.findByIdAndUserId(incomeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ingreso", incomeId)));
    }

    public IncomeResponse update(UUID userId, UUID incomeId, IncomeRequest request) {
        Income income = incomeRepository.findByIdAndUserId(incomeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ingreso", incomeId));

        income.setAmount(request.getAmount());
        income.setCurrency(request.getCurrency());
        income.setSourceType(Income.IncomeSource.valueOf(request.getSourceType()));
        income.setIncomeDate(request.getIncomeDate());
        income.setDescription(request.getDescription());
        income.setUpdatedAt(LocalDateTime.now());

        return toResponse(incomeRepository.save(income));
    }

    public void delete(UUID userId, UUID incomeId) {
        incomeRepository.findByIdAndUserId(incomeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ingreso", incomeId));
        incomeRepository.deleteByIdAndUserId(incomeId, userId);
    }

    private IncomeResponse toResponse(Income income) {
        IncomeResponse response = new IncomeResponse();
        response.setId(income.getId());
        response.setAmount(income.getAmount());
        response.setCurrency(income.getCurrency());
        response.setSourceType(income.getSourceType().name());
        response.setIncomeDate(income.getIncomeDate());
        response.setDescription(income.getDescription());
        response.setCreatedAt(income.getCreatedAt());
        response.setUpdatedAt(income.getUpdatedAt());
        return response;
    }
}