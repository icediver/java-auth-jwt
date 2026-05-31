package ru.coffeecoder.auth.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Set;
/*
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private String login;
    private String password;
    private String firstName;
    private String lastName;
    private Set<UserRole> roles;
}*/

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id", nullable = false)
    private int id;

    @Column(name = "login", nullable = false, length = 20)
    private String login;

    @Column(name = "first_name", nullable = false, length = 20)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 20)
    private String lastName;

    @Column(name = "email", unique = true, nullable = false, length = 30)
    private String email;

    @Column(name = "password", nullable = false, length = 60)
    private String password;

    @Column(name = "role", nullable = false)
    private UserRole role;






    public boolean isSimpleUser() {
        return this.role == UserRole.USER;
    }

    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }

    public  boolean isSuperAdmin() {
        return this.role == UserRole.SUPER_ADMIN;
    }

}
