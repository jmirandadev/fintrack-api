package com.fintrack.application.service;

import com.fintrack.application.dto.request.SavingGoalRequest;
import com.fintrack.application.dto.response.SavingGoalResponse;
import com.fintrack.domain.exception.ResourceNotFoundException;
import com.fintrack.domain.model.SavingGoal;
import com.fintrack.domain.repository.SavingGoalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SavingGoalService {

    private final SavingGoalRepository savingGoalRepository;

    public SavingGoalService(SavingGoalRepository savingGoalRepository) {
        this.savingGoalRepository = savingGoalRepository;
    }

    public SavingGoalResponse create(UUID userId, SavingGoalRequest request) {
        SavingGoal goal = new SavingGoal();
        goal.setUserId(userId);
        goal.setName(request.getName());
        goal.setTargetAmount(request.getTargetAmount());
        goal.setCurrentAmount(request.getCurrentAmount());
        goal.setCurrency(request.getCurrency());
        goal.setTargetDate(request.getTargetDate());
        goal.setStatus(SavingGoal.GoalStatus.IN_PROGRESS);
        goal.setCreatedAt(LocalDateTime.now());
        goal.setUpdatedAt(LocalDateTime.now());

        return toResponse(savingGoalRepository.save(goal));
    }

    public List<SavingGoalResponse> findAll(UUID userId) {
        return savingGoalRepository.findByUserId(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public SavingGoalResponse findById(UUID userId, UUID goalId) {
        return toResponse(savingGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Meta de ahorro", goalId)));
    }

    public SavingGoalResponse update(UUID userId, UUID goalId, SavingGoalRequest request) {
        SavingGoal goal = savingGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Meta de ahorro", goalId));

        goal.setName(request.getName());
        goal.setTargetAmount(request.getTargetAmount());
        goal.setCurrentAmount(request.getCurrentAmount());
        goal.setCurrency(request.getCurrency());
        goal.setTargetDate(request.getTargetDate());
        goal.setUpdatedAt(LocalDateTime.now());

        // Actualiza el estado automáticamente
        if (goal.isCompleted()) {
            goal.setStatus(SavingGoal.GoalStatus.COMPLETED);
        }

        return toResponse(savingGoalRepository.save(goal));
    }

    public void delete(UUID userId, UUID goalId) {
        savingGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Meta de ahorro", goalId));
        savingGoalRepository.deleteByIdAndUserId(goalId, userId);
    }

    private SavingGoalResponse toResponse(SavingGoal goal) {
        SavingGoalResponse response = new SavingGoalResponse();
        response.setId(goal.getId());
        response.setName(goal.getName());
        response.setTargetAmount(goal.getTargetAmount());
        response.setCurrentAmount(goal.getCurrentAmount());
        response.setRemainingAmount(goal.getRemainingAmount());
        response.setProgressPercentage(goal.getProgressPercentage());
        response.setCurrency(goal.getCurrency());
        response.setTargetDate(goal.getTargetDate());
        response.setStatus(goal.getStatus().name());
        response.setCreatedAt(goal.getCreatedAt());
        return response;
    }
}