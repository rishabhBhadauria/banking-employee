package com.banking.employee_management_service.service;

public interface OtherConcepts {
    default void displayMessage(){
        System.out.println("I am Interface!");
    }
    void printMessage();
}
