package com.kuko.Taekwondo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "competidores")
public class Competidor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 30)
    private String cinturon;

    @Column(name = "categoria_peso", length = 30)
    private String categoriaPeso;

    // Aquí viene la magia de las relaciones SQL en Java
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tutor")
    private Usuario tutor;

    // Constructores vacíos exigidos por JPA
    public Competidor() {}

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCinturon() { return cinturon; }
    public void setCinturon(String cinturon) { this.cinturon = cinturon; }

    public String getCategoriaPeso() { return categoriaPeso; }
    public void setCategoriaPeso(String categoriaPeso) { this.categoriaPeso = categoriaPeso; }

    public Usuario getTutor() { return tutor; }
    public void setTutor(Usuario tutor) { this.tutor = tutor; }
}