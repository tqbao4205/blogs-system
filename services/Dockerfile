# Multi-stage Dockerfile dùng chung cho cả 5 Spring Boot services.
# Build từ thư mục gốc repository:
#   docker build -f services/Dockerfile --build-arg SERVICE_NAME=api-gateway -t blogs/api-gateway:local .

# ── Stage 1: Build JAR bằng Maven + JDK 21 ──
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

# Bước 1: Nhận tên service cần build qua build-arg và kiểm tra bắt buộc phải truyền vào
ARG SERVICE_NAME
RUN test -n "$SERVICE_NAME" || (echo "SERVICE_NAME build-arg is required" && exit 1)

# Bước 2: Copy toàn bộ file pom.xml trước để Docker tận dụng layer cache khi tải dependency
COPY pom.xml .
COPY libs/common-redis/pom.xml libs/common-redis/pom.xml
COPY libs/common-storage/pom.xml libs/common-storage/pom.xml
COPY libs/common-outbox/pom.xml libs/common-outbox/pom.xml
COPY libs/common-security/pom.xml libs/common-security/pom.xml
COPY libs/common-web/pom.xml libs/common-web/pom.xml
COPY services/api-gateway/pom.xml services/api-gateway/pom.xml
COPY services/identity-service/pom.xml services/identity-service/pom.xml
COPY services/notification-service/pom.xml services/notification-service/pom.xml
COPY services/blog-service/pom.xml services/blog-service/pom.xml
COPY services/engagement-service/pom.xml services/engagement-service/pom.xml

# Bước 3: Copy source code của các thư viện dùng chung (libs) và các service
COPY libs libs
COPY services services

# Bước 4: Build đúng service được yêu cầu cùng các module libs phụ thuộc (-am), bỏ qua unit test
# Sau đó copy file JAR kết quả ra đường dẫn cố định /workspace/app.jar
RUN mvn -pl "services/${SERVICE_NAME}" -am package -DskipTests \
    && cp "services/${SERVICE_NAME}/target/"*.jar /workspace/app.jar

# ── Stage 2: Runtime image gọn nhẹ chỉ chứa JRE 21 ──
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Bước 5: Tạo user non-root (appuser) để tăng bảo mật khi chạy container trên Kubernetes
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Bước 6: Copy duy nhất file JAR từ stage build sang runtime image và gán quyền sở hữu cho appuser
COPY --from=build --chown=appuser:appgroup /workspace/app.jar /app/app.jar

# Bước 7: Chuyển sang user non-root và khởi chạy ứng dụng Spring Boot
USER appuser
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
