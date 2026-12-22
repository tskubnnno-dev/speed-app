import express from 'express';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import fs from 'node:fs';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const distDir = path.join(__dirname, 'dist');
const indexFile = path.join(distDir, 'index.html');

const app = express();
const port = Number.parseInt(process.env.PORT ?? '8080', 10) || 8080;

app.disable('x-powered-by');

// Basic security headers appropriate for a Cloud Run hosted SPA
app.use((_req, res, next) => {
  res.setHeader('X-Content-Type-Options', 'nosniff');
  res.setHeader('X-Frame-Options', 'SAMEORIGIN');
  res.setHeader('Referrer-Policy', 'strict-origin-when-cross-origin');
  res.setHeader(
    'Permissions-Policy',
    'geolocation=(self), camera=(self), microphone=(self), payment=()',
  );
  next();
});

// Cloud Run health check
app.get('/healthz', (_req, res) => {
  res.status(200).json({
    status: 'ok',
    service: 'speed-web-demo',
    demoMode: true,
    timestamp: new Date().toISOString(),
  });
});

// Public Firebase Web SDK config injected exclusively from runtime environment variables
app.get('/api/config', (_req, res) => {
  res.setHeader('Cache-Control', 'no-store');

  const apiKey = (process.env.FIREBASE_API_KEY ?? '').trim();
  const projectId = (process.env.FIREBASE_PROJECT_ID ?? '').trim();
  const authDomain = (process.env.FIREBASE_AUTH_DOMAIN ?? '').trim();
  const storageBucket = (process.env.FIREBASE_STORAGE_BUCKET ?? '').trim();
  const messagingSenderId = (process.env.FIREBASE_MESSAGING_SENDER_ID ?? '').trim();
  const appId = (process.env.FIREBASE_APP_ID ?? '').trim();
  const databaseId = (process.env.FIREBASE_DATABASE_ID ?? '').trim();

  const firebaseConfigured = Boolean(apiKey && projectId && appId);

  res.status(200).json({
    demoMode: true,
    firebaseConfigured,
    firebase: firebaseConfigured
      ? {
          apiKey,
          authDomain: authDomain || `${projectId}.firebaseapp.com`,
          projectId,
          storageBucket,
          messagingSenderId,
          appId,
          ...(databaseId ? { databaseId } : {}),
        }
      : null,
  });
});

// Serve built static assets
if (fs.existsSync(distDir)) {
  app.use(
    express.static(distDir, {
      index: false,
      maxAge: '1d',
      setHeaders: (res, filePath) => {
        if (filePath.endsWith('index.html')) {
          res.setHeader('Cache-Control', 'no-cache');
        }
      },
    }),
  );
}

// Express 5 compatible SPA fallback for GET requests
app.use((req, res) => {
  if (req.method !== 'GET') {
    res.status(405).json({ error: 'Method Not Allowed' });
    return;
  }
  if (req.path.startsWith('/api/')) {
    res.status(404).json({ error: 'Not Found' });
    return;
  }
  if (!fs.existsSync(indexFile)) {
    res.status(503).send('SPEED Web DEMO build not found. Run npm run build first.');
    return;
  }
  res.setHeader('Cache-Control', 'no-cache');
  res.sendFile(indexFile);
});

app.listen(port, '0.0.0.0', () => {
  console.log(`SPEED Web DEMO server listening on http://0.0.0.0:${port}`);
});
