package com.shahana.railway.model;

import com.shahana.railway.enums.Gender;
import com.shahana.railway.enums.UserRole;

import java.util.Objects;

public class Passenger {

    private String passengerId;
    private String name;
    private int age;
    private Gender gender;
    private String phone;
    private String email;
    private String password;
    private UserRole role;

    public Passenger() {
        this.role = UserRole.PASSENGER;
    }

    public Passenger(
            String passengerId,
            String name,
            int age,
            Gender gender,
            String phone,
            String email,
            String password) {
        this.passengerId = passengerId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.role = UserRole.PASSENGER;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(String passengerId) {
        this.passengerId = passengerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role != null ? role : UserRole.PASSENGER;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Passenger)) {
            return false;
        }
        Passenger other = (Passenger) obj;
        return Objects.equals(passengerId, other.passengerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passengerId);
    }

    @Override
    public String toString() {
        return "Passenger{"
                + "passengerId='" + passengerId + '\''
                + ", name='" + name + '\''
                + ", age=" + age
                + ", gender=" + gender
                + ", phone='" + phone + '\''
                + ", email='" + email + '\''
                + ", role=" + role
                + '}';
    }
}
