package model;

import java.time.LocalDate;

public class User
{
    private int id;
    private String name;
    private String email;
    private LocalDate registrationDate;

    public User(String name, String email)
    {
        this.name = name;
        this.email = email;
    }

    public User(int id, String name, String email, LocalDate registrationDate)
    {
        this.id = id;
        this.name = name;
        this.email = email;
        this.registrationDate = registrationDate;
    }

    public int getId()
    {
        return this.id;
    }

    public String getName()
    {
        return this.name;
    }

    public String getEmail()
    {
        return this.email;
    }

    public LocalDate getRegistrationDate()
    {
        return this.registrationDate;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    @Override
    public String toString()
    {
        return "User #" + this.id + " | " + this.name + " | " + this.email + " | Registered: " + this.registrationDate;
    }
}