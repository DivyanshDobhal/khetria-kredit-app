import express, { Request, Response, NextFunction } from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import { checkDatabaseConnection, prisma } from './utils/prisma';

import authRoutes from './routes/authRoutes';
import loanRoutes from './routes/loanRoutes';
import dashboardRoutes from './routes/dashboardRoutes';
import walletRoutes from './routes/walletRoutes';
import chatbotRoutes from './routes/chatbotRoutes';

dotenv.config();

const app = express();

app.use(cors({
  origin: true,
  credentials: true,
  methods: ['GET', 'POST', 'PUT', 'DELETE', 'PATCH', 'OPTIONS'],
  allowedHeaders: ['Content-Type', 'Authorization', 'x-language', 'Accept']
}));

app.use(express.json());

// Request logging middleware
app.use((req: Request, _res: Response, next: NextFunction) => {
  console.log(`${new Date().toISOString()} - ${req.method} ${req.originalUrl || req.path}`);
  next();
});

// Root & Health Status
app.get(['/', '/api'], (_req: Request, res: Response) => {
  res.json({
    name: 'Kshetra Kredit Native Android Backend',
    version: '1.0.0',
    database: 'PostgreSQL (kshetra_kredit_android)',
    status: 'healthy',
    timestamp: new Date().toISOString()
  });
});

app.get(['/api/health', '/health'], async (_req: Request, res: Response) => {
  const dbStatus = await checkDatabaseConnection();
  if (dbStatus.connected) {
    res.json({
      status: 'OK',
      database: 'connected',
      dbEngine: 'PostgreSQL',
      latencyMs: dbStatus.latencyMs,
      timestamp: new Date().toISOString()
    });
  } else {
    res.status(503).json({
      status: 'ERROR',
      database: 'disconnected',
      error: dbStatus.error,
      timestamp: new Date().toISOString()
    });
  }
});

// Notifications endpoint
app.get('/api/notifications', async (req: Request, res: Response) => {
  try {
    const authHeader = req.headers.authorization;
    if (!authHeader) {
      res.status(401).json({ message: 'Token required' });
      return;
    }
    const notifications = await prisma.notification.findMany({
      orderBy: { createdAt: 'desc' },
      take: 20
    });
    res.json({ notifications });
  } catch (error: any) {
    res.status(500).json({ error: error.message });
  }
});

// API Routes
app.use(['/api/auth', '/auth'], authRoutes);
app.use(['/api/loans', '/loans'], loanRoutes);
app.use(['/api/dashboard', '/dashboard'], dashboardRoutes);
app.use(['/api/wallet', '/wallet'], walletRoutes);
app.use(['/api/chatbot', '/chatbot'], chatbotRoutes);

// 404 Handler
app.use((req: Request, res: Response) => {
  res.status(404).json({
    message: 'Route not found',
    path: req.originalUrl || req.path
  });
});

// Global Error Handler
app.use((err: any, _req: Request, res: Response, _next: NextFunction) => {
  console.error('Unhandled Server Error:', err);
  res.status(500).json({
    message: 'Internal server error',
    error: process.env.NODE_ENV === 'development' ? err.message : undefined
  });
});

const PORT = process.env.PORT || 5001;

if (process.env.NODE_ENV !== 'test') {
  app.listen(PORT, () => {
    console.log(`🚀 Kshetra Kredit Android Backend running on port ${PORT}`);
    console.log(`📊 Health check: http://localhost:${PORT}/api/health`);
    console.log(`🐘 Connected to PostgreSQL db: kshetra_kredit_android`);
  });
}

export default app;
