# ---------------------------------------------------------------
# Imagem da Academia API, montada em duas etapas (multi-stage):
#   1. "build": compila o projeto com o JDK e o Maven Wrapper
#   2. final: só o JRE e o .jar, sem código-fonte nem ferramentas
# Resultado: imagem menor e com menos superfície de ataque.
# ---------------------------------------------------------------

# Etapa 1: compilação
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# Copia primeiro só o que define as dependências. Enquanto o pom.xml
# não mudar, o Docker reaproveita esta camada e não baixa tudo de novo.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

# Depois copia o código e gera o .jar (os testes já rodam no CI)
COPY src src
RUN ./mvnw -B package -DskipTests

# Etapa 2: execução
FROM eclipse-temurin:17-jre
WORKDIR /app

# Roda com um usuário comum, e não como root
RUN groupadd --system academia && useradd --system --gid academia academia
USER academia

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
