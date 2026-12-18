package com.springcorex.clinic.web;

public class NotFoundException extends RuntimeException{

    public NotFoundException(String message){
        super(message);
    }
}
