-- Esquema inicial WinBin (alineado con las entidades JPA)

CREATE TABLE cursos (
    id_curso INT NOT NULL AUTO_INCREMENT,
    nombre_curso VARCHAR(255) NULL,
    puntos_totales INT NULL,
    PRIMARY KEY (id_curso)
);

CREATE TABLE materiales (
    id_material INT NOT NULL AUTO_INCREMENT,
    nombre_material VARCHAR(255) NULL,
    PRIMARY KEY (id_material)
);

CREATE TABLE periodoRanking (
    id_periodo VARCHAR(30) NOT NULL,
    nombre_periodo VARCHAR(255) NULL,
    fecha_inicio DATE NULL,
    fecha_fin DATE NULL,
    activo BIT(1) NULL,
    PRIMARY KEY (id_periodo)
);

CREATE TABLE usuarios (
    documento VARCHAR(255) NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    rol VARCHAR(255) NOT NULL,
    id_curso INT NOT NULL,
    contrasenna VARCHAR(255) NOT NULL,
    puntos INT NOT NULL,
    activo BIT(1) NOT NULL,
    avatar_url VARCHAR(255) NULL,
    PRIMARY KEY (documento),
    CONSTRAINT fk_usuarios_curso
        FOREIGN KEY (id_curso) REFERENCES cursos (id_curso)
);

CREATE TABLE categoriaPuntaje (
    id_categoria INT NOT NULL AUTO_INCREMENT,
    tamanno VARCHAR(255) NULL,
    puntos INT NULL,
    id_material INT NULL,
    PRIMARY KEY (id_categoria),
    CONSTRAINT fk_categoria_material
        FOREIGN KEY (id_material) REFERENCES materiales (id_material)
);

CREATE TABLE detalleSession (
    id_session VARCHAR(36) NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    documento VARCHAR(255) NOT NULL,
    id_categoria INT NULL,
    id_periodo VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_session),
    CONSTRAINT fk_session_usuario
        FOREIGN KEY (documento) REFERENCES usuarios (documento),
    CONSTRAINT fk_session_categoria
        FOREIGN KEY (id_categoria) REFERENCES categoriaPuntaje (id_categoria),
    CONSTRAINT fk_session_periodo
        FOREIGN KEY (id_periodo) REFERENCES periodoRanking (id_periodo)
);

CREATE TABLE registroIA (
    id_ia INT NOT NULL AUTO_INCREMENT,
    confianza DOUBLE NULL,
    utl_imagen VARCHAR(255) NULL,
    id_session VARCHAR(36) NOT NULL,
    id_material INT NOT NULL,
    id_categoria INT NOT NULL,
    PRIMARY KEY (id_ia),
    CONSTRAINT fk_registro_session
        FOREIGN KEY (id_session) REFERENCES detalleSession (id_session),
    CONSTRAINT fk_registro_material
        FOREIGN KEY (id_material) REFERENCES materiales (id_material),
    CONSTRAINT fk_registro_categoria
        FOREIGN KEY (id_categoria) REFERENCES categoriaPuntaje (id_categoria)
);

CREATE TABLE historialGanadores (
    id_historial INT NOT NULL AUTO_INCREMENT,
    puesto INT NULL,
    tipo_premio VARCHAR(255) NULL,
    puntosLogrados INT NULL,
    fecha DATE NULL,
    premio_dado VARCHAR(255) NULL,
    documento VARCHAR(255) NULL,
    id_curso INT NULL,
    id_periodo VARCHAR(30) NULL,
    PRIMARY KEY (id_historial),
    CONSTRAINT fk_historial_usuario
        FOREIGN KEY (documento) REFERENCES usuarios (documento),
    CONSTRAINT fk_historial_curso
        FOREIGN KEY (id_curso) REFERENCES cursos (id_curso),
    CONSTRAINT fk_historial_periodo
        FOREIGN KEY (id_periodo) REFERENCES periodoRanking (id_periodo)
);

CREATE TABLE auditoria (
    id_auditoria BIGINT NOT NULL AUTO_INCREMENT,
    accion VARCHAR(50) NOT NULL,
    tabla_afectada VARCHAR(100) NOT NULL,
    valor_anterior TEXT NULL,
    valor_actual TEXT NULL,
    fecha DATETIME(6) NOT NULL,
    documento VARCHAR(255) NULL,
    PRIMARY KEY (id_auditoria),
    CONSTRAINT fk_auditoria_usuario
        FOREIGN KEY (documento) REFERENCES usuarios (documento)
);
