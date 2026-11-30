package com.miniautocare.jobcard;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class JobCardService {

    private final JobCardRepository jobCardRepository;

    public JobCardService(JobCardRepository jobCardRepository) {
        this.jobCardRepository = jobCardRepository;
    }

    public List<JobCard> getAllJobCards() {
        return jobCardRepository.findAll();
    }

    @Transactional
    public JobCard createJobCard(JobCardRequest request) {
        JobCard jobCard = new JobCard();
        jobCard.setCustomerId(request.customerId());
        jobCard.setVehicleRegNo(request.vehicleRegNo());
        jobCard.setVehicleMake(request.vehicleMake());
        jobCard.setVehicleModel(request.vehicleModel());
        jobCard.setNotes(request.notes());
        jobCard.setStatus(JobStatus.PENDING);
        
        return jobCardRepository.save(jobCard);
    }
}

// A simple DTO record to handle the incoming JSON payload from React
record JobCardRequest(
    Long customerId, 
    String vehicleRegNo, 
    String vehicleMake, 
    String vehicleModel, 
    String notes
) {}