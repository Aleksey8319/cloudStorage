package ru.netology.cloudStorage.entity;

import lombok.*;
import ru.netology.cloudStorage.model.Role;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Set;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Column(length = 25, nullable = false, unique = true)
    private String login;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Set<Role> roles;

    @Transient
    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL)
    private List<CloudFileEntity> cloudFileEntityList;

}
