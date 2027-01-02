# Goldrunner Logistics

Website and quote system for a San Diego box truck freight company.

**Live site:** https://goldrunner-logistics.onrender.com

- **Customers** load pallets onto a picture of the truck, fill in the trip, and send a quote request.
- **The owner** logs in at `/admin` to see requests, keep notes, and book jobs. The truck can't be
  double-booked: the code checks, and a unique index in the database backs it up.

**Built with** Java, Spring Boot, PostgreSQL, React, and TypeScript.

## Run it on your computer

1. Start PostgreSQL and create a database called `boxtruck`. If your database username isn't the one in
   `application.properties`, set `SPRING_DATASOURCE_USERNAME`.
2. Create `secrets.properties` next to `pom.xml` with `spring.security.user.password=your-password`.
3. Start the backend: `sh mvnw spring-boot:run`
4. In another terminal, start the website: `cd frontend`, `npm install`, `npm run dev`
5. Open http://localhost:5173

Run the tests with `sh mvnw test`.

## Settings for hosting

The `Dockerfile` builds the website and backend into one app. Set these on the host:

| Setting | What it is |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://host:5432/database` |
| `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | Database login |
| `SPRING_SECURITY_USER_PASSWORD` | Admin password. Use a long one. |
| `RESEND_API_KEY`, `EMAIL_FROM` | Optional. Turns on email through resend.com. |
| `EMAIL_OWNER` | Optional. Where new request alerts go. |
