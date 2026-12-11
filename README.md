# FoodShare
Spring Boot 3 (Java 17, Maven) + H2 + plain HTML/CSS/JS.

Run: `mvn spring-boot:run`  then open http://localhost:8080

Demo logins: restaurant@demo.com / demo123, ngo@demo.com / demo123, admin@foodshare.com / admin123

Flow: Restaurant posts -> NGO requests -> Restaurant accepts -> NGO marks picked up -> NGO marks delivered.
Pages: index, login (+register), restaurant, ngo, history, track?id=, admin. DB console: /h2-console
