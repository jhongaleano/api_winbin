package tareas.demo.models;

import jakarta.persistence.*;
import java.util.*;
import lombok.Data;
import tareas.demo.config.AuditoriaListener;

@Entity
@EntityListeners(AuditoriaListener.class)
@Data
@Table(name = "materiales")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_material;

    @Column(name = "nombre_material")
    private String nombreMaterial;


}
