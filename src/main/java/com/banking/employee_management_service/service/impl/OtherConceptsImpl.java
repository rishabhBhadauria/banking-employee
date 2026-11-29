package com.banking.employee_management_service.service.impl;

import com.banking.employee_management_service.service.OtherConcepts;

public class OtherConceptsImpl extends AbstractClass implements OtherConcepts {

    @Override
    public void displayMessage() {
        //OtherConcepts.super.displayMessage();
        System.out.println("I am Abstract or Interface ?");
    }

    @Override
    public void printMessage() {
        System.out.println("I am override of Interface");
    }
}
