package com.banking.employee_management_service.event.producer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmployeeEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public EmployeeEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishCreated(Long employeeId, String email) {
        kafkaTemplate.send("employee.created", String.valueOf(employeeId), email)
                .whenComplete((result, ex)->{
                    if (ex != null){
                        log.error("Failed to publish employee.created for id {}", employeeId, ex);
                    }else {
                        log.info("Published to topic={} partition={} offset={}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
