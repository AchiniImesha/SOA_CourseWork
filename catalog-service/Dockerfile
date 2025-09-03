FROM tomcat:9.0-jdk11

# Set working directory
WORKDIR /usr/local/tomcat

# Copy the WAR file to Tomcat webapps
COPY target/catalog-service.war webapps/

# Expose port 8080
EXPOSE 8080

# Start Tomcat
CMD ["catalina.sh", "run"] 