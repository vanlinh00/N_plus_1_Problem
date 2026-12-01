import http from 'node:http';

const PORT = Number(process.env.PORT || 3000);
const SPRING_BOOT_ORIGIN = process.env.SPRING_BOOT_URL || 'http://127.0.0.1:8080';

const server = http.createServer(async (req, res) => {
  const url = req.url || '/';

  if (url.startsWith('/api/')) {
    try {
      const upstream = await fetch(`${SPRING_BOOT_ORIGIN}${url}`, {
        method: req.method,
        headers: {
          accept: req.headers.accept || 'application/json',
        },
      });
      const body = await upstream.text();
      res.writeHead(upstream.status, {
        'Content-Type': upstream.headers.get('content-type') || 'application/json',
      });
      res.end(body);
      return;
    } catch {
      res.writeHead(502, { 'Content-Type': 'application/json' });
      res.end(
        JSON.stringify({
          error: 'Spring Boot backend is not running on port 8080 inside this container.',
          hint: 'Run the Java Spring Boot project locally with: mvn spring-boot:run',
        })
      );
      return;
    }
  }

  res.writeHead(200, { 'Content-Type': 'application/json' });
  res.end(
    JSON.stringify(
      {
        service: 'hospital-backend',
        stack: 'Java 17 + Spring Boot 3.4 + Spring Data JPA + H2',
        frontend: false,
        endpoints: [
          'GET /api/doctors/n-plus-one',
          'GET /api/doctors/with-join-fetch',
        ],
        runLocally: 'mvn spring-boot:run',
      },
      null,
      2
    )
  );
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`Backend runner listening on http://0.0.0.0:${PORT}`);
});
