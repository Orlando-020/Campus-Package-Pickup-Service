# 后端镜像：多阶段构建
# 阶段 1：使用 Maven + Temurin 21 编译打包
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -ntp -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -ntp -DskipTests clean package

# 阶段 2：只保留 JRE 和可执行 JAR，减小镜像体积
FROM eclipse-temurin:21-jre AS runtime

WORKDIR /app
ENV TZ=Asia/Shanghai

COPY --from=build /workspace/target/campus-runner-*.jar /app/app.jar
# 预置 .keep 文件，首次挂载空数据卷时触发目录内容与属主复制，保证 UID 1000 可写
RUN mkdir -p /app/upload && touch /app/upload/.keep && chown -R 1000:1000 /app

# 使用非 root 用户运行；/app/upload 由 Compose 挂载为持久化卷
USER 1000:1000

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
