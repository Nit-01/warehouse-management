lsof -iTCP:8080 -sTCP:LISTEN

kill <PID>

kill -9 <PID>(if not)


lsof -iTCP:8080 -sTCP:LISTEN || echo "✅ Port 8080 free"

mvn -q clean compile

mvn spring-boot:run


cd ~/Desktop/warehouse-management
mvn -q clean package

http://localhost:8080/pages/index.html
