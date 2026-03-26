FROM adoptopenjdk/openjdk17:alpine-jre

VOLUME /tmp

EXPOSE 8085

ADD src/main/resources/static/users src/main/resources/static/users

ADD src/main/resources/application.properties src/main/resources/application.properties

CMD ["java", "-jar" ,"cloud-app-by.jar"]
