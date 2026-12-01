import { Request, Response } from 'express';
import { validationResult } from 'express-validator';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import { prisma } from '../utils/prisma';
import { AuthRequest } from '../middleware/authMiddleware';
import { Role } from '@prisma/client';

export const register = async (req: Request, res: Response): Promise<void> => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ errors: errors.array() });
      return;
    }

    const { name, email, password, role, phone } = req.body;

    const existingUser = await prisma.user.findUnique({
      where: { email: email.toLowerCase() }
    });

    if (existingUser) {
      res.status(409).json({ message: 'User with this email already exists' });
      return;
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const userRole = role === 'LENDER' ? Role.LENDER : Role.BORROWER;

    const user = await prisma.user.create({
      data: {
        name,
        email: email.toLowerCase(),
        password: hashedPassword,
        phone,
        role: userRole,
        creditScore: userRole === Role.BORROWER ? 650 : 780,
        trustScore: 75,
        walletBalance: userRole === Role.BORROWER ? 5000.0 : 50000.0,
      },
      select: {
        id: true,
        name: true,
        email: true,
        phone: true,
        role: true,
        creditScore: true,
        trustScore: true,
        walletBalance: true,
        createdAt: true
      }
    });

    const secret = process.env.JWT_SECRET || 'kshetra_kredit_android_super_secret_jwt_key_2026';
    const token = jwt.sign(
      { id: user.id, email: user.email, role: user.role },
      secret,
      { expiresIn: '7d' }
    );

    res.status(201).json({
      message: 'Registration successful',
      token,
      user
    });
  } catch (error: any) {
    console.error('Register error:', error);
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const login = async (req: Request, res: Response): Promise<void> => {
  const ip = req.ip || req.socket.remoteAddress;
  const userAgent = req.headers['user-agent'];

  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      res.status(400).json({ errors: errors.array() });
      return;
    }

    const { email, password } = req.body;
    const lowerEmail = email.toLowerCase();

    const user = await prisma.user.findUnique({
      where: { email: lowerEmail }
    });

    if (!user) {
      await prisma.loginHistory.create({
        data: {
          email: lowerEmail,
          success: false,
          failureReason: 'User not found',
          ipAddress: ip,
          userAgent
        }
      });
      res.status(401).json({ message: 'Invalid email or password' });
      return;
    }

    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) {
      await prisma.loginHistory.create({
        data: {
          userId: user.id,
          email: lowerEmail,
          success: false,
          failureReason: 'Incorrect password',
          ipAddress: ip,
          userAgent
        }
      });
      res.status(401).json({ message: 'Invalid email or password' });
      return;
    }

    // Update login statistics
    await prisma.user.update({
      where: { id: user.id },
      data: {
        lastLogin: new Date(),
        loginCount: { increment: 1 }
      }
    });

    await prisma.loginHistory.create({
      data: {
        userId: user.id,
        email: lowerEmail,
        success: true,
        ipAddress: ip,
        userAgent
      }
    });

    const secret = process.env.JWT_SECRET || 'kshetra_kredit_android_super_secret_jwt_key_2026';
    const token = jwt.sign(
      { id: user.id, email: user.email, role: user.role },
      secret,
      { expiresIn: '7d' }
    );

    res.json({
      message: 'Login successful',
      token,
      user: {
        id: user.id,
        name: user.name,
        email: user.email,
        phone: user.phone,
        role: user.role,
        creditScore: user.creditScore,
        trustScore: user.trustScore,
        walletBalance: user.walletBalance
      }
    });
  } catch (error: any) {
    console.error('Login error:', error);
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const getCurrentUser = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const user = await prisma.user.findUnique({
      where: { id: req.user!.id },
      select: {
        id: true,
        name: true,
        email: true,
        phone: true,
        role: true,
        creditScore: true,
        trustScore: true,
        walletBalance: true,
        lastLogin: true,
        createdAt: true
      }
    });

    if (!user) {
      res.status(404).json({ message: 'User not found' });
      return;
    }

    res.json({ user });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const switchRole = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const currentUser = await prisma.user.findUnique({
      where: { id: req.user!.id }
    });

    if (!currentUser) {
      res.status(404).json({ message: 'User not found' });
      return;
    }

    const newRole = currentUser.role === Role.BORROWER ? Role.LENDER : Role.BORROWER;

    const updatedUser = await prisma.user.update({
      where: { id: currentUser.id },
      data: { role: newRole },
      select: {
        id: true,
        name: true,
        email: true,
        role: true,
        creditScore: true,
        trustScore: true,
        walletBalance: true
      }
    });

    const secret = process.env.JWT_SECRET || 'kshetra_kredit_android_super_secret_jwt_key_2026';
    const newToken = jwt.sign(
      { id: updatedUser.id, email: updatedUser.email, role: updatedUser.role },
      secret,
      { expiresIn: '7d' }
    );

    res.json({
      message: `Role switched to ${newRole}`,
      token: newToken,
      user: updatedUser
    });
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};

export const logout = async (_req: AuthRequest, res: Response): Promise<void> => {
  res.json({ message: 'Logged out successfully' });
};
