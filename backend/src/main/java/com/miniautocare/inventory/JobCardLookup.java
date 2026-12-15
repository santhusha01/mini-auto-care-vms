package com.miniautocare.inventory;

/**
 * Cross-module lookup for validating whether a job card can accept part changes.
 */
public interface JobCardLookup {

    boolean isOpenOrInProgress(Long jobCardId);
}
