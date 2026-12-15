package com.miniautocare.inventory;

import org.springframework.stereotype.Component;

// TODO replace with Dev 2
@Component
public class StubJobCardLookup implements JobCardLookup {

    @Override
    public boolean isOpenOrInProgress(Long jobCardId) {
        return jobCardId != null && jobCardId > 0;
    }
}
