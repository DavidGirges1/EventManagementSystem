package com.example.pl2finalproject;

public abstract class User implements Authenticatable{
    protected int userId;
    protected String username;
    protected String password;
    protected String email;

    public User(int userId, String username, String password, String email) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
    }
    @Override
    public boolean login(String inputUser, String inputPass) {
        return this.username.equals(inputUser) && this.password.equals(inputPass);
    }

    @Override
    public void logout() {
        System.out.println("User " + username + " logged out.");
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "[" + this.getClass().getSimpleName() + "] ID: " + userId + ", Name: " + username;
    }

}