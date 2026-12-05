# Tomcat 9 / JDK 17 from AWS ECR Public (multi-arch: linux/amd64, linux/arm64).
FROM public.ecr.aws/docker/library/tomcat:9-jdk17-corretto

# The app loads ./living-config.yml and ./logback.groovy relative to the
# working directory. Point those paths at the read-only EFS mount instead of
# copying anything at start-up. The base image's standard CMD does the rest.
RUN ln -s /efs/app /usr/local/tomcat/app-config \
 && ln -s /efs/app/apni/logback.groovy /usr/local/tomcat/logback.groovy

# The war name determines the context path: /living-collection
COPY nsl#services.war /usr/local/tomcat/webapps/

# /efs/app/living/living-config.yml
ENV JAVA_OPTS="-Djava.awt.headless=true -Dlogging.config=app-config/${APP_NAME}/logback.groovy --add-opens java.base/sun.nio.fs=ALL-UNNAMED"

EXPOSE 8080
