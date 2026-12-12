package com.itxinfei.finance.api.reconciliation;

import lombok.Data;

@Data
public class DiffHandleRequest {
    private String handler;
    private String handleNote;
}
