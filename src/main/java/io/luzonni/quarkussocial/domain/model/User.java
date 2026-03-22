package io.luzonni.quarkussocial.domain.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name") //Usar apenas quando o nome na tabela for diferente do nome na variavel
    private String name;

    @Column
    private Integer age;

}
