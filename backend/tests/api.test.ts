import request from 'supertest';
import app from '../src/index';

describe('Kshetra Kredit Android Backend API Health', () => {
  it('GET /api should return healthy status and PostgreSQL info', async () => {
    const res = await request(app).get('/api');
    expect(res.status).toBe(200);
    expect(res.body.name).toBe('Kshetra Kredit Native Android Backend');
    expect(res.body.database).toContain('PostgreSQL');
  });

  it('POST /api/chatbot should respond with bilingual financial guidance', async () => {
    const res = await request(app)
      .post('/api/chatbot')
      .send({ query: 'How do I create a loan request?', language: 'en' });
    expect(res.status).toBe(200);
    expect(res.body.message).toBeDefined();
    expect(res.body.suggestions).toBeInstanceOf(Array);
  });
});
