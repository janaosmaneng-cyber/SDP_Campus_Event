/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.campusevent;

/**
 *
 * @author lenovo
 */
public interface EventState {
    RegistrationResult register(Participant p);
    RegistrationResult cancel(Participant p);
}