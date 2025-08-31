package com.example.Kubera.utils.transaction;

import com.example.Kubera.constants.OrderConstants;
import com.example.Kubera.constants.enums.OrderStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class ValidationUtils {


    private String getCurrentUser() {
        // Get current authenticated user
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }


    public boolean isValidOrderStatus(String status) {
        if (status == null) {
            return false;
        }
        try {
            OrderStatus.valueOf(status.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }




}
