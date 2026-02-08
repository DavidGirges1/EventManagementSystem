package com.example.pl2finalproject;

public interface Authenticatable {
    boolean login(String inputUser, String inputPass);
    void logout();
}
