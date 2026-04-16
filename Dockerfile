# 基础镜像：使用Windows Server Core + OpenJDK 8
FROM openjdk:8-jdk-windowsservercore

# 设置工作目录
WORKDIR /app

# 设置时区
ENV TZ=Asia/Shanghai

# 复制Maven配置文件
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY mvnw.cmd .

# 下载依赖（利用Docker缓存）
RUN cmd /c "mvnw.cmd dependency:go-offline -B"

# 复制源代码
COPY src ./src

# 构建应用
RUN cmd /c "mvnw.cmd package -DskipTests"

# 复制jar文件
RUN cmd /c "copy target\\*.jar app.jar"

# 暴露端口
EXPOSE 8080

# 健康检查（使用PowerShell）
HEALTHCHECK --interval=30s --timeout=3s \
  CMD powershell -Command "try { Invoke-WebRequest -Uri 'http://localhost:8080/login' -UseBasicParsing | Out-Null; exit 0 } catch { exit 1 }"

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]
