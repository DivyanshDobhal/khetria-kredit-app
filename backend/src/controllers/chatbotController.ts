import { Request, Response } from 'express';

interface ChatResponse {
  message: string;
  suggestions: string[];
}

const KNOWLEDGE_BASE: Record<string, Record<string, ChatResponse>> = {
  en: {
    loan: {
      message: "To request a loan on Kshetra Kredit:\n1. Open the 'Borrow' tab\n2. Enter your desired loan amount (₹2,000 - ₹1,00,000)\n3. State the purpose (e.g. seeds, machinery, business)\n4. Choose a repayment term (1-24 months)\n5. Submit! Local lenders will review and fund your request.",
      suggestions: ["What interest rate will I get?", "How to boost Trust Score?", "How does UPI repayment work?"]
    },
    interest: {
      message: "Kshetra Kredit connects borrowers and lenders directly with transparent rates between 6.5% to 9.5% p.a., avoiding middlemen commissions. Your exact rate depends on your Trust Score and credit history.",
      suggestions: ["How to create a loan?", "What is Trust Score?", "Lender returns"]
    },
    trust: {
      message: "Your Trust Score (0-100) measures your reliability in the community. It increases with on-time repayments (+2 per installment), verified Aadhaar/PAN, and positive lender reviews. A score above 75 unlocks lower interest rates and higher borrowing limits!",
      suggestions: ["How to check repayment schedule?", "Borrower dashboard", "Marketplace loans"]
    },
    repayment: {
      message: "You can repay easily using any UPI app (PhonePe, Google Pay, Paytm, BHIM) directly from your Kshetra Wallet. Every timely payment directly boosts your Trust Score and credit rating.",
      suggestions: ["View my loans", "UPI add money", "Contact on WhatsApp"]
    },
    invest: {
      message: "Lenders can earn up to 8% - 9.5% annual returns by funding community-verified agricultural and small business loans. You can fund loans fractionally starting from just ₹500 to diversify your portfolio safely.",
      suggestions: ["Browse marketplace", "Lender statistics", "Risk management"]
    },
    default: {
      message: "Namaste! I am Kshetra AI, your digital financial assistant. I can guide you through loan applications, interest calculations, trust scoring, and UPI wallet management.",
      suggestions: ["How to request a loan?", "What are the interest rates?", "What is Trust Score?", "How do I invest?"]
    }
  },
  hi: {
    loan: {
      message: "क्षेत्र क्रेडिट पर लोन लेने के चरण:\n१. 'उधार लें' टैब खोलें\n२. आवश्यक राशि दर्ज करें (₹2,000 से ₹1,00,000 तक)\n३. उद्देश्य बताएं (जैसे बीज, सिंचाई पंप, व्यापार)\n४. चुकौती अवधि चुनें (1-24 महीने)\n५. सबमिट करें! समुदाय के निवेशक इसे जल्द फंड करेंगे।",
      suggestions: ["ब्याज दर क्या है?", "ट्रस्ट स्कोर कैसे बढ़ाएं?", "चुकौती कैसे करें?"]
    },
    interest: {
      message: "क्षेत्र क्रेडिट पर सीधे किसानों और स्थानीय निवेशकों को जोड़ा जाता है, जिससे ब्याज दरें केवल 6.5% से 9.5% वार्षिक रहती हैं। कोई छिपा हुआ शुल्क या बिचौलिया नहीं है।",
      suggestions: ["लोन कैसे लें?", "ट्रस्ट स्कोर क्या है?", "निवेश कैसे करें?"]
    },
    trust: {
      message: "आपका ट्रस्ट स्कोर (0-100) आपकी ईमानदारी और समय पर भुगतान का माप है। हर समय पर दी गई किश्त से +2 अंक बढ़ते हैं। 75 से अधिक स्कोर पर कम ब्याज दर और अधिक लोन मिलता है।",
      suggestions: ["लोन किश्त कैसे भरें?", "डैशबोर्ड देखें", "मार्केटप्लेस लोन"]
    },
    repayment: {
      message: "आप अपने फोन से किसी भी UPI ऐप (फोनपे, गूगल पे, पेटीएम) के जरिए सीधे अपनी किश्त भर सकते हैं। समय पर भुगतान से आपका सिबिल व ट्रस्ट स्कोर बढ़ता है।",
      suggestions: ["मेरे सक्रिय लोन", "वॉलेट में पैसे जोड़ें", "व्हाट्सएप पर सहायता"]
    },
    invest: {
      message: "निवेशक स्थानीय किसानों और व्यापारियों के सत्यापित लोन को फंड करके 8% से 9.5% तक का सुरक्षित वार्षिक रिटर्न प्राप्त कर सकते हैं। आप ₹500 से भी शुरुआत कर सकते हैं।",
      suggestions: ["मार्केटप्लेस देखें", "निवेश आंकड़े", "लोन कैसे फंड करें?"]
    },
    default: {
      message: "नमस्ते! मैं क्षेत्र AI हूँ, आपका डिजिटल वित्तीय सहायक। मैं आपको लोन प्रक्रिया, ब्याज दरों, ट्रस्ट स्कोर और UPI वॉलेट में सहायता कर सकता हूँ।",
      suggestions: ["लोन के लिए आवेदन कैसे करें?", "ब्याज दर क्या है?", "ट्रस्ट स्कोर क्या है?", "निवेश कैसे करें?"]
    }
  }
};

export const chatWithBot = async (req: Request, res: Response): Promise<void> => {
  try {
    const { query, language = 'en' } = req.body;
    const lang = language === 'hi' ? 'hi' : 'en';
    const lowerQuery = (query || '').toLowerCase().trim();
    const langDict = KNOWLEDGE_BASE[lang];

    let matchKey = 'default';

    if (lowerQuery.includes('loan') || lowerQuery.includes('borrow') || lowerQuery.includes('लोन') || lowerQuery.includes('उधार') || lowerQuery.includes('ऋण')) {
      matchKey = 'loan';
    } else if (lowerQuery.includes('interest') || lowerQuery.includes('rate') || lowerQuery.includes('ब्याज') || lowerQuery.includes('दर')) {
      matchKey = 'interest';
    } else if (lowerQuery.includes('trust') || lowerQuery.includes('score') || lowerQuery.includes('ट्रस्ट') || lowerQuery.includes('स्कोर') || lowerQuery.includes('क्रेडिट')) {
      matchKey = 'trust';
    } else if (lowerQuery.includes('repay') || lowerQuery.includes('schedule') || lowerQuery.includes('चुकौती') || lowerQuery.includes('किश्त') || lowerQuery.includes('भुगतान')) {
      matchKey = 'repayment';
    } else if (lowerQuery.includes('invest') || lowerQuery.includes('fund') || lowerQuery.includes('निवेश') || lowerQuery.includes('कमाई')) {
      matchKey = 'invest';
    }

    const response = langDict[matchKey] || langDict.default;
    res.json(response);
  } catch (error: any) {
    res.status(500).json({ message: 'Internal server error', error: error.message });
  }
};
