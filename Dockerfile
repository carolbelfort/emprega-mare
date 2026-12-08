# Receita para a hospedagem (Render) montar e rodar o Emprega Maré.
# Sao 2 etapas: 1) compilar o projeto; 2) rodar so o resultado (imagem menor e mais segura).

# ===== Etapa 1: compilar (gera o arquivo .jar) =====
FROM maven:3.9-eclipse-temurin-21 AS compilacao
WORKDIR /app
COPY pom.xml .
COPY src ./src
# -DskipTests: os testes precisam de um banco local, que nao existe na hospedagem
RUN mvn -q -B -DskipTests package

# ===== Etapa 2: rodar =====
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=compilacao /app/target/emprega-mare-0.0.1-SNAPSHOT.jar app.jar

# Roda com um usuario comum (sem poderes de administrador): mais seguro
RUN useradd --system --no-create-home emprega
USER emprega

EXPOSE 8080
# Ajustes de memoria para o plano gratuito (512 MB)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-XX:+UseSerialGC", "-Xss512k", "-jar", "app.jar"]