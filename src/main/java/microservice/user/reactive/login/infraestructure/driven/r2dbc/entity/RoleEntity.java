package microservice.user.reactive.login.infraestructure.driven.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "role", schema = "security")
public class RoleEntity {
    @Id
    private Long id;
    private String name;
}