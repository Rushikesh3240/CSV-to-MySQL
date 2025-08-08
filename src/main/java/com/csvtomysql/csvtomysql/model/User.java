package com.csvtomysql.csvtomysql.model;

public class User {

    private String id;
    
    private String firstName;
    private String lastName;
    private String webSite;
    
    public User() {
    }

    public User(String id, String firstName, String lastName, String webSite) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.webSite = webSite;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getWebSite() {
        return webSite;
    }

    public void setWebSite(String webSite) {
        this.webSite = webSite;
    }
    
    
}